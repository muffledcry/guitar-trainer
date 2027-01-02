from pathlib import Path
from fontTools import subset
from fontTools.ttLib import TTFont
import base64,io
p=Path('round7r1/Round 7R1 Prototype.html')
s=p.read_text()
root=Path('/usr/share/fonts/truetype/artifacts')
license_texts=[(root/'fraunces/OFL.txt').read_text(),(root/'inter/OFL.txt').read_text()]
# Music copyright and complete OFL text, identical license version, retained from installed font metadata.
noto=TTFont('/usr/share/fonts/truetype/noto/NotoMusic-Regular.ttf')
license_texts.append('Noto Music: '+noto['name'].getDebugName(0)+'\n'+noto['name'].getDebugName(13)+'\n'+noto['name'].getDebugName(14)+'\nFull SIL OFL 1.1 terms reproduced above.\n')
notices="Prototype subsets — family names changed to ScoreStage; fallback for unbundled Unicode.\n\n"+'\n\n'.join(license_texts)
Path('round7r1/FONT-LICENSES.txt').write_text(notices)
faces=[]
paths=[
(root/'fraunces/Fraunces_400Regular.ttf','ScoreStage Display',400),
(root/'fraunces/Fraunces_700Bold.ttf','ScoreStage Display',700),
(root/'inter/Inter_400Regular.ttf','ScoreStage UI',400),
(root/'inter/Inter_700Bold.ttf','ScoreStage UI',700),
(Path('/usr/share/fonts/truetype/noto/NotoMusic-Regular.ttf'),'ScoreStage Music',400)]
for file,family,w in paths:
 f=TTFont(file)
 opt=subset.Options();opt.name_IDs=['*'];opt.name_legacy=True;opt.name_languages=['*']
 sub=subset.Subsetter(options=opt)
 if family=='ScoreStage Music':sub.populate(unicodes=[0x1D11E,0x1D13D,0x1D13E,0x266D,0x266E,0x266F])
 else:sub.populate(unicodes=set(range(32,127))|set(range(0xA0,0x180))|set(range(0x2000,0x2070))|{0x2190,0x2191,0x2192,0x2193,0x266D,0x266E,0x266F,0x2713,0x2715,0x25B6,0x25A0,0x25C0})
 sub.subset(f)
 post=family.replace(' ','')+('-Bold' if w==700 else '-Regular')
 for n in f['name'].names:
  if n.nameID in (1,16):v=family
  elif n.nameID==4:v=family+(' Bold' if w==700 else ' Regular')
  elif n.nameID==6:v=post
  else:continue
  n.string=v.encode(n.getEncoding(),errors='replace')
 b=io.BytesIO();f.save(b);enc=base64.b64encode(b.getvalue()).decode()
 faces.append('@font-face{font-family:"'+family+'";font-weight:'+str(w)+';font-style:normal;font-display:swap;src:url(data:font/ttf;base64,'+enc+') format("truetype")}')
 print(family,w,len(b.getvalue()))
s=s.replace('font-family:Fraunces,','font-family:"ScoreStage Display",Fraunces,').replace('font-family:Inter,','font-family:"ScoreStage UI",Inter,').replace('font-family:Archivo,','font-family:"ScoreStage UI",Archivo,').replace('font-family:"Noto Music",','font-family:"ScoreStage Music","Noto Music",')
s=s.replace('<style>','<style>\n/* Embedded local, renamed OFL font subsets; licenses included below. */\n'+'\n'.join(faces)+'\n',1)
s=s.replace('</head>','<!--\n'+notices.replace('--','- -')+'\n-->\n</head>',1)
p.write_text(s)

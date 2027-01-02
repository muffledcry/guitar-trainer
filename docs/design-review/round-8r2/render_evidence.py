from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import json,hashlib,sys
from datetime import date
p=Path(sys.argv[1]);d=json.loads((p/'results.json').read_text())
for c in d['captures']:
    assert hashlib.sha256((p/(c['name']+'.png')).read_bytes()).hexdigest()==c['sha256']
pages=[]
font=lambda n: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',n)
bold=lambda n: ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',n)
passed=sum(c['pass'] for c in d['checks'])
def page(title,subtitle,pairs):
    im=Image.new('RGB',(1600,1050),'#f4f1ea');dr=ImageDraw.Draw(im)
    dr.text((38,28),'SCORE & STAGE  /  ACTUAL BROWSER EVIDENCE',font=bold(22),fill='#5f4832')
    dr.text((38,64),title,font=bold(35),fill='#20211e')
    dr.text((38,112),subtitle,font=font(19),fill='#4f5048')
    cursor=38; avail=1524
    for label,names,width in pairs:
        dr.text((cursor,153),label,font=bold(19),fill='#20211e')
        y=190
        for name in names:
            img=Image.open(p/(name+'.png')).convert('RGB'); img.thumbnail((width-10,(790//len(names))-32),Image.Resampling.LANCZOS)
            im.paste(img,(cursor+(width-img.width)//2,y));dr.text((cursor+3,y+img.height+4),name,font=font(14),fill='#44443e')
            y+=790//len(names)
        cursor+=width+26
    dr.line((38,1000,1562,1000),fill='#afa99d',width=1)
    dr.text((38,1014),f'Chromium {d["browser"]}  |  {passed}/{len(d["checks"])} checks  |  {d["sha256"][:16]}…  |  scaled captures, not native UI',font=font(16),fill='#4f5048')
    dr.text((1500,1014),str(len(pages)+1),font=bold(17),fill='#4f5048');pages.append(im)
for family in ['home','learn','play','create','progress','perform-ready','perform-active']:
    for theme in ['light','dark']:
        page(f'{family.replace("-"," ").title()} · {theme.title()}','Same actual page state, compact and expanded viewport', [('360 × 800',[f'360x800-{theme}-{family}'],400),('1366 × 768',[f'1366x768-{theme}-{family}'],1090)])
for theme in ['light','dark']:
    page(f'Constrained layouts · {theme.title()}','320 × 640 and short landscape: immediate action and transport', [('320 × 640',[f'320x640-{theme}-home',f'320x640-{theme}-perform-200pct-HC'],450),('800 × 360',[f'800x360-{theme}-home',f'800x360-{theme}-perform-200pct-HC'],1040)])
    page(f'Square and large text · {theme.title()}','Actual score and 200% text/high-contrast evidence', [('600 × 600',[f'600x600-{theme}-perform-ready',f'600x600-{theme}-perform-200pct-HC'],735),('1366 × 768',[f'1366x768-{theme}-perform-200pct',f'1366x768-{theme}-perform-200pct-HC'],735)])
out=p.parent/'Score-and-Stage-Actual-Browser-Evidence.pdf'
pages[0].save(out,save_all=True,append_images=pages[1:],resolution=144,quality=88)
print(len(pages),out.stat().st_size,hashlib.sha256(out.read_bytes()).hexdigest())

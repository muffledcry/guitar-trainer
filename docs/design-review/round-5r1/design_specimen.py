"""Offline static design target, not a browser or app screenshot. Exact original supplied score events."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import json,re,math
ROOT=Path(__file__).parent
html=(ROOT/'Round 5R1 Prototype.html').read_text()
# The original score's explicit object list (source syntax is JS object literals).
data=re.search(r'const EVENTS=\[(.*?)\];',html,re.S).group(1)
data=re.sub(r'(\b\w+)\s*:',r'"\1":',data)
events=json.loads('['+data+']')
F='/usr/share/fonts/truetype/artifacts/fraunces/Fraunces_'
I='/usr/share/fonts/truetype/artifacts/inter/Inter_'
fonts={}
def font(size,serif=False,bold=False):
 k=(size,serif,bold)
 if k not in fonts: fonts[k]=ImageFont.truetype((F if serif else I)+('700Bold.ttf' if bold else '400Regular.ttf'),size)
 return fonts[k]
THEMES={'Paper':dict(bg='#FBF8F1',surface='#FFFFFF',surface2='#F1EBDD',ink='#171410',muted='#5F5540',accent='#9E2F16',on='#FFFFFF',line='#C9BBA0',border='#5F5540',gold='#765B10',sel='#F3E3BC',bad='#8F1F10',badbg='#F6DCD2'),
 'Stage':dict(bg='#16120E',surface='#211B14',surface2='#2C241A',ink='#F5EDDC',muted='#C4B294',accent='#E88A5A',on='#1E1408',line='#5A4A33',border='#C4B294',gold='#D9B45C',sel='#3A2C10',bad='#E88A6A',badbg='#3A1C10')}
def draw_view(W,H,theme):
 c=THEMES[theme]; im=Image.new('RGB',(W,H),c['bg']);d=ImageDraw.Draw(im); compact=W<600
 def text(x,y,t,size=14,color='ink',serif=False,bold=False,anchor=None):d.text((x,y),t,font=font(size,serif,bold),fill=c.get(color,color),anchor=anchor)
 def line(x1,y1,x2,y2,color='line',width=1):d.line((x1,y1,x2,y2),fill=c.get(color,color),width=width)
 def box(l,t,r,b,fill='surface',border='line',rad=12,width=1):d.rounded_rectangle((l,t,r,b),radius=rad,fill=c.get(fill,fill),outline=c.get(border,border),width=width)
 def button(l,t,r,b,title,kind='normal',size=14):
  bg,fg,bd={'normal':('surface','ink','border'),'primary':('accent','on','accent'),'stop':('badbg','bad','bad'),'selected':('sel','ink','border')}[kind];box(l,t,r,b,bg,bd,8,2);text((l+r)//2,(t+b)//2,title,size,fg,bold=True,anchor='mm')
 # top mark: vertical strings and a soundhole ring (original simple glyph)
 mx=18 if compact else 36
 d.ellipse((mx,18,mx+26,44),outline=c['accent'],width=2)
 for q in range(3):line(mx+9+q*4,16,mx+9+q*4,46,'accent',1)
 text(mx+37,14,'Score & Stage',24 if compact else 29,serif=True,bold=True)
 text(mx+39,47,'GUITAR TRAINER',9 if compact else 10,'muted',bold=True)
 button(W-(68 if compact else 124),15,W-mx,63 if compact else 65,'Exit',size=13)
 line(mx,69,W-mx,69)
 if compact: L=14; R=W-14; top=87; rail=None; bottom=574
 else: L=36;R=1000;top=94;rail=(1020,94,W-36,593);bottom=593
 # top hierarchy
 text(L+4,top,'PRACTICE / ORIGINAL STUDY',10 if compact else 12,'gold',bold=True)
 text(L+4,top+20,'Mid-phrase',28 if compact else 38,serif=True,bold=True)
 text(L+4,top+(56 if compact else 67),'Measure 2 of 2  •  Beat 2' if compact else 'Measure 2 of 2  ·  Beat 2  ·  Step 3 of 4',13 if compact else 16,'muted')
 if not compact:text(R-4,top+66,'72 BPM',19,'accent',bold=True,anchor='ra')
 # visual phrase area; show measure 2 compact, two wide. Source-bound exact durations.
 y0=top+(88 if compact else 100); scorebot=bottom-(35 if compact else 30)
 box(L,y0,R,scorebot,'surface','line',14)
 text(L+15,y0+14,'G MAJOR   /   4/4',10 if compact else 13,'gold',bold=True)
 text(R-15,y0+14,'STANDARD • CAPO 0',9 if compact else 12,'muted',anchor='ra')
 st_left=L+13; st_right=R-14; st_top=y0+(78 if compact else 65)
 spacing=9 if compact else 14
 staff_bottom=st_top+4*spacing
 for k in range(5):line(st_left,st_top+k*spacing,st_right,st_top+k*spacing,'ink',1)
 # Use the installed Noto Music glyph and a drawn sharp; avoid font tofu.
 clefx=st_left+12
 music=ImageFont.truetype('/usr/share/fonts/truetype/noto/NotoMusic-Regular.ttf',39 if compact else 57)
 bb=d.textbbox((0,0),'𝄞',font=music)
 d.text((clefx-(bb[0]+bb[2])/2,staff_bottom-2*spacing-(bb[1]+bb[3])/2),'𝄞',font=music,fill=c['ink'])
 sx=st_left+33;sy=st_top
 line(sx-2,sy-8,sx-2,sy+8,'ink',1);line(sx+3,sy-10,sx+3,sy+6,'ink',1)
 line(sx-5,sy-3,sx+6,sy-6,'ink',2);line(sx-5,sy+3,sx+6,sy,'ink',2)
 text(st_left+48,st_top+1,'4',13 if compact else 18,'ink',bold=True)
 text(st_left+48,st_top+2*spacing+3,'4',13 if compact else 18,'ink',bold=True)
 start=st_left+(74 if compact else 104); nbeats=4 if compact else 8
 beatw=(st_right-start-10)/nbeats
 if not compact:
  xm=start+beatw*4-6;line(round(xm),st_top,round(xm),staff_bottom,'ink',1)
  text(start+beatw*4,st_top-28,'M. 2',12,'muted',bold=True)
 else:text(start,st_top-25,'M. 2',11,'muted',bold=True)
 off=4 if compact else 0
 current=5
 xcur=round(start+(current-off)*beatw)
 # translucent-like pale guide with exact no-blue accent outline
 line(xcur,st_top-18,xcur,scorebot-34,'accent',3)
 d.polygon([(xcur-5,st_top-18),(xcur+5,st_top-18),(xcur,st_top-10)],fill=c['accent'])
 letters={'C':0,'D':1,'E':2,'F':3,'G':4,'A':5,'B':6}
 tab_top=staff_bottom+(107 if compact else 126)
 for si in range(6):line(st_left,tab_top+si*(10 if compact else 14),st_right,tab_top+si*(10 if compact else 14),'muted',1)
 text(st_left+2,tab_top+12,'TAB',10 if compact else 12,'muted',bold=True)
 for e in events:
  if compact and e['measure']!=2:continue
  x=round(start+(e['onset']-off)*beatw)
  if e['midi'] is None:
   # Draw minimal distinct rest mark; note that actual app font will render engraving.
   symbol='𝄾' if e['dur']==.5 else '𝄽'
   mf=ImageFont.truetype('/usr/share/fonts/truetype/noto/NotoMusic-Regular.ttf',23 if compact else 30)
   bb=d.textbbox((0,0),symbol,font=mf);d.text((x-(bb[0]+bb[2])/2,st_top+2*spacing-(bb[1]+bb[3])/2),symbol,font=mf,fill=c['ink'])
   continue
  y=round(staff_bottom-((int(e['name'][-1])*7+letters[e['name'][0]])-(4*7+2))*spacing/2)
  ly=staff_bottom+spacing
  while ly<=y+2:
   line(x-10,ly,x+10,ly,'ink',1);ly+=spacing
  rx=6 if compact else 8;ry=4 if compact else 5
  d.ellipse((x-rx,y-ry,x+rx,y+ry),fill=c['surface'] if e['dur']>=2 else c['ink'],outline=c['ink'],width=2)
  if e['dur']!=4:
   stem=x+rx-1 if e['voice']=='melody' else x-rx+1
   line(stem,y,stem,y+(-23 if e['voice']=='melody' else 23),'ink',2)
  if e['dur']==1.5:d.ellipse((x+rx+4,y-2,x+rx+8,y+2),fill=c['ink'])
  if e.get('tieTo'):
   x2=round(start+(next(t['onset'] for t in events if t['id']==e['tieTo'])-off)*beatw)
   d.arc((x,y-20,x2,y-3),195,345,fill=c['ink'],width=2)
  ty=tab_top+(e['string']-1)*(10 if compact else 14)
  d.rectangle((x-9,ty-7,x+9,ty+7),fill=c['surface'])
  text(x,ty,str(e['fret']),11 if compact else 14,'ink',bold=True,anchor='mm')
 # prompt below score
 text(L+16,scorebot-26,'Guidance on  ·  Sounding-pitch notation',10 if compact else 13,'muted')
 if rail:
  l,t,r,b=rail;box(l,t,r,b,'surface','line',14)
  text(l+20,t+19,'YOUR PRACTICE',11,'gold',bold=True);text(l+20,t+40,'Context',29,serif=True,bold=True)
  line(l+20,t+85,r-20,t+85)
  text(l+20,t+103,'03 / 04',12,'accent',bold=True);text(l+20,t+124,'Rejoin the phrase',21,serif=True,bold=True)
  line(l+20,t+165,r-20,t+165)
  pairs=[('SECTION','Measure 2 · beat 2'),('VOICES','Melody + bass'),('CUES','Guidance on'),('LISTEN','Off · no mic')]
  for i,(a,bx) in enumerate(pairs):
   yy=t+182+i*48;text(l+20,yy,a,10,'muted',bold=True);text(l+20,yy+15,bx,15,'ink',bold=True)
  button(l+20,t+381,r-20,t+433,'Context controls')
  text(l+20,t+447,'Simulated score. No audio.',11,'muted')
 else:
  button(L,scorebot+6,R,scorebot+54,'Context & score options',size=14)
 # bottom stable footer
 fy=H-(177 if compact else 144);d.rectangle((0,fy,W,H),fill=c['surface']);line(0,fy,W,fy,'border')
 if compact:
  button(14,fy+12,106,fy+70,'STOP','stop',15);button(114,fy+12,232,fy+70,'Pause','primary',16)
  text(242,fy+17,'72 BPM',14,'ink',bold=True);text(242,fy+40,'Beat 2',12,'muted')
  bw=(W-28-4*6)//5
  for idx,t in enumerate(['Prev','− BPM','+ BPM','Loop','Next']):
   x=14+idx*(bw+6);button(x,fy+79,x+bw,fy+132,t,size=11)
  text(14,fy+146,'Loop off',12,'muted',bold=True);text(W-14,fy+146,'No audio · prototype',10,'muted',anchor='ra')
 else:
  button(36,fy+19,162,fy+82,'STOP','stop',17);button(174,fy+19,337,fy+82,'Pause','primary',19)
  text(354,fy+23,'72 BPM',25,'ink',bold=True);text(354,fy+57,'M. 2 • Beat 2',13,'muted')
  for idx,t in enumerate(['Previous','Tempo −','Tempo +','Loop off','Next']):
   x=534+idx*154;button(x,fy+19,x+143,fy+82,t,size=15)
  text(36,fy+105,'Performance workspace · simulated playback only',12,'muted')
  text(W-36,fy+105,'THEME: '+theme.upper(),11,'gold',bold=True,anchor='ra')
 return im
for theme in THEMES:
 for W,H in [(1366,768),(360,800)]:
  im=draw_view(W,H,theme);im.save(ROOT/f'Score-and-Stage-{theme}-{W}x{H}.png')
# two matched theme rows, exact sizes, labels outside viewport
board=Image.new('RGB',(1790,1710),'#F5F1EA');d=ImageDraw.Draw(board)
for i,theme in enumerate(THEMES):
 y=42+i*840
 d.text((18,y-29),theme.upper()+" • STATIC DESIGN TARGET (not a browser screenshot)",font=font(16,bold=True),fill='#29231B')
 board.paste(Image.open(ROOT/f'Score-and-Stage-{theme}-1366x768.png'),(18,y))
 board.paste(Image.open(ROOT/f'Score-and-Stage-{theme}-360x800.png'),(1400,y))
board.save(ROOT/'Score-and-Stage-Performance-Design-Specimen.png')

"""Static design specifications generated locally, NOT screenshots of HTML.
Uses author-supplied exact original score event fixture; no external music.
"""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import json, re
ROOT=Path(__file__).parent
src=(ROOT/'Round 7R1 Prototype.html').read_text()
raw=re.search(r'const EVENTS=\[(.*?)\];',src,re.S).group(1)
events=json.loads('['+re.sub(r'(\b\w+)\s*:',r'"\1":',raw)+']')
F='/usr/share/fonts/truetype/artifacts/fraunces/Fraunces_'
I='/usr/share/fonts/truetype/artifacts/inter/Inter_'
M='/usr/share/fonts/truetype/noto/NotoMusic-Regular.ttf'
fonts={}
def font(n,serif=False,bold=False):
 k=(n,serif,bold)
 if k not in fonts:fonts[k]=ImageFont.truetype((F if serif else I)+('700Bold.ttf' if bold else '400Regular.ttf'),n)
 return fonts[k]
themes={'Paper':dict(bg='#FBF8F1',surface='#FFFFFF',surface2='#F1EBDD',ink='#171410',muted='#5F5540',accent='#9E2F16',on='#FFFFFF',line='#C9BBA0',border='#5F5540',gold='#765B10',sel='#F3E3BC',bad='#8F1F10',badbg='#F6DCD2',good='#3F5A1E'),
 'Stage':dict(bg='#16120E',surface='#211B14',surface2='#2C241A',ink='#F5EDDC',muted='#C4B294',accent='#E88A5A',on='#1E1408',line='#5A4A33',border='#C4B294',gold='#D9B45C',sel='#3A2C10',bad='#E88A6A',badbg='#3A1C10',good='#ACBE79')}
FAMILIES=['Today','Learn','Play','Create','Progress','Performance']
class Canvas:
 def __init__(self,W,H,theme,family):
  self.W=W;self.H=H;self.c=themes[theme];self.im=Image.new('RGB',(W,H),self.c['bg']);self.d=ImageDraw.Draw(self.im);self.small=W<600;self.Family=family;self.targets=[]
 def tx(self,x,y,s,n=14,color='ink',serif=False,bold=False,anchor=None):
  self.d.text((x,y),s,font=font(n,serif,bold),fill=self.c.get(color,color),anchor=anchor)
 def line(self,x,y,x2,y2,color='line',w=1):self.d.line((x,y,x2,y2),fill=self.c.get(color,color),width=w)
 def rect(self,x,y,x2,y2,fill='surface',border='line',r=12,w=1):
  self.d.rounded_rectangle((x,y,x2,y2),radius=r,fill=self.c.get(fill,fill),outline=self.c.get(border,border),width=w)
 def action(self,x,y,x2,y2,t,kind='normal',n=14):
  bg,fg,border={'normal':('surface','ink','border'),'primary':('accent','on','accent'),'stop':('badbg','bad','bad'),'selected':('sel','ink','border')}[kind]
  assert x2-x>=48 and y2-y>=48,(t,x2-x,y2-y)
  self.targets.append([t,x,y,x2,y2])
  self.rect(x,y,x2,y2,bg,border,9,2);self.tx((x+x2)/2,(y+y2)/2,t,n,fg,bold=True,anchor='mm')
 def label(self,x,y,t):self.tx(x,y,t.upper(),10 if self.small else 12,'gold',bold=True)
 def header(self):
  W,H=self.W,self.H;L=20 if self.small else 36
  # Original rosette/string motif from the established direction, deliberately quiet.
  cx=L+16;cy=34
  for r in [15,11,7]:self.d.ellipse((cx-r,cy-r,cx+r,cy+r),outline=self.c['accent'],width=1)
  for dx in [-6,-2,2,6]:self.line(cx+dx,cy-13,cx+dx,cy+13,'accent')
  self.tx(L+39,20,'Score & Stage',22 if self.small else 29,serif=True,bold=True)
  if self.small:self.label(W-20-self.d.textlength(self.Family.upper(),font=font(10,bold=True)),26,self.Family)
  else:self.tx(W-36,28,self.Family,18,'muted',serif=True,bold=True,anchor='ra')
  self.line(L,62,W-L,62,'line')
 def bottom(self):
  h=self.H;w=self.W
  if self.Family=='Performance':return
  if self.small:
   y=h-76;self.d.rectangle((0,y,w,h),fill=self.c['surface']);self.line(0,y,w,y,'border')
   for i,f in enumerate(FAMILIES[:5]):
    x=i*w/5
    if self.Family==f:self.rect(x+4,y+7,x+w/5-4,y+60,'sel','border',8)
    self.tx(x+w/10,y+20,['I','II','III','IV','V'][i],11,'accent' if self.Family==f else 'muted',bold=True,anchor='mm')
    self.tx(x+w/10,y+44,f,11,'ink',bold=self.Family==f,anchor='mm')
    self.targets.append([f,x,y,x+w/5,y+64])
  else:
   self.rect(36,86,177,h-80,'surface','line',12);self.label(50,104,'STUDIO')
   for i,f in enumerate(FAMILIES[:5]):self.action(48,136+i*65,165,190+i*65,f,'selected' if f==self.Family else 'normal')
   self.tx(52,482,'Private',14,'muted',bold=True);self.tx(52,504,'by default',13,'muted')
   y=h-66;self.d.rectangle((0,y,w,h),fill=self.c['surface']);self.line(0,y,w,y,'border')
   self.action(195,y+8,334,y+56,'Play study','primary independent'.split()[0])
   self.action(346,y+8,454,y+56,'STOP','stop')
   self.action(466,y+8,580,y+56,'Tuner')
   self.tx(w-36,y+24,'Practice transport · original study · simulated',14,'muted',anchor='ra')
 def title(self,title,sub):
  x=20 if self.small else 195
  self.label(x,82,'YOUR STUDIO / '+self.Family)
  self.tx(x,103,title,29 if self.small else 43,serif=True,bold=True)
  self.tx(x,145 if self.small else 160,sub,12 if self.small else 16,'muted')
 def head(self,x,y,t,sub=None):
  self.tx(x,y,t,20 if self.small else 26,serif=True,bold=True)
  if sub:self.tx(x,y+(28 if self.small else 35),sub,13 if self.small else 16,'muted')
 def score(self,x,y,r,b,measure=1,tab=False,both=False,cursor=None):
  self.rect(x,y,r,b,'surface','line',13);self.label(x+14,y+11,'G MAJOR / 4/4')
  self.tx(r-14,y+13,'GUITAR TREBLE 8vb' if not tab else 'STANDARD / CAPO 0',9 if self.small else 12,'muted',anchor='ra')
  d=self.d;staff_x=x+13;staff_r=r-14
  step=5 if self.small else 7
  top=y+(76 if self.small else 82);base=top+8*step
  for i in range(5):self.line(staff_x,top+i*2*step,staff_r,top+i*2*step,'ink')
  mf=ImageFont.truetype(M,35 if self.small else 48);bb=d.textbbox((0,0),'𝄞',font=mf)
  d.text((staff_x+12-(bb[0]+bb[2])/2,base-4*step-(bb[1]+bb[3])/2),'𝄞',font=mf,fill=self.c['ink']);self.tx(staff_x+12,base+12,'8',11,bold=True,anchor='ma')
  sx=staff_x+30;sy=top
  self.line(sx-2,sy-7,sx-2,sy+8,'ink');self.line(sx+3,sy-9,sx+3,sy+6,'ink');self.line(sx-5,sy-2,sx+6,sy-5,'ink',2);self.line(sx-5,sy+4,sx+6,sy+1,'ink',2)
  for yy in (top+step,top+5*step):self.tx(staff_x+43,yy,'4',13 if self.small else 17,bold=True,anchor='ma')
  start=staff_x+(70 if self.small else 90);count=8 if both else 4;bw=(staff_r-start-12)/count;off=0 if both else (measure-1)*4
  if both:
   bar=round(start+4*bw-4);self.line(bar,top,bar,base,'ink');self.label(bar+6,top-22,'M2')
  else:self.label(x+14,y+32,'M'+str(measure))
  self.line(staff_r,top,staff_r,base,'ink',2)
  if cursor is not None:
   xx=round(start+(cursor-off)*bw);self.line(xx,top-16,xx,base+12*step+28,'accent',3);d.polygon([(xx-5,top-16),(xx+5,top-16),(xx,top-7)],fill=self.c['accent'])
  letters=dict(C=0,D=1,E=2,F=3,G=4,A=5,B=6)
  tabtop=base+12*step+25
  if tab:
   gap=9 if self.small else 13
   for q in range(6):self.line(staff_x,tabtop+q*gap,staff_r,tabtop+q*gap,'muted')
   self.tx(staff_x,tabtop+gap,'TAB',10,'muted',bold=True)
  for e in events:
   if not both and e['measure']!=measure:continue
   xx=round(start+(e['onset']-off)*bw)
   if e['midi'] is None:
    g='𝄾' if e['dur']==.5 else '𝄽';f=ImageFont.truetype(M,20 if self.small else 28);bb=d.textbbox((0,0),g,font=f);d.text((xx-(bb[0]+bb[2])/2,top+4*step-(bb[1]+bb[3])/2),g,font=f,fill=self.c['ink']);continue
   yy=base-(((int(e['name'][-1])+1)*7+letters[e['name'][0]])-30)*step
   ly=base+step*2
   while ly<=yy+1:self.line(xx-10,ly,xx+10,ly,'ink');ly+=step*2
   ly=top-2*step
   while ly>=yy-1:self.line(xx-10,ly,xx+10,ly,'ink');ly-=step*2
   rx=6 if self.small else 8;ry=4 if self.small else 5
   d.ellipse((xx-rx,yy-ry,xx+rx,yy+ry),fill=self.c['surface'] if e['dur']>=2 else self.c['ink'],outline=self.c['ink'],width=2)
   if e['dur']!=4:
    ss=xx+rx-1 if e['voice']=='melody' else xx-rx+1
    self.line(ss,yy,ss,yy+(-3*step if e['voice']=='melody' else 3*step),'ink',2)
   if e['dur']==1.5:d.ellipse((xx+rx+3,yy-2,xx+rx+7,yy+2),fill=self.c['ink'])
   if e.get('tieTo'):
    x2=round(start+(next(a['onset'] for a in events if a['id']==e['tieTo'])-off)*bw)
    d.arc((xx,yy-19,x2,yy-2),195,345,fill=self.c['ink'],width=2)
   if tab:
    ty=tabtop+(e['string']-1)*gap;d.rectangle((xx-8,ty-6,xx+8,ty+6),fill=self.c['surface']);self.tx(xx,ty,str(e['fret']),10 if self.small else 14,bold=True,anchor='mm')
  self.tx(x+14,b-22,('TAB hidden · sounds one octave lower' if self.Family=='Performance' else 'Guitar treble · written one octave higher') if not tab else 'Immutable score · fixture TAB',10 if self.small else 13,'muted')
def row_card(c,x,y,r,t,sub,tag=None):
 c.rect(x,y,r,y+68,'surface','line',9);c.tx(x+13,y+11,t,16 if c.small else 20,serif=True,bold=True);c.tx(x+13,y+40,sub,12 if c.small else 15,'muted')
 if tag:c.tx(r-12,y+13,tag,10,'gold',bold=True,anchor='ra')
 if tag in {'OPEN','CREATE','NOW','REVIEW'}:c.targets.append([t,x,y,r,y+68])
def render(W,H,theme,fam):
 c=Canvas(W,H,theme,fam);s=c.small;L=20 if s else (36 if fam=='Performance' else 195);R=W-(20 if s else 36);mid=R if s else 885
 c.header()
 if fam=='Performance':
  c.label(L,83,'CUE-FREE / MEASURE 1 OF 2')
  c.tx(L,102,'Play it like\nit’s yours.' if s else 'Play it like it’s yours.',28 if s else 43,serif=True,bold=True)
  c.tx(L,173 if s else 160,'Measure 1 · Beat 2 · 72 BPM',13 if s else 17,'muted')
  c.action(R-70,79,R,127,'Exit',n=13)
  c.score(L,207 if s else 198,mid,428 if s else 510,measure=1,both=not s,cursor=1)
  if s:
   c.tx(L,441,"Next: measure 2 of 2",13,"muted",bold=True)
   c.action(L,475,R,525,'Context / score options')
  else:
   x=905;c.rect(x,198,R,545,'surface','line',12);c.label(x+20,217,'YOUR PRACTICE');c.head(x+20,243,'Context','Step 4 · cue-free')
   for i,(a,b) in enumerate([('SECTION','Measure 1 · beat 2'),('VOICE','Melody + bass'),('CUES','TAB withheld'),('LISTEN','Off · no mic')]):
    yy=305+i*43;c.label(x+20,yy,a);c.tx(x+20,yy+14,b,15,bold=True)
   c.action(x+20,490,R-20,538,'Context controls')
  y=H-(224 if s else 151)
  c.d.rectangle((0,y,W,H),fill=c.c['surface']);c.line(0,y,W,y,'border')
  if s:
   c.action(L,y+12,120,y+70,'STOP','stop',15);c.action(130,y+12,246,y+70,'Pause','primary',16);c.tx(256,y+22,'72 BPM',13,bold=True)
   bw=(R-L-4*5)//5
   for i,t in enumerate(['Prev','− BPM','+ BPM','Loop','Next']):c.action(L+i*(bw+5),y+82,L+i*(bw+5)+bw,y+134,t,n=11)
   c.tx(L,y+145,'Stopped is not failed.',15,serif=True,bold=True);c.tx(L,y+166,'Leaving mid-run records a stopped attempt.',11,'muted')
   c.tx(L,H-18,'Prototype • no audio',10,'muted')
  else:
   c.action(L,y+17,160,y+79,'STOP','stop',17);c.action(172,y+17,337,y+79,'Pause','primary',19);c.tx(355,y+23,'72 BPM',25,bold=True);c.tx(355,y+57,'M.1 · Beat 2',13,'muted')
   for i,t in enumerate(['Previous','Tempo −','Tempo +','Loop off','Next']):c.action(530+i*154,y+17,673+i*154,y+79,t,n=15)
   c.tx(L,y+106,'Stopped is not failed.  ·  Leaving mid-run records a stopped attempt.  ·  Simulated only.',14,'muted')
  return c
 if fam=='Today':
  c.title('Make music today.','Your 15-minute fingerstyle plan')
  c.rect(L,185,mid,335 if s else 383,'surface','line',14)
  c.label(L+15,199,'NEXT / LEARN → PLAY → REVIEW');c.head(L+15,220,'Alternating bass', 'One bottleneck, then a phrase.')
  c.action(L+15,270 if s else 287,mid-15,318 if s else 342,'Play now','primary',15)
  if not s:c.tx(L+15,355,'Ready when you are · no account or mic needed',14,'muted')
  yy=350 if s else 402
  for i,(a,b,t) in enumerate([('01  Learn','4 min · C4 positions','4 MIN'),('02  Play','8 min · guided phrase','8 MIN'),('03  Review','3 min · reflect / transfer','3 MIN')]):
   row_card(c,L,yy+i*76,mid,a,b,t)
  c.action(L,yy+235,mid,yy+285,'Change goal / time',n=14)
  if not s:
   x=905;c.rect(x,185,R,670,'surface','line',14);c.label(x+20,204,'TODAY’S STUDIO');c.head(x+20,230,'One next step','No streaks. Rest is practice too.')
   c.score(x+15,294,R-15,611,measure=1,tab=False);c.tx(x+20,631,'Original study · preview only',13,'muted')
 elif fam=='Learn':
  c.title('Learn by doing.','A path from fundamentals to mastery')
  c.rect(L,185,mid,320 if s else 340,'surface','line',12);c.label(L+14,200,'CURRENT SKILL · LEARN');c.head(L+14,220,'C4 in two positions','Find one sound in more than one place.')
  c.action(L+14,265 if s else 279,mid-14,313 if s else 327,'Open fretboard exercise','primary',14)
  yy=335 if s else 352
  for i,(a,b,t) in enumerate([('Open strings & staff','Self-check · simulated','REVIEW'),('C4 equivalent positions','In progress · no result yet','NOW'),('Alternating bass','Prerequisite: C4','LATER'),('Read / hear / perform','Independent transfer','LATER')]):row_card(c,L,yy+i*75,mid,a,b,t)
  if not s:
   x=905;c.rect(x,185,R,670,'surface','line',12);c.label(x+20,204,'SELECTED TASK');c.head(x+20,230,'Find C4','No answer cues until requested.')
   # six strings, selected target not revealed; readable structural labels
   x0=x+47;y0=315;gw=(R-x-100)//4
   for i in range(6):
    yy=y0+i*39;c.tx(x+15,yy-7,str(i+1),12,'muted');c.line(x0,yy,R-23,yy,'ink',2)
   for i in range(5):
    c.line(x0+i*gw,y0,x0+i*gw,y0+195,'border',3 if i==0 else 1)
    c.tx(x0+i*gw,y0-22,"Open / nut" if i==0 else str(i),11,"muted",anchor="ma")
   c.tx(x+20,540,'Standard tuning · capo 0',13,'muted')
   c.action(x+20,576,R-20,624,'Choose string / fret')
 elif fam=='Play':
  c.title('Find your next piece.','Original, private or rights-cleared')
  c.action(L,185,mid,233,'Filter repertoire / tuning')
  yy=249
  for i,(a,b,t) in enumerate([('Score & Stage study','Original · intermediate · G','OPEN'),('D-major sight line','Original · beginner','OPEN'),('Private practice card','Create your own · local','CREATE'),('Held import','Rights unresolved · unavailable','HELD')]):row_card(c,L,yy+i*78,mid,a,b,t)
  c.action(L,yy+321,mid,yy+369,'Open score reader','primary')
  if not s:
   x=905;c.rect(x,185,R,670,'surface','line',12);c.label(x+20,202,'SELECTED ORIGINAL');c.head(x+20,226,'Study in G','Melody + bass · 2 measures')
   c.score(x+12,290,R-12,615,measure=1);c.tx(x+20,637,'Long-score reader available separately',13,'muted')
 elif fam=='Create':
  c.title('Write your own music.','Drafts are separate from originals')
  c.score(L,185,mid,400 if s else 455,measure=1,tab=False,both=not s)
  yy=415 if s else 470
  c.rect(L,yy,mid,yy+60,'surface','line',10);c.label(L+13,yy+9,'DRAFT / 10 EVENTS');c.tx(L+13,yy+27,'Voice totals 4/4 · validate before export',12 if s else 16,bold=True)
  c.action(L,yy+70,mid,yy+118,'Edit note / rest','primary')
  c.action(L,yy+126,mid,yy+174,'Undo · save draft · versions')
  if not s:
   x=905;c.rect(x,185,R,670,'surface','line',12);c.label(x+20,203,'EDITOR INSPECTOR');c.head(x+20,227,'Selected event','m1 · G4 · quarter note')
   for i,(a,b) in enumerate([('VOICE','Melody'),('DURATION','1 beat'),('PROFILE','Standard'),('PROVENANCE','Original study, draft copy')]):
    yy2=300+i*50;c.label(x+20,yy2,a);c.tx(x+20,yy2+16,b,15,bold=True)
   c.action(x+20,524,R-20,572,'Insert note / rest');c.action(x+20,584,R-20,632,'Preview export')
 elif fam=='Progress':
  c.title('Notice what changed.','Evidence, reflection and next steps')
  c.rect(L,185,mid,284,'surface','line',12);c.label(L+13,199,'EVIDENCE / SIMULATED');c.head(L+13,221,'One recorded self-check','C4 positions · not independently verified')
  yy=300
  for i,(a,b,t) in enumerate([('Self-check','C4 · simulated example','SELF-CHECK'),('Listening','No audio assessed · abstained','UNAVAILABLE'),('Delayed transfer','No real delay elapsed','PENDING'),('Journal','Private reflection · not evidence','LOCAL')]):row_card(c,L,yy+i*76,mid,a,b,t)
  c.action(L,yy+310,mid,yy+358,'Review portfolio','primary')
  if not s:
   x=905;c.rect(x,185,R,670,'surface','line',12);c.label(x+20,202,'SELF-DIRECTED REVIEW');c.head(x+20,228,'What comes next','Capstone is not a click-based grade.')
   for i,(a,b) in enumerate([('PRACTICE','Complete a cue-free attempt'),('TRANSFER','Try unfamiliar material'),('REFLECT','Rate four criteria honestly'),('DELAYED','Unavailable until real delay')]):
    yy2=300+i*55;c.label(x+20,yy2,a);c.tx(x+20,yy2+16,b,14,bold=True)
   c.action(x+20,548,R-20,596,'Open capstone');c.tx(x+20,624,'No teacher required.',14,'muted')
 c.bottom();return c
out=ROOT/'artboards';out.mkdir(exist_ok=True)
manifest=[]
for family in FAMILIES:
 for theme in themes:
  for W,H in [(360,800),(1366,768)]:
   c=render(W,H,theme,family);fn=f'{family.lower()}-{theme.lower()}-{W}x{H}.png';c.im.save(out/fn);manifest.append({'file':fn,'w':W,'h':H,'family':family,'theme':theme,'targets':c.targets})
# Stressed layouts: 200% text in short landscape and fold/square. Explicitly
# reserve the persistent transport; score and infrequent details may scroll.
def stress_view(W,H,theme):
 c=Canvas(W,H,theme,'Performance');L=14;R=W-14
 if W==800:
  c.tx(L,10,'Cue-free practice',27,serif=True,bold=True);c.tx(L,46,'M.1 · Beat 2',23,'muted')
  c.score(L,81,485,346,measure=1,cursor=1)
  c.rect(500,10,R,346,'surface','line',12);c.tx(515,23,'72 BPM',24,bold=True);c.tx(515,56,'Playing',20,'muted')
  c.action(515,87,641,145,'STOP','stop',21);c.action(650,87,R-15,145,'Pause','primary',20)
  c.action(515,155,641,207,'− BPM',n=18);c.action(650,155,R-15,207,'+ BPM',n=18)
  c.action(515,218,641,270,'Loop',n=19);c.action(650,218,R-15,270,'Next',n=19)
  c.action(515,281,R-15,332,'More / exit',n=19)
 else:
  c.tx(L,12,'Cue-free practice',30,serif=True,bold=True);c.tx(L,54,'Measure 1 · Beat 2',23,'muted')
  c.score(L,93,R,372,measure=1,cursor=1)
  y=395;c.line(0,y,W,y,'border')
  c.action(L,y+9,145,y+69,'STOP','stop',22);c.action(155,y+9,320,y+69,'Pause','primary',22);c.tx(335,y+23,'72 BPM',24,bold=True)
  bw=(W-28-4*8)//5
  for i,t in enumerate(['Prev','− BPM','+ BPM','Loop','Next']):c.action(L+i*(bw+8),y+82,L+i*(bw+8)+bw,y+137,t,n=17)
  c.action(L,y+147,R,y+195,'Context / exit',n=19)
 return c
for W,H in [(800,360),(600,600)]:
 for theme in themes:
  c=stress_view(W,H,theme);fn=f'stress-{theme.lower()}-{W}x{H}.png';c.im.save(out/fn)
  manifest.append({'file':fn,'w':W,'h':H,'family':'Stress','theme':theme,'targets':c.targets})
# Pair of each family per form factor in a PDF, 12 pages, exact images on a neutral artboard.
pages=[]
for family in FAMILIES:
 for W,H in [(360,800),(1366,768)]:
  board=Image.new('RGB',(2*W+60,H+100),'#F5F1EA');d=ImageDraw.Draw(board)
  d.text((20,14),f'{family}  /  {W} × {H}  /  STATIC DESIGN REFERENCE — NOT HTML SCREENSHOTS',font=font(15,bold=True),fill='#29231B')
  for i,theme in enumerate(themes):
   x=20+i*(W+20);d.text((x,50),theme.upper(),font=font(13,bold=True),fill='#29231B');board.paste(Image.open(out/f'{family.lower()}-{theme.lower()}-{W}x{H}.png'),(x,76))
  pages.append(board)
for W,H in [(800,360),(600,600)]:
 board=Image.new('RGB',(2*W+60,H+100),'#F5F1EA');d=ImageDraw.Draw(board)
 d.text((20,14),f'Stress layout  /  {W} × {H}  /  LARGE-TEXT STATIC DESIGN TARGET',font=font(15,bold=True),fill='#29231B')
 for i,theme in enumerate(themes):
  x=20+i*(W+20);d.text((x,50),theme.upper(),font=font(13,bold=True),fill='#29231B');board.paste(Image.open(out/f'stress-{theme.lower()}-{W}x{H}.png'),(x,76))
 pages.append(board)
pages[0].save(ROOT/'Score-and-Stage-Design-Suite.pdf' ,save_all=True,append_images=pages[1:],resolution=110)
# Six compact family panels for fast inspection.
board=Image.new('RGB',(6*360+7*16,2*800+90),'#F5F1EA');d=ImageDraw.Draw(board)
for row,theme in enumerate(themes):
 y=30+row*835;d.text((16,y-23),f'{theme.upper()} • STATIC DESIGN REFERENCE / 360×800',font=font(15,bold=True),fill='#29231B')
 for i,f in enumerate(FAMILIES):board.paste(Image.open(out/f'{f.lower()}-{theme.lower()}-360x800.png'),(16+i*376,y))
board.save(ROOT/'Score-and-Stage-Compact-Families.png')
(ROOT/'artboard-targets.json').write_text(json.dumps(manifest,indent=2))

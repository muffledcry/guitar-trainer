"""Design-only actual browser capture/checks. Requires an existing Playwright
Chromium installation. Never connects to external pages, uses audio, or builds app.
Exit 1 for observed geometry/interaction defect; always emits screenshots/results.
"""
from pathlib import Path
import argparse, hashlib, json, re, sys
from playwright.sync_api import sync_playwright
p=argparse.ArgumentParser();p.add_argument("html",type=Path);p.add_argument("--sha256",required=True);p.add_argument("--out",type=Path,required=True)
a=p.parse_args();data=a.html.read_bytes();digest=hashlib.sha256(data).hexdigest()
if digest!=a.sha256:raise SystemExit("candidate SHA-256 mismatch")
html=data.decode();a.out.mkdir(parents=True,exist_ok=True)
results={"sha256":digest,"scope":"actual browser HTML only; no audio/mic/native/learner efficacy/physical AT certification","checks":[],"captures":[],"errors":[]}
def check(name,ok,detail=None):
 results["checks"].append({"name":name,"pass":bool(ok),"detail":detail})
def capture(page,name):
 path=a.out/(name+".png");page.screenshot(path=path,animations="disabled")
 results["captures"].append({"name":name,"sha256":hashlib.sha256(path.read_bytes()).hexdigest(),"viewport":page.viewport_size})
GEOMETRY="""() => {const view={w:innerWidth,h:innerHeight};const visible=e=>{const b=e.getBoundingClientRect(),s=getComputedStyle(e);return b.width>0&&b.height>0&&s.visibility!=='hidden'&&s.display!=='none'};
const btns=[...document.querySelectorAll('#transport button')].filter(visible).map(e=>{const r=e.getBoundingClientRect();let on=r.top>=0&&r.left>=0&&r.right<=view.w+1&&r.bottom<=view.h+1;let hit=false;if(on){const t=document.elementFromPoint(r.x+r.width/2,r.y+r.height/2);hit=t===e||e.contains(t)}return {name:e.innerText,act:e.dataset.act,w:r.width,h:r.height,on,hit,disabled:e.disabled}});
const stop=btns.find(e=>e.act==='t-stop'),play=btns.find(e=>e.act==='t-play');return {view,stop,play,btns,width:document.documentElement.scrollWidth,bodyWidth:document.body.scrollWidth,activeMeasure:document.querySelector('.compact-score')?.dataset.measure}}"""
# On real pages, scroll for normal content as needed; STOP must still be accessible.
def geometry(page,label):
 g=page.evaluate(GEOMETRY);check(label+": one reachable STOP and Play/Pause",len([x for x in g["btns"] if x["act"]=="t-stop"])==1 and len([x for x in g["btns"] if x["act"]=="t-play"])==1 and all(g[k] and g[k]["on"] and g[k]["hit"] and g[k]["w"]>=48 and g[k]["h"]>=48 for k in ["stop","play"]),g)
 check(label+": no horizontal page overflow",g["width"]<=g["view"]["w"]+1,g)
 check(label+": routine registered button geometry",all(b["w"]>=48 and b["h"]>=48 and (b["disabled"] or b["on"] and b["hit"]) for b in g["btns"]),g["btns"])
# Token/color contrast from actual computed style; contrast of rasterized glyphs
# or complex translucent layers is not claimed by this calculation.
CONTRAST=r"""() => {const parse=x=>{const m=x.match(/rgba?\(([^)]+)\)/);return m?m[1].split(',').map(s=>Number(s.trim())):null}, l=a=>a.slice(0,3).map(x=>x/255).map(x=>x<=.04045?x/12.92:((x+.055)/1.055)**2.4).reduce((s,v,i)=>s+v*[.2126,.7152,.0722][i],0),vis=e=>e.getClientRects().length&&getComputedStyle(e).visibility!=='hidden';
return [...document.querySelectorAll('button:not(:disabled),.status,.eyebrow,.family-lede,.muted,.kind,.pill')].filter(vis).map(e=>{let fg=parse(getComputedStyle(e).color),bg=null,n=e;while(n){let c=parse(getComputedStyle(n).backgroundColor);if(c&&(c[3]===undefined||c[3]===1)){bg=c;break}n=n.parentElement};if(!fg||!bg)return null;const sz=parseFloat(getComputedStyle(e).fontSize),fw=parseInt(getComputedStyle(e).fontWeight)||400,threshold=(sz>=24||(sz>=18.66&&fw>=700))?3:4.5;return {text:e.innerText.slice(0,60),ratio:(Math.max(l(fg),l(bg))+.05)/(Math.min(l(fg),l(bg))+.05),threshold}}).filter(Boolean)}"""
def contrast(page,label):
 pairs=page.evaluate(CONTRAST);check(label+": computed text contrast",bool(pairs) and all(x["ratio"]>=x["threshold"] for x in pairs),{"pairs":len(pairs),"minimum":min((x["ratio"] for x in pairs),default=0),"failures":[x for x in pairs if x["ratio"]<x["threshold"]]})
def click(page,selector):
 page.locator(selector).first.click(timeout=4000)
def nav(page,dest):
 click(page,f'#tabs button[data-route="{dest}"]')
SCORE_GEOMETRY="""() => {const el=[...document.querySelectorAll(".perform-main .zoomwrap svg")].find(x=>x.getBoundingClientRect().width>0&&x.getBoundingClientRect().height>0);const r=el.getBoundingClientRect(),t=document.querySelector("#transport").getBoundingClientRect();const side=t.left>=r.right-1;const limit=side?innerHeight:t.top;return {top:r.top,bottom:r.bottom,left:r.left,right:r.right,limit,w:r.width,h:r.height,fraction:r.height/innerHeight,side,fit:r.top>=0&&r.bottom<=limit+1&&r.left>=0&&r.right<=(side?t.left:innerWidth)+1}}"""
FOCUS="""() => {const e=document.activeElement,s=getComputedStyle(e),r=e.getBoundingClientRect();return {act:e.dataset.act,outline:s.outlineStyle,outlineWidth:parseFloat(s.outlineWidth),outlineColor:s.outlineColor,focusVisible:e.matches(':focus-visible'),rect:{x:r.x,y:r.y,w:r.width,h:r.height}}}"""
def focus_ok(d,act):return d["act"]==act and d["focusVisible"] and d["outline"]!="none" and d["outlineWidth"]>=2
with sync_playwright() as pw:
 browser=pw.chromium.launch()
 results["browser"]=browser.version
 for w,h in [(320,640),(360,800),(600,600),(800,360),(768,1024),(1024,768),(1366,768)]:
  for theme in ["light","dark"]:
   label=f"{w}x{h}-{theme}";context=browser.new_context(viewport={"width":w,"height":h},device_scale_factor=1,offline=True,permissions=[])
   page=context.new_page();page.on("pageerror",lambda e: results["errors"].append({"case":label,"error":str(e)}))
   page.route("**/*",lambda route:route.abort());page.set_content(html,wait_until="load")
   page.evaluate("""async () => {await document.fonts.load('16px "ScoreStage UI"');await document.fonts.load('700 24px "ScoreStage Display"');await document.fonts.load('30px "ScoreStage Music"','𝄞');await document.fonts.ready}""")
   fonts=page.evaluate("Array.from(document.fonts).map(f=>({family:f.family,status:f.status,weight:f.weight}))");check(label+": embedded font load",all(any(f["family"].strip('"')==name and f["status"]=="loaded" for f in fonts) for name in ["ScoreStage UI","ScoreStage Display","ScoreStage Music"]),fonts)
   try:
    if theme=="dark":
     click(page,"#appearanceMenu summary");click(page,"#themeBtn");click(page,"#appearanceMenu summary")
    # Main destinations and real interaction. Deep links used only to initialize
    # exact review states via actual buttons, never inject replacement DOM.
    for dest in ["home","learn","play","create","progress"]:
     if dest!="home":nav(page,dest)
     page.evaluate("window.scrollTo(0,0)");capture(page,label+"-"+dest);geometry(page,label+"-"+dest);contrast(page,label+"-"+dest)
     if dest=="home":
      g=page.evaluate(GEOMETRY);cta=g["play"];check(label+": immediate Today action fully visible",cta and cta["on"] and cta["hit"] and cta["w"]>=48 and cta["h"]>=48,cta)
      q=page.evaluate("""() => {const vis=e=>e.getBoundingClientRect().width>0&&e.getBoundingClientRect().height>0; const n=document.querySelector('#tabs').getBoundingClientRect();return {play:[...document.querySelectorAll('[data-act="t-play"],#main [data-route="perform"]')].filter(vis).length,tuner:[...document.querySelectorAll('[data-route="tuner"]')].filter(vis).length,navHeight:n.height}}""")
      check(label+": one Home Play and Tuner",q["play"]==1 and q["tuner"]==1,q)
      if w<=760 and h>=600:check(label+": compact nav <=64px",q["navHeight"]<=64,q)
     if dest in ["home","learn","create","progress"]:
      copy=page.locator("#main").inner_text();check(label+":"+dest+" learner copy",not any(x in copy for x in ["plan-fingerstyle-15-a","Screen:","ROUND 7R4"]),{"hasDebugIdentity":any(x in copy for x in ["plan-fingerstyle-15-a","Screen:","ROUND 7R4"])})
     if dest=="create":check(label+": musical draft surface",page.locator(".draft-notation").count()==1,page.locator(".draft-notation").get_attribute("aria-label"))
     if dest=="progress":check(label+": evidence timeline separates reflections",page.locator(".evidence-timeline li").count()>=4,page.locator(".evidence-timeline").inner_text()[:500])
    nav(page,"home");click(page,'#transport [data-act="t-play"]');check(label+": Home start opens and starts performance",page.evaluate("S.route==='perform'&&S.task.playing"))
    click(page,'#transport [data-act="t-stop"]')
    page.evaluate("window.scrollTo(0,0)")
    capture(page,label+"-perform-ready");geometry(page,label+"-perform-ready")
    q=page.evaluate(SCORE_GEOMETRY);check(label+": complete score surface in frame",q["fit"],q)
    if w<=480:check(label+": compact score >=55% viewport height",q["fraction"]>=.55,q)
    click(page,'#transport [data-act="t-play"]')
    # Simulated timer tick not audio. Verify actual active control form.
    page.wait_for_timeout(500);geometry(page,label+"-perform-active");contrast(page,label+"-perform-active");capture(page,label+"-perform-active");q=page.evaluate(SCORE_GEOMETRY);check(label+": active score in frame",q["fit"],q)
    if w<=480:check(label+": active compact score >=55% viewport height",q["fraction"]>=.55,q)
    click(page,'#transport [data-act="t-play"]');check(label+": pause status",page.evaluate("S.task.paused&&!S.task.playing"))
    click(page,'#transport [data-act="t-stop"]');check(label+": stop",page.evaluate("!S.task.playing&&!S.task.paused&&S.task.countIn===0"))
    # Keyboard focus and selection without invoking model reducer.
    page.locator('#transport [data-act="t-stop"]').focus();page.keyboard.press("Tab");f=page.evaluate(FOCUS);page.keyboard.press("Enter");check(label+": keyboard play",page.evaluate("S.task.playing") and focus_ok(f,"t-play"),f)
    page.locator('#transport [data-act="t-play"]').focus();page.keyboard.press("Shift+Tab");f=page.evaluate(FOCUS);page.keyboard.press("Enter");check(label+": keyboard STOP",page.evaluate("!S.task.playing") and focus_ok(f,"t-stop"),f)
    click(page,'#main button[data-act="r5-panel"]')
    click(page,'#main button[data-act="big"]');click(page,'#main button[data-act="r5-panel"]');page.evaluate("window.scrollTo(0,0)");capture(page,label+"-perform-200pct");geometry(page,label+"-perform-200pct");contrast(page,label+"-perform-200pct")
    click(page,'#main button[data-act="r5-panel"]');click(page,'#main button[data-act="hc"]');click(page,'#main button[data-act="r5-panel"]');page.evaluate("window.scrollTo(0,0)");capture(page,label+"-perform-200pct-HC");geometry(page,label+"-perform-200pct-HC");contrast(page,label+"-perform-200pct-HC")
    if w==360: 
     q=page.evaluate(SCORE_GEOMETRY);check(label+": 200% HC score in frame, context closed",q["fit"] and not page.evaluate("S.r5.panel"),q)
    if w==1366:
     click(page,'#main button[data-act="r5-panel"]');click(page,'#main button[data-act="rm"]')
     m=page.evaluate("""() => {const s=getComputedStyle(document.querySelector('#transport button'));return {enabled:document.documentElement.classList.contains('rm'),transition:s.transitionDuration,animation:s.animationDuration}}""")
     check(label+": reduced motion preference disables transitions",m["enabled"] and m["transition"]=="0s" and m["animation"]=="0s",m)
     click(page,'#main button[data-act="rm"]');click(page,'#main button[data-act="r5-panel"]')
    # Verify semantic accessibility snapshot from browser, not a screen reader.
    if w in [360,1366]:
     (a.out/(label+"-aria.txt")).write_text(page.locator("body").aria_snapshot(timeout=5000))
   except Exception as e:results["errors"].append({"case":label,"error":str(e)})
   finally:context.close()
 browser.close()
(a.out/"results.json").write_text(json.dumps(results,indent=2))
checks=results["checks"];print(f"{sum(x['pass'] for x in checks)}/{len(checks)} checks; {len(results['errors'])} errors; {len(results['captures'])} captures")
sys.exit(0 if checks and all(x["pass"] for x in checks) and not results["errors"] else 1)

from pathlib import Path
p=Path('round8/Round 8 Prototype.html');h=p.read_text();s=h.split('<script>')[1].split('</script>')[0]
def rep(a,b,n=1):
 global s
 assert s.count(a)>=n,a[:180]
 s=s.replace(a,b,n)
# No stale stopped feedback competing with the actual musical object. Still appears below score.
rep('+alignmentBanner(st)+(st.msg?\'<p aria-live="polite">\'+esc(st.msg)+\'</p>\':"")+','+alignmentBanner(st)+')
rep(' \'<span class="num"><strong>\'+t.tempo+\' BPM</strong></span><span class="pill">simulated playback — no audio</span></div>\'+panel+',' \'<span class="num"><strong>\'+t.tempo+\' BPM</strong></span><span class="pill">simulated playback — no audio</span></div>\'+panel+(st.msg?\'<p class="small muted" aria-live="polite">\'+esc(st.msg)+\'</p>\':"")+')
# concise status but includes anchor/follow and loop via context/accessible descriptor
rep('return st.route==="perform"&&st.prefs.big?', 'return st.route==="perform"?')
rep('+" BPM · m"+t.measure+" b"+(Math.floor(t.beat%4)+1):transportDescriptor(st);','+" BPM · m"+t.measure+" b"+(Math.floor(t.beat%4)+1):transportDescriptor(st);')
rep('data-act="t-stop">■ STOP</button>\'+btn("t-play",t.playing?', 'data-act="t-stop">■ STOP</button>\'+btn("t-play",t.playing?')
rep('<p class="eyebrow">Performance · original study</p>', '<p class="eyebrow">Original study · practice</p>')
# split Home into intro, actual musical object, and editable plan; place first score on compact.
rep('<section class="card wide hero home-hero"><div class="home-copy">','<section class="card wide hero home-hero"><div class="home-intro">')
rep('esc(st.plan.goal)+" · "+st.budget+" minutes")+','esc(st.plan.goal)+" · "+st.budget+" minutes")+\'<p class="small muted home-preview-note">Original study · simulated practice</p></div><div class="home-copy">\'+')
rep('▶ Play today’s study','▶ Play today')
rep('Play today’s study starts the count-in.','Play today starts the count-in.')
# put writing action above draft, not below fold
rep('+(validateDraft(st.composer.notes).ok?"Ready to export":"Export held")+\'</span></div>\'+','+(validateDraft(st.composer.notes).ok?"Ready to export":"Export held")+\'</span>\'+navBtn("composer","create","Continue writing","primary")+\'</div>\'+')
rep('+"Review durations and voices before export")+\'</p>\'+navBtn("composer","create","Continue writing","primary")+\'</div>\'+','+"Review durations and voices before export")+\'</p></div>\'+') if False else None
rep('</p>\'+navBtn("composer","create","Continue writing","primary")+\'</div>\'+','</p></div>\'+')
# Neutral-key draft accidental handling with pitch-class tracking per measure, explicit natural only after an alteration.
rep('for(const e of notes){const x=x0+e.onset*step+10;', 'const accidentalState=new Map();for(const e of [...notes].sort((a,b)=>a.onset-b.onset)){const x=x0+e.onset*step+10;')
old='if(e.name.includes("♯")||e.name.includes("♭"))g+=\'<text x="\'+(x-24)+\'" y="\'+(y+5)+\'" font-size="18">\'+(e.name.includes("♯")?"♯":"♭")+\'</text>\';else g+=\'<text x="\'+(x-24)+\'" y="\'+(y+4)+\'" font-size="15">♮</text>\';'
new='const accidental=e.name.includes("♯")?"♯":e.name.includes("♭")?"♭":"";const ak=e.measure+":"+e.name.replace(/[♯♭]/g,"");if(accidental!==(accidentalState.get(ak)||"")){g+=\'<text x="\'+(x-24)+\'" y="\'+(y+5)+\'" font-size="18">\'+(accidental||"♮")+\'</text>\';accidentalState.set(ak,accidental);}'
rep(old,new)
# Correct all exact note events without mutating canonical material.
h=h.split('<script>')[0]+'<script>'+s+'</script>'+h.split('</script>',1)[1]
h=h.replace('Round 8 prototype','Round 8R1 prototype')
h=h.replace('</style>',Path('round8/r1.css').read_text()+'\n</style>',1)
Path('round8/Round 8R1 Prototype.html').write_text(h);Path('round8/r8r1.js').write_text(s)

from pathlib import Path
p=Path('round8/Round 7R4 Prototype.html'); h=p.read_text(); s=h.split('<script>')[1].split('</script>')[0]
def rep(a,b,n=1):
 global s
 assert s.count(a)>=n,a[:200]
 s=s.replace(a,b,n)
# Product copy; preserve diagnostic IDs in model and evidence detail screens.
rep('esc(st.plan.id)+\' v\'+st.plan.version+\' · \'+esc(STEPS[t.step])','esc(st.plan.goal)+\' · \'+esc(STEPS[t.step])')
rep('document.getElementById("crumb").textContent="Screen: "+S.route+" · tab: "+S.tab;', 'document.getElementById("crumb").textContent=({home:"Today",learn:"Learn",play:"Play",create:"Create",progress:"Progress",perform:"Practice"})[S.route]||S.route.replace(/-/g," ").replace(/^./,c=>c.toUpperCase());')
rep('  \'<div class="home-actions">\'+navBtn("perform","today","▶ Play now — performance mode","primary")+navBtn("tuner","play","Tune first")+"</div>"+\n','')
rep('familyHead("Today · one plan, one tap to music","One bottleneck, then music.","Plan <code>"+esc(st.plan.id)+"</code> v"+st.plan.version+" — the same plan state drives Learn, performance and Progress.")','familyHead("Your daily practice","Make music today.",esc(st.plan.goal)+" · "+st.budget+" minutes")')
rep('Play Now opens the guided score in one tap; Play starts the count-in. Tune is one tap. No account, no mic, no streak punishment — rest days are fine.','Play today’s study starts the count-in. Tune any time. Practice without an account or microphone.')
rep('familyHead("Learn · competency, lessons, playable exercises","Learn by playing, not by menu.","Current node: C4 equivalent positions (<code>lesson_04_octaves_unisons</code>) inside plan <code>"+esc(st.plan.id)+"</code>. Every study below opens a real model state — simulated playback is labeled, attempts are not evidence.")','familyHead("The practice room","Learn to read, hear and play.","Current study: C4 equivalent positions. Start with a phrase, then refine the skill.")')
rep('readNotation(SIGHT_PHRASE,3,1)+\'<p class="small muted">Sight-reading line (sounding pitch, D major) — cues fade inside the exercise.</p>','readNotation(SIGHT_PHRASE,3,0)+\'<p class="small muted">Sight-reading preview · D major · pitch answers withheld.</p>')
rep('btn("t-play","Play study",\'class="primary" aria-pressed="false"\')','btn("t-play",st.route==="home"?"▶ Play today’s study":"Play study",\'class="primary" aria-pressed="false"\')')
rep('Original study · simulated transport','Original study · simulated audio')
# Progress/creation surfaces: actual current draft events, never sample evidence invented.
idx=s.index('function screen(')
helper=r'''
function draftPreview(st){
 const notes=st.composer.notes, W=660,top=64,bottom=112,x0=102,step=61;
 let g='';
 for(let i=0;i<5;i++)g+='<line class="staffline" x1="20" x2="640" y1="'+(top+i*12)+'" y2="'+(top+i*12)+'"/>';
 g+='<text x="25" y="114" class="music-glyph" font-size="36">𝄞</text><text x="39" y="140" font-size="13">8</text><text x="66" y="82" font-size="18">4</text><text x="66" y="106" font-size="18">4</text>';
 for(let m=1;m<=2;m++)g+='<line class="staffline" x1="'+(x0+m*4*step)+'" x2="'+(x0+m*4*step)+'" y1="'+top+'" y2="'+bottom+'"/>';
 const end=notes.reduce((n,e)=>Math.max(n,e.onset+e.dur),0);
 if(end>8||notes.some(e=>e.onset<0||!Number.isFinite(e.onset)))return '<p class="status">Draft extends beyond this two-measure preview. Open the composer to inspect the complete draft.</p>';
 for(const e of notes){const x=x0+e.onset*step+10;
 if(e.midi===null){g+='<text x="'+x+'" y="94" class="music-glyph" font-size="20" aria-label="Rest '+e.dur+' beats">'+(e.dur===.5?'𝄾':e.dur===2?'𝄼':e.dur===4?'𝄻':'𝄽')+'</text>';if(e.dur===1.5)g+='<circle class="notehead" cx="'+(x+14)+'" cy="94" r="2.6"/>';continue;}
 const y=staffY(e.name,bottom,1);g+=ledgerLines(x,y,top,bottom);if(e.name.includes("♯")||e.name.includes("♭"))g+='<text x="'+(x-24)+'" y="'+(y+5)+'" font-size="18">'+(e.name.includes("♯")?"♯":"♭")+'</text>';else g+='<text x="'+(x-24)+'" y="'+(y+4)+'" font-size="15">♮</text>';
 g+='<ellipse class="'+(e.dur>=2?"hollow":"notehead")+'" cx="'+x+'" cy="'+y+'" rx="8" ry="5.5" transform="rotate(-18 '+x+' '+y+')"/>';
 if(e.dur!==4)g+='<line class="stem" x1="'+(x+(e.voice==="melody"?7:-7))+'" x2="'+(x+(e.voice==="melody"?7:-7))+'" y1="'+y+'" y2="'+(y+(e.voice==="melody"?-32:26))+'"/>';
 if(e.dur===1.5)g+='<circle class="notehead" cx="'+(x+16)+'" cy="'+y+'" r="2.6"/>';
 if(e.dur===.5){const fx=x+(e.voice==="melody"?7:-7),fy=y+(e.voice==="melody"?-32:26);g+='<path d="M '+fx+' '+fy+' q '+(e.voice==="melody"?'12 8 13 19':'12 -8 13 -19')+'" fill="none" stroke="currentColor" stroke-width="2"/>';}
 if(e.tieTo){const v=notes.find(n=>n.id===e.tieTo);if(v&&v.midi===e.midi){const tx=x0+v.onset*step+10;g+='<path d="M '+x+' '+(y-9)+' Q '+((x+tx)/2)+' '+(y-24)+' '+tx+' '+(y-9)+'" fill="none" stroke="currentColor"/>';}}
 }
 return '<svg class="music draft-notation" viewBox="0 0 '+W+' 184" role="img" aria-label="Current draft, '+notes.length+' events; guitar treble 8vb, two measures. Exact durations and voices in composer.">'+g+'</svg>';
}
function studioLinks(rows,tab){return '<div class="studio-index">'+rows.map(x=>'<div class="studio-line"><div><h3>'+x[1]+'</h3><p>'+x[2]+'</p></div>'+navBtn(x[0],tab,x[3]||"Explore")+'</div>').join("")+'</div>';}
function evidenceTimeline(st){return '<ol class="evidence-timeline">'+st.evidence.map(e=>'<li><span class="ev-mark" aria-hidden="true">✦</span><div><p class="eyebrow">'+esc(e.kind.replace(/-/g," "))+' · '+(e.simulated?"simulated":"recorded")+'</p><h3>'+esc(e.scope)+'</h3><p>'+esc(e.result)+'</p><p class="small muted">'+esc(e.provenance||"No provenance supplied")+'</p></div></li>').join("")+(st.r5.journal.length?st.r5.journal.map(e=>'<li><span class="ev-mark" aria-hidden="true">○</span><div><p class="eyebrow">Reflection · not evidence</p><p>'+esc(e.text)+'</p></div></li>').join(""):'<li><span class="ev-mark" aria-hidden="true">○</span><div><p class="eyebrow">Reflection</p><p>No journal entries yet. Your notes will appear separately.</p></div></li>')+'</ol>';}
'''
s=s[:idx]+helper+s[idx:]
a=s.index(' case "create": return');b=s.index(' case "guided": return',a)
s=s[:a]+r''' case "create": return '<section class="card wide hero studio-page">'+familyHead("The writing desk","Give an idea its shape.","Compose, revise and arrange without changing the original study.")+
 '<div class="studio-object"><div class="object-heading"><div><p class="eyebrow">Your working score</p><h3>Original study · draft '+st.composer.version+'</h3></div><span class="kind">'+(validateDraft(st.composer.notes).ok?"Ready to export":"Export held")+'</span></div>'+
 '<div class="draft-sheet">'+draftPreview(st)+'</div><p class="small muted">'+st.composer.notes.length+' events · Guitar treble 8vb · '+(validateDraft(st.composer.notes).ok?"All measures validated":"Review durations and voices before export")+'</p>'+navBtn("composer","create","Continue writing","primary")+'</div>'+
 studioLinks([["progression","Develop a motif","Variation, contrast and phrase","Develop"],["arrange","Arrange the study","Compare alternatives; preserve the source","Arrange"],["projects","Your projects","Versions and print preview","Projects"],["export","Export & restore","Review collision and cancel states","Export"]],"create")+'</section>';
 case "progress": return '<section class="card wide hero studio-page">'+familyHead("The practice journal","Listen to your progress.",esc(st.plan.goal)+" · reflections and assessments stay distinct.")+
 '<div class="studio-object"><div class="object-heading"><div><p class="eyebrow">Learning record</p><h3>Your musical work</h3></div><span class="kind">Example session · simulated</span></div>'+evidenceTimeline(st)+
 '<p class="small muted">'+(st.placement.kind?"One provisional placement estimate":"No placement estimate")+' · '+st.r5.journal.length+' reflections · none presented as verified performance.</p>'+
 navBtn("review","progress","Review evidence","primary")+'</div>'+
 studioLinks([["capstone","Capstone assessment","Readiness and transfer, without cue scores","Assess"],["portfolio","Performance portfolio","Review the work and its provenance","Portfolio"],["settings","Privacy, settings & recovery","Your local practice data","Settings"]],"progress")+'</section>';
'''+s[b:]
# Engraving: responsive portrait system retains exact notes, register, and timing.
rep('function scoreSVG(st,onlyMeasure=null){','function scoreSVG(st,onlyMeasure=null,portrait=false){')
rep('const W=onlyMeasure?440:720,x0=118,beatW=68,oct=st.prefs.register==="guitar"?1:0,top=oct?84:62,bottom=top+48;', 'const W=portrait?340:onlyMeasure?440:720,x0=portrait?91:118,beatW=portrait?51:68,oct=st.prefs.register==="guitar"?1:0,top=portrait?(oct?112:90):(oct?84:62),bottom=top+48;')
rep('data-first="'+ "'+first+'" +'" x="','data-first="'+ "'+first+'" +'" data-x0="'+ "'+x0+'" +'" data-beatw="'+ "'+beatW+'" +'" x="')
rep('(withTab?288:176)','(withTab?(portrait?392:288):(portrait?220:176))')
rep('const tabY=s=>230+(s-1)*15;', 'const tabY=s=>(portrait?292:230)+(s-1)*(portrait?23:15);')
rep('if(withTab&&!onlyMeasure)g+=','if(withTab&&!onlyMeasure)g+=') # unchanged
rep('(withTab?330:220)', '(portrait?(withTab?440:270):(withTab?330:220))')
rep('scoreSVG(st,m)+\'</div>\'','\'<div class="portrait-score">\'+scoreSVG(st,m,true)+\'</div><div class="landscape-score">\'+scoreSVG(st,m)+\'</div></div>\'')
rep('c.setAttribute("x",118+18+(t.beat-Number(c.dataset.first||0))*68-2)', 'c.setAttribute("x",Number(c.dataset.x0||118)+18+(t.beat-Number(c.dataset.first||0))*Number(c.dataset.beatw||68)-2)')
# Ready phase kept as a concise accessible heading; avoid duplicated descriptor.
rep('<p class="phase serif perf-phase" aria-live="polite">','<p class="phase serif perf-phase" aria-live="polite">')
rep('<p class="status transport-status num" aria-live="off">'+ "'+transportDescriptor(st)+'" +'</p>', '<p class="status transport-status num perf-secondary" aria-live="off">'+ "'+transportDescriptor(st)+'" +'</p>')
rep('<p class="small muted register-line">'+ "'+registerLabel(st)+'" +'</p>', '<p class="small muted register-line">'+ "'+registerLabel(st)+'" +'</p>')
# Access adjustments close the context after theme/size/HC so reading surface remains in frame.
# Test/browser can reopen when another setting is needed.
rep('case "r5-panel": st.r5.panel=!st.r5.panel; break;', 'case "r5-panel": st.r5.panel=!st.r5.panel; break;')
h=h.split('<script>')[0]+'<script>'+s+'</script>'+h.split('</script>',1)[1]
h=h.replace('Guitar Trainer · Round 7R4 synthetic prototype — simulated audio/capture, no real mic','Guitar Trainer · interactive design preview')
h=h.replace('Round 7R4 prototype','Round 8 prototype')
css=Path('round8/refinement.css').read_text()
h=h.replace('</style>',css+'\n</style>',1)
Path('round8/Round 8 Prototype.html').write_text(h)
Path('round8/r8.js').write_text(s)

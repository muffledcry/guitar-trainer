# Guitar Trainer — Round 3 independent reconciliation (Score & Stage)
**Dotagnan → Corbeau | 2027-01-01 | REVISE.** Direction is converging; Round 3 is a materially better prototype. **Not A, not Done**. Separate the design prototype from product implementation and native qualification.

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

## 1. Verified evidence, scope and what improved

| Exact supplied artifact | Bytes | SHA-256 |
|---|---:|---|
| Round 3 Prototype.html | 61,775 | b9a491e869873821c983d6daecf50ba6b3aa94e919d0e67f49e86de56a9777a8 |
| Round 3 Revision.md | 10,816 | d518cf2521fc576c0be64c766f07a0b229796143ac3bb6e1eddf20f40081cd99 |

Reviewed exact owner-provided files, prototype hash matches Corbeau's report. [Corbeau's frozen authoritative rubric 02](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md), [functional matrix](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md), [Round 2 independent report](https://github.com/muffledcry/guitar-trainer/blob/b66283fafc5eac4aa3a0df379ed38b0407013d71/docs/design-review/round-2-independent-review.md). Rubric unchanged and no competing weights. Source line anchors refer to exact 61,775-byte HTML. No production code, data, dependency, roadmap, native or release change.

**Genuine advances:** The app shell now has actual different Home/Learn/Play/Create/Progress templates, a hideable review harness, route stack/Back, editable goal/budget, independently usable synthetic music surfaces, canonical event dataset, actual exercise selection/check/reveal, typed capture transitions, derived band state, actual beat ticks, composer duration/voice edits/Undo/Save/Reopen, Ctrl-K search, and viewport media rules. No need for a different aesthetic direction. Keep Score & Stage.

Methods:
- Read all source. No external URLs, real microphone API or fetch found. Checked JS syntax and executed exact script in an isolated Node v24 VM, with deterministic DOM/timer stubs, **no real audio, browser, network, file or destructive operations**. Re-ran the original 22 assertions, independently checked all 10 music events with complete interval/parity/tie and string conflicts, all 31 route entries (19 unique templates) and all 18 scenario initial states. Executed targeted adversarial transitions and actual handler logic.
- Independently recomputed 4-theme contrast using actual cascade, including a new selected-primary interaction state. The 37 declared literal hex colors still have zero blue under the prior hue check.
- **Still no actual rendered pixels available** (same environments lack browser executable, local file URLs disallowed in cloud browser). Do not claim a final visual/ergonomic grade from source. This is now the right moment to obtain renders **in parallel**, not keep waiting through source-only rounds. Stephen can give exact Round 3 HTML + the offline rendering instructions in Corbeau §5 to Antigravity. Round 4 exact renders will supersede any Round 3 visuals for final acceptance.

## 2. Reconciliation of Round 2 blockers

| ID | Independent disposition | Actual result |
|---|---|---|
| B01R source contrast | **OPEN — new regression** | Prior normal palettes and essential border fixes confirmed; actual pressed primary Play/Pause selected-on-color fails at 1.27–1.55:1 across four themes. |
| B02R route depth/G4 | **Partial, substantial improvement** | 31 IDs map to 19 real templates rather than descriptions in one view; many material routes still generic or wrong context, especially ear/transfer, fingerstyle, genre/setlist, composition curriculum and physical instrument profile. Real prototype flow needed, no production backend required. |
| B03R music | **Close corrected dataset and C4 portions; new/remaining rendering/arrange blockers** | Independent 10-event validation no errors. C4 positions exact; SVG reveal explicit and left-hand geometry recomputed. But wrong D5 alternate assignment, incorrect duration/rest glyphs and cursor geometry; see §4. |
| B04R playing layer | **Partial** | Home/Back, Next step, loop, playing/ticks and Stop of playback now exist; actual timer tempo does not update when changing during play, replay fails at end, resume countdown semantics and whole-view redraw lose continuity; capture unaffected by global Stop. |
| B05R capture/band | **Partial** | Idle/denied Save rejected, Record→Listen rejection, valid simulated path; mode descriptor no longer hardcoded Anchor. Active permission revoke and absolute Stop do not stop capture, saved take identity can be overwritten, Follow allows objective dropout terminology. |
| B06R accessibility | **Partial** | Ctrl-K is actually bound, labels/geometry improved, 200%/HC/RM toggles, Fretboard SVG cells have tab/Enter/Space. Per-tick innerHTML replacement and search modal/focus issues unresolved; actual focus/native/access evidence still owed. |
| B07R adaptable | **Partial** | Width, short-height/landscape and square-ish rules actually exist, flexible columns, harness no longer first in flow. Same fixed footer height assumptions at 200%, actual responsive render and focus/reflow not established. |
| M01R identity | **Direction resolved** | Coherent Score & Stage; now need actual paired visual assessment, not more identity alternatives. |
| M02R/M03R | Partial | Reduced motion and guarded transitions improved; timer/whole redraw/semantic selected-state regression, no actual native timing. |
| M04R | Partial | Real editable goal/budget and placement flow, but graph/list readiness examples, no actual independent transfer variant/path. |
| M05R | Partial | Actual library/filter/import preview and provenance text; valid/warn branches identical, manual input ignored; held item can route to import, no rights-bound current score identity. |
| M06R | Partial | Typography/tabular actual CSS, fallback declared honestly, score engraving and chosen font metrics not established. |

## 3. Gates and actual contrast regression

Core normal text pairs and newly strengthened essential borders were independently recalculated:

| CSS pair | Light | Dark | Light HC | Dark HC |
|---|---:|---:|---:|---:|
| ink/background | 17.31 | 16.00 | 21.00 | 21.00 |
| ink/surface | 18.36 | 14.64 | 21.00 | 21.00 |
| muted/surface2 | 6.18 | 7.38 | 17.40 | 14.87 |
| onaccent/accent (unpressed primary) | 7.31 | 7.09 | 10.41 | 11.90 |
| gold/surface2 | 5.40 | 7.74 | 11.31 | 13.56 |
| good/goodbg | 6.31 | 6.26 | 6.31 | 6.26 |
| warn/warnbg | 5.33 | 7.01 | 5.33 | 7.01 |
| bad/badbg | 6.78 | 6.11 | 6.78 | 6.11 |
| border/surface | 7.34 | 8.24 | 21.00 | 21.00 |
| border/surface2 | 6.18 | 7.38 | 21.00 | 18.42 |
| ink/selected | 14.45 | 11.65 | 16.52 | 13.57 |
| **onaccent/selected (actual pressed primary Play/Pause)** | **1.27** | **1.34** | **1.27** | **1.55** |

**Confirmed G2 failure, not speculative:** CSS lines 29–30. button.primary sets color onaccent + background accent. The later selector button[aria-pressed="true"] has equal specificity (one element plus attribute/class), changes background to sel, but does not change text color. The actual persistent t-play button has class primary and aria-pressed true when playing (transportHTML). Thus selected light text on pale light selected background, dark text on dark selected background, all four appearances fail even the large/UI 3:1 threshold. Set the pressed/current on-color explicitly to ink or dedicated onSelected, and define precedence for all combined primary/pressed/hover/focus/disabled styles; verify actual playing and paused screenshots and computed contrast. This preserves style and is one straightforward correction. The essential playback cursor uses opacity .28 accent on surface; approximate composited contrast 1.61/1.67/1.72/1.75. Add opaque contrasting edge/line/shape and a clear measure/beat label; verify graphical cue at actual size. The stop and normal button borders otherwise meaningfully improved. Print stylesheet exists but dark card/SVG token backgrounds still inherit; print override all relevant tokens to true readable black/white and test export preview (no need to submit actual print).

| Gate | Round 3 independent result |
|---|---|
| G1 no blue | Literal custom tokens pass; UA/default, rendered all states and native Material/dynamic/print not established. |
| G2 AA | **FAIL** — pressed primary Play/Pause source cascade, all four modes. |
| G3 target/focus/keyboard | Not established; source model key handlers improved but active focus loss/repaint, modal focus containment and actual targets/reflow unverified. |
| G4 roadmap coverage | **FAIL** at design-evidence level: actual screen framework improved, but material capabilities still point to generic or mismatched views without their essential content and transitions (§6). |
| G5 in-hand uninterrupted | Not established; actual timer/Stop/replay and fixed footer/focus issues need corrective proof. |
| G6 separate mode intent | Source tokens provisional OK. Matched rendered parity required. |
| G7 no manipulation | Depicted non-punitive states sound; unsupported broader claims not presumed. |

Confirmed G2 (independently also G4) caps eligible total at 64. No A until all gates pass; actual visuals still required.

## 4. Music review — canonical dataset earns genuine pass; preserve it

Independent stronger data audit (not just adding duration sums): verified exact pitch against string+fret and named MIDI for all pitched events; each voice covers each four-beat measure without gaps/overlaps, all ties contiguous/same pitch/reciprocal and all same-string **interval overlaps** rejected by check (not merely same-onset collisions). All 10 events pass. Melody 1 fills 1+1+1.5+.5; bass 2+2; melody2 1 rest +2+1 tie; bass4. The exact standard-tuning C4 two positions enumerate B3+1 and G3+5 only; C3 wrong-octave tested. Left-hand column mapping no inverted glyphs; answerLayer toggles CSS visibility and aria-hidden; real exercise selection/check now available. Retain canonical events and these new stronger invariants.

Remaining source-confirmed issues, not criticism of the supplied original notes:
1. **Arrangement alternate still musically wrong:** HTML line427 claims D5 on string2 fret3 same sounding pitch as string1 fret10. B3 (59)+3=62 = D4, not D5 MIDI74. Either valid alternative string2 fret15 (not lower position), or choose a genuinely lower alternate for a different note/phrase; never claim D4 or a capo change is the same D5. Model the alternate using exact pitch/string/fret ledger, compare and check playable reach. A/B toggles only a selected label; derivative not real in mock. Demonstrate actual event-diff and preserve source; no protected reconstruction.
2. **Canonical rendering still misrepresents durations:** scoreSVG lines 298–316 emits same quarter rest glyph for 0.5 and 1, uses fill-opacity=.25 for half/whole heads rather than hollow, stems all pitched notes including 4-beat bass. Distinguish rest durations, filled/hollow and whole-note without stem. Lower bass notes' ledger/stems reach into TAB: G2 y182 + 30 downstem=212 while first TAB line y196; even if pitch math right, engraving zones overlap. TAB event text is accurate pitch assignment, but real visual alignment and clearance not established. Make correct compact readable notation or honest accessible table alternative; actual clef, bars, signs, notation metrics and voices/held/rest/ties.
3. **Cursor/data alignment:** cursor center x=70 + beat*74, event center x=88 + onset*74; at beat0 cursor ends before first head and uses .28 accent fill/no high-contrast outline. Tie while playing may land between events; define measure grid and event center using same transform, clear visual indicator and event label. Ensure cue-free transfer changes content and does not reveal the practiced answer.
4. Composer starts from filtered pitched melody only (no rests/original measure identity), total 6.5 beats, shows draft total rather than exact per-voice measure sum. Prototype permits invalid total 7.5 save. Saving an unfinished draft is legitimate **if explicitly marked incomplete**; cannot present as valid/playable/export-ready score. Distinguish draft storage from validation, record explicit measures/voice/rest/undo, validate overlap, and connect A/B and export preview to actual selected item.

Do not throw out the corrected source fixture. Add a small correct duration-glyph mapping and real ledger-spacing check or use a reviewed local score representation; no production engraving or acoustic execution required now. The review needs a meaningful actual score, not a fake engraved chart.

## 5. Actual state/interaction tests and counterexamples

Reproduced original **22/22 displayed** under VM stub, of which **21 meaningful assertions + one vacuous “all buttons bound (0 checked)”** as Corbeau disclosed. Additional generated template check across 19 distinct route-map screens showed all emitted data-act action IDs present in handler table for initial states, not real browser dispatch. All 18 scenarios defined and produce actual route state, though many leave default tab=Today even for composer/score/band. Search and route use actual actions, not merely labels. Praise: Save idle stays idle, denial→Save stays denied, Record→Listen preserves recording, valid record→stop→save succeeds, Back recovers Home with Play Now, wrong octave checks feedback, left hand no scaleX, Next increments step. After count-in the descriptor uses Follow from single model; original test only checked count-in text didn't say Anchor, so explicitly assert descriptor **after** count-in in next runner.

| ID / severity | Independent reproduced or source-observed case | Correction and focused regression |
|---|---|---|
| C1 **Blocking** R3/R8 G2 | Selected playing primary contrast §3 all four themes fail. | Define explicit combined-state on-color; investigate cursor & render all pressed/focus modes; test computed pair on actual HTML (state active) as part of automated checks. |
| C2 **Blocking** R2/R7 F27/F32/F42 | Canonical fixture good but wrong A/B alternative octave and duration/ledger/cursor display §4. | Derive playable alternate pitch from model, correct engraving and cursor alignment, include actual dense fixture and images. Validate model and prototype UI representation, not just event sum. |
| C3 **Blocking** R6/R7 F35 | Start Record→toggle permission denied: status still recording, permission denied and message “Recording…”. Press global STOP: still recording. Start Listen then revoke similarly. Capture permission and tuner permission independently stored. Saved→idle via Stop capture retains old take then new Record later replaces it without explicit delete; no foreground/revoke listener. | Define single permission/capture owner across tutor/listen/tuner, explicit permission revoke/background/unavailable action; active record aborted or finalized into clearly unsaved/discard according to explicit simulated policy, active listen stops, absolute STOP interrupts audible activity/capture safely, never auto-save; one take slot either warn before overwrite or separate saved/unsaved IDs. Re-grant doesn't resume. Distinguish stopping playback vs capture if separate controls; “absolute” means no active operation omitted. Guard invalid actions visibly. Test revoke-in-record/listen, deny→stop/regrant, saved/unsaved replacement, Stop all and state after nav. No real mic. |
| C4 **Blocking** R6/R7 F23/F30/F38 | At tempo72, play creates interval 416.67ms; tempo+4 to 76 still 416.67ms (expected 394.74ms for half-beat). End reaches 7.5 done=true; Play again starts count-in then immediately ends at 7.5. Pause at measure2 → Play creates fresh count-in, state descriptor says “Stopped” for paused/end, not resume. Follow can enter “phase dropout” via shared band-drop; no distinct hold control. | Pure states Ready/Count-in/Playing/Paused/Ended with explicit replay vs resume, usable loop bounds and beat/cursor; reschedule/rebase simulated delay at tempo changes (clock qualification later), maintain same task/role. Separate Follow locking/holding/resync not fixed-time dropout grade. Cursor and mode same state. Regression simulate timer records, end→replay, pause→resume, actual loop re-entry, Follow lock/hold/manual cue. |
| C5 **Blocking** R5/R6/R8/R9 | render() lines559–568 rewrites entire tabs/main/transport innerHTML on every tick and every action, invalidating focused control, selected input and scroll. On active music every ~417ms. Source confirms old DOM refs gone: keyboard fret select/screen search focus can be lost; editing/title/select or tempo control disappears while active. closeSearch focuses lastFocus which may be detached by tick; modal overlay role=dialog but no focus trap/inert, Escape while confirm dialog can trigger global playback stop rather than modal-scoped cancel. | Do not rebuild entire application per tick. Stable DOM/state binding, update only cursor/status/necessary controls on tick, preserve focused input/selection/scroll across state changes, or suspend protected editing appropriately. Keep focus in modal/search, restore logical control by stable ID when closing, context-specific Escape then absolute Stop. Use actual browser harness on focused input/button during 10 ticks, keyboard-only sequence and return after search. Native Compose map stable keys & recomposition. |
| C6 **Blocking** R5/G4 F22–F47 | Route map has real screen framework, some mis-mapped or merely prose: F24 ear→fret exercise only; F32 phrase fingering→incorrect arrangement; F34 fingerstyle→general guided score; F39 genre sets→library without genre/setlists; F41 composition curriculum→editor only; F31 custom profile 6 tunings/capo said “full design,” not actual; F46 capstone phrase without distinct independent assessment. | Add representative actual screens/states **reusing templates** with controls and meaningful content: ear-to-guitar choice/unseen; phrase fingering alternatives/playability; bass/treble fingerstyle split→combine; genre/sets/expressive path; composition motif→variation/A-B→revision; actual instrument profile; independent capstone/transfer. Include no-mic route. Do not implement all backend functions, but no material capability can remain a text promise. |
| C7 **Material** R5/R6 F28/F29/F43 | MusicXML valid and ABC warn go identical preview with warning; manual title/key inputs not bound; confirm claims imported privately regardless method; held item clickable Open→Import, not explicit rights hold; confirm/back not library record update. Delete-all only message, restore replace only message. | Type source (valid/warn/unsupported/manual), real preview/confirm/cancel and private local sample record fields in synthetic model; manual card title/key saved and listed, warning only when relevant, held not playable. Restore preview includes before/after sample identity, confirm and non-destructive Cancel/Keep; synthetic state changes reflect actual modeled record, no fake claim. |
| C8 **Material** R5/R8 F44 | Scenario J03/J05/J07/J08/J11/J12/J14/J15/etc route changes but tab stays Today; harness/search route without tab may preserve wrong nav. Ctrl-K does open/search but active selected top-level destination may contradict displayed screen. | Canonical route→parent tab metadata for all menu/search/harness/back entry, meaningful names not route IDs. Tests scenario initialize + search F40 → Create tab, score→Play, exercise→Learn, review→Progress. Back stack must include selected task/view context, not only screen label. |
| C9 **Material** R4/R9 F44/F45 | Real media queries good; fixed bottom multirow transport plus app padding7rem (short5.2rem). At 320 and 200%/short landscape transport expands due wrapping, potential obstruction (render unverified). Always-on header preference buttons/review harness toggle at top may overlap and dominate Home; fold sim borders not actual hinge. Print dark token problem. | Reserve actual dynamic transport height/insets, collapse contextual controls with readily accessible primary Stop/tempo/loop, scroll without buried actions; settings controls not all primaries and harness toggle outside capture/interaction. Render actual 320/360, 200%, short/square/wide and reasonable fold simulation; test focused score/editor and print dark. |
| C10 **Material** R2/R4/R8 | Selected faces absent (system fallback), note/label small in proportionally scaled SVG, 36 SVG fret cells tabbable with no selected aria-pressed and no alternate note input. | Real type specimens, correctly licensed fonts at intended size, focus and selected noncolor states. Accessible list/keyboard grid navigation (not 36 stops for core action), zoom/reflow and spoken string/fret/pitch without revealing answer. Render score and dense/200% tasks. |
| C11 **Material** R7 F23/F24/F46 | “Cue-free delayed transfer (unseen variant)” displays exactly same scoreSVG(EVENTS) as previous stages, task cue toggles text not actual aids. J01 Play Now navigates guided but doesn't start count-in until inner Play; J02 just preset beat/budget. | Show separate synthetic task IDs/data for practiced vs unseen transfer, hide hints without hiding notation required for task, retain evidence provenance. If Play means start play, make it trigger count-in or label “Open practice” and count actual ≤2 actions. Show short plan step→rejoin→independent review. |
| c12 **Minor** | Source config claims 91 values with handlers, own runtime assertion tests presence of data-act not existence in ACTIONS (and stub zero). | Use nonvacuous tests enumerating every template/state/action including keyboard/svg, assert ACTIONS membership and actual state transitions. Rendered browser smoke confirms real element count/input/focus. |

The goal is credible **design prototype** with authentic state/visual communication, not production-grade storage engines or performance qualification. Fix mock contradictions and core transitions in the synthetic design, then native actual behavior later.

## 6. All 31 roadmap IDs / 18 journeys

All IDs map to real screens now rather than a description paragraph. Independent generated map: **19 unique initial route-map screens**, emitted actions all in ACTIONS table (including exam SVG cells); not all actions have correct behavior or all material screens have correct content. Distinguish positive template evidence from depth missing. A shared template may fulfill multiple requirements if each real experience is shown.

| IDs | Improvement | Material remaining |
|---|---|---|
| F22/F23/F24/F25 | Real Home/placement/exercise/review, editable goal & budget, due labels | F22 graph/provisional readiness mostly text, no independent advanced path; F23 short timed plan/interruption/restore absent; F24 actual progressive sight-reading/ear/withheld transfer not same C4 board; F25 evidence per-record scope/unknown/delay and journaling action. |
| F26/F27/F28/F29/F30 | Canonical dataset, score/TAB/event list, seek/loop, library/filter, import mock | Correct duration/rest/cursor, actual score identity and voice selector, same score used for all entries; preview branch/manual card and rights filters, per-item selection, real loop start/end and transport state. |
| F31/F32/F33/F34 | Tuner string/reference simulated and simple lab, exact board, left-hand | F31 profile custom tuning/other presets/capo/range/right-hand edit not visible; F32 arrangement wrong mapping/pitch and no true phrase hand cue; F33 technique original visual slow/step/comfort; F34 explicit bass/treble fingerstyle patterns→combine→phrase, PIMA vs D/U. |
| F35/F36/F37/F38/F39 | Capture guarded partial, theory tap text, band role and dropdown, library route | Capture revoke/stop/save and backup ownership; harmony/voice-leading alternate and groove compound/odd/accent grouping control; Follow/Anchor independent cue, genre lanes and full setlist/expressive task rather than general library. |
| F40/F41/F42/F43 | Actual rudimentary note edits/undo/save/reopen, A/B selection, project/version/print | Per-voice measures and draft validation, motif→variation→comparison curriculum, valid derivative ledger, explicit compare/cancel/restore/export selection/private rights, dark print preview. |
| F44/F45/F46/F47 | Real nav/back/search, responsive CSS, evidence table and synthetic packet, settings restore | Canonical parent tab, focus preservation and actual view proof; capstone with chosen stage/goal/independent evidence and no-mic, structured selected packet/preview/accept-decline; simulated backup/restore/collision safety and no fake action logs. |
| L1/L2/L3/L4/L5 legacy | Tuner & C4 actual, style input, 4 lesson sample, packet choices | Exact same legacy four mastery modes, due scope, lesson stable 58 IDs and knowledge vs demonstration/right hand; real 26 style selection/search/detail original tasks (currently echoed query), tuner profile, packet explicit evidence/take/rights and structured import. |

All 18 scenario initializers now genuinely set route/task/mode fields; the following evidence disposition remains (not actual completed browser journeys).

| J | Round 3 outcome | Remaining specific proof |
|---|---|---|
| J01 | Home Play/Tune real route | Count action to actual task start, no mic denial state and no compulsory setup; selected tab right. |
| J02 | Sets beat2 & budget5 | Resume/short timer/skip/interruption and recovery, no duplicate completion; actual replay vs resume. |
| J03 | Placement provisional example | Attempt/skip/expert path & earliest blockers/strict, editable goals. |
| J04 | Sets unknown capture | Evidence scoped per task vs actual sensor, reference/self-check and uncertainty. |
| J05 | Sets score measure2 & loop | Actual correct score cursor and A–B range/voice, alternate string and no phantom tie. |
| J06 | Step1 tempo64 | Tempo interval rebase and exact phase/rejoin/comfort. |
| J07 | Exercise state cleared | Reveal/check correct, withheld variant **different**, delayed revisit. |
| J08 | Import choose state | Valid/warn/manual/unsupported distinct, real synthetic card/title and cancellation. |
| J09 | Guiding playing=true | 320/short/200 safe controls, visible Stop and focus retained while ticking. |
| J10 | Home plus search binding | Actual keyboard-only practice/tuner/score/composer, restore focus after search. |
| J11 | Score big+HC | Actual rendered contrast selected regression, semantic note/board input and 200%. |
| J12 | Composer dirty + measure2/loop | True width/fold/IME focus/dirty/selection preserved; no repaint loss. |
| J13 | Dark guided init | Actual paired renders including selected Play/Pause and visual parity. |
| J14 | Follow locked init | Correct after count-in, separate Hold / resync, no fixed grade or dropout conflation. |
| J15 | Composer actual draft | Note edits/Undo yes; measure sum per voice, valid derivative vs original, actual A/B/preview/reopen; draft incomplete label. |
| J16 | Idle capture granted | Revocation/Stop, saved/unsaved state identity, valid/invalid transitions, quota/privacy/deletion. |
| J17 | Review screen | Actual independent delayed goal-capstone action, optional packet preview/import choice. |
| J18 | Collision state | Show actual modeled version diff then retain/replace/cancel, selected export and black-on-white print. |

## 7. Independent score, unchanged authoritative rubric 02

Corbeau self-score 70.50 provisional C and no A. A real advance on Round2 60.00 independent; newly demonstrated selected-state contrast failure and other counterexamples prevent accepting her provisional 70.50. We score **demonstrated source/interaction** not claimed rendering. L/D category lower plus coherence; no additional rubric. Static R6/R9 cap is no longer imposed merely for staticness (actual interactivity exists), but current evidence still doesn't earn higher. Numerical grades are conservative and provisional until actual pixel inspection.

| Category | Weight | L / D + coh = score where applicable | Pts | Evidence |
|---|---:|---:|---:|---|
| R1 identity | 14 | 3.75/3.50+.25=**3.75** | 10.50 | Accept coherent direction/harness separation; rendered beauty/unseen states unknown. |
| R2 typography | 10 | 3.00/3.00+.25=**3.25** | 6.50 | Tabular and coherent fallback; duration engraving, overlapping ledger zones and real font/readability not proven. |
| R3 color | 12 | 2.00/2.00+.25=**2.25** | 5.40 | Actual pressed-primary G2 fail in both appearances despite otherwise excellent tokens; anchor 2 contrast failure. |
| R4 layout | 12 | 3.25/3.25+.25=**3.50** | 8.40 | True distinct Home/real musical object, major index removed; fixed transport/header/short-scale concern, no pixels. |
| R5 IA | 12 | **3.25** | 7.80 | 19 real screens/back/search and 31 IDs, some major material gaps and parent tab inconsistency. |
| R6 interaction | 10 | 3.00/3.00+0=**3.00** | 6.00 | Real reducer and controls stronger, counterexamples capture/tempo/replay/focus. |
| R7 musicianship | 12 | **3.00** | 7.20 | Canonical events and C4 pass, actual persistent controls, engraving/arrangement/timing/transfer and in-hand issues. |
| R8 access | 10 | **2.50** | 5.00 | Real keyboard and HC/scale/RM, but exact active control contrast fails and focus/semantic/reflow incomplete. Between anchors2/3. |
| R9 adaptive | 8 | **3.00** | 4.80 | Actual media queries and flexible grid, but no viewport/IME/fold render, fixed footer and accessibility reflow unproven. |
| **Raw total** |100||**61.60**| Provisional D, not pixel-reviewed |
| **Gate adjusted** |||**61.60**| min(raw,64); G2/G4 FAIL |

R1–R4 descriptive subtotal 30.80/48, R5–R9 30.80/52. Not separate rubric. Relative to Round2 independent 60.00: meaningful architecture improvements despite new active contrast regression costing 3.6 points vs if R3 had held at 3.75. Fix the regression immediately, then evaluate real displays. Do not mistake conservative provisional score for final visual quality: it is intentionally not a final A or a judgment of offscreen beauty.

## 8. Focused Round 4: fix bounded highest-value problems and obtain visual evidence in parallel

Do **not** restart identity or expand the prototype into an actual production app. Keep canonical event model and single Redux-like state, true screen shell, use of original materials, and 19 templates. Tackle three batches, one coherent successor:
1. **Correctness batch:** C1 combined active-state contrast with regression (all four modes and cursor); C2 correct actual arrangement alternate and engraving duration/ledger zones/cursor; C3 capture permission/background/absolute stop state, one permission owner/saved-vs-unsaved identity; C4 tempo timer, replay/resume and Follow distinction; C5 incremental stable UI/keyboard and modal state during ticks. Add exact adversarial checks above, **nonvacuous** state/handler tests and rendered browser smoke separately. Data fixture stays proof, no actual sound.
2. **Roadmap UX batch:** C6 representative screen states (reuse actual structure, no more giant audit lists), configure route metadata, actual independent task/ear/transfer, instrument profile, fingerstyle, genre/set and composer curriculum, playable alternatives, private library/manual import fields and capstone/recovery. No demand for production algorithms. Show meaningful controls and synthetic outcomes plus unsupported states with explicit no claim of backend. C7–11 and c12 corrections. Provide exact artifact ID + route + state + entry/exit for 31 requirements and start/end scenario tests, not “listed = complete.” All J states correct top-level tab route and keyboard/back.
3. **Visual batch:** no more palette explorations. Refine Score & Stage through actual paired render evidence and critique. Focus on actual playing/loop (Stop, selected Pause readable), dense valid score+fretboard, Home with restrained hierarchy, import preview/library, tuner/denied/capture and band Follow, composer/arrange and review/portfolio. Both L/D at comparable states, high contrast and 200% text, keyboard focus, compact/narrow/short/square/expanded. Real layout reflow; responsive transport safe area and no harness on actual app. Type face specimen and notation metrics (current fonts clearly fallbacks; no new implementation dependency without authorization). A polished screenshot sequence cannot substitute for prototype route/interaction or native later; all are distinct evidence.

## 9. Antigravity handoff in parallel — exact request to Stephen

**Stephen may pass this now to Antigravity together with original Round 3 HTML** to remove the pixel-evidence bottleneck, while Corbeau fixes Round 4. Rendering Round 3 is formative visual baseline only, not final accepted artifact. Re-render the eventual frozen successor after changes; no need to wait to understand current aesthetics.

> Antigravity: offline design-artifact rendering and synthetic UI smoke only. Start with exact Round 3 Prototype.html, 61,775 bytes, SHA-256 b9a491e869873821c983d6daecf50ba6b3aa94e919d0e67f49e86de56a9777a8. Verify the bytes, inspect source for external access, use an existing local browser capable of opening the owner-provided file. No network upload, no account, no actual mic/audio, no school data, no production code or app build/install, no new software acquisition unless separately authorized. Open with review harness closed (toggle can remain identified as review-only; do not modify actual design). Capture real paired light/dark full-res PNGs and contact sheet for actual same content, including Home, guided active Play/Pause/loop, score/fretboard, import preview/library, tuner permission-denied, Listen/Record/denied, Follow band, composer/arrange, review/portfolio. Sizes: 320/360×800, short ~800×360, square ~600×600, actual Googlebook expanded and narrow split, fold simulation explicitly labeled, high contrast/200%, focus/selected and dark print preview. Measure computed contrast on actual pressed primary; check footer obstruction and focus persistence while simulated ticks occur. Test exact source counterexamples C3–C5 and route/tab and manual fields if browser permits, report failure honestly. Include browser/version/viewport/theme/actual font/focus/state/source hash and exact steps/results, no native target dp/latency/physical device claims. If renderer absent, report limitation, never fabricate screenshots. Return ZIP/contact sheet and full-res images to Stephen/Dotagnan, not a production implementation.

Corbeau should include paired rendered assets for final Round 4 design or have Antigravity render that exact hash when available. Dotagnan will independently inspect pixels and compute unchanged rubric against exact artifacts. **The path to A is now a finite corrective/testable backlog, not indefinite new aesthetic directions.** No redesign restart, no shortcut, no lowering standards.

## 10. Disposition

**REVISE (not Done).** Direction and corrected underlying music dataset accepted. Strong architecture progress, but G2/G4 fail and actual prototype model evidence shows concrete counterexamples. Continue with one consolidated Round 4, render in parallel, then independently reconcile corrected artifacts. Both reviewers must concur under the authoritative unchanged 02 before Done; Stephen has final approval. Actual Android/Googlebook implementation, native accessibility/physical/acoustic/privacy/rights and A-grade learning outcome remain separate. No repository production change, build, native operation or roadmap change.

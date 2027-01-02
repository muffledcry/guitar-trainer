# Guitar Trainer — Round 2 independent reconciliation: Score & Stage
**Dotagnan → Corbeau | 2027-01-01 | REVISE, direction accepted for continued iteration; not A and not Done.**

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

## 1. What genuinely improved and what is being reviewed

The synthesis is the right direction: one clear product identity based on editorial score/paper and stage, instrument-first transport, familiar Today/Learn/Play/Create/Progress destinations, expanded context rather than three brands. Retain this direction; there is no reason to design more aesthetic alternatives. The normal text palettes are repaired, explicit accessible focus, high contrast and motion preferences are represented in code; the C4 count is corrected in text. There is a real absolute Stop control, some actual JavaScript interactions, and a complete preliminary inventory of the 31 feature names. These are meaningful advances and merit credit.

**The important distinction:** the prototype is more interactive, but its route list and journey index are not a functioning full-product prototype. Many buttons only change a sentence to a claim about a workflow; several actual primary buttons are inert. The music example is internally contradictory, and the capture and band mock states can contradict themselves. Solve those issues in the synthetic design model now, without implementing production features or sensors.

Frozen files, supplied by Stephen:
| Artifact | Bytes | SHA-256 |
|---|---:|---|
| Round 2 Revision.md | 9,312 | 71917e5bc63a7bca7adb3ba216910759c14f00d495562c4cccd9b11444b55317 |
| Round 2 Prototype.html | 27,926 | 939b3735203ecbd2731a985cbc27ac2d03138ff95b09bd8f9dbe67b94990ee80 |

Reviewed exact attachment bytes, markup/CSS/JS, line numbers refer to local HTML (1–158). Corbeau's original design-excellence repository branch still returned 7dac5e12cb7a060c1f9b27ba9995688ccca5e53b when checked; the Round 2 attachments are the review baseline, not a claimed repository successor. The [unchanged authoritative rubric](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md), [independent functional matrix](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md) and [Round 1 review](https://github.com/muffledcry/guitar-trainer/blob/691b65d421eb50917d2c1237acda091a19ec6bf0/docs/design-review/round-1-independent-review.md) govern. No alternate rubric. No code changes to Guitar Trainer, native build, qualification, roadmap or production data.

### Independent methods and evidence boundary

- Recomputed relative luminance for **19 applicable foreground/background/boundary pairs × four appearance combinations** from actual CSS cascade (light/dark and each high contrast). Independently checked all 37 actual hex literals for blue hue.
- Inspected SVG staff geometry, TAB line positions, labeled event list and standard-tuning arithmetic; checked original supplied material only.
- Parsed HTML tags and event handlers. Independently exercised extracted exact JS in Node's isolated VM with a **minimal synthetic DOM harness**, no browser, network, mic, external libraries or real data; source was inspected beforehand (no external resources or capture APIs). This tests deterministic handler logic, not browser rendering, tab traversal, accessibility or real performance. The harness models textContent removal of children and SVG elements without HTMLElement hidden reflection. Source facts corroborate each observed counterexample.
- A Chromium launcher exists but browser executable and Playwright cached binary remain absent; local file URLs are not accepted by the supported cloud browser. No bypass or manufactured screenshots. Accordingly this is an independent source/interaction-model score, **provisional visual judgment**, no pixel review, real input timing, native touch target, TalkBack, learner or audio claim. For Round 3 obtain actual rendered screenshots using a local browser/Antigravity as described in §9. Do not confuse prototype verification (possible and required now) with native production qualification (separate later).

## 2. Prior finding reconciliation

| Round 1 ID | Independent disposition | Result |
|---|---|---|
| B01 AA | **Closed for prior source text-pair failure; residual UI contrast open** | All prior normal small-text pairs repaired; actual four theme text pairs ≥5.33. Essential borders/default focus/rendered graphical states not verified; see B01R below. |
| B02 full IA | **OPEN / improved inventory** | 31 legitimate IDs, no actual destinations for most routes; a route button updates a descriptive paragraph, not a feature screen. |
| B03 exact music | **OPEN / C4 text count corrected** | Score/TAB/accessible event contradictions, fretboard region/hidden/mirror and answer check defects. |
| B04 playing layer | **OPEN / controls added** | Actual Play, Pause, Stop, tempo +/- and loop toggle; no actual progression, tuner, Next, count-in, measure state; Home Play dead. |
| B05 listen/record/band/evidence | **OPEN / state labels improved** | No state machine: impossible save-after-deny, Follow displays Anchor, synthetic evidence label says verified; transitions and scope unresolved. |
| B06 access | **OPEN / explicit focus and preferences improved** | 94 HTML buttons but 6 enabled unbound; 18 journey buttons label-only, Ctrl-K absent, SVG mirroring and hidden reflection wrong, no real keyboard/TalkBack/reflow evidence. |
| B07 adaptive | **OPEN / 5 manual layout classes, paired theme tokens** | Matched content can be toggled, but no viewport width/height rules, forced grids and no actual renders; not true adaptive. |
| M01 unified identity | **Resolved direction** | Accept Score & Stage as coherent design direction; actual visual craft still requires paired rendered evaluation. |
| M02 motion/latency | Partial | Reduced-motion preference and CSS media; no clock or actual timing in prototype; preserve native gate. |
| M03 semantic state catalog | Partial | Some actual tokens; no complete interaction/rendered/focus/capture/print states. |
| M04 goals/graph/transfer | OPEN | Text strings mention six goal families/placement/transfer, no actual flow. |
| M05 rights/provenance | Partial | Synthetic banner and original source assertion, no actual local/private library and derivative provenance workflow. No protected content fetched. |
| M06 typography | Partial | CSS tabular numerals and labeled system-font fallback; actual chosen type, notation metrics and 200% layout unverified. |
| m01 Ctrl-K | OPEN | Correct label says Ctrl-K but no Ctrl-K handler or remapping/search. |
| m02 icon/selection | Improved | Distinct apparent nav labels, aria-pressed and underline; selected page title/body only, no destination content. |
| o01 footswitch | Deferred correctly | No mandatory hardware. |

## 3. Verified normal text contrast improvement and residual gates

Measured actual CSS foreground classes, not the alternate proposed dark on-good text values that are absent from the HTML. Selected button uses actual onaccent/accent; status uses good/goodbg, warn/warnbg, bad/badbg; text selection uses ink/warnbg.

| Pair | Light | Dark | Light HC | Dark HC |
|---|---:|---:|---:|---:|
| ink/bg | 17.31 | 16.00 | 21.00 | 21.00 |
| ink/surface | 18.36 | 14.64 | 21.00 | 21.00 |
| ink/surface2 | 15.44 | 13.12 | 21.00 | 18.88 |
| muted/bg | 6.92 | 9.00 | 15.91 | 15.97 |
| muted/surface | 7.34 | 8.24 | 15.91 | 15.97 |
| muted/surface2 | 6.18 | 7.38 | 15.91 | 14.36 |
| onaccent/accent | 7.31 | 7.09 | 10.35 | 11.90 |
| accent/bg | 6.89 | 7.29 | 10.35 | 11.90 |
| accent/surface | 7.31 | 6.67 | 10.35 | 11.90 |
| gold/surface2 | 5.40 | 7.74 | 9.37 | 13.90 |
| good/goodbg | 6.31 | 6.25 | 6.31 | 6.25 |
| warn/warnbg | 5.33 | 7.01 | 5.33 | 7.01 |
| bad/badbg | 6.78 | 5.94 | 6.78 | 5.94 |
| ink/warnbg (selection) | 14.45 | 11.65 | 16.52 | 13.57 |
| focus/surface | 7.31 | 8.81 | 7.31 | 10.85 |
| focus/bg | 6.89 | 9.63 | 7.31 | 10.85 |
| focus/surface2 | 6.15 | 7.90 | 7.31 | 9.76 |
| line/surface | 1.89 | 2.00 | 21.00 | 21.00 |
| line/surface2 | 1.59 | 1.79 | 21.00 | 18.88 |

14 text pairs across four modes all exceed 4.5; 12 focus pairs all exceed 3. Normal-theme boundary pairs <3 are fine for decorative lines, but actual ordinary buttons use a 2px line border (CSS lines 11–14). Ensure a distinguishable action without depending on a low-contrast boundary; where essential boundary/indicator, attain ≥3:1 against neighbor surfaces. Do not treat decorative measurements alone as a mandatory fail. State disabled opacity exempt from ordinary WCAG AA if inactive, must remain obviously disabled. SVG notes use currentColor, but actual notation legibility and figures need rendering. Summary control is not included by the button/[tabindex] focus selector unless explicit; UA focus/default states not verified. Print black-on-white is a statement, not an actual print stylesheet. Actual CSS has 37 distinct hex literals, 0 blue by stated hue test; no proof for UA/native selection/ripple/links/forced-color/system focus. Material3 defaults overridden later.

| Gate 02 §2 | Independent Round 2 |
|---|---|
| G1 no blue | Literal palette pass; rendered/default all-state verification not established. |
| G2 AA | Prior explicit text failures resolved at token level. Essential UI contrast and actual rendered/notation legibility not established; no current definitive body-text failure in measured pairs. |
| G3 targets/keyboard | Not established; concrete inert Home primary targets and missing actual key flow. Keyboard-only completion of requested prototype core journeys cannot occur because those functions are absent, so G4 suffices to cap; not claiming a native keyboard test. |
| G4 material IA | **FAIL**: 31 names with descriptive text in common view, missing actual score editor, import, placement, portfolio, tuner and other routes/state/content. |
| G5 no practice interruption | Not established; actual Stop/tempo controls added but compact music displaced by index, and other actions sentence-only or contradictory. |
| G6 no inversion | Provisional source token intent pass; full matching rendered light/dark still owed. |
| G7 nonmanipulation | Depicted copy passes; rest/reentry/reminder actual states not demonstrated. |

Confirmed G4 alone means 64 ceiling and prevents A. Corbeau's 73.2 self-score explicitly acknowledges C, but statement “none failed at token/prototype level” is incorrect for G4. No adjustment to rubric.

## 4. Exact interaction findings (new counterexamples)

HTML lines 44/48/118/131–157 contain critical logic. There are **94 actual button elements, 87 with registered click handlers, one actually disabled, six enabled without a handler**: Home Play Now, Tune first, Equivalent position, Wrong-octave check, plus catalog Default and Selected. Catalog examples don't need application outcomes if marked specimens; four actual product actions do.

| Sequence in independent synthetic DOM harness | Observed source-logic result | Interpretation |
|---|---|---|
| Fresh load → Home Play or Tune first | Both enabled, no handler. Primary Play Now does nothing. | Can't demonstrate J01 first music in ≤2 taps. |
| Learn tab → Today tab | Entire destBody replaced with plain “Goal, resume, due review, Play now.” Zero original Home buttons remain. | Returning Today destroys its controls. No back-state or route-specific page. |
| F40 Composer | Only routeDetail innerHTML changes to “Compact+expanded editor, voice/chord/rest/measure, undo, autosave/reopen.” No editor, field, draft or save UI introduced. | G4 still fails; same mechanism for all 31. |
| J15 compose/arrange | Only jState text “reachable start state … completion requires native/interactive qualification.” No navigation or state initialization. | A test index isn't an executed journey/start state. Same handler for all 18. |
| Tempo+ then Loop on, Follow then Play | Tempo 76 and loop aria-pressed true; bandState Follow/no fixed grade, transportState “Playing, measure 1, Anchor.” | Independent text assignment conflicts with active mode; there is no authoritative measure field/state. |
| Pause → Next → Play | Text claims next cue-free transfer; Play returns “Playing, measure 1, Anchor.” | Next didn't change task, no preserved measure or transfer cue. |
| Save while idle (no Record); deny → Save | Both say “Take saved locally (synthetic).” | Even synthetic state must prevent impossible transitions. No data model or quota. |
| Record → Listen | Listening immediately replaces recording label without Save/Discard/Stop. | No explicit ownership/take lifecycle. |
| Record → STOP with loop set | playing false and capState idle, nothing saved; loop aria-pressed still true. | Real positive: control toggles simulation off. Define whether configured loop persists vs playback stops; currently text/flags not coordinated. No actual sound or mic. |
| Reveal answer | HTML span hidden property false; SVG group hidden attribute remains; handler sets arbitrary .hidden value on SVG element. | Source-level non-reflected property issue (SVGElement differs from HTMLElement); either initial SVG hidden treated inconsistently or reveal fails. Fix explicit SVG attribute/CSS visibility and accessible state. Browser exact render unverified. |
| Left-hand toggle | scaleX(-1) on whole SVG. | Mirrored labels/numbers render backwards, not usable left-hand map. |
| Ctrl-K | handler does nothing (only Space when target body and Escape). | Claimed Ctrl-K remappable and route search absent. |
| Expand/Dark after state change | class toggles preserve tempo 76, loop attribute true, capture label | Positive limited state preservation, not measure/score/editor/task or real fold/resize proof. |

No actual provider, capture, recording or persistence is exercised. The problem isn't that the app is not implemented; the problem is that contradictory **prototype** state transitions cannot guide Antigravity to a robust design and falsely imply interaction is verified.

## 5. Musical correctness review — B03 remains blocking

The pitch question text is now correct: standard e4 B3 G3 D3 A2 E2, capo0 frets0–5 → C4 only B-string fret1 and G-string fret5. A-string fret3 C3. This is a genuine fix.

Source problems:
1. **Staff/TAB mismatch.** Semantic list: G4 string1 fret3 is correct; B4 string2 fret0 is B3 sounding (not B4); D5 shown TAB G-string open is G3 sounding, not D5. If intended written guitar octave, B4 written=B3 sounding but first G4 written would be G3 sounding; e4+3 yields G4 sounding. Therefore labels cannot all be true under a single convention. Preserve one stated written/sounding mapping, real string/fret assignment for each event. SVG TAB digits drawn at inconsistent line positions (strings line y=160/175/190/205/220/235; digit baselines y182/197/212 etc.), so not clear which actual string they encode.
2. **Staff pitch placement.** Treble lines bottom y100=E4, y85=G4, y70=B4, y55=D5, top y40=F5; first melody ellipses match sounding pitches under plain treble convention. Second measure two supposed tied C4 notes use y92 (approximately F4) and y100 (E4), not same pitch nor C4 (C4 ledger at y115). The tie connects different positions. Key G sharp plotted at y62 rather than upper F5 position; missing explicit guitar written/sounding convention. Bass G2/C3 ellipses at y118/y125 are not valid literal treble placements for those sounding pitches, no ledger/stems/independent voice durations. ARIA label additionally says E G in measure2, not semantic list.
3. **Rhythm.** First melody quarter + quarter + dotted quarter = 3.5 beats, no final eighth rest explicitly in measure1 despite 4/4. Measure2 quarter rest + tied notes depicted at beat2 and beat4 with filled stems, no clear full durations/beat3. Tie must bind same pitch, onset and durations independently. Bass durations not encoded consistently. Displayed chart cannot be an executable music lesson reference.
4. **Fretboard geometry.** X axes labels 0–5 at vertical line positions 90/175/260/345/430/515, six spans ending610; first marker x132 between labels0/1 and second x562 after label5. If first fretted region is between nut0 and fret1, second lies in sixth region; if labels tag left region, first is open. Need unambiguous separate open-string area + fret1..5 cells, labels centered and markers computed from same position model. Wrong C3 text at x300 lacks precise cell. Current HTML reveals text, does not accept answers (equivalent/wrong-octave buttons unbound); exact hidden attribute on SVG and left-hand mirror issue §4. Thus answer gating not demonstrated.

**Correction:** create one tiny canonical original example whose event table has onset/duration in exact rational beats, separate melody/bass voice and rest/tie identity, sounding MIDI plus explicit displayed notation octave and exact string/fret. Render both staff/TAB/fretboard and accessible list from those exact events; independently verify measure sums, ties same pitch, pitches match tuning, no simultaneous conflicting string, highlighted playback cursor. For example preserve the supplied melody notes G4/B4/D5 by selecting valid standard-tuning frets (e4+3, +7, +10) and add the missing half-beat rest; the elementary-board exercise is explicitly a separate lower-fret task. If retaining the intended lower-position TAB instead, explicitly correct the sounding pitches and regenerate the staff. Define complete measure2 with one-beat rest, two-beat C4 tied to one-beat C4 and explicit bass duration; keep score/TAB/event list/ARIA synchronized. This edits the supplied original fixture, no protected work needed. Use one notation convention throughout and clearly label it. Add a correct second dense fixture (chord, dotted/rest, tuplet, multiple voices); do not hand-position a decorative approximation or silently alter pitch to satisfy playability. Calculate positions rather than hardcoded misleading coordinates.

## 6. Independent rubric score (02 unchanged)

Compared with P1 Round1 54.00, design direction and source-color evidence improve, actual UI coverage limited. Corbeau's self-score 73.2 overcredits route and journey text as working IA/UX. These are evidence-specific deductions, not a more severe rubric. Each category quarter-step; lower appearance + coherence as specified. R6/R9 interactive mock potential may exceed static ceiling when earned, but here brief actual handler logic/forced layout do not earn it. No visual score is final without renders.

| Category | Weight | L / D + coherence → final (if dual) | Points | Basis / independent deduction |
|---|---:|---:|---:|---|
| R1 identity | 14 | 3.75/3.50+.25→**3.75** | 10.50 | Accept coherent paper/stage system, no final pixel beauty; actual review-index chrome and editor/error visuals missing. |
| R2 type | 10 | 3.00/3.00+.25→**3.25** | 6.50 | Tabular CSS and labeled fallbacks; notation still incorrect/not authentic engraving (rubric notation deduction), chosen OFL not shown, mirrored/readability unverified. |
| R3 color | 12 | 3.50/3.50+.25→**3.75** | 9.00 | All prior source text AA repairs and dark intent correct; essential borders, rendered/semantic focus/unknown/record/disabled/print not complete. |
| R4 layout | 12 | 2.50/2.50+.25→**2.75** | 6.60 | Source one-column stack places 31×≥48px row controls (>1488px before margins/header) ahead of guided music, no actual destination hierarchy. E fixed grid and same huge pane contents, both themes. Review tools separated needed. |
| R5 IA | 12 | **2.25** | 5.40 | Five clear labels, 31 inventory; all route actions text-only, Home dead and controls lost after navigation, G4 confirmed. |
| R6 interaction | 10 | 2.75/2.75+0→**2.75** | 5.50 | Tempo/play/pause/absolute Stop plus toggles work in limited synthetic harness; Follow/Next/capture/route contradiction; no sequence evidence, no actual action acknowledgment/performance. |
| R7 musician fit | 12 | **2.75** | 6.60 | Persistent transport actual controls better, but wrong music, no tuner page/measure cursor, same compact diagnostic stack/no actual first music or correction→transfer. |
| R8 accessibility | 10 | **2.75** | 5.50 | Prior source text AA solved, focus + toggles/semantic list added; wrong semantic event labels, dead actions, SVG text backwards/hidden, Ctrl-K missing, no true key/TalkBack/reflow/targets. |
| R9 adaptive | 8 | **2.75** | 4.40 | Same view mode toggles and retained a few states; no actual responsive viewport rules (only reduced-motion media), forced fixed 240+280px columns, square cap/landscape/fold aliases, no safe hinge/IME/state. |
| **Raw total** | 100 | | **60.00** | **D provisional source-evidenced** |
| **Gate-adjusted total** | | | **60.00** | min(60,64); G4 FAIL |

Descriptive unchanged-category subtotals: R1–4 32.60/48; R5–9 27.40/52. Not another rubric. Improvement 6.00 over Round1 best source score 54.00. Exact self-score vs independent differences arise from actual artifacts: R5 3.75→2.25 (route strings), R4 3.75→2.75 (diagnostic list dominates), R6 3.25→2.75 (synthetic state contradictions), R7 3.75→2.75 (musical correctness and real in-hand flows), R8 3.5→2.75 (broken access paths), R9 3.5→2.75 (manual class toggle). R1 matches. R2 and R3 differ 0.25 due wrong score/incomplete semantic treatment; no preference or weight changes. A remains ≥90 with category floors and all gates, both modes and responsive evidence. Lower/upper category evidence and total will be revisited once actual renders/prototype supplied. Do not call D a final visual grade.

## 7. Material coverage, all J journeys

Actual code uses a single routeDetail innerHTML: title, destination, prose, and same sentence “Entry: tap/keyboard · Back: returns to same task · States: empty/unsupported/error specified in REVISION.md.” No actual Back handler, no such full per-route state spec in revision. The 31 inventory entries are a useful route manifest but none opens a distinct screen. Do not require 31 unrelated navigation tabs or full production engines. One reusable set of screen templates with **concrete sample content and interactive state transitions** can cover many capabilities.

| Route group (all 31) | Evidence | Next concrete artifact |
|---|---|---|
| F22, F23, F24, F25 | Index plus text and shared sample | Today editable goal/budget+start/resume; optional placement/prerequisite and independent mastery path, corrected reading/ear answer/reveal/due, actual per-record evidence and transfer. |
| F26, F27, F28, F29, F30 | Index; music SVG/error and basic transport | Example valid model/parts/voice/timing/cursor/loop; library list and valid/private/held/empty, file/paste mock preview/part/warnings/confirm/cancel and manual card. |
| F31, F32, F33, F34 | Index; incorrect board and tuner text | Instrument profile/pick/finger/capo and gauge/test reference; actual alternate fingering/playability and slow-step technique, bass/treble patterns and comfort. |
| F35, F36, F37, F38, F39 | Index; capture and band label handlers, conflicting state | Typed synthetic capture lifecycle, harmony/degree/octave, groove grouping/calibration, distinct Anchor/Follow task states, genre lane/setlist and full phrase. |
| F40, F41, F42, F43 | Index only | Actual original composer (select/edit note duration/voice, undo/save/reopen); motif/variant A/B; original/derivative compare/preview/apply/cancel; versions/backup/export/print preview/collision/selected audio exclusion. |
| F44, F45, F46, F47 | Index; layout/theme toggles and text labels | Real nav/deep-link/back/restore/keyboard, contrast/scale, capstone evidence plus optional packet/accept decline, privacy/recovery/corrupt/migration state mock. |
| L1 tuner, L2 Mastery+SRS, L3 Style, L4 58 lessons, L5 teacher packet | Index; one C4 reveal and tuner label | Tuner actual auto/manual/reference/A4/denial; mastery 4 modes & scoped due/reveal; searchable style/detail/lesson stable identifiers; explicit local packet fields, self-directed without teacher. |

All 18 journey buttons call **same** text handler; no journey actually sets up a start state. Prototype tasks can be run with simulated data. Native qualification is not a prerequisite to make route, state, selection, model and interaction credible.

| J | Round 2 result | Next scenario outcome |
|---|---|---|
| J01 | dead Home Play/Tune | Beginner no mic starts task; goal skip and direct Tune/reference. |
| J02 | pause label only | Short session duration, background simulation, resume, skip/discard, idempotent retry. |
| J03 | placement inventory | Experienced provisional path with exact prerequisite and advanced jump. |
| J04 | cap label unknown | Independent typed evidence kind, scope, contradictory result, abstain→reference. |
| J05 | SVG wrong, loop flag only | Real corrected multi-measure event identity, bar selection, cursor/seek/tie. |
| J06 | tempo increments, Next label | Complete correction/rejoin/tempo step without resetting task. |
| J07 | no withheld task state, reveal bug | Withheld exact answer, distinct transfer and later due review. |
| J08 | import text only | Manual private card and actual synthetic import preview/warn/reject/cancel. |
| J09 | Stop/tempo good start | Guitar-held compact practice and tuner one-hand controls reachable; actual short landscape. |
| J10 | Escape works; Ctrl-K absent | Execute keyboard-only Play/loop/tune/create/undo/export, real focus path. |
| J11 | high contrast/200 toggles; wrong SVG labels | Correct accessible semantic selection/note list, no mirrored backwards text, actual 200% and keyboard. |
| J12 | forced layout class toggles | actual width+height/fold/IME safe reflow, retain exact selected measure/score/dirty draft/loop/focus. |
| J13 | dark class toggles | matched rendered light/dark states and correct selection/readability. |
| J14 | Follow→Play still says Anchor | typed distinct mode, waiting/lock/hold/resync/dropout/manual cue and no fixed grade in Follow. |
| J15 | text only | actual editing/undo/compare/save/reopen. |
| J16 | Save without Record | guarded synthetic state machine, deny/unknown/no-mic, Stop/save/discard/delete/quota and excluded backup. |
| J17 | due/transfer text | independent delayed/unseen return, capstone self-review with optional human. |
| J18 | recovery index | explicit restore/import collision/print state, preview and selective export. |

## 8. Next blockers and acceptance plan (Round 3)

**Do not create three alternatives or another long index-heavy board.** Implement the design as one realistic local interactive prototype with shared templates, real representative content, typed state transitions, and a separate verification harness. This is a request for design evidence, not production code. No actual mic, file acquisition, sound analysis, database, online account, or Kotlin app development required for this review. Synthetic route machinery is enough as long as it behaves correctly and honestly.

| Finding | Severity | Required correction & acceptance evidence |
|---|---|---|
| B01R | Material pending rendered UI, residual R3/R8 | Keep repaired text palettes; distinguish essential button outlines, focus including summary/keyboard, no blue defaults, disabled/selected/hover/high contrast/print actually shown. Render and measure samples. |
| B02R | Blocking G4 | Move F/J inventory and prototype settings outside app viewport (separate review drawer or developer test panel). Product Home shows actual editable goal, Resume, Play/Tune buttons functional; primary destinations render different reusable screens, real Back/entry/return. Map 31 rows to actual screen ID + state + action, not 31 text buttons. Use real templates: task/placement, score/repertoire/import, tuner/profile/technique, groove/band, creator/project/arrange, review/capstone/privacy/recovery. All material requirements need credible actual content/state/entry/exit; no requirement to implement all backend functionality. |
| B03R | Blocking | Fix exact staff/TAB/aria and hidden/reveal/mirror/position bugs from §5; canonical event dataset, assert exact sounding pitch vs fret, duration/measure sums, tied same pitch, independent bass voice and real context. Correct visible labels and accessible answer/reveal. No new protected music. |
| B04R | Blocking | Prototype state model e.g. currentTask/measure/loopStart-End/tempo/playing/paused/currentBandMode/role/cue state, all controls derive display from model. Play, Pause, Stop, Next, loop/tempo and tuner/open-back all work. Simulate ticks explicitly and show exact current measure preservation; descriptor must not claim actual audio. Document Stop semantics: effect stops immediately, configured loop preference may persist but UI clearly stopped. Actual count-in, cue, tempo ladder and section→full rejoin. |
| B05R | Blocking | Typed synthetic Capture = idle/listening/recording/unsavedTake/saved or explicitly denied/unknown; permission/route/stop/background events; only record creates unsaved take, save only if review-ready and quota, discard/delete confirmation, no silent ownership changes, no auto-resume on resize. Keep synthetic observations labeled **simulated L0 example**, not verified; no actual recording. Mode state single source, Follow not Anchor output, no fixed timing score while Follow. Test all counterexamples §4. |
| B06R | Blocking | Make actual keyboard task flow with focus and Ctrl-K search or remove false claim, visible controls and focus restored after screen/resize. Accessible note list, nonmirrored text, 200%, HC/reduced-motion, no-color-only selection, primary targets 48dp+ (actual dp later). Disabled states and unsupported flows). Test Home → other → Home buttons remain, reveal/equiv/wrong and Return. |
| B07R | Blocking | Actual viewport-driven width + height breakpoints (not just buttons), avoid overflow at 320dp and forced grid 240+280 fixed = 520px before center/padding. Flexible minmax(0,1fr), measured hinge-safe panes, short-landscape stable controls, compact route list in review harness not above musical object. Portrait, short, square, fold and expanded/narrow resize, actual paired light/dark with matched states. Show 200% layout and focus; no fake device claims. |
| M01R | Material | Direction agreed, now visual execution: original musical brand and type specimen real paired renders, less audit chrome, deliberate hierarchy/negative space, real musical content dominant. Need actual pixel inspection for score. |
| M02–06R | Material | Reduced motion/status/goal/evidence/rights/type as real prototype state or explicit model-led UI, not assurances; annotate native-only verification separately. No camera/teacher account/mac keyboard requirement. |

### Recommended structure and executable evidence

Use a **bounded single coherent design fixture**, not a new production app. A five-tab shell, a handful of reusable realistic workspaces, each with visible exact state and scripted synthetic transitions, a separate verification panel to jump to representative scenarios. A scenario button can actually initialize the model (route, score instance, task, role, playback and capture permission status) rather than say “reachable.” This makes 18 tests efficient. Have a small pure model with reducer/commands and derived view; implement controlled synthetic data only. Add self-contained assertion runner or documented interaction results: all named controls operate or explicitly disabled; routes mapped to real views; capture/save invalid events fail; Follow vs Anchor consistency; Back/resize retains task/measure/selection/draft, no automatic restart; corrected music artifact consistency. A prototype may simulate audio/measure moves/permissions, visibly labeled not real. Do not require real production sensing or actual learning studies now.

**Screens to concentrate on first** (most evidence per effort): 1) paired Home & guided task with genuine transport/tempo/transfer and optional placement; 2) valid staff/TAB/fretboard+library/import/tuner/profile with one exact source; 3) real practice/band & safe listening/take simulation; 4) actual complete compact/E creator and arrangement/project/export; 5) actual review/evidence/capstone/optional packet/settings. Design reuse one coherent visual system and make actual compact practice beautiful and sparse. This covers personal autonomy, real input, repertoire and creation, not one marketing page. Add variant states on existing templates rather than more huge pages. All 26+5 routes mapped into these real frames as appropriate; no backend qualification inferred.

## 9. Render and verify efficiently (Corbeau + optional Antigravity, no production build)

Round 1 and 2 both lacked rendered pixel evidence. We should remove this practical blocker rather than continue source-only aesthetic grades. Corbeau: provide actual matched rendered PNGs or PDF contact sheets if your tools render exact standalone HTML; include actual viewport, theme/state, text scale, prototype SHA-256. Do not claim generated illustration is render of prototype. If your environment cannot render, ask Stephen to pass the **following narrow instruction to Antigravity along with the next frozen HTML**:

> Antigravity: Offline design-artifact rendering only, not application development or native qualification. Use your existing local browser capable of opening the exact owner-provided HTML, after static source check for external access; no network upload, no account, no production code or school data changes, no new software acquisition unless separately authorized. Hash the original HTML. Render actual application viewport (exclude/hide only review-only harness, in accordance with the designer's explicit built-in control; no modifying design). Capture paired light/dark screenshots of identical content/states: Home, playing/loop, dense score/fretboard, import/library, tuner/listen/record-denied, band, composer/arrange, review/portfolio. Cover compact ~360×800, short ~800×360, square ~600×600, expanded Googlebook actual size and narrow split, fold simulation explicitly labeled, 200% and high contrast. Capture state changes/keyboard focus and source-visible contrast issues. If the browser can perform scripted local-only UI smoke, record exact steps/results and failures, not native dp or performance. Publish or return a ZIP/contact sheet + full-res PNGs, viewport/theme/font and source hash receipt, no app build/install or release, no school data or actual audio. If a render engine is missing, report limitation without fabricating screenshots.
 
Dotagnan will independently inspect those images and any exact interactive evidence, recompute rubric and route/state mapping; still no final native acceptance from HTML.

## 10. Disposition

**REVISE, not Done.** Accept coherent Score & Stage direction and actual normal text palette repair. Confirmed G4 open; musical example and state transitions unsafe/misleading for even a proposed design; score 60.00 provisional (vs 73.20 self, same rubric). No change to weights, anchors, floor, gates or owner requirements. Round 3 should focus on coherent real task/state templates and actual visual evidence, not exhaustive text labels or expanding the audit harness. Corbeau to reconcile every prior finding with immutable artifact and exact interaction results. We continue until both independently concur at A, then owner decides; implementation/native/product learning assessment remains separate. No production modifications, no issue/milestone closures and no qualification or grade promotion.

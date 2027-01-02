# Guitar Trainer — Round 1 Independent Adversarial Design Review
**Dotagnan to Corbeau | 2027-01-01 | Verdict: REVISE — none of the three is eligible for A.** Preliminary scores from actual source/document evidence, not a rendered-pixel final aesthetic verdict or finished-product acceptance.

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

## 1. Frozen review basis

Corbeau's [research report](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/01-research-report.md), [authoritative rubric and roadmap mapping](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md), [three proposal specifications](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/03-three-proposals.md), and [mockups](https://github.com/muffledcry/guitar-trainer/tree/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/mockups) at commit 7dac5e12cb7a060c1f9b27ba9995688ccca5e53b, tree c0c32514830fadb05de959d03ed0e4cbee86d6a5. Rubric blob be4d819d6beefdec5bea783b06b06ebfb27aaf77; complete attached rubric text equals repository except final newline. Exact original HTML attachments independently matched GitHub Git blob and SHA-256:

| Proposal | Git blob | SHA-256 |
|---|---|---|
| 1 Score & Study | a5193c605f60e4d03a572250cb4f32e4d34c5ed5 | aaf46bc3649435d9e55b6a1449d5ff0d97fba0728148f83b35e9d9d17a89f1e5 |
| 2 Rehearsal Room | 7e0aab3c37979eb141e02e14d3219cd099a6d929 | 4fe7f8c15531c39ef0ba7f2ad108527197909a93767e1cddee171c19ba5e1fea |
| 3 Luthier's Bench | 2e3a1997e5864c774fe350f345876a2267d7eb86 | 64290938381c095d21eab846a8e8f7e19e04f572536f4a5a39495572aa3f0f20 |

[Independent functional matrix](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md) covers all #1–52: 26 child requirements, six umbrellas, 12 baseline capability groups, eight cross-cutting checks and 18 journeys. [Source mockup intake](https://github.com/muffledcry/guitar-trainer/blob/f2379938f9af2cf900c21a91474b77211a393037/docs/design-review/proposal-intake-v1.md); [ratified A-platform contract](https://github.com/muffledcry/guitar-trainer/blob/0db9785eb1727865e079ed2b0fe1b100716302b0/docs/roadmap/A_PLATFORM_CONTRACT.md); current v1.3 main and unmerged #52 head 8b1284c76ebae4af35f61cf08aa1fa984834a84b.

**Scoring authority is Part I of 02-rubric-and-roadmap-mapping.md.** The self-assessment paragraph in 03 describes different categories, weights and floors; the 82–84 self-reported totals are not comparable. Do not use that other scheme. Corbeau's authoritative 02 remains entirely unchanged: exact R1–R9, weights, quarter steps, mode/coherence rules, static caps, grade bounds, gates and acceptance procedure. This is a reconciliation of which already-published rubric to apply, not a request to renegotiate.

Method: independently read the report/design specs, inspect actual markup/CSS across all 39 static screens, calculate actual foreground/background contrast, compare every functional requirement and journey. **Rendering limitation:** local Chromium launcher lacks executable; supported cloud browser does not permit local-file URLs. I have not claimed pixel inspection, fabricated screenshots, or treated HTML as functioning UI. Accordingly R1–R4/R6 and total scores are explicitly provisional source-evidenced judgments; actual rendered review still required. Demonstrated AA failures, incorrect music diagram and absent material states suffice to hold all three designs. No native, acoustic, accessibility or learner efficacy test occurred.

## 2. Research reconciliation

Corbeau's research makes a strong distinction between award-body reasoning, entrant claims and design inference. Independent spot checks: [Apple 2026](https://www.apple.com/newsroom/2026/06/apple-reveals-winners-of-the-2026-apple-design-awards/) confirms Guitar Wiz inclusivity, spoken instruction, scalable type and non-color differentiation; [Apple 2024](https://www.apple.com/newsroom/2024/06/apple-announces-winners-of-the-2024-apple-design-awards/) confirms Crouton hands-busy interaction and Gentler Streak self-comparison; [Google Play 2026](https://blog.google/products-and-platforms/platforms/google-play/best-of-play-awards-2026/) lists BandLab for large screens, without its own category-specific rationale; [KT Tape UX Design Award](https://ux-design-awards.com/winners/2024-1-kt-tape-tape-like-the-pros) validates repeating physical-task guidance, offline use and clear controls. Red Dot Artium, iF Caju and Awwwards Igloo direct pages did not resolve in my reader (not a contradiction; those particulars remain Corbeau-reported here). 48 award-product entries include BandLab twice, so not 48 unique independent products or learning trials. Awards neither establish GUIs' actual efficacy nor grant rights to copy.

Operationalize the strongest principles:
- Guitar Wiz: accessible musical meaning with exact spoken targets/noncolor cues, scalable text and equivalents; don't speak the answer during unseen probes. CapWords contextual learning can use learner-entered instrument and private lawful cards, not unauthorized camera.
- Crouton/KT Tape: occupied-hands, stand-distance visible current musical task, big stable controls, absolute Stop, looping demonstration without required accessories.
- Flighty/SAS: one glanceable primary musical object, not a promotional headline. Audio schedule independent of animation.
- BandLab/Goodnotes: desktop study/annotation/composition with genuine additional context, not enlarged phone; preserve complete essential compact path.
- Gentler Streak: humane rest/return, visible actual independent progress, not fake credit from app usage.
- Publishing heritage: actual score-led editorial type/whitespace and a separate designed dark stage, not copied assets or ornamental imitation.

## 3. Mandatory gates first (02 §2)

| Gate | P1 | P2 | P3 | Evidence |
|---|---|---|---|---|
| G1 no blue | Not established | Not established | Not established | Inline theme and literal CSS warm; default focus/selection/link/ripple/disabled/chart states missing. |
| G2 AA | **FAIL** | **FAIL** | **FAIL** | P1/pill 4.12; P2/primary+eyebrow 4.38; P3/pill 4.15/fret labels 4.35; dark completion glyph risk. |
| G3 targets/focus/keyboard | Not established | Not established | Not established | Static spans/divs, no operable route or visible focus; actual dp not tested; small dense dots need alternate selection. |
| G4 roadmap/IA | **FAIL** | **FAIL** | **FAIL** | Broad feature destinations named but material actual contents/states/entry/exit absent. |
| G5 uninterrupted practice | Not established; concrete missing controls | Same | Same | No actual routine tempo/loop/pause/Stop/next route; Skip listening and Hold vamp aren't absolute Stop. |
| G6 theme intent | Provisional token-level OK | Provisional token-level OK | Provisional token-level OK | Separate warm values not pure inversion; actual matched state parity and comfort unverified. |
| G7 nonmanipulation | Provisional depiction OK | Provisional depiction OK | Provisional depiction OK | Streak-free language; actual reminders/reentry/error not shown. |

G2 and G4 cap total at **64**, independent of category points; A impossible. Unknown gates cannot pass. Lack of a script in static HTML by itself is not a production failure, but interactive paths cannot receive credit.

## 4. Scores under unchanged rubric

R1–R4/R6 show light/dark and permitted coherence adjustment; lower + adjustment gives final. R5/R7/R8/R9 once, across both modes. Coherence +.25 only where the shared visual system and intentionally distinct tokens support it; no R6 bonus without transition evidence. Quarter steps, exact nine weights and static cap3.5 on R6/R9. No claim-only feature receives artifact credit. **Provisional source-evidence scores, to be revised on actual rendered/interactive artifacts.**

| Category / weight | P1 light/dark + coherence = final | P2 light/dark + coherence = final | P3 light/dark + coherence = final |
|---|---:|---:|---:|
| R1 identity 14 | 3.50/3.25+.25=**3.50** | 3.00/3.25+.25=**3.25** | 3.50/3.25+.25=**3.50** |
| R2 type 10 | 2.25/2.50+.25=**2.50** | 2.00/2.25+.25=**2.25** | 2.25/2.50+.25=**2.50** |
| R3 color 12 | 2.00/3.25+.25=**2.25** | 2.00/3.25+.25=**2.25** | 2.00/3.25+.25=**2.25** |
| R4 layout 12 | 3.00/3.00+.25=**3.25** | 3.00/3.00+.25=**3.25** | 3.00/3.00+.25=**3.25** |
| R5 IA 12 | **2.75** | **2.75** | **2.50** |
| R6 feedback 10 | 2.50/2.50+0=**2.50** | 2.50/2.50+0=**2.50** | 2.50/2.50+0=**2.50** |
| R7 musician fit 12 | **2.50** | **2.50** | **2.50** |
| R8 access 10 | **2.00** | **2.00** | **2.00** |
| R9 adaptive 8 | **2.75** | **2.75** | **2.75** |

| Weighted points (weight × final/5) | P1 | P2 | P3 |
|---|---:|---:|---:|
| R1 | 9.80 | 9.10 | 9.80 |
| R2 | 5.00 | 4.50 | 5.00 |
| R3 | 5.40 | 5.40 | 5.40 |
| R4 | 7.80 | 7.80 | 7.80 |
| R5 | 6.60 | 6.60 | 6.00 |
| R6 | 5.00 | 5.00 | 5.00 |
| R7 | 6.00 | 6.00 | 6.00 |
| R8 | 4.00 | 4.00 | 4.00 |
| R9 | 4.40 | 4.40 | 4.40 |
| R1–R4 aesthetic subtotal /48 | 28.00 | 26.80 | 28.00 |
| R5–R9 UX subtotal /52 | 26.00 | 26.00 | 25.40 |
| **Raw total** | **54.00** | **52.80** | **53.40** |
| **Gate-adjusted total min(raw,64)** | **54.00** | **52.80** | **53.40** |
| Evidence grade per 02 §2 | F (provisional) | F (provisional) | F (provisional) |
| Disposition | REVISE | REVISE | REVISE |

Subtotals are only the existing category contributions grouped to describe aesthetic/UX evidence, not new thresholds, weights or scoring instrument. F means insufficient demonstrated evidence under the strict rubric, not that the concepts have no value or the unviewed rendered pixels look poor. No category reaches required floor. No A. Static-only artwork cannot earn A, since R6/R9 cap below category floor.

### 4.1 Criterion-level evidence and deductions

C = compact, E = expanded, L/D themes. Each of 3 HTML files has 13 screens (7 L C, 4 D C, L E Home, D E Performance+notation), identical 23 button labels/order, content composition and structural CSS, distinct type stacks/palettes/radius/nav labels. These templates do not yet demonstrate three actual interaction architectures. Distinguish source-observed and unproven.

| Criterion | Shared evidence/deduction | P1 | P2 | P3 |
|---|---|---|---|---|
| R1 | Pleasant professional structure and different material identity, same generic card composition and glyph nav L/D. Not sustained over actual score/editor/error states. Coherence +.25 from separate palette and shared system. | L3.50 paper/ink/editorial serif/4px radius; D3.25 intentional ink, dark curriculum/fret/reader missing. | L3.00 amber 18px generic card frame, stage identity not evidenced; D3.25 evening warm but same template. No penalty for sans preference. | L3.50 olive/rust craft/10px tray; D3.25 wood tone, no true tool grid or profile/panel state. |
| R2 | **−1** notation afterthought (Unicode glyphs manually positioned, no Bravura/real engraved notes/TAB). **−.5** tabular timing numeral evidence absent; CSS big tempo type has no tabular setting, even if specs claim it. Actual fonts fallback, small labels and no scale specimen. | L2.25/D2.50 after deductions; serif/sans rationale strong, actual specimens missing. | L2.00/D2.25 after deductions; generic fallback and planned serif-title use absent; no taste deduction. | L2.25/D2.50 after deductions; serif/sans rationale, real dense fret/tool labels lacking. |
| R3 | L2 from actual AA failures; D3.25 independently derived palette & good ordinary text but incomplete semantic/focus/unknown/Record/on-good states. +.25 coherence. | Gold small pill fails. | Light orange primary/eyebrow fails, amber warning ambiguity. | Rust pill/muted board labels fail, olive primary/positive distinction needs shape/text. |
| R4 | L/D3 from strong layout intent minus **−1** primary real musical object not dominant in Guided, placeholder score contribution ≤3. Same cards and titles in practice; no actual dense/long error/short/creator. | Editorial white space useful, needs real chart/score rather than prose above music. | Claimed large stage controls, actual shared small Hold/Cue and cards. | Claimed workspace strips/trays, actual shared hero and fixed three-column layout, no pane arrangement. |
| R5 | G4 fail; broad destinations, missing states/back/deep-link; E rail names tuner/composer/settings with compact reach unclear. | 2.75 Today/Curriculum/Play clearer; Library Studio creator hidden, Explore not clear, Portfolio-adjacent profile. | 2.75 Play/Learn/Review labels, actual Guided/performance active **Review** contradict mapped Play; Songs/Me overloaded. | 2.50 Guided/performance active **Scores**, not Bench/Studio, notation active Fretboard not Scores, Journal placement/ear overload. |
| R6 | L/D2.50 visible one correction, no interactive timing/recovery, no actual reduced motion transition or perceived response; static cap. No coherence bonus. | Fades must not delay Stop/Next. | Beat motion must not bind musical time to UI. | Drag/drawer motions optional, no mid-play interruption. |
| R7 | 2.50 each: same exact buttons, no routine loop/tempo/Stop/next actual route, wrong musical board, unknown/no-mic/transfer not fully present. | Book's performance energy not demonstrated. | Strong stated in-hand design, actual screens same controls. | Real workspace potential but no guitar-held workflow distinction. |
| R8 | 2 each: AA failures, actual operable keyboard/semantic list and large-text/left-hand/high contrast states missing; no verified target dp. | Small serif/data must be tested, serif not itself disqualifying. | Promised 56dp, voice/switch not shown. | Olive/rust acknowledged but actual non-hue semantics/axes/alternatives absent. |
| R9 | 2.75 each: expanded adds real side context, not merely a stretched phone, but fixed 360px demonstration and fixed 240px/280px outer grid, no responsive media rules/actual breakpoints/fold/short/IME/state retention. Static cap. | Useful rails but actual resizable score/editor needed. | Stage layout described, not differentiated in E performance mockup. | Most costly panel persistence; no real drag/reset/keyboard route. |

### 4.2 Per-proposal assessment

**P1 Score & Study:** strongest editorial identity rationale. Appropriate for real notation and attractive serious study. Risks becoming a reading app with music buttons. Require musician-first performance layer, actual Explore, Create and local library routes, credible dark parity and all states. Highest provisional raw total by 0.6 over P3; no winner declared.

**P2 Rehearsal Room:** strongest described play-first agenda, but actual HTML not distinct in interaction or stage composition. Implement real persistent in-hand controls and advanced study/creator depth; fix orange AA and Review/Play mismatch. Sans approach not penalized for departing from preference.

**P3 Luthier's Bench:** strongest advanced workspace breadth in description. Beginner clarity and tool category overlaps weakest. Real panel system could benefit Googlebook but should not burden compact practice or rely on drag, and needs olive/rust semantics, pitch correctness and reachable curriculum/creator.

## 5. Findings and closure tests

Use severity descriptions without changing rubric. Blocking prevents A/required functionality, material meaningfully diminishes quality/coverage, minor localized, optional enhancement. Findings from source are distinguished from missing evidence.

| ID severity / trace | Finding | Corrective action and proof |
|---|---|---|
| B01 **Blocking** R3/R8 G2 | Source-confirmed light P1 pill #8A6D1F on #F1EBDD 4.12:1; P2 #FFF6E8 on #C2510A (button, reverse eyebrow) 4.38:1; P3 pill #A0521F on #E7DCC4 4.15:1, fret cell #71624A on #E7DCC4 4.35:1. Fixed #FFF8EC check on dark positive backgrounds 1.99/1.83/1.97 if used (dark curriculum absent, risk shown by source). | Example nonmandatory repairs: P1 pill #765B10 achieves 5.40; P2 #AD4508 yields 5.40; P3 pill #8A4519 5.24/muted #5F523D 5.59; D on-good #1E1408/#241203/#1C2410 gives 8.64/9.37/7.71. Retest actual text/essential graphics, focus/hover/selection/disabled/unknown/error/mic, high contrast and both modes. Border/surface 1.42–1.55 acceptable for decoration only, not necessary state/control indicator. |
| B02 **Blocking** R5/G4 | Named generic destinations do not meet required content/states/entry/exit e.g. creator, import, profile, capture, restore, transfer. | Actual route+states+artifact IDs for all F22–47, legacy and A-platform tasks, accessible entry/back/exit, empty/unsupported/error. No dead generic screen. |
| B03 **Blocking** R2/R4/R7/R8 F24/F27/F31/F32 | Mock Standard/capo0 frets0–5 “Find C4” claims 3 same-octave positions; exact C4 (MIDI60) only B3+1 string2 fret1 and G3+5 string3 fret5; A2+3 is C3, not C4. Primary dots on B while C alt conflicts with “vermilion root,” legend doesn't match P2/P3 hues. Missing axes/octaves. Staff claims G, TAB and current note; actually glyphs on lines, no displayed clef/key/time/bars/TAB/real voice data. | Real source-model original or approved PD example; exact axes/pitch/string/fret, root/voice and labels/non-hue, answer withheld/reveal/equivalent position/wrong octave; alternate tuning/capo/left-hand/unplayable. Engrave several measures with polyphony/chord/tie/dotted/rest/tuplets, real meter/key/notation and independent musical check. Do not reconstruct protected music. |
| B04 **Blocking** R6/R7/G5 F23/F30/F35/F37/F38 | Guided Again slower/Skip listening; performance Hold vamp/Cue chorus. No concrete Stop/Pause/Next, tempo/loop/seek/count-in, current task controls or safe capture stop. | Real persistent practice layer, current score/board/chart dominates, Stop/Pause/tempo/loop/next/manual cue with min48dp controls or accessible alternative; safe insets, keyboard, compact one-hand. Demonstrate isolate → tempo → rejoin → cue-free without losing measure or requiring navigation/putting guitar down for routine action. |
| B05 **Blocking** R7/R8 F25/F35/F33/F34/F38/F46 | Numeric chord accuracy/timing and “verified by listening” without scope/route/qualified level, precise physical technique ambiguity, mandatory-take implication. Follow + dropout described together with no clear fixed-time distinction. No deny/noisy/no-mic/record lifecycle. | L0 supported route and later separately qualified L1, per-evidence provenance/uncertainty, no physical inference. Listen transient vs explicit Record; timer/Stop/deny/revoke/background/route, abstain/reference/self-check, Save/Discard/Delete/quota/backups exclusions. Anchor fixed/dropout objective, Follow rehearse lock/hold/resync no fixed score; manual no-mic cue, optional teacher only. |
| B06 **Blocking** R8/R9 G3 F44/F45 | Static nav spans/divs, no operable key routes/focus or accessible music list, small dots not proven targets. No 200%/high contrast/left-hand/reduced-motion states. | Actual prototype focus/key/semantic task routes and target overlays or alternative list, 100/150/200%, no color-only, nonspam screen-reader playback, switch accessibility, visible focus and keyboard input. Native separately. |
| B07 **Blocking** R4/R9 F27/F40/F44/F45 | 13 screens each, four D compact vs 7 L, only L E Home and D E performance. No match for opposite modes, square/hinge/short/resize/IME/editor. | Actual paired rendered same content each theme, compact 320/360, short landscape 800×360, square ~600, fold cover/expanded/hinge, real wide/narrow Googlebook; preserve selection/measure/draft/focus/Stop through transitions. Show real responsive score/editor and state. |
| M01 **Material** R1/R4 | Same actual template/content/control order, identity differences mostly colors/fonts/radius/nav name; three narratives not realized distinctly. | Choose one coherent original musical identity, distinctive real practice/study/creation components and beautiful complete states. Do not combine three brands. |
| M02 **Material** R6/R7/R9 | Beat/fade/drawer motion and dark-screen practice claimed, actual state/latency/reduced motion unshown. | Presentation independent from monotonic player; Stop immediate, stable loop/focus, reduced-motion equivalent and no background mic/autoresume. |
| M03 **Material** R1/R3 | Literal no-blue not proof all defaults and actual states; incomplete semantic on-colors, fatigue/print/high contrast. | Full theme/state catalog with focus, hover, dynamic/ripple/link/selection/disabled/unknown/listen/record/score, print and non-color; actual paired contrast. |
| M04 **Material** R4/R5/F22/F25/F46 | Pre-placed linear chapter list and progress metrics without actual evidence/goal/advanced return, no delayed transfer. | Six editable goal families, skip/placement with provisional vs strict readiness and prerequisite, expandable accessible graph/list; actual per-evidence next correction and independent delayed transfer. |
| M05 **Material** R5/F29/F40–43 | Named example song and sample take/score symbolic, no specific rights/edition or actual project workflow. | Mark fictional records; verified original/identified qualifying PD or authorized exact user score, visible private/source/hold provenance, separate derivative, recovery/export scope. No protected acquisition or reconstruction. |
| M06 **Material** R2/R8 | Proposed typography in prose, actual fallback, no font sample or real musical glyph metrics/tabular number. | Exact OFL version/license/specimen, size/subset/fallback and measured real notation/long text/100–200%/stand-distance. |
| m01 **Minor** R5/R9 | Googlebook chip says Command-K. | Ctrl-K or platform-aware remappable shortcut/help, actual focus. |
| m02 **Minor** R1/R5 | Generic reused icons, Review uses play symbol, selected color only. | Original meaningful icons with labels and selected outline/weight/shape; no default blue. |
| o01 **Optional** | Footswitch could enrich performance. | Never prerequisite, direct touch/keyboard/no-mic route first. |

## 6. 02 Part II line-by-line coverage reconciliation

P partial artifact; D described/named without actual requisite state/entry/exit; X contradiction or correctness/safety finding. None fully verified. Routes from written proposals, actual selected tabs when inconsistent. Use F-number in frozen functional matrix. Every row requires concrete next-round mapping, not a new score.

| Capability | P1 | P2 | P3 | Missing evidence |
|---|---|---|---|---|
| #22 graph/placement | Today/Curriculum P | Me/onboarding D | Bench/Journal P | Six editable goals, placement/skip/advanced/prerequisite graph/readiness, not pre-placed linear path. |
| #23 Today | Today P | Play P | Bench P | Quick start shown; plan duration/edit/order/skip/tempo/rejoin/pause/restore/save retry/reminders. |
| #24 sight/ear transfer | Curriculum X | Review/Learn X | Scores/Journal X | Wrong fret and placeholder score, ear modes/answer gating/unseen/delay/cue; P3 notation active Fretboard. |
| #25 evidence/journal | Portfolio P | Me/Review P | Journal P | Per-record evidence/method/route/scope/uncertainty, actual journal/contradiction/review. |
| #26 source model | Library/Play D | Songs/Play D | Scores/Studio D | Part/voice/measure/version/provenance and true time/repeat/attack/rest. |
| #27 engraving/TAB | Library/Curriculum X | Songs/Review X | Scores X | Exact multi-measure staff/TAB/chords/voices/ties/rests/key/meter, accessible list/cursor/zoom. |
| #28 import | Library D | Songs D | Scores D | BYO label; file/paste preview/part/warnings/unsupported/confirm/cancel/manual card. |
| #29 repertoire/library | Library D | Songs D | Scores D | Search/filter/source/edition/private/held/approved/offline/level/goal, favorite/section/resume. |
| #30 transport | Play P | Play X | Studio X | Actual loop/tempo/seek/Stop/mute/count-in and cursor; P2/P3 selected nav mismatch. |
| #31 profile/tuner | header/profile P | header/long press/Me P | strip/Fretboard P | Standard/capo chip; no gauge, six tunings, A4/reference/deny/custom tuning/hand/frets/preview. |
| #32 phrase fingering | Curriculum/Library X | Learn/Songs X | Fretboard/Scores X | Actual voice allocation, alternatives/held notes/playability, same sounding pitch, real PIMA/D/U and source marks. |
| #33 technique | Curriculum D | Learn D | Fretboard D | Original step/slow diagrams, comfort/dose/stop/reference/actual phrase and sensor limits. |
| #34 fingerstyle | Curriculum/Play P | Learn/Play P | Fretboard/Studio P | One lesson and marks; bass/treble isolate→combine→piece, pattern held/muted/rest. |
| #35 listen/record | guided/Portfolio X | Play/Me X | Studio/Journal X | B04/B05 distinct foreground capture, permission/unknown/stop/take compare/save/delete/no-mic. |
| #36 theory/harmony | Curriculum/Library D | Learn D | Fretboard D | No chord/scale/function/inversion/voice-leading/alternate tuning, independent hearing and transfer. |
| #37 groove | Play/Curriculum P | Play/Review P | Studio/Fretboard P | BPM/Anchor label, actual grouping/tap/offset/swing/odd meter/timebase and independent calibration. |
| #38 band/improv | Play X | Play X | Studio X | Fixed Anchor vs Follow lock/hold/resync/no grade, role/dropout/reentry/manual cue. |
| #39 genre/sets | Play/Library P | Play/Songs P | Studio/Scores P | One example, no graded genre/goal paths, expressive rubric/setlist/cue-free full piece. |
| #40 composer | Library Studio/E rail D | Songs/E rail D | Studio/E rail D | Actual compact & E edit voice/chord/rest/measure, selection vs playhead, undo/save/reopen. |
| #41 composition | Library Studio D | Songs/Learn D | Studio D | Original motif→variation→contrast→piece, A/B audition/revise and independent output. |
| #42 arrangement | Library D | Songs D | Studio D | Immutable source/derivative diff, pitch/time/playability, preview/apply/cancel/undo, rights. |
| #43 projects/export/print | Library/Portfolio D | Songs/Me D | Studio/Journal D | Versions/collision/restore, export/print preview and selection, PracticePacket/data/audio exclusions. |
| #44 IA/adaptive | P | X | X | Exact selected route/back/deep link/tool detour, ≤2-action practice, resize/fold/context. |
| #45 accessibility | X | X | X | G2 failure, not demonstrated target/keyboard/accessibility/text/hand/hinge/theme states. |
| #46 portfolio/capstone | Portfolio P | Me P | Journal P | Goal stage capstone, withheld/delayed independent evidence, optional human packet/accept decline, no-mic/no-teacher. |
| #47 reliability | settings/Portfolio D | Me D | Journal/settings D | Real save/retry/restore/corrupt/collision/privacy/data/delete/lifecycle. |
| Legacy tuner | Header D | Header/long-press D | Strip D | Tune first not gauge/auto/manual/ref/consent/no-mic alt. |
| Legacy mastery/SRS | Curriculum/Today X | Review X | Fretboard/Journal X | Four modes, exact octave, answer gate, correct position/reveal/scope/due. |
| Legacy Style Of | Library D | Songs D | Scores D | 26 profiles search/genre/technique/details/original practices. |
| Teacher packet | Portfolio D | Me D | Journal D | Actual selected scope/evidence/source/optional take/timecode/PDF+JSON/import review, no grade uplift. |
| 58 lessons | Curriculum P | Learn P | Fretboard/Journal P | Stable IDs and full course, knowledge vs actual playing, right-hand choice and prerequisites. |

All 12 §7 unresolved requirements remain explicit: abstention/chord scope (B05), Follow state (B05), repertoire provenance/manual BYO (F28/29), evidence-kind grammar/scalable graph (M04), compact editor (F40), no camera (retain), cohort consent/testing separate not mandatory (F46/47), print (F43), square/fold score (B07). No compulsory teacher/mic/account/hardware.

## 7. Adversarial journey outcomes (not executed)

Partial examples are not validated completions. All outcomes common except selected-route conflicts noted above. In the next prototype, demonstrate actual start/end/action/state, not merely describe.

| J | Round 1 | Required next |
|---|---|---|
| J01 beginner no mic | Partial quick-start/Tune | First-run and return, optional goal, real music ≤2 actions/≤30s navigation, no forced quiz/account. |
| J02 interrupted 5min | Partial plan card | Budget/change, active time, pause/restore/skip/retry/no duplicate completion. |
| J03 experienced | Already placed | Advanced goal/profile, strict/provisional and actionable missing prerequisite. |
| J04 evidence conflict | X unsupported numeric claim | Exact scope + unknown/deny, wrong scope vs actual observation, one reasoned next step. |
| J05 dense private score | X fret/notation | Voice and accurate held/rest/chord/time, loop bars 9–12, alternative positions/seek. |
| J06 tempo→rejoin | Partial Again slower | Actual steps/hold, comfort stop and full phrase, no interruption. |
| J07 unseen/delayed | Text cue fade | Hide, attempt, reveal, delayed matched variant, separate familiarity. |
| J08 BYO private | Card text only | Manual card, real supported file preview, reject/retry/cancel, offline private. |
| J09 guitar held | Partial Tune/Hold | Big direct Stop/Pause/Tune/ref/tempo/loop in short landscape and 200%. |
| J10 keyboard Googlebook | Shortcut text only | Actual key route choose/loop/compose/undo/save/export, visible focus. |
| J11 screen reader | X contrast/missing alternate | Accessible note/event list, exact octave/voice, high contrast/large text/reduced motion. |
| J12 fold/resize/IME | Fixed expanded frames | Preserve selection, paused loop, draft/focus and Stop while reflowing. |
| J13 theme | Partial palette, G2 fail | Actual same task L/D, focus/disabled/no blue, stable state. |
| J14 band | X mode confusion | Distinct Anchor/Follow, dropout/phase/reentry/manual cue and no fixed grade in Follow. |
| J15 compose/arrange | Not shown | Original idea/voices/time, A/B/source variant/undo/autosave/reopen/export. |
| J16 secure audio | X no actual lifecycle | Ownership/listen/record/deny/stop/save/delete/export and no-mic equivalent. |
| J17 retention and return | Partial due metrics | Unseen delayed recall, real evidence and optional packet review, no teacher gate. |
| J18 preservation/print | Not shown | Restore preview/collision/corrupt/error/retry/non-destructive, Letter/A4 and audio exclusions. |

## 8. Recommended coherent iteration, not a competing design

I recommend **Score & Study-inspired editorial identity and real engraving, Rehearsal Room's playing-first persistent performance interaction, Luthier's useful broad workspace panes on large screens.** This is a hypothesis, not a fourth rubric/proposal nor declared winner. Corbeau remains creative director. Decide one coherent identity, not three brands, not a pasted feature collage. The finished product should feel like a good instrument.

- One Home with editable goal, real first music, next task/review due and Resume/Tune. One dominant musical object in practice (actual score/TAB/fretboard/chart) with stable large transport and absolute Stop, tempo/loop, next/manual cue and status. Demote prose/details when musician is holding guitar. One correction then rejoin whole phrase, then cue withdrawal/withheld transfer. In expanded view, index/context rail + musical object + optional inspector, not centered phone.
- Direct task-oriented language. Corbeau's Part II Today/Learn/Play/Create/Progress is a sensible starting arrangement, not mandatory labels. Play includes repertoire/reader/band; Learn includes Explore chords/scales/theory/style/ear/groove; Create direct, Progress reviews/journal/capstone/optional packet, instrument context and tuner/practice layer reachable everywhere, Settings accessible. Prove discoverability if another naming system better. Back returns to same task. Compact editor with contextual palette/list alternative, expanded score+inspector, no drag requirement.
- Beautiful paper/ink/white light and separately authored warm dark stage if chosen; one music-rooted, restrained identity; serif preference considered, not mandatory. Actual typography specimens, tabular data, semantically accurate real notation. Warm accent and contrast consistent across all states, no blue or color-only, original visual language. Preserve accessible content instead of deleting it for aesthetics.
- Secure musical truth visible: no mandatory mic/teacher, one capture owner, explicit Listen vs Record, unknown fallback, no fake physical technique inference. Anchor vs Follow, actual role and clue semantics. Progress based on specific evidence not app-open streak. Private source/versions/takes and rights choices explicit.
- Googlebook first-class resizable workspace, adequate keyboard and pointer, adaptive width AND height/hinge/IME; compact can complete independent practice and composition, no special hardware. Optional persisted pane layout with accessible reset if helpful.

### Round 2 deliverables to Corbeau

1. Select coherent direction; explain retained strengths and rejected risks; grade yourself strictly under unchanged 02 with L/D category scores, exact weights/gates. Reconcile B01–B07, M01–M06 and minors by changed artifact ID and fix/rebuttal/open disposition. No revision of scoring or thresholds.
2. One high-fidelity paired L/D suite, **actual rendered PNG/PDF contact sheets and selected full-res images**, resolution, theme, screen/state and exact prototype hash. Actual proposed fonts or labeled fallback, lawful original/verified PD examples. Representative workspaces/states: first-run/Today+placement, real practice/technique/tuner/Listen/Record/no-mic, dense score+fretboard+library/import, band Anchor/Follow/dropout, composer/arrange, Progress/portfolio/packet + settings/recovery. Empty/unsupported/error/denied/unknown/paused, focus, high contrast and 200%. No placeholder future destinations. Map every F22–47 and legacy to concrete route and state. Reusable component-state catalog, not 39 redundant cosmetic variants.
3. **Interactive prototype (not production implementation)** for J01/02/03/05/06/09/10/11/12/14/15/16/18 minimum; remaining J04/07/08/13/17 states reachable or equivalent evidence. Fully marked synthetic sensor/UI state, no actual capture necessary or permission implied. Show keyboard focus/traversal and same-task transitions, no stale route, actual stop and state preservation through resize. Static R6/R9 cap 3.5 prevents A; interactive evidence necessary to move beyond it. Native timing/mic, privacy/accessibility and learning efficacy qualification still separate.
4. Compact 320/360 tall/narrow, short landscape, square, fold cover/open/hinge, real Googlebook resizable narrow/wide with font and keyboard/pointer cases; pair same tasks L/D. Demonstrate exact note and measure state and reflow, IME/focus/dirty draft. Include actual rendered images to enable independent visual review rather than relying on HTML availability; short transition series or video supplements, not substitute for interactive paths.
5. Supply exact semantic token/usage/state contrast, no-blue across defaults/focus/hover/disabled/score charts/print, 48dp targets or alternate, color-independent selection/readiness, actual type/notation glyph metrics and rights. Correct real C4 example and dense notation model, verify independently. Distinguish source calculations/rendered pairs/interactive outcomes and show unsupported states truthfully. No protected music, camera, real school or learner data.
6. Concrete implementation-facing Compose mapping (not code edits): theme/tokens→shared components and persistent practice layer→ViewModel action/state→score/audio clock→Room/versioning; exact navigation/selection/restore. No change to roadmap or actual program until owner authorizes after concurrence.

### Engineering constraints for eventual Antigravity handoff

- Existing Compose Material3, Color/Type/DesignTokens, StudioComponents/TodayScreen, GuitarTrainerViewModel StateFlow, Room schema3 migrations, GuitarAudioEngine/TunerAudio, FretboardCanvas and SheetStaffCanvas are useful state/component anchors. Change visual destinations as justified, not stable IDs/history/measurement scopes/session identity. Do not duplicate canonical score/music clock. Current 8-event/fixed-height limits are #26–30 implementation work: model-driven virtualized measure systems, event identity, accessible selection and actual timestamps, not merely a music font.
- Fraunces, Source Serif 4, Inter, Archivo and Bravura proposed as OFL: verify exact licenses/versions, size/subset/fallback and actual glyph accuracy before bundling; no runtime asset fetch or copied proprietary design. Native performance and memory remain measured later. Avoid decorative expensive effects.
- R6 transitions never gate audio or delay stop; monotonic scheduling, exact Anchor vs Follow separate. Reduced motion and optional local cues follow no-mic/secure capture and answer privacy. No camera/network/teacher account/hardware dependency.
- Width-height/insets/hinge-aware Compose, lazy music systems, semantic event/keyboard alternatives and focus restoration, optional keyboard-accessible pane controls. Data failure/recovery states and clear progress; exact native Android/Googlebook tests and accessibility, rights/privacy and learning evaluation remain independently qualified later. No new permission or operational authority.

## 9. Disposition

**Not Done: REVISE.** Solid research, three useful concept starters, insufficient demonstrated evidence and explicit failures. No A, no selected winner, no rubric revision. B01–B07 and M01–M06 open. Corbeau should create one coherent next direction and demonstrate closure. Dotagnan will independently re-score the exact unchanged rubric, inspect actual visual/interaction evidence and verify prior findings or reasoned rebuttals. Both must concur before Done; Stephen has final approval. Proposal acceptance does not confer implementation/native/accessibility/acoustic/rights/privacy qualification or an A-grade actual learning outcome. No production, roadmap, PR52, issue-state, or release changes.

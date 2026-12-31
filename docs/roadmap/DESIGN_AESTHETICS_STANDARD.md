# Guitar Trainer — A-level design & aesthetics standard

**Owner caveat (2026-12-30):** design and aesthetics must earn an A in their own right, planned and executed at every stage. This is a release-gating product requirement independent of the mastery-score rubric. Start in M4/A0; #23 delivers the living foundation, #44/#45 supply the standing constraints and final integrated audit. Every visible issue uses the system, every internal issue commits to visible behavior and failure states where applicable, every umbrella requires a design verdict. Do not ship a visually mediocre milestone and defer polishing to v2.0. No product/design score awarded by this specification.

## 1. Visual direction: a warm acoustic studio

An inviting, contemporary, quiet music space rather than a spreadsheet of exercises or a noisy game. Distinctive visual identity without distracting from the guitar. Current app already uses Compose Material 3, warm copper/terracotta, amber-gold, subdued olive/sage, cream/parchment and espresso charcoal, rounded shapes and adaptive rails/bottom navigation. Retain the excellent zero-blue guardrail and evolve deliberately. The approved PDF's forest green and copper is compatible inspiration, not an obligation to wholesale recolor established screens. Use native conventions and a consistent app identity, not a clone of another teaching platform.

Pinned baseline `main df7657b0f49bbaed2aef6777beba37af6d7cee9e`, [Color.kt](https://github.com/muffledcry/guitar-trainer/blob/df7657b0f49bbaed2aef6777beba37af6d7cee9e/app/src/main/java/com/muffledcry/guitartrainer/ui/theme/Color.kt), [Type.kt](https://github.com/muffledcry/guitar-trainer/blob/df7657b0f49bbaed2aef6777beba37af6d7cee9e/app/src/main/java/com/muffledcry/guitartrainer/ui/theme/Type.kt), [Theme.kt](https://github.com/muffledcry/guitar-trainer/blob/df7657b0f49bbaed2aef6777beba37af6d7cee9e/app/src/main/java/com/muffledcry/guitartrainer/ui/theme/Theme.kt), [AGENTS](https://github.com/muffledcry/guitar-trainer/blob/df7657b0f49bbaed2aef6777beba37af6d7cee9e/AGENTS.md). Source-only contrast calculation for 22 explicitly paired `on*` scheme colors: all >=4.5 (minimum light onPrimary/primary 5.48:1, dark onSurfaceVariant/surfaceVariant 5.64:1). This is not rendered contrast/semantic acceptance for real screens; disabled, focus, canvas overlays, alpha compositing, dynamic/system and high contrast remain to test.

| Token family | Required direction |
|---|---|
| Surface/brand | Existing parchment #FBF7F0 and warm paper hierarchy; espresso #211A14; dark base #171310, readable warm text #EDE2D6. Copper #B5451B primary action in light, #FFB596 dark primary; amber #8A5D19 / #F2C078 secondary; moss/sage #3D693E / #A5D1A4 purposeful positive/support emphasis. Use the canonical theme tokens, no hardcoded arbitrary colors or dynamic wallpaper injection (including system/link/default blue inside app surfaces). |
| Semantic state | Primary action copper; selected/playing position has strong outline/shape/label, not color alone. Positive moss + check/text, caution amber + icon/text, error warm red + cause/recovery, unknown muted neutral + explicit "not measured"/"couldn't hear reliably." Capture status intentionally distinct red record icon + timer/Stop; Listen waveform/listen label, never look alike. Do not misuse color as sole status; no color-only correctness on fretboard/score. |
| Type | Existing readable Material-compatible type hierarchy: display 32/40, headline 26/32 or 22/28, title 20/26 or 16/22, body 15/22 and 14/20, labels 14/20 and 12/16 (sp). Strengthen consistent hierarchy and responsive scale; title/primary action not shouting. Large tabular numerals for BPM/timer/cents/measure; avoid tiny text in musical annotations; scaled UI at 100/150/200%. If additional display font or engraving font is considered, license/size/legibility review first, never fetch or copy proprietary assets by default. |
| Space/surfaces | Adopt shared spacing tokens 4/8/12/16/24/32dp, 16dp compact edge margins (adapt to window); 24–32dp expanded, meaningful whitespace; consistent 8/12/16/20/28dp existing shapes, unobtrusive tonal separation, no unnecessary elevation or nested card-on-card stacks. One primary action per section; use dividers/typography before more chrome. |
| Icons/music | Coherent original vectors or reviewed platform icons with labels; guitar diagrams, strings/noteheads, staff/TAB, chord symbols, accents, rests and articulation rendered from the same canonical model. No decorative fake scores or protected-looking transcriptions. Use actual shape, proportion and sensible scale. Use meaningful monochrome/accessible shapes and explicit labels; left-handed mirrors only geometry, not pitches. |
| Motion/feedback | Gentle transitions (target ~120–220ms where suitable), stable focus and transport, no bouncing metronome clutter, no flashing or flashy gamification. Reduced-motion setting, usable static equivalent, optional haptics/reference pulse disabled by choice; motion/visual updates must never reschedule sound or flood TalkBack. Clear paused/playing, empty/loading/unsupported/denied/error, retry/cancel, success and undo states. |

Use reusable Material 3 components/Compose state patterns in `ui/theme` and `ui/components` with semantic names, centralized tokens and a single preview/demo state catalog. Appropriate custom drawing for staff/fretboard/waveform, not a second design system. Either reuse baseline or document intentional token change and independently review contrast and screenshots. No blue in print/export graphics where app controls palette; OS-controlled permission/system dialogs and user artwork are not recolored or misrepresented. 

## 2. Interaction and responsive information architecture

Make guitar the focal point, the screen a supportive instrument, not the centerpiece. Today is the landing/next-action card. Keep shared destination families **Practice (Today/Play/Review), Learn, Explore, Repertoire, Create** (show as capabilities exist; never dead placeholders); context Tools including Tuner/Metronome, quick Play/Resume accessible within two interactions, Review available without ending free play unexpectedly. Performance can hide cues and screen. Maintain route/back stack, selected profile/tuning/capo, filters/position, scroll, player measure/loop, and saved drafts on resize, folding, rotation and app relaunch under established lifecycle/audio policies. Do not automatically resume recording or playback that policy stops.

| Surface | Compact layout priority | Medium/expanded adaptation | States and checks |
|---|---|---|---|
| Today/Play/Review | Goal and "Play now" above fold; next musical win, warmup/solve/make music; details/correction collapsed until requested. | Rail + Today/task pane and score/fretboard/player detail where useful, not giant stretched cards. | New/returning, no goals, no mic, paused/error, skipped/resumed, existing lessons reachable. |
| Learn/placement | One prompt and action, short demonstration, matching staff/TAB/fretboard, visible selected tuning/RH, hint toggle, no mandatory quiz before music. | Lesson index + task/diagram panes; context actions grouped near content. | Advanced placement, changed tuning, pitch/fret labels, cue fading, plausible alternatives, unknown. |
| Tuner and listening | Large stable note/cents or timing, strong indication with text; Listen vs Record distinct. | Use larger well-spaced instrument diagram, optional comparison panel; mic status and Stop always visible. | Permission denied, unsupported route/noisy, intentional Save/Discard, no false score when uncertain. |
| Score & library | Search and provenance cards, title/level/source, resume; staff or TAB synchronized on one view, transport fixed within safe insets; scrolling/zoom/section selection. | Split list/detail score and optional fretboard, independent synchronized viewport; reserve width for measure systems. | Long scores, empty/missing file, chord/polyphonic/rest/tie, repeat/CODA warnings, accessible list equivalents. |
| Technique and jam | Slow/step demo with pick/fingerstyle label and close-up original diagrams; one instruction per step; Anchor or Follow distinctly labeled and count-in/role; ungraded free Play. | Side-by-side demonstration, chart/role and fretboard; transport stable, noninteractive visual fallback. | Alternate voicings, physical-unobservable prompts, stop comfort, missing/noisy input, dropout, route change, Follow hold/resync. |
| Composer/Arrange/Portfolio | Canvas foreground, tool palette in adaptive sheet; edit/play/undo/save visible, selection/playhead distinct, private source provenance; progress evidence not percent mastery. | List/detail editor, inspector, keyboard shortcuts, paired compare preview/undo; library/portfolio coherent. | Save and damaged-file recovery, undo confirmation, error/cancel, print/export preview, no automatic audio share. |

**Illustrative compact Practice hierarchy (not literal build screenshot):**

```text
Today                                     Tune
Rhythm guitarist  •  10 min  •  Standard / Pick
Your next musical win
Change cleanly and land on beat 1.
[ Play now ]     Resume last
Warm up  2 min   Tune & pulse
Solve    4 min   One transition
Music    4 min   Rejoin the band
Optional: see why / edit goal / compare take
Practice  Learn  Explore  Repertoire  Create
```

Before implementation, produce compact/light, compact/dark, square window and expanded wireframes for this flow plus representative score, tuner/listening, technique, jam and editor layouts as their phases approach. Include high contrast, accessibility focus order, engine-facing state mapping and empty/error/permission states. Antigravity turns these into checked Compose previews and actual responsive screens; Dotagnan gives precise critique/content and Corbeau or an independent reviewer evaluates exact artifacts. Stephen is final aesthetic authority, not required to design every screen.

## 3. Hard requirements: accessibility, screen adaptability and musical use

Internal acceptance criteria adapted from [Android design accessibility](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility), [Android adaptive apps](https://developer.android.com/develop/adaptive-apps/guides/get-started-with-adaptive-apps), [WCAG 2.2 contrast minimum](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html) and [non-text contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html). These are practical product targets, not an assertion of formal web conformance.

- 48dp minimum touch target (can extend beyond visual bounds, never overlap); accessible alternative for dense note gestures/selection and instrument diagram via list, larger buttons, keyboard. Stable tab/focus, shortcuts documented, semantic labels for note/string/fret/pitch/rhythm, section/measure/part, selected/focused/disabled/error state. TalkBack navigation reads relevant summary, not every noisy frame. 
- Text >=4.5:1 normal, >=3:1 large text; essential nontext controls, focus/selection and graphical cues >=3:1 adjacent; check actual rendered states, not merely tokens. No blue, no color-only info; high contrast light/dark and shape/text/audio alternatives. No hidden grade or forced mic/teacher.
- Compact (<600dp) bottom navigation; >=600dp rail with appropriate responsive multi-pane when *both* width/height and fold/insets allow. Test actual window dimensions not device model names, include narrow split, square ~600×600, 320×640, 360×800, 800×360 landscape, 700/840 fold posture/hinge, >=840 tablet/Googlebook resizable window. Support system bars, IME, keyboard, trackpad, pointer, left-handed/mirror, font scales 100/150/200%, reduced motion. Do not simply center a phone card in a wide empty canvas.
- Use real music layouts with readable note heads/accidentals, string spacing, measure/voice distinctions, independent chord/rest durations, cue focus and no clipping. Low-confidence states distinct from bad playing. One-hand control for Stop/Pause/Resume/Tune, audio focus/permissions and accessibility navigation respected. Graceful unsupported input; no surprise destructive actions; restore/undo and explicit export.
- No blocking visible defect (clipping/overlap, illegible notation or wrong highlighted pitch, broken navigation/state, inaccessible primary action, misleading status, hidden mic state, unintended blue, frozen playback or loss of data). No "looks good on developer phone" pass. Function and privacy/security tests remain separate and nonnegotiable.

## 4. Independent design A rubric: freeze before implementation

Original musical product score weights stay unchanged. Design is **a second independent gate**, with this 100-point anchored rubric. Each scored 0–5; contributions weight×score/5. Anchor 0 absent/harmful; 1 token/inconsistent; 2 functional but cluttered/incomplete; 3 sound ordinary app; 4 consistently polished, coherent and accessible across shipped scope; 5 exceptional, perceptibly refined, differentiated and validated by actual use. Half-step scores justified by observed evidence, not taste adjectives. The planning design target is 90+ (all 4.5); no score awarded until a build/artifact is reviewed.

| Design dimension | Weight | 4: excellent | 5: exemplary |
|---|---:|---|---|
| V1 Visual craft & identity | 30 | Intentional warm studio palette, coherent typography/shape/spacing, visual rhythm, aligned controls, crafted actual diagrams; no arbitrary decoration or template clutter. | Distinctive, restrained and premium across light/dark/high contrast, exceptional balance and tiny details, independent comparative aesthetic review favors coherence beyond baseline. |
| V2 Information hierarchy & legibility | 20 | Immediate primary action, purposeful grouping, progressive detail, stable status, accessible names and efficient navigation. | Users naturally understand unaided; hierarchy scales from silent quick play to dense expert tasks without lost orientation; zero ambiguous primary states. |
| V3 Musical visual communication | 20 | Staff/TAB/fretboard, timing/notes/hand cues readable, consistent and accurate; teaching diagrams visually purposeful. | Dense real musical contexts remain elegant and intuitive, screen-free transition deliberate, equivalent representations and accessible paths independently validated. |
| V4 Interaction quality & delight | 15 | Predictable touch/keyboard controls, safe confirmation/undo, smooth reduced-motion alternatives, quality playback/status transitions and sensible errors. | Effortless task flow, responsive meaningful transitions, restorative not punitive; actual user feedback demonstrates desire to use. No scoring manipulation. |
| V5 Adaptive coherence & finish | 15 | Responsive real compact/square/foldable/tablet/desktop, themes, focus, font scaling, consistent UI system without layout break. | Thoughtfully composed per window, high-density notation/editing and one-handed quick practice equally polished; stable across folding/resizing. |

**Design PASS/A requires each of two independent reviews >=85/100, every dimension >=4.0 and V1 >=4.5, all hard requirements in §3 passed.** Compare exact artifact and known prior accepted scope. Dotagnan and Corbeau or separately designated independent reviewer score independently; owner adjudicates taste/scope and explicitly accepts final aesthetic direction, but cannot substitute a liking rating for failed hard requirements. A disagreement triggers correction and another review; no averaging away a defect. Same threshold for individual milestone shipped scope and integrated v2.0. Do not penalize missing future features at a staged preview; do not award credit to missing screens. A preview with insufficient gate evidence may be owner-testable with status **NOT GRADED / HOLD** but is not an approved milestone/release or final A.

## 5. How Antigravity executes and proves at every issue/milestone

1. **Before code:** issue owner reads this standard, identifies impacted screens/behavior; design brief with task, primary CTA, layout variants, accessible names/focus, state/error/missing paths, ethical limits and visual reference. M4 #23 establishes reusable tokens/components plus previews, not a separate future polish sprint. All later issues reuse/extend them and document new patterns and contrast. Pure data/engine issues map to exact rendering/error/fallback semantics; UI N/A explicitly justified, not an excuse to omit integration acceptance.
2. **Implement:** write reviewed reusable Compose UI and preview fixtures (actual current code path), musical model states, screenshot snapshots and semantic tests, keyboard/assistive flows, functional and audio behavior independently. No unreviewed new fonts/assets, blue variants, screenshot-only "mock" substitutes or bypassing policy. Review at feature increments, not after final integration.
3. **Verify on exact candidate:** produce labeled captures of normal/light/dark/high contrast, compact/square/expanded, font scale 100/150/200, key states (empty/loading, denied/unsupported, paused/playing, error/cancel/undo, success), focus/keyboard and haptic/visual/audio alternatives for relevant changed surfaces. Automated screenshot diffs tied to reviewed golden states plus independent actual device task walkthrough; test representative supported actual Android/ChromeOS devices and report unavailable form factors honestly. Do not assume preview or emulation is physical acceptance. Capture only synthetic/local test data, not school or private takes.
4. **Independent review:** each reviewer sees same versioned screenshot sheet and scripted walkthrough with actual timings/actions/errors, current+baseline comparison and documented edge cases. Record V1–V5 scores with concrete finding/screenshots and hard-gate pass/fail. Reviewer who wrote UI cannot be sole approver. Rework and re-review exact revision on any <A or blocker. Keep actual evidence versioned; prior A not inherited after UI change. A single attractive hero screenshot cannot stand in for complete experience.
5. **Release closure:** umbrella #16–21 requires this milestone's exact design-A report + hard gates + independently verified applicable learning/content/native test evidence. #47 repeats integrated matrix final. No release or closure with a known blocking issue or absent evidence; owner controls scope, qualification/native install, and release. Plan and build continuously; design regressions are functional blockers. 

### Milestone visual acceptance packet

| Milestone | Required first visual delivery and review before close |
|---|---|
| M4 / #16 | Reusable theme/component/preview catalog; Today/Play/Review, onboarding goal and microtask, tuning/RH, Listen/Record statuses and denial/no-mic flow; playable in <=2 interactions and <=30 seconds navigation once guitar-ready, correct timer, first-week learning independently. |
| M5 / #17 | Library list/detail/search source badges, readable multi-measure staff/TAB/chords/rests, stable transport/loop/seek and import/unsupported preview; actual score stress, density and zoom, no clipped glyphs, fast find/open/play. |
| M6 / #18 | Instrument profile (tuning, capo, orientation, handedness), phrase-aware two-hand cues, slow/step demonstrations, low-confidence feedback vs reference. Correct note semantics under mirror/alternate tuning, no misleading physical attribution. |
| M7 / #19 | Anchor/Follow labels, visible fixed/drift mode status, rhythm/timing and band chart/role, dropout/resync, expressive genre/repertoire selection, free jam without grade. Actual audible quality, visual phase coherent with scheduler, no chaotic animated groove UI. |
| M8 / #20 | Score editor/tool selection/undo live playhead, arrangement A/B and warnings, project library/restore/export/print preview, selected PracticePacket. Consistent score/fretboard interaction, clear data loss and private-source protections. |
| M9 / #21 | Whole-app state continuity, onboarding-to-capstone navigation, accessibility/full A-design evidence and all prior screens regressed on supported widths/themes/font, portfolio/export. Final owner-selected visual direction and independent A proof. |

## 6. Evidence record template (store review alongside candidate)

```text
candidate commit/tree/build hash; screens and states; theme/token version;
devices/window dp/orientation/hinge/font scale/theme/accessibility/input/route;
preview/golden refs and actual device captures (mark distinct);
task script, action count, navigation time and blocking/confusion incidents;
contrast actual pairs, semantics/focus, targets, adaptive and no-blue checks;
V1..V5 per independent reviewer, score evidence and disagreements;
hard-gate pass/hold + issue links + remediation/re-review revision;
owner acceptance, learning/content/security/native gates separately.
```

Final platform requires both this independent design A and product A in [A-platform contract](A_PLATFORM_CONTRACT.md). No teacher, network, purchases or new permissions to make design usable; no changes to current app by this document. Existing code already has warm theme; evolve it thoughtfully rather than start an unrelated skin. 

### Offline report shape / gate checker

Use [a-platform-gates.json](a-platform-gates.json) and [empty A-design report template](a-design-report-template.json) alongside the narrative gate. Record exact candidate hashes, milestone, independent reviewer IDs, actual evidence references for each V1–V5 and each hard check. At M9 also provide separate product D1–D9 reviews and hard-gate evidence on the same artifact plus references to M4–M8 design reports. `python3 -I -B tools/check_a_platform_report.py` validates the owner-approved plan; `python3 -I -B tools/check_a_platform_report.py --report <candidate-review.json>` refuses missing/failed gates, below-floor scores, same-reviewer reuse, wrong artifact, absent references or premature final grading. Its best output is STRUCTURALLY_ELIGIBLE_NOT_QUALIFIED; it cannot inspect pixels, authenticate reviewers, verify evidence, grant grades or authorize release. Human independent review and owner acceptance remain mandatory. Empty template intentionally HOLD.

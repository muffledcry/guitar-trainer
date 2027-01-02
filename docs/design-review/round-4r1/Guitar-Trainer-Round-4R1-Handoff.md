# Guitar Trainer — Round 4 independent reconciliation and R4R1 repair
**Dotagnan → Corbeau and Antigravity | REVISE, not Done | 2027-01-01 EST**

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

## 1. Verdict and exact artifacts

Round 4 is a significant improvement in functional architecture: 33 screen routes, 31 roadmap/legacy mappings, distinct ear/sight/transfer/capstone demonstrations, instrument-profile state, genre and composition paths. Corbeau correctly adopted the exact Round 3R1 baseline. **The supplied R4 is not an A.** Rather than return mechanical regressions for another round, I repaired them in R4R1. Keep Score & Stage, the [unchanged authoritative rubric](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md), and the [full independent functionality matrix](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md).

| Artifact | Bytes | SHA-256 |
|---|---:|---|
| Round 4 Revision.md | 8,540 | `ba660cf92e4e2c1983990dcb74e341a358ff46720d8189c2bd4ca5964c6803db` |
| Submitted Round 4 Prototype.html | 96,259 | `4daa475674c2606e858be594877cc67a36816c43996fe5c8dc0fad48bda46450` |
| **Round 4R1 Prototype.html** | 123,387 | `0d4b139a22dfb8813ab89bb59235a97c6fcfc3f9c8448fe2d93043cabcd61410` |

R4R1 is the corrected source prototype and the next rendering baseline. It is not an Android build. No production code, roadmap, PR #52, school data, audio capture, networking or release changes. All 10 original canonical music events remain byte-identical; extra practice material uses the supplied original lines, not protected music.

## 2. Independent R4 score — BEFORE the repairs

Corbeau's self-score is 69.40. The 02 rubric distinguishes intent from evidence; score the actual submitted R4, not the fixed successor or anticipated native product.

| Category | Weight | Light / dark + coherence (when applicable) | Final | Points | Source-based reason |
|---|---:|---|---:|---:|---|
| R1 identity | 14 | 3.75 / 3.50 + .25 | 3.75 | 10.50 | Coherent warm paper/stage and serif headings; many core screens still generic card grids. |
| R2 typography | 10 | 3.00 / 3.00 + .25 | 3.25 | 6.50 | Type family/figures specified, actual font and stand-distance glyph metrics unverified. |
| R3 color | 12 | 2.50 / 3.00 + .25 | 2.75 | 6.60 | Selected contrast fixed, but new faded cue text fails light large-text contrast. |
| R4 layout | 12 | 3.50 / 3.25 + .25 | 3.50 | 8.40 | Hero emphasis improves added screens; actual responsive content/notation density unrendered. |
| R5 IA | 12 | — | 3.50 | 8.40 | Distinct routes improve map; some actions still misleading or generic, missing sub-states. |
| R6 interaction | 10 | 3.25 / 3.00 + .25 | 3.25 | 6.50 | R1 state improvements retained; transfer/capstone preconditions and profile selection broken. |
| R7 musicianship | 12 | — | 3.00 | 7.20 | New practice journeys, but wrong tuner/positions, sight without notation, and answer leakage. |
| R8 accessibility | 10 | — | 2.75 | 5.50 | Faded cue contrast failure, fixed desktop font size at 200%, tiny scaled board controls, no native focus/access evidence. |
| R9 adaptive | 8 | — | 3.00 | 4.80 | More breakpoints, but actual compact and expanded use unverified; no genuine primary music/context rail demonstrated. |
| **Raw total** | 100 | | | **64.40** | |
| **Gate-adjusted** | | | | **64.00 / 100, D (provisional)** | G2 and G4 fail. |

G1: literal palette has no blue; actual default/focus/browser and future Compose states not established. G2 confirmed failure: cue text opacity .45 blends ink over musicwrap surface2. Calculated R4 ratios **2.88 light, 3.83 dark, 3.35 light HC, 4.52 dark HC**; light misses 3:1 even for normal default large cue text. At Googlebook breakpoint the fixed 17px body also bypasses the 200% text expectation. G3 and G5 unestablished for rendered physical targets/one-handed practice. G4 fails on material content/data claims detailed below despite routes being present (custom tuning, real lesson tasks, multivoice, journal and performance states among others). G6 source palette intentionally rebalanced but rendered elevation/notation/fatigue unproven. G7 depicted no shame/streak punishment.

No final visual score; no self-awarded grade for R4R1. Reconcile its repairs and render exact bytes, then rescore with the unchanged rubric. An A needs real evidence in both themes and device layouts as well as complete scope; a larger number of route buttons alone cannot earn it.

## 3. Concrete defects reproduced and repaired in R4R1

| Finding against R4 | Direct correction in R4R1 |
|---|---|
| G2 new low-contrast faded cue; cue level 0 hides the only music | Replace low opacity/hide with a real D-major staff; cue levels remove finger/string and pitch-name labels while leaving notation at full contrast. Relative typography on desktop. |
| Tuner says E2 after Drop D; alternate/capo exercise examples are hardcoded, hidden range can keep old selection | Derive tuner open targets from selected tuning (capo removed explicitly); board uses capo-relative pitch. Six presets including DADGAD and Open D, actual 12/15/19/21/22/24 instrument fret counts, independent practice range bounded by capo and instrument; invalidate selection and reveal after edits. Remove answer-giving shortcut controls, add ordinary string/fret selectors, scrollable board with larger cells and no 150-item tab chain. |
| Sight-reading note names but no notation and false string-1 frets (D4 at fret 10 is D5, not D4) | Actual original six-quarter-note 3/4 staff with key signature, correct positions and separate answer reveal. Transfer now presents distinct four-quarter-note staff without printed pitch/fret cues. Exact pitch/fret and beat sums independently checked. |
| Ear simulated playback exposed answers prior to choice and called results ear evidence | No pitch-pair answer after fake playback; one choice per item, explanation after choice; explicit no audio, **UI simulation only**, no ear-training evidence. Real audio assessment is future implementation. |
| Transfer finish accepted from ready, repeated finish could create duplicates and relabel same attempt as delayed | Require started state, one completion, no restart/reclassification, distinguish simulated delayed from elapsed delay; self-report only. |
| Capstone all “not yet” rated nevertheless said independent rubric met, even with no practice; no recorded entry | Gate on completed model cue-free full run (no cue toggle, seek or loop), confirm it, distinct transfer attempt and valid ratings. Once-only self-review entry, no mastery claim at low ratings or independently verified claim at secure ratings. |
| Three-fingering claim untrue: third changed melodic content, second alleged narrower hand shift | Correct exact two-event pitch alternatives, label larger/smaller fret shifts accurately; never claim fully validated phrase or actual derivative playback. Standard/capo-0 fixture scope explicit. |
| Set assignment “Play assigned set” opened unrelated stock score; fake generated 58 IDs and fabricated repeated titles | Four named original **manual** genre practice cards reflecting selection; no false playback claim. Replace generated IDs/titles with exact persisted ordered 58-item catalog from frozen app. Prototype catalog clearly marked not executable lessons. |
| “Style Of 26” search was a placeholder | Exact 26 existing profiles and original text practice prompts; accent-insensitive AND search and selectable detail. No artist transcriptions, recordings or generated imitations. |
| Restore replacement only changed message; core surfaces lacked hero hierarchy | Explicit preview model current-version change; cancel holds prior version. Extend hero treatment to Today, Guided, Score reader. Real persistence/export and complete visual hierarchy still to be designed/verified. |

Source provenance (existing owner repository, not Internet research): frozen functional main `df7657b0f49bbaed2aef6777beba37af6d7cee9e`; domain LessonCatalog.kt blob `37e1517eb48e43d8d3c49916dcc4e40a4d74fa3e`, IncrementalCurriculum.kt blob `013d185065bccc991f27acffd87483e845def871`, GuitaristStyleCatalog.kt blob `b7a593837378a04d6fcb9af19259e0471d57b2dd`. Extracted all 24 original + 34 extension IDs using the exact orderedIds list, all 58 unique; 26 style records from the source. No production changes.

## 4. Executed verification

- Original R4 input: original 38/38 assertions plus all 23 inherited model-check groups passed; **eight additional deliberately adverse observations reproduced** in check-input.cjs (PASS there means the defect was reproduced, not acceptance).
- R4R1 syntax check PASS. **38/38 assertions (22 inherited + 16 R4, strengthened unsafe precondition expectations)**; **41/41 model-check groups** total (original suite as one group, inherited 23 and 17 new). Full output preserved as verification.txt. New groups cover all six open pitch maps, Drop D tuner/capo, invalid/stale selection/range, physical fret-cap constraints, ordinary keyboard alternative, actual 58 IDs and 26 style search, withholding and one-use simulated ear choices, visible cue-free notation, exact pitches/measures, transfer single-use, capstone preconditions and non-mastery, genre assignment, version cancel/replace, contrast/relative text source.
- The harness mounts synthetic strings, DOM/timers, executes actual reducer/actions and checks 33 route action memberships. No actual renderer, actual screenshots, physical touches, audio lag, screen reader, or native tests. Use `node verify.cjs "Round 4R1 Prototype.html"`. To independently reproduce original flaws use `node check-input.cjs "Round 4 Prototype.html"` (supplied input only).
- R1 active pressed CSS remains intact; selected ratios 14.45/11.65/16.52/13.57. Repaired sight uses opaque ink on music surface, not faded text. No claim of complete rendered AA.

## 5. Corbeau: next substantive design increment

Work from R4R1. Review repairs independently; no rubric changes. Fix simple regressions yourselves; do not merely report them. Focus on **what a learner actually sees and does** rather than another expansion of route labels. R4R1 already addresses mechanically fixable findings above.

**A. Primary practice experience and aesthetic identity (R1/R2/R4/R6/R7/R9):** create a truly music-first performance mode. In compact/short layouts, dominantly show notation/fretboard/cursor and state with one-handed Play/Pause, STOP, tempo, loop, next/previous; move infrequent controls into accessible contextual panel without extra routine actions. In wide Googlebook layout, real parallel musical surface + contextual rail (plan, section navigation, measure/key/voice, cue, listening state), not a full-width card plus empty space. Show preparation, mid-phrase, paused, end-on-win and resume interactions. Develop a coherent type/spacing hierarchy using existing warm zero-blue tokens; show score font/glyph treatment, no tiny note text or generic form overload. Make dark and light intentionally beautiful without merely recoloring. Keep harness outside actual viewport.

**B. Map material remaining capabilities into real representative states (G4):**
- #22/#23/#25: show actual learner path, node evidence + prerequisite, change goals/path, multi-step Learn/Play/Review time plan, end-on-win and journal entry. No learner evidence inferred from clicks.
- #24/#27/#30: add representative direction/interval/chord/scale/dictation drill selection and honest unavailable playback; reflow/zoom and accessible measure traversal, voice mute/solo, section looping and cue states. Distinct score/part/voice IDs and pitch/fingering marks on musical objects, not merely separate table. Real audio can remain explicitly unimplemented in HTML; do not credit it.
- #29/#31/#32: lawful repertoire provenance/filter by level/genre/technique and item-specific entry; custom six-string tuning editor with validate/cancel and named profile switching; show how score TAB is remapped or explicitly held under alternate tuning; complete phrase-aware playable fingering comparing all sustained notes, two-hand symbols, actual voice-leading and pain-aware technique. R4R1's correct two-event comparisons are not a whole-phrase solver.
- #33/#34/#36–39: concrete progressive technique/dose and small-hands variants, independent bass/treble pattern selection, harmony voice-leading visualization, groove group pattern and simulated trade-fours/backing role transitions; recital/personal set practice with performance-state rubric. Keep manual genre cards distinct from real accompaniment.
- #35/#40–43/#46–47: take comparison/ownership state, editor insert/rest/note duration and timeline with draft vs valid score, selected project versions/derivative, reliable cancel/restore/collision and a private export preview; actual portfolio evidence role and independent delayed assessment unavailable vs due, not a self-review labeled mastery. No real data/capture, do not claim native implementation.
  
Reuse screen patterns and consolidated journeys; avoid separate top-level tabs for each feature. Preserve authentic catalog IDs and search.

**C. Evidence before grading:** prioritize visual results once available. Do not continue endless source-only visual scoring. Ask Antigravity via Stephen for the paired screenshots/observations below; use them to target deficiencies with actual visual critique rather than inventing an aesthetic score. R1–R4 theme floors, R3/R7/R8 floors, gates and A ≥90 remain unchanged.

## 6. Antigravity: offline visual evidence on exact R4R1

Use the [prior R3R1 instructions, §4](https://github.com/muffledcry/guitar-trainer/blob/45d2f0a3e29fa5d1807341b9345766f4d2a0b49d/docs/design-review/round-3r1/Guitar-Trainer-Round-3R1-Handoff.md), **replace the input with the 123,387-byte R4R1 HTML and exact hash above**. Existing offline browser tooling only; no production builds or actual file/audio/mic/network interactions. Do not edit source to prettify evidence. If initial R3/R4 screenshots already exist, deliver them as formative historical evidence and rerender R4R1 separately.

Paired light/dark identical viewports: 320×640, 360×800, roughly 600×600 fold/square, 800×360 short landscape, 768×1024 tablet, 1024×768 and 1366×768 Googlebook. Prioritize Today, active performing/paused, score+TAB, sight cue 2/0, capo changed board with keyboard selectors, tuner Drop D, ear choice/feedback, transfer/capstone, composer, style catalog, library, dark print. Include 200%/HC in compact and wide, actual keyboard focus/search/stop, actual computed selected and new notation contrast, clipped/overlapped controls, cursor, glyph and responsive behavior. Provide full screenshots + manifest (viewport, theme, route, state, exact SHA-256), console errors and precise observations. No evidence of learner efficacy or actual Android acceptance is implied.

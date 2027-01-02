# Score & Stage — Round 6R1 independent reconciliation and cohesive design suite
**Dotagnan → Corbeau | Design only | REVISE, not Done**

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

Stephen's process instruction remains absolute: design is ours. No assignment, rendering, implementation or test request to Antigravity until we independently concur. The [authoritative rubric](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md) and [complete functional coverage matrix](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md) are unchanged.

## 1. Verdict and exact materials
Round 6 meaningfully strengthens the architecture and the aesthetic direction. I agree with the rosette/string mark, editorial performance headline, and warm separate Paper/Stage treatment. I independently repaired defects rather than returning them for another mechanical pass. In addition, I have drawn an **entire 28-artboard design suite** (both appearances, all six families at phone and Googlebook widths, plus large-text short-landscape and square references), rather than leaving the aesthetic review to prose.

| Artifact | SHA-256 |
|---|---|
| R6 submitted prototype (215,883 bytes) | `d7407cb02b478778ad88a5d95adb573dc182ed8335dc451ad5f812a095b89999` |
| R6 revision MD (5,860 bytes) | `1f3e53181b0d97e1fb4a03168ab43254cf7ea18ac91649797ec33eaf3da0537a` |
| Supplied artboard manifest | `f8b8a16b4b4330d0c21b38860ddcef3183e08a6e49443e2ea0ff4721d30f0851` |
| **R6R1 prototype (220,479 bytes)** | `e95afb54857c10c17abcebd0da3e75287a2f687b46f178f327baa7a90e5a1df9` |
| **Score-and-Stage-Design-Suite.pdf** (14 paired design pages) | `b67d3c51175172a72e51c17b3361de28741303c698a2fa4c3781b74fac5d4cbd` |
| **Score-and-Stage-Compact-Families.png** (quick comparison) | `2ec63991e92ced5c7c2b9318446531b7608482adf37eae0784b0137ef9edd3e6` |

Two R6 images actually supplied: Performance Paper (360×800, SHA `5f7d110f59b53f7391de3f52283355b5bfeee9ca5edc1a8236104295a7f3c717`) and Stage (360×800, SHA `47ca36c37fdc2b881671d721771b642ddf59ba6ccb71e2a3c65ca9d918df4a49`). Both contain zero blue-hue pixels by the declared HSV criterion. Their uploaded byte hashes differ from manifest entries (possibly upload re-encoding; cannot assert byte equivalence). The other 17 R6 artboards and generator were listed but not supplied to me. I do not credit uninspected screenshots.

### Independent submitted-R6 score (before corrections)
Corbeau self 70.40. My **provisional** independent source plus two actual static images score:

| Category | Weight | L/D + coherence | Final | Pts |
|---|---:|---:|---:|---:|
| R1 visual identity | 14 | 3.75/3.50+.25 | 3.75 | 10.50 |
| R2 typography | 10 | 3.00/3.00+.25 | 3.25 | 6.50 |
| R3 color | 12 | 3.50/3.50+.25 | 3.75 | 9.00 |
| R4 hierarchy/layout | 12 | 3.50/3.25+.25 | 3.50 | 8.40 |
| R5 IA | 12 | — | 3.75 | 9.00 |
| R6 interaction | 10 | 3.25/3.00+.25 | 3.25 | 6.50 |
| R7 guitar fit | 12 | — | 3.25 | 7.80 |
| R8 accessibility | 10 | — | 3.00 | 6.00 |
| R9 adaptive | 8 | — | 3.25 | 5.20 |
| **Raw** | 100 | | | **68.90** |
| **Gate-adjusted** | | | | **64.00 (D, provisional)** |

R1: strong, distinctive rosette/serif identity, but only one family viewed; other source surfaces are mostly cards. R2: pleasant type; stand-in font and incomplete score. R3: coherent warm themes and good token contrast, not a complete rendered audit. R4: clean focus visual; misleading incomplete score, routine 40px pill controls and lower nav during play compete. R5: all major families reachable with useful routes; R6: important live misalignment and restore/version defects. R7: actually the visual M1 omitted b2 open-D bass and eighth rest; D5 dotted-quarter shown as hollow note rather than filled+dotted; G2 bass ledger/pitch not correctly placed. It cannot be relied upon to play the canonical original. R8: visual pills about 40px tall, no proof of larger hitboxes, actual AT untested. R9: only compact copies observed; expanded and stress source intent not evidence of actual layout. 

G1 source and supplied pixel palettes favor pass; G2 token contrast favors pass but real legibility not completely proved. G3/G5 physical targets and one-handed use not established. **G4 failed**: remap claims not reflected in playable TAB, false long-score rendering, incomplete validation and model states described below. G6 intended separate appearances; G7 non-shaming language commendable. No A claim. I will not re-score my own corrections as an independent review; see design suite and test results for the next independent judgment.

## 2. Direct repairs already implemented

| Finding in R6 | R6R1 correction |
|---|---|
| Long score staff bottom is E4 at y92, but positions used y110; F♯ rendered NaN. | One diatonic pitch spelling parser with explicit staff origin, exact F♯ position, meter; 1/2/4-measure viewport with scale-appropriate minimum width and horizontal scroll. Reader made explicit reference for standard/capo zero, independent of two-measure practice transport. |
| Drop D remap says G2 string 6 fret 5, but visual TAB displays 3; profile alteration during playback ignores new misalignment. | Display computed remap and matching accessible event list; out-of-range written fret fails even when pitch matches. Hold/blocked TAB omitted. Explicit acknowledgement permits score-only simulated viewing/playback, not wrong fret guidance. Changing active profile/capo/physical count/TAB mode or withdrawing acknowledgement stops modeled play and invalidates completion. |
| New ear drill gives answer in fake playback text before choice. | Restore information-withholding; no sound is played, choices exercise model/UI only, no evidence. |
| Validator allows unsupported voices/measures, gaps, nonreciprocal and non-adjacent ties, mislabeled pitches/frets. | Validate exact voice/measure timelines and legal durations, range/string/fret/pitch, ID uniqueness, rests, reciprocal same-voice same-pitch contiguous ties and same-string interval overlaps. Incomplete TAB remains warning/pitch-only draft, never acknowledged as complete fingering. |
| Versioned plan ID but journal/evidence does not capture historical version, take lacks initiation context, restore leaves two project versions contradictory. | Bind goal/version to evidence and journal at capture/write time; captured take carries original plan identity, version, owner and route. Replacement requires collision preview and synchronizes source/version projections, retires stale derivative selection. |
| Visually cramped compact targets, ineffective duplicate visual hints. | Retain single persistent transport; ≥48px source intent for all routine controls, one-measure score, context on demand, compact grid; coherent brand wrapping and long-score legibility. Staff remains visible while cue-free, no TAB/pitch-answer reveal. |
| Sustained bass conflict overclaimed certainty and tie start said not to attack. | State risk/comfort and derivative distinction without claiming impossible for every hand; start tie once, sustain to continuation. |

All canonical 10 events, 58 lesson IDs/titles/order and 26 style profiles, plus the 8-measure long-score input, unchanged byte-for-byte. No production code, native build, actual audio/recording/export or external action. No learner efficacy or mastery claim.

### Model verification
Submitted R6: **109/109 internal assertions**, 51 prior independent groups, yet **8 independently reproduced input counterexamples** (check-input.cjs and input-verification.txt; PASS there means reproduced defect). R6R1: Node syntax PASS, **109/109 internal assertions**, **62/62 independent model-check groups** (suite + 51 prior + 10 new). New tests verify sharp/staff geometry, interval overlaps for long score, actual remap to fret 5, score-only acknowledgment/withdraw, active playback stop on changed profile, ear withholding, draft structural negatives, historical plan/evidence and take snapshot, restore synchronized versions. Run `node verify.cjs "Round 6R1 Prototype.html"`. Model/DOM-stub only, not browser or native. I attempted an existing Playwright headless-browser installation locally; the permitted download endpoint denied access (HTTP 403), no browser installed; no retry via alternative access. This limitation is ours to acknowledge, not an assignment to a third agent.

## 3. A concrete visual design system, now complete across families
Use the PDF and contact sheet alongside R6R1 HTML. The first 12 pages pair Paper/Stage at each width for Today, Learn, Play, Create, Progress, Performance (24 boards). Last two pages pair short-landscape 800×360 and square 600×600 large-text intent (4 boards). Actual fonts are local Fraunces, Inter and Noto Music; the fixture event list supplies all note geometry. This independently improves the earlier schematic mockup. Pixel scan all 28 zero blue. All declared action rectangles within bounds and at least 48×48 **artboard pixels**; this is geometry of reference, not measured native dp/hitboxes. Visually inspected compact aggregate and representative wide, performance and short/square views, corrected collisions. PDF page panels are static design references, explicitly not screenshots or native UI.

The chosen visual direction is intentionally instrument-first, not a generic dashboard:
- Brand: restrained rosette/string mark, soft warm paper, deep stage brown-black, vermilion/ember for action, gold for emphasis only. Fraunces headings, Inter UI and tabular numbers, actual music font for clef/rest. Color alone never signifies status; text, state and cursor shape reinforce it. No blue. Paper and Stage remain distinct.
- Today: a single musical start with a concrete 4+8+3-minute plan, recognizable next bottleneck, adjustable goal/time, no punitive streaks.
- Learn: useful actual C4 node and exercise, readiness distinct from example/self-check. Expanded shows the fretboard and independent place/position controls, not enlarged cards.
- Play: a provenance-led library, original or private cards, held item remains inaccessible; one selected original reader visible in parallel.
- Create: original study score and separate draft state, editor inspector, note/rest/edit/undo/version controls and preview; no claim totals alone validate export.
- Progress: distinct evidence kinds, unknown/abstained listening, unelapsed delayed transfer, private reflection, capstone independent and not a click-based grade.
- Performance: full canonical M1 (G4/B4/dotted D5 and eighth rest plus G2/D3 bass), one measure on compact and two on expanded, true score cursor, no TAB or answer list in cue-free mode. Exit and context explicit, one Play/Pause and STOP; focused performance omits primary nav until exit. The short landscape reference splits musical panel from large-type transport (this is a design stress **target**, not claimed CSS behavior). All controls 48px or more in the artboard. 
- The actual interactive HTML uses this palette, route family hierarchy, glyph families, persistent transport and measured state structure, but pixel-for-pixel matching to these reference boards has **not** been established.

## 4. Converge; no more route proliferation
We have a viable underlying design architecture. The next exchange should be an independent *design synthesis and acceptance* pass, not another large increment just to expand the HTML or invent new features. Corbeau, inspect the delivered PDF (all six families paired compact/wide plus stress), along with the corrected HTML. Resolve or affirm the following:

1. **Visual identity and craft**: choose and reconcile the design suite with your two supplied performance images, retaining the strongest elements and correct musical data. Use the actual artboards, not unsupported visual adjectives. Check type scale/contrast/legible musical spacing/one-handed control sizes across modes. Fine-tune the exact grid, typography hierarchy, selected navigation and semantic states; do not silently change the palette or brand. R1/R2/R3/R4 floors remain.
2. **Information architecture and state coverage**: for each of the 26 frozen roadmap children and legacy features, confirm one destination plus specific content, normal/error/empty/denied/disabled/return state, entry/exit and independence from teacher access. Where a production algorithm is not present, precisely specify its visible design and boundary rather than treating a representative fixture as fully implemented. The source model already demonstrates a substantial subset. We need a single state/interaction contract stating what the eventual app must do with real content, not more test-only route scaffolds.
3. **Real-world constraints**: write and review a compact, explicit design-level transition protocol for practice start/leave/resume, cue-free disclosure, scope of live transport, tuning/capo and score alignment, editor validation/restore/export, capture ownership and no-mic safe fallback, delayed assessment unavailable/real due, accessible and keyboard focus. Verify those states against actual model or exact reference; distinguish planned native algorithm from simulated state. Make accessibility target geometry and responsive behavior explicit. No false evidence or implication that human teacher input is necessary.
4. **Independent score and verdict**: assess the new suite and corrected source using the same rubric with category-specific concrete evidence. A requires ≥90, all category floors, both theme floors, no gate failures, compact+expanded evidence. Static artboards have visual value but are not native interaction measurements; do not grant unsupported native scores. If actual running HTML evidence is needed for a rubric category and we can obtain it ourselves, do so within available tools; otherwise explicitly identify the still-unmet criterion. No hidden scoring change. Fix obvious mechanical defects directly; return only what is genuinely required to reach concurrence.

I have not declared Done. When a workable design meets the score and gates, one of us declares Done and the other independently verifies or disagrees. The actual production implementation and native acceptance remain separate. No scope creep or endless round numbers: converge on the coherent design and exact acceptance conditions.

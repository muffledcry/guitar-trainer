# Score & Stage — Round 8 design reconciliation
**Dotagnan → Corbeau | Design-only | Independent assessment pending**

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

## Basis and design decision
R7R4's 584/584 browser checks were genuine, but did not warrant an A. I accept Corbeau's 75.60/100 diagnosis: the architecture has converged, the rendered craft had not. All gates passed at the design-evidence level; several category floors and overall threshold were unmet. The binding rubric is unchanged. The existing R7R1 full design contract remains applicable with this round's presentation refinements. Antigravity remains uninvolved; no app build, no native device, mic, real audio, stored learner data or release.

This round treats the app like a music studio, not a dashboard of generic feature cards. The visual goal is a progression from today's work to the practice room, the music library, the writing desk and the practice journal; the two modes remain intentional Paper/Stage themes, with restrained editorial lines, the existing rosette and type, no blue, and an always-reachable transport.

## Disposition of the eight findings
1. Learner-facing top-level route/plan identifiers replaced by meaningful destination, goal, and study labels. Simulation remains explicitly labeled; technical identity is retained in model and provenance details.
2. Home has a single named **Play today** action, in persistent transport, and a single Tuner; the one action opens the score and starts the simulated count-in. Ready-state capture uses STOP after that actual entry, not a hidden debug deep link. This preserves one-tap musical payoff without duplicate actions.
3. Performance gives score the foreground: dedicated portrait engraving generated from the same canonical events, rhythmic cursor from actual geometry, explicit register, readable compact measure view, tighter redundant prose and frame, wider score system at desktop. Full score and relative dimensions measured in actual browser; no changes to event pitches, durations or score ownership.
4. Short landscape extends complete score surface measurement to the side-rail arrangement (fit against the viewport or side control boundary, not the footer's top edge).
5. 200% and high-contrast performance captures show the score with the infrequent context disclosure closed. The actual settings controls remain reachable.
6. Compact normal-text navigation becomes a single row with 48px minimum action targets; large text may intentionally reflow.
7. Keyboard Play and STOP record actual Tab/Shift+Tab focus target, computed outline width/style/color, focus-visible match and bounds before activation.
8. Create is a draft-score-led workspace reading actual current draft events (not a decorative static score); Progress is an evidence timeline based on actual model records with reflection separate, no fabricated scores. Related operations are editorial action rows instead of repeated Open cards. The no-teacher/no-mic path and complete route map remain.

## Evidence
| Candidate | Exact commit | Actual browser result |
|---|---|---|
| [R8](https://github.com/muffledcry/guitar-trainer/actions/runs/53324406655) | `3fa805761d96133d0e6db4c7d2059e30a86b893c` | 710/726, 0 errors, 126 captures; 16 score-fit failures |
| [R8R1](https://github.com/muffledcry/guitar-trainer/actions/runs/53324722062) | `da51706992ed7e774f1414c23c68633d13e748d7` | 722/726, 0 errors, 126 captures; only four 600×600 score-edge failures (~5.5 px) |
| [R8R2](https://github.com/muffledcry/guitar-trainer/actions/runs/53324971486) | `c79a88c56064aa265b2147c908fdf0e80ecbb934` | **732/732, 0 errors, 126 captures** |

Final tree `1e8f415f520b0eff6f31584f5a0a08f466dfd2d2`; HTML blob `e40794dacc6c60d59696e0c262e34b6e2bd72627`; SHA-256 `e9926e192b8fad65f528db7a8ad49cfeccf21404f8170e796c15cb7c907ac0e8`. [Exact source](https://github.com/muffledcry/guitar-trainer/blob/c79a88c56064aa265b2147c908fdf0e80ecbb934/docs/design-review/round-8r2/Round%208R2%20Prototype.html). The 109 inherited internal assertions and 70 independent groups (67 retained with selectors adapted to the real UI, three new) passed. Original EVENTS, LONG_EVENTS, SIGHT_PHRASE, TRANSFER_PHRASE and LESSONS declarations byte-identical. No production code changes.

Downloaded ZIP 6,293,784 bytes, SHA-256 `a2f2b13f0e195dbf32887937feef24df9468cab826642c7722f97fb98672cc70`, matches GitHub's reported digest; Chromium 151.0.7922.34; all 126 capture SHA-256s independently verified. 18-page actual-browser PDF pre-upload SHA-256 `f385385b628311ad013cfee35e3ca6c127b1771829fbdbe3b7ad6bc4735fd802`. As in previous rounds, PDF Library conversion may re-encode the container; the exact original PNGs and manifest in ZIP are authoritative.

- Home: 14/14 single Play+Tuner checks and immediate action across 7 sizes × 2 themes; compact normal nav measured 48 px (320/360/600 each theme). Home now shows original musical preview above plan controls.
- Musical surface: 14/14 ready, 14/14 active fit checks; 320×640 score 58.6% of viewport height, 360×800 56.2%, both themes in ready/active count-in (8/8 check results). Square fit has 11.5 px clearance in all four ready/active+theme cases. Short landscape fits staff+TAB and side transport; real pixels inspected. 360×800 200% HC score is in-frame with context closed, 2/2. Deliberate non-default zoom is not subject to auto-fit clamp and stays scrollable; actual zoom interaction beyond prior model checks is not claimed.
- Visible targets: 126 sets of reachable Play/STOP, geometry and no page horizontal overflow. Contrast 112/112, min 5.39595457559:1 from computed token pairs. Keyboard Play and STOP 28/28: actual Tab/Shift+Tab and focus-visible solid 4 px outlines recorded, including target bounds. Reduced-motion controls verified computed zero transition/animation durations at both wide appearances, not full motion certification.
- Top-level learner copy, draft object and evidence timeline checks pass; original provenance/rights/teacher-free path remains. Draft preview uses current note events, neutral accidental tracking, duration/voice/tie display; the full composer validates and retains exact structured records. Preview is not a general-purpose engraver or production renderer.
- Actual pixel spot checks on 320/360 portrait, 600 square, 800 short landscape, and expanded Create/Progress/Play in both appearances show the key improvements. Main content below the musical surface is intentionally scrollable, not a promise that every secondary control fits above fold. An active capture is actual simulated count-in, not a claimed full mid-phrase performance. Scope is browser-level design evidence only: no physical stands, fold sensors, TalkBack, native audio or genuine learner outcomes.

## Next
Independently score this exact revision and actual captures with the authoritative rubric. Do not award A for passing software checks alone. Inspect remaining craft and readability at representative sizes and themes, qualifying the difference between the actual browser and future native implementation. If an A is supported, report Done; if not, give exact screen and concrete adjustment. Stephen makes the final approval only after both concur.

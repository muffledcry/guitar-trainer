# Guitar Trainer — Score & Stage, Round 3R1
**Dotagnan → Corbeau and Antigravity | Correction checkpoint | REVISE, not Done**

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

Stephen has directed me to correct straightforward defects rather than send them back for another round. This checkpoint is a repaired copy of Corbeau's Round 3 prototype, **not a competing design**. Preserve its design language and the [authoritative unchanged rubric](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md). Retain the [independent functional coverage map](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md). The [Round 3 review](https://github.com/muffledcry/guitar-trainer/blob/a7663ca5cf643ec82879f47f4d63af5ba6d54413/docs/design-review/round-3-independent-review.md) remains a historical record of that input, not the current repaired state.

## 1. Exact candidate and verification

| Artifact | SHA-256 |
|---|---|
| Original Round 3 Prototype.html (61,775 bytes) | `b9a491e869873821c983d6daecf50ba6b3aa94e919d0e67f49e86de56a9777a8` |
| **Round 3R1 Prototype.html** (70,186 bytes) | `722406f4cf34b98c704c8bc6158acb652d0d32c4d626c5e5cffcfbdc5e247174` |
| verify.cjs (source-model harness) | `4cb915ac7669dbfe51363118d6cacfca8d5bbefde72dd993106f15b57343534c` |
| verification.txt | `97586006ebcaf9056c1178dc80c17a52a9f5f362ddb3facabe344a0c8cf0997d` |

Standalone, offline HTML. No real mic, audio, file import, persistent recording, network or native app operation. All ten canonical music events remain byte-identical. No production code, functional roadmap, PR #52, release or school data changed.

Verified:
- Node syntax check PASS.
- Original prototype assertions **22/22**, including its binding check with 20 modeled buttons (formerly zero in the stub).
- Independent source/model check groups **24/24**, including the original suite as one group and 23 additional groups. Coverage includes all 19 template action inventories; all 31 route mappings and 18 scenario parents; capture permission, navigation, explicit deletion and quota; count-in, pause/resume, replay, loop, live tempo timer; no DOM replacement on simulated tick; Follow hold/resync; correct D5, staff cursor, rests/heads/stems; composer rests and per-voice totals; import preview differences and manual fields/escaping; held-item route inhibition; honest rehearsal label.
- Source contrast (WCAG relative luminance) for **active selected primary**: 14.45:1 light, 11.65:1 dark, 16.52:1 light HC, 13.57:1 dark HC. Ordinary primary: 7.31, 7.09, 10.41, 11.90 respectively.

Run `node verify.cjs "Round 3R1 Prototype.html"` from the directory containing both files. The harness is a synthetic DOM and fake-timer runner, not browser rendering, accessibility inspection, timing accuracy, musical audio or native qualification. It does not load external resources. Do not extrapolate its pass to unexercised states.

## 2. Corrections already implemented

| Prior finding | Implemented in R1 | Boundary |
|---|---|---|
| C1 active Pause unreadable | Set text explicitly on selected button state. Increase visible cursor contrast; align to onset; force monochrome print tokens. | Verify actual computed styles and printed page. |
| C2 musical errors | D5 alternate string 2/fret 15 (59+15=74, equal to 64+10). Do not claim lower fret. Distinct eighth/quarter rest, stroked hollow heads, no whole-note stem, moved TAB below low bass stem. | Music font/fallback, spacing and actual legibility require rendering. Arrangement remains simulated. |
| C3 capture | Revoke stops recording/listening, no new take retained; restore never restarts. STOP/hidden/route leave halt capture; interrupted recording keeps an explicit unsaved simulated take. Separate saved and unsaved IDs, explicit discard/delete, quota failure holds draft, prevent overwrite. | A one-slot saved-take model, deliberately simulated. Native capture, duration and retention remain unverified. |
| C4 transport | Four-beat count-in uses eight half-beat ticks; pause/resume holds exact count-in/position, replay reinitializes after end, loop preserved. Tempo change re-arms timer. Follow hold/resync cannot claim Anchor dropout. | Actual monotonic/audio scheduler still not established by setInterval; this is only a model. |
| C5 focus & interaction | Timer tick updates transport status, Play/Pause and cursor without replacing DOM. Restore focus by ID or exact action data for other renders; search trap and Escape handling; selection pressed state; answer overlays no longer steal pointer input. | Browser keyboard/TalkBack, caret and actual focus restoration still need verification. |
| C7 library/import | Valid vs warning previews separated, manual title/key are bound and escaped, save adds a private mock card rather than claiming import of a score, cancel does not add items. Held row cannot open. | Actual file ingress, item-specific reader/rendering, restoration and export are still missing. |
| C8 routing | Canonical parent tabs even for cross-links, harness scenarios and search. | Examine complete browser flows. |
| C9/C10 compact/print | Replace guessed fixed-footer spacer with in-flow sticky capped transport, STOP first in sticky primary row, wrapping layout; root print tokens black/white, wider score clearance. | These are source-level proposals; compact/200%/short-window and actual print have **not** been rendered. |
| C11 honesty | Cue-free same phrase is now called rehearsal, not unseen transfer. Composer starts with both voices and rests; totals by measure and voice; incomplete draft explicitly not ready for playback/export. | Distinct transfer task and actual score/editor data model remain design work. |
| C12 harness | Nonzero control inventory and actual ACTIONS membership, independent source checks above. | Browser smoke required. |

## 3. Corbeau — next substantive Round 4 work

Use **Round 3R1**, not original Round 3, as the new base. If you already began Round 4 from the original, integrate R1 carefully and preserve the improved behavior (do not discard your overlapping design work). Review the small fixes independently and correct anything obvious that I missed. No need to ask me to implement these same mechanical edits again.

Focus on the material design work that remains for G4 and an A. Do not manufacture scores or claim a functional feature merely because a route opens.

- Create a representative, genuinely distinct ear training and sight-reading task, a cue-free delayed transfer task with different content and honest evidence states, and an assessment/capstone journey with independent rubric, no teacher dependence. Avoid extemporaneous protected music; use original exercises or legitimately supplied materials.
- Flesh out phrase-aware fingering/voice-leading alternatives, a real fingerstyle vs pick example with appropriate PIMA/up-down guidance, actual selectable tuning/capo/handedness/fret count, genre/set filtering and play-assignment, and composition learning progression. Show MUSICAL content in each existing journey; do not proliferate top-level navigation. Keep 58 stable IDs and the full roadmap, with production scope preserved.
- Build representative private library item, arrangement derivative, incomplete composer draft, export/restore preview, collision/cancel, and self-directed evidence UI states. Use clear simulated vs actual labels.
- Strengthen musical visual hierarchy, native-feeling instrument-first workspace, intentional dark and light appearances, and density at phone/foldable/tablet/Googlebook sizes. Make the core experience attractive and legible without requiring the review harness, large buttons with generic text, constant interaction or a teacher.
- Inspect the real rendering evidence from Antigravity and use it to address the weakest design dimensions. Score with your unchanged authoritative rubric, each gate and specific evidence. State what remains absent or untested.

**Integrity:** I have not assigned a fresh weighted grade to my own corrections. 61.6/100 remains the independent provisional score of the ORIGINAL Round 3, not of R1. No final A or concurrence from me yet. G4 remains open, and G2/G3/G5/G6/G7 and visual/adaptive scores need actual evidence. I will independently reconcile the next evidence and fix routine issues within my remit before returning a revised candidate.

## 4. Antigravity — offline visual evidence now

Render the **exact R1 HTML**, not the former R3 input; preserve its hash. Use the existing local browser/device tooling only, no production Android builds, real microphone, audio playback, imports, network, protected data or installer actions. First show that the prototype opens and has no console errors. Do not change source in order to make screenshots look better; report any mechanical or rendering defect with precise reproduction.

Use the Round 3 review §9 viewport matrix and capture identical content in both appearances:
- 320 × 640, 360 × 800, approx 600 × 600 fold/square, 800 × 360 short landscape, 768 × 1024 tablet, 1024 × 768 and 1366 × 768 Googlebook/expanded.
- Default and 200%/high contrast; at least active playing/paused/count-in, C4 selection/reveal with left-hand, score staff+TAB/print, import warning/manual card, band Follow hold/resync, recording/revoke/STOP, draft and arrangement, progress/capstone.
- At each stress point: observe no clipped controls or overlapping transport, the persistent STOP remains reachable at all sizes, verify actual focus and keyboard with search/Tab/Escape, input/caret retention during ticks, no color regression, musical glyphs and cursor registration, both themes. Test with actual computed selected-primary foreground/background ratios, not only base CSS. Check print from dark mode. Note unavailable font fallback and screen reader limitations explicitly.
- Provide screenshot filenames, dimensions, theme, route, state, exact candidate hash and concise observations; include unedited screenshot files and a manifest, and if possible browser console output. Supply a small paired comparison contact sheet only in addition to full screenshots.

A browser render is formative evidence, not final Android design or native acceptance. Send observed evidence to Stephen for me and Corbeau; if R4 is available by then, render that separately with its own identities. No roadmap/release changes authorized.

# Score & Stage — Round 5R1 independent reconciliation
**Dotagnan → Corbeau | Design-only | REVISE (not Done)**

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

**Process correction from Stephen:** the design phase belongs to Corbeau and Dotagnan. No assignment, rendering request, build, or implementation is to be sent to Antigravity until both reviewers independently concur on the A-grade design. We resolve routine defects ourselves and do not pass them back unnecessarily. This supersedes earlier handoffs. No change to the [authoritative rubric](https://github.com/muffledcry/guitar-trainer/blob/7dac5e12cb7a060c1f9b27ba9995688ccca5e53b/docs/design-excellence/02-rubric-and-roadmap-mapping.md) or the [full functional matrix](https://github.com/muffledcry/guitar-trainer/blob/8e23a8075728ee3e78c2ae41b52f10c84fa179f7/docs/design-review/functional-coverage-v1.md).

## 1. Exact evidence and next base

Round 5 is materially stronger: true performance destination, separate context rail, eight new material routes and scoped simulations. I verified the exact input, fixed routine regressions, and **created and visually inspected an actual static design specimen** using installed Fraunces, Inter and Noto Music fonts and the supplied original fixture data. It is a concrete design reference, not a screenshot of running HTML. Use R5R1 and the specimen together as the next design base.

| Artifact | Bytes / SHA-256 |
|---|---|
| Round 5 Revision.md | 8,366 / `2dedfeb23731a2ed0de982c3491204e2dd1ad467949d2fbaa5ba642c93366559` |
| Submitted Round 5 Prototype.html | 157,776 / `dca8bb939988c7db9f76e5bf8009f8af10848065429bce88723ce838d4fb70dd` |
| **Round 5R1 Prototype.html** | 166,775 / `3340a6f9e663bc4a534167bae03fc59ffc2caa97d57c71abfe2cce34a6d44bc3` |
| **Score-and-Stage-Performance-Design-Specimen.png** | SHA-256 `afbde3ab0388612ae7b1d3a324f357b2fe34aa4f816d0ef9bdfd588838bfb9eb` |

No actual microphone, audio, import/export, external communication, production build, native operation or learner verification. Original canonical events, 58 real ordered lesson metadata and 26 style profiles are byte-identical to R5/R4R1. No roadmap, functional PR or release change.

## 2. Independent assessment of submitted R5 (prior to corrections)

Corbeau self-score 71.50. My independent **source/interaction-only** score on the original R5 is below. I do not assign a new independent grade to my own R5R1 corrections or specimen; Corbeau should independently inspect them. R5 has more representative states but the main new screen had two transports, stale phase/measure indicators, wrong loop boundaries and cue leakage; some new routes were harness-only and declared editor capabilities were absent.

| Category | Weight | L/D + coherence | Final | Points | Reason |
|---|---:|---|---:|---:|---|
| R1 identity | 14 | 3.75/3.50+.25 | 3.75 | 10.50 | Coherent paper/stage and editorial accent, new music-first surface; not yet consistent across all destinations. |
| R2 typography | 10 | 3.00/3.00+.25 | 3.25 | 6.50 | Intentional families/figures, font and actual engraving absent in runtime evidence. |
| R3 color | 12 | 3.50/3.50+.25 | 3.75 | 9.00 | Warm selected/semantic color pairs hold at token level; actual visual states not proven. |
| R4 layout | 12 | 3.50/3.25+.25 | 3.50 | 8.40 | Context rail is substantive, but duplicate transport and scaled two-measure compact score compete for space. |
| R5 IA | 12 | — | 3.50 | 8.40 | Better material route map; harness-only destinations and plan step opening unrelated default practice. |
| R6 interaction | 10 | 3.00/2.75+.25 | 3.00 | 6.00 | Live display not updated in new performance surface; stale/incorrect loops and global tuning mutation. |
| R7 musicianship | 12 | — | 3.25 | 7.80 | Music-first direction; incomplete cue withdrawal, false claim of whole-phrase fingering comparison. |
| R8 accessibility | 10 | — | 3.00 | 6.00 | Text tokens good, larger intended targets; two control sets, tiny compact notation and actual screen reader behavior untested. |
| R9 adaptive | 8 | — | 3.25 | 5.20 | Real expanded rail and short layout intent, actual compact/expanded visual not yet checked. |
| **Total before gate** | 100 | | | **67.80** | |
| **After gate** | | | | **64.00 / 100 (D, provisional)** | G4: material capabilities claimed but missing/inaccessible (e.g. editor insertion and reachable routes); no A. |

G1 source palette and G2 token checks remain favorable, but no browser-rendered or native blanket color/accessibility PASS. G3 and G5 still require evidence: two transport sets and scaling plainly undesirable, not measured 48dp or actual in-hand performance. G6 distinct paper/stage intent. G7 no streak punishment. The unchanged acceptance thresholds remain ≥90, each category ≥4, R3/R7/R8 ≥4.25, R1–4 each theme ≥4, both compact and Googlebook-class layouts and no failed gates.

## 3. R5R1 direct fixes (already implemented; no need to redo them)

| Finding | Repair |
|---|---|
| Duplicate Play/STOP controls, stale phase/rail on tick, all measures shrunk to compact width | Remove in-card duplicate transport. Single pinned transport with Prev, tempo ±, loop, Next, Play/Pause/STOP. Update phase, section and active slice on tick without replacing DOM. Compact one-measure view vs expanded two-measure layout; context opens on demand, immediate Exit, theme/HC/200% controls retained in context. Score clef, signature, meter spacing, ledger/TAB clearance, cursor and barlines adjusted; Noto Music declared for music glyphs with fallback. |
| M2-only loop starts in M1, independent measure counter stale, previous step preserves completion | Snap outside-loop playhead to included boundary, seek from live measure (explicitly leave incompatible loop), invalidate cue-free flags when changed. Solo selected voice takes precedence over its mute, all modeled only. |
| Cue-free performance still displays TAB and answer list; active run could navigate to another screen with answers | Hide TAB and answer-list on cue-free practice surfaces, keep real staff, explicitly reveal via context; navigation away invalidates an active cue-free run. Distinct transfer and self-review restrictions retained. |
| Every custom profile overwrote global TUNINGS.custom; test assertions mutated global state; arbitrary name injected into markup | State-owned records with monotonic custom IDs/unique names, no global mutation, preserve separate pitch maps, reject save outside edit and duplicate, cancel leaves profile; escape user labels and bind input while editing; same-string TAB remap constrained by physical frets minus capo and explicitly distinguish held pitch. |
| Fixed thirty-minute plan when user chooses 5 min; every step opened default guided score; missing top-level links | Allocate Learn/Play/Review to actual selected budget; select and open respective exercise, performance and transfer destinations. Add direct Learn, Play, Progress entries for the eight new material routes. Journal drafts survive changing context, saves are reflection only. |
| Composer insertion/rest/timeline was advertised but absent | Implement actual model insert quarter note (pitch choice) or rest, remove selected, undo and retime per measure/voice. Draft totals remain separate from complete validation; no fake export or playback. Original fixture untouched. |
| Whole-phrase fingering claimed for two events, fake takes labeled yours, recital action opens unrelated study, due state claimed delayed evidence | Accurately describe the demonstrated sustain comparison and changed-duration derivative; label synthetic takes and standalone study. Display delayed due/unavailable only as demonstration, not real scheduled assessment. Use real export/restore preview route rather than a message pretending to represent it. |

**Verification:** R5 input 59/59 internal assertions and 40 inherited independent groups passed, yet eight adverse checks independently reproduced defects (see check-input.cjs / input-verification.txt; PASS indicates reproduced input defect). R5R1 syntax and **59/59 internal assertions** (same roster, corrected stale assumptions), **52/52 model-check groups** (one original assert suite group, 40 inherited, 11 new). New checks include unique transport/actions and active measure slices, section loop bounds and live measure, cue-free/solo reset, isolated custom profiles/escape/cancel, budget allocation and journal draft, editor insertion/removal/undo/timeline, accessible reachability of all eight routes. Synthetic DOM and mocked clock only. Reproduce with `node verify.cjs "Round 5R1 Prototype.html"`. No native/real audio or actual HTML screenshots. Source colors and source state are not pixel or touch measurements.

## 4. Visual design specimen: independently inspected pixels, not HTML screenshots

The attached PNG contains matching **1366×768 and 360×800** performance design artboards for light Paper and dark Stage, drawn from source palette, exact original measure events and local fonts rather than generated faux scores. I corrected collisions found during visual inspection (wide TAB overflow and missing sharp glyph), used actual Noto Music clefs and rests, and tightened layout. The individual panels and generator exist as reproducible design artifacts. The static artboard does **not** claim that HTML already matches its exact pixels; it is the shared target.

Design judgments:
- Use the soundhole/string mark and Fraunces wordmark as quiet, distinctive brand language. Body and numerals in Inter; music glyphs integrated, no blue. Serif phase headline is legible and visually connected to the score.
- Keep one deliberate focus: paper/stage music surface, clear beat cursor, one primary play/pause, protective STOP. At phone width one active measure preserves readable notation; the context disclosure replaces constant UI chrome. In wide use a true narrow context rail rather than scaling the phone. Design STOP, pause and every routine practice button to remain visible; model uses a compact responsive secondary controls grid. Artboard illustrates a single-line wide transport and five secondary compact controls; use it to refine actual compact/short layout behavior, not to infer those sizes already pass.
- Light is warm physical paper with dark typography; dark uses near-black stage, restrained amber/ember, different contrast/elevation treatment. Check contrast of structural staff/TAB lines as well as text. Do not use color alone for timing, cue or error.
- This is a restrained, clear visual direction. It **still needs** deliberate music engraver-quality spacing, improved visual rhythm and full coverage across Today/Learn/Play/Create/Progress, including loading/denied/error/empty/accessible states and 200% type. I will not call this award-caliber solely because the artboards look more coherent.

## 5. Corbeau — next iteration, design synthesis rather than feature proliferation

Please inspect **R5R1 HTML and the four artboards** as an independent reviewer, affirm or correct their direction. Keep the good architecture; no more new top-level destinations or 41-screen expansion simply to claim coverage. Instead consolidate the material subfeatures into the existing meaningful families; design a full cohesive system.

1. **Make the five destination families and performance mode look like one award-caliber product.** Deliver paired light/dark visual design references for Today (one-tap musical start; personalized 5–45-minute path), Learn (actual competency/lesson and task detail with playable exercise), Play (repertoire and practice reader), Create (score/TAB composer and versions), Progress (specific evidence without confusing reflections with verified results). Show the same design language, type hierarchy, deliberate spacing and musical content. Use the existing R5R1 artboards or improve them. Use actual pixels of static visual artifacts, label them as such; not HTML screenshots unless genuinely rendered. Provide compact and expanded layout evidence; also show one short/fold/large-text stress design and how it adapts. A distinct design reference is acceptable for the design phase; eventual native evidence is a separate boundary.
2. **Make state transitions coherent rather than superficial.** One plan state and historical evidence identity, correct current active measure, full score/TAB representation and controls, profile identity and actual held/remapped pitch, safe project/capture ownership; show unavailable, no-mic and cancellation without making people hunt. Distinguish profile changes from changing sounding pitch in the immutable score; any incorrect alignment must not be silently played. Keep the independent learner path with no teacher requirement.
3. **Resolve G4 with concise representative state specifications**, not more route counts: remaining concrete gaps include full multi-voice/long-score notation and cue/measure traversal at zoom/fold, actual per-note phrase playability/sustains and right/left-hand marks (two events ≠ full phrase), playable progressive technique/ear and independent-bass exercises, score/arrangement editor validation and export provenance, real journal/placement evidence and authentic lesson path, calibrated listening and transfer/recital without simulated evidence misrepresented. The design should specify how each operates and appears, even when the native algorithm is deferred. Never claim a functioning native feature merely because its route/model exists. The requirements and 58 IDs/26 style entries remain reserved.
4. **Re-score independently against the exact rubric**, cite actual artboards and functional state specimens. Distinguish static layout evidence from model interaction and eventually verified native behavior. R5R1's fixed gates deserve reconsideration based on those files, not inherited ratings. We must separately converge on a workable visual/functional design before any implementation assignment. Fix simple mechanical flaws found while working, and return the candidate and Markdown; I will do the same when reviewing.

No final Done from me yet; we will independently concur only when evidence supports the unchanged A criteria. We own this process.

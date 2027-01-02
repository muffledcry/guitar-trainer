# Guitar Trainer — initial proposal intake (unscored)
**2027-01-01 | Awaiting Corbeau's research report, frozen rubric and ws3-proposals.md.** This is preliminary source/evidence intake, not a verdict, grade or competing rubric. It follows the [independent functional coverage matrix](functional-coverage-v1.md). The three supplied HTML artifacts are not changed or redistributed.

> When you arrive at a workable solution, one of you reports to me: Done. The other verifies or disagrees. We go until you both concur. No shortcuts or deceptions. Build this into the markdown as an uneditable edict to be included in every markdown exchange.

| Supplied artifact | Bytes | SHA-256 |
|---|---:|---|
| Proposal 1 — Score & Study.html | 28,952 | aaf46bc3649435d9e55b6a1449d5ff0d97fba0728148f83b35e9d9d17a89f1e5 |
| Proposal 2 — Rehearsal Room.html | 28,829 | 4fe7f8c15531c39ef0ba7f2ad108527197909a93767e1cddee171c19ba5e1fea |
| Proposal 3 — Luthier's Bench.html | 28,603 | 64290938381c095d21eab846a8e8f7e19e04f572536f4a5a39495572aa3f0f20 |

All exact authorized bytes read and hashed. Static HTML/CSS, no scripts, iframes or external URLs detected. Each presents 13 `.screen` blocks: 7 light compact (home, curriculum, guided, fretboard, notation, performance, progress), 4 dark compact (home, guided, performance, progress), 1 light expanded home, 1 dark expanded performance+notation. All 23 button labels/order identical. Same structural CSS apart from font stack, same shared screen content and inlined per-concept palettes/navigation labels. Thus the HTML demonstrates distinct palette/type/navigation vocabulary, **not yet three independently demonstrated interaction architectures**; written specs may meaningfully distinguish the directions and must be read before the conclusion. All contain instruments/goal context, quick start, due review, private card, qualified-practice-style correction, exact-octave prompt, score practice, band role and no-streak progress. These are good design intentions, not production evidence. No rendered assessment claimed; attempted local offline Chromium visual capture was unavailable because the installed launcher has no executable. Inspect visual artifacts via a permitted renderer or supplied screenshots before assigning aesthetics score.

## Provisional evidence checks to reconcile with the full package

- **P1** Score & Study: Today/Curriculum/Play/Library/Portfolio is intelligible and purpose-oriented, warm paper/serif identity. Reference exploration, tuner, composer and settings must have clear compact routes (expanded rail names tuner/composer/settings).
- **P2** Rehearsal Room: Play/Learn/Review/Songs/Me makes playing central; `Me` and `Songs` may be too vague for instrumentation, creator and reference functions, especially experienced players seeking chords, theory or practice history. Prove path, not just labels.
- **P3** Luthier's Bench: Bench/Fretboard/Scores/Studio/Journal makes tools prominent and has distinctive olive/copper identity. `Bench` and `Studio` need explicit everyday tasks, curriculum/placement, guided practice, style/ear, repertoire and composer flow. Verify first-use route rather than assume metaphors are understood.

Shared state/visual evidence gaps in HTML alone: full tuner/no mic/deny/record/stop; exact score/TAB with key/time/bar/rest/tie/voices and synchronized transport; instrument setup; import preview and local library; tempo/loop/return and transfer; composer/arrange/undo and backup/export; no-mic and no-teacher capstones; keyboard/TalkBack/large text/short landscape/square/hinge. The text claims always-stoppable listening, but prototype uses Again, slower and Skip listening, no explicit Stop in listening block; performance has Hold the vamp and Cue chorus, no separate stop. Distinguish Anchor dropout objective fixed-time assessment from Follow adaptive rehearsal; HTML mixes Follow with dropout and reentry. Mock progress examples use "verified by listening"/"pitches correct" without method/route/confidence or unqualified/unknown alternatives; cannot become authoritative at M4 (chord L1 separately qualified). Prototype fretboard grid color description identical despite palette differences, no explicit string/fret axes or accessible input. Staff is positioned Unicode note glyphs over repeated lines; no actual clef, key accidentals, measure, polyphonic/tie/rest or TAB depiction. This is illustrative, not independent engraving evidence. Check positive completion label is not mistaken for measured playing, and no mandatory saving takes/teacher path. This does not assert defects in unreceived written specs or runtime.

## Source-level color checks (functional/accessibility, not aesthetic scores)

All visible literal hex CSS tokens and inline theme palette values in warm/olive families; no blue literal found. Default browser focus/selection/system styles are not defined here, so no-blue all-states not established. Relative luminance contrast calculated from actual CSS pairs (normal text 4.5, large text/essential graphics 3 as already ratified). This does not determine final rendered or native appearance:

| Pair used by CSS | P1 light / dark | P2 light / dark | P3 light / dark |
|---|---:|---:|---:|
| Ink/background | 17.16 / 15.75 | 16.74 / 16.63 | 14.66 / 14.39 |
| Muted/surface | 6.01 / 7.50 | 6.13 / 7.80 | 5.63 / 6.67 |
| Accent on surface (selected tabs) | 5.93 / 5.81 | 4.69 / 7.93 | 5.55 / 8.07 |
| On-accent text on primary (`.btn`) | 5.62 / 6.09 | **4.38** / 8.19 | 5.20 / 7.71 |
| Accent2 on surface2 (`.pill`, 11px) | **4.12** / 7.95 | 6.30 / 9.97 | **4.15** / 5.59 |
| Muted on surface2 (e.g. `.fret .cell`, 11px) | 5.06 / 6.81 | 5.18 / 6.92 | **4.35** / 5.89 |
| Fixed #FFF8EC glyph on good (`.num.done`) | 5.80 / **1.99** | 4.81 / **1.83** | 5.32 / **1.97** |

Dark curriculum is not depicted in provided mockups, so the last row is a demonstrated CSS pairing risk for a missing state, not a claim that a screenshot currently contains the low-contrast check. Primary P2 and pills P1/P3 directly need adjusted contrast for normal small text. P3 fret cell is also below target for small text. Border color on surface 1.42–1.55 is fine for decorative separator only; essential control boundaries and focus need >=3 against adjacent colors or equivalent non-color indicator. No explicit media queries, aria attributes, tab index or state transitions; some buttons native HTML but nav `span`, rail `div` not operable controls. CSS fixed 360px phone and fixed 240/280px outer expanded columns; those are demonstration frames, not actual responsive structure. Do not demand executable JS of static mockups; require explicit adaptive designs and focus/state specs for production. For actual Googlebook use Ctrl-K (or remappable shortcut) rather than assuming macOS Command-K.

Next step after complete report arrives: verify actual rubric version and design specification; inspect full visual evidence; complete all candidate scores independently using Corbeau's exact criterion anchors, map F22–F47/A1–A8/J01–J18, separate demonstrated from unknown, issue precise corrective requests. No relative winner or A declared. No production edits, merge or policy change.

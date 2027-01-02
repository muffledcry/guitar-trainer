# Guitar Trainer — Authoritative Design Scoring Rubric & Roadmap-to-Interface Mapping

**Workstream 2, Design Excellence Initiative. Status: authoritative once published; not subject to negotiation. Iterations improve designs, never thresholds.**
**Constraints honored throughout:** no blue anywhere in app-controlled identity, accents, controls, selection, navigation, charts, or decoration — including Material defaults and dynamic color, which must be explicitly overridden; light and dark both intentionally designed, scored independently plus coherence; owner preferences (white/black light interfaces, serif typography) explored seriously, departable only with evidence; compact/tall/square phones, foldables, tablets, desktop/Googlebook (primary qualification platform); touch, keyboard, pointer, accessibility input; Kotlin/Jetpack Compose feasibility with design tokens.

---

# Part I — The Rubric

## 1. Scoring architecture

Nine categories, weights summing to 100. Each scored 0–5 against anchored descriptors (§3). Category points = score × weight/5. Total /100.

| # | Category | Weight |
|---|---|---:|
| R1 | Visual identity & aesthetic distinction | 14 |
| R2 | Typography & typographic rhythm | 10 |
| R3 | Color system (light, dark, semantic, no-blue) | 12 |
| R4 | Layout, hierarchy, spatial organization, density | 12 |
| R5 | Navigation, IA & discoverability | 12 |
| R6 | Interaction, motion & feedback | 10 |
| R7 | Musicianship fit (playing-while-using) | 12 |
| R8 | Accessibility & ergonomics | 10 |
| R9 | Adaptive/responsive & platform craft | 8 |
| | **Total** | **100** |

**Light/dark protocol:** R1–R4 and R6 are scored separately for light and dark; the category score is the *lower* of the two appearances plus a coherence adjustment of at most +0.25 if the two are recognizably one product with intentionally adapted (not inverted) values. A design beautiful in one appearance only cannot score above 3.0 in those categories. R5, R7, R8, R9 are scored once but must be verified in both appearances; a defect visible in only one appearance still deducts.

**Evidence rules:** shipped/implemented > interactive mockup > static mockup > description. Static mockups cap R6 at 3.5 and R9 at 3.5. Claims without artifacts score as absent. Screenshots must show realistic musical content, not lorem/placeholder data; placeholder content caps R4 at 3.0 for that screen's contribution.

## 2. Grade boundaries and mandatory gates

| Total | Grade | Meaning |
|---:|---|---|
| 90–100 | **A** | Exceptional; award-caliber |
| 85–89.9 | A− | Excellent; near-exceptional |
| 78–84.9 | B | Strong, competent-plus |
| 68–77.9 | C | Competent but unexceptional |
| 55–67.9 | D | Mediocre |
| <55 | F | Deficient |

**A-grade acceptance requires ALL of:** total ≥90; every category ≥4.0; R3, R7, R8 each ≥4.25; light and dark subscores each ≥4.0 in R1–R4; no mandatory-gate failure (below); complete roadmap mapping with no unresolved material requirement hidden behind a generic screen; verified on compact phone and Googlebook-class expanded layout in both appearances.

**Mandatory gates (any failure caps total at 64 regardless of points):**
- G1 Blue present in any app-controlled element, including Material default/dynamic-color leakage, default selection/focus/ripple/link colors, chart palettes.
- G2 Any text/background pair below WCAG AA (4.5:1 body, 3:1 large/UI) in either appearance; notation/fretboard legibility below equivalent contrast.
- G3 Touch targets <48dp on primary practice controls; keyboard-only completion of core journeys impossible; focus indicator invisible in either appearance.
- G4 A roadmap capability with no IA destination, or a destination that is a generic placeholder ("future screen") without specified content, states, and entry/exit.
- G5 Practice interruption defect: modal, navigation, or layout shift that forces the learner to stop playing, put down the guitar, or use two hands for a routine in-practice action (tempo, loop, pause, next).
- G6 Dark or light appearance is a mechanical inversion (same hues, flipped lightness) without intentional rebalancing of contrast, elevation, notation, and fatigue.
- G7 Manipulative engagement: streak punishment, loss-framed notifications, artificial scarcity, error-shaming states.

**Archetype discrimination (the rubric must separate these):**
- *Exceptional A:* ≥90 with gates passed; identity unmistakable in a thumbnail; practice flow invisible.
- *Competent unexceptional:* 68–84; correct, clean, forgettable; identity interchangeable with a generic productivity app.
- *Attractive but unusable:* R1–R3 high, R5/R7/R8 <3; total capped by gates/category floors — beauty cannot compensate.
- *Functional but mediocre aesthetics:* R5/R7/R9 high, R1–R3 <3; cannot reach B.
- *Inaccessible/incomplete:* any G2/G3/G4 failure; capped at 64 however beautiful.

## 3. Anchored scales (0–5 per category; interpolate in 0.25 steps with stated reason)

**R1 Visual identity & distinction (14).** 5: unmistakable identity rooted in music/guitar (not generic dashboard), coherent across every surface incl. empty/error/loading states, award-caliber restraint. 4: distinctive, mostly coherent, minor generic surfaces. 3: pleasant, professional, interchangeable. 2: dated or template-default look. 1: incoherent. 0: no identity. *Deduct:* stock Material appearance −1; decorative elements competing with notation −0.5 each surface; identity collapses in dark/light −1.

**R2 Typography (10).** 5: deliberate type system (serif-led per owner preference or evidence-based departure), musical notation/TAB/chord symbols typographically integrated, rhythm via scale/leading/measure, tabular figures for tempo/timing, legible at arm's length on a music stand. 4: strong system, minor inconsistencies. 3: default sans, adequate hierarchy. 2: hierarchy by size alone, cramped leading. 1: illegible/conflicting. *Deduct:* notation rendered as afterthought font −1; no tabular numerals where timing shown −0.5; line lengths >75ch in reading surfaces −0.5.

**R3 Color system (12).** 5: exact token values for light+dark, intentional (not inverted), semantic states (correct/incorrect/listening/recording/selected/disabled) clear without blue and without color-only encoding, fatigue-aware for long sessions, print/notation contrast preserved. 4: complete tokens, minor semantic ambiguity. 3: palette works, semantics partly color-only. 2: contrast failures or garish accents. 1: default palette. *Gate G1/G2/G6 apply.* Deduct: semantic state distinguishable only by hue −0.75; accent overuse (>~10% of surface) −0.5.

**R4 Layout & hierarchy (12).** 5: composition with clear primary musical object per screen, whitespace as structure, density matched to context (sparse in performance, rich in study), consistent spacing scale, no orphaned controls. 4: strong, occasional crowding. 3: grid-correct, flat hierarchy. 2: cluttered or cavernous. 1: chaotic. *Deduct:* primary musical content not dominant on practice screens −1; inconsistent spacing scale −0.5.

**R5 Navigation & IA (12).** 5: complete roadmap mapping (§Part II) realized; ≤2 taps to Play/practice from anywhere; Today/curriculum/repertoire/progress discoverable without instruction; deep-linkable states; back behavior predictable; expanded layout uses space for parallel context, not enlargement. 4: complete, minor depth issues. 3: main paths clear, future features bolted on. 2: feature pile, hunting required. 1: maze. *Gate G4 applies.*

**R6 Interaction, motion & feedback (10).** 5: feedback immediate and musical (beat, onset, correctness) without visual distraction; motion explains state change, respects reduced-motion; transitions preserve musical continuity (score position, loop); every action acknowledged <100ms perceived. 4: polished, minor gratuitous motion. 3: functional, abrupt. 2: laggy/confusing states. 1: broken affordances. *Deduct:* animation delaying practice control −0.75; no reduced-motion path −0.75.

**R7 Musicianship fit (12).** 5: designed for a learner holding a guitar — one-handed routine controls, glanceable notation/fretboard, seamless explain→demonstrate→perform, beginner confidence and advanced efficiency in same system, cue-withdrawal supported, minimal interruption. 4: strong, occasional two-hand moments. 3: usable at a desk, awkward with instrument. 2: dashboard with guitar words. 1: impedes playing. *Gate G5 applies.* Deduct: routine control requiring precise small-target tap mid-practice −0.5 each.

**R8 Accessibility & ergonomics (10).** 5: WCAG AA+ verified both appearances, TalkBack/keyboard/switch paths complete, left-handed and small-hands adaptation, pain/comfort stop rules in dosing UI, scalable text without layout collapse, color-independent semantics. 4: AA met, minor gaps. 3: basics only. 2: contrast/target failures. 1: exclusionary. *Gates G2/G3 apply.*

**R9 Adaptive & platform craft (8).** 5: intentional layouts for compact/tall/square/foldable/tablet/Googlebook-desktop; design tokens + reusable Compose components; state survives rotation/fold/resize; performance headroom (no jank in score scroll/transport); offline/local-first states designed. 4: strong adaptation, minor breakpoints. 3: responsive scaling. 2: stretched phone UI. 1: broken on some form factor. *Deduct:* phone layout merely enlarged on desktop −1.5.

## 4. Evaluation procedure

1. Reviewer scores independently from artifacts (mockups/prototype/build), both appearances, compact + expanded, before discussion.
2. Every deduction cites category, anchor, screen/state, appearance, form factor. "Feels dated" is not a finding; "R1 −0.5, home, dark, stock Material card elevation/shadow" is.
3. Gate check first; gate failure ends A eligibility regardless of total.
4. Roadmap completeness checked against Part II mapping line by line.
5. Scores reconciled only on evidence; unresolved disagreement recorded with both scores, lower governs acceptance.
6. Re-score after revision on same rubric; rubric itself never revised to facilitate acceptance.

---

# Part II — Roadmap-to-Interface Mapping

## 5. Information architecture (destinations)

Five primary destinations + persistent practice layer. Names are functional placeholders; proposals may rename but must preserve coverage.

- **Today** — daily practice home: planner, Play Now, due reviews, goal, streak-free persistence view.
- **Learn** — curriculum, competency graph, placement, lessons, technique labs, theory/ear/rhythm studies, Style Of.
- **Play** — repertoire, BYO songs, score library/reader, band/accompaniment, improv, performance/recital.
- **Create** — composer, arrangement, projects, export/print.
- **Progress** — evidence, journal, portfolio/capstones, assessments, teacher packet.
- **Practice layer (persistent, not a tab):** transport (play/pause/loop/tempo/count-in), tuner, metronome/groove, listening/recording indicator, cue controls — reachable ≤1 tap from any musical surface, one-handed.
- **Settings/Profile:** instrument profiles, handedness, accessibility, appearance, privacy/data, preferences.

Expanded (tablet/Googlebook): two-pane — primary musical object + contextual rail (Today plan, competency context, score navigation, evidence). Compact: single column, practice layer as bottom bar. Square/foldable: verified breakpoints, no clipped notation.

## 6. Feature mapping (roadmap issue → destination → required states)

| Capability (issue) | Destination | Required interface content/states |
|---|---|---|
| Competency graph, placement, paths, goal (#22) | Learn + Today | Graph/map view with evidence state per node; placement flow (play-based + knowledge); goal picker (6 families); path switcher; prerequisite explanation |
| Today planner, deliberate practice (#23) | Today | Session plan (Learn/Play/Review modes), dose/time picker, one-bottleneck focus, end-on-win state, consent reminders, ≤2 taps to Play |
| Sight-reading + ear-to-guitar (#24) | Learn | Progressive notation drills, ear modes (direction/interval/chord/scale/dictation), cue states, transfer variants |
| Skill evidence, journal, formative assessment (#25) | Progress | Evidence badges by kind (never merged), journal entries, assessment results with provenance, self-check vs verified distinction |
| Lossless score model (#26) | Play/Create (substrate) | Part/voice/measure identity visible in navigation; version/provenance display |
| Engraving, TAB, accessible score nav (#27) | Play (reader) | Staff+TAB synchronized, measure navigation, keyboard/TalkBack score traversal, fingering/stroke marks, zoom/reflow |
| Score import/conversion (#28) | Play + Create | MusicXML/ABC import flow, validation errors, conversion-loss warnings, BYO 60-second card |
| Score library, PD repertoire (#29) | Play | Graded repertoire ladder, provenance/rights labels, offline state, search/filter by level/genre/technique |
| Long-score transport, loops, multivoice (#30) | Play + practice layer | Section loop, tempo ladder, voice mute/solo, count-in, dropout controls |
| Instrument profiles, tunings, capo, handedness (#31) | Settings + tuner | Profile switcher, custom tuning editor, capo/fret-range, left-handed mirroring everywhere incl. fretboard/TAB |
| Phrase-aware fingering, two-hand notation (#32) | Learn/Play reader | Fingering alternatives with rationale, pick ↓/↑ and P/I/M/A, playability warnings |
| Technique labs: fretting/picking/articulation/tone/health (#33) | Learn | Progressive labs, animated demonstrations, comfort/pain stop states, load/dose display |
| Fingerstyle independence, accompaniment technique (#34) | Learn/Play | Independence drills, pattern library, role-based accompaniment practice |
| Listening, feedback, recording (#35) | Practice layer + Progress | Listen/Record states unmistakable, consent/permission flows, abstention ("couldn't distinguish") state, take compare, save/discard/delete, storage/backup exclusion indicators |
| Applied theory, harmony, voice leading (#36) | Learn | Fretboard-integrated theory, chord/scale/harmony explorers, voice-leading visualizations |
| Rhythm/groove lab (#37) | Learn + practice layer | Meter/grouping, metronome, tap timing feedback, groove patterns, Anchor/Follow band modes |
| Improv, accompaniment, ensemble (#38) | Play | Backing/band (Anchor/Follow/dropout/trade-fours), changes-aware improv prompts, role swap, cue controls |
| Genre pathways, repertoire sets, expressive performance (#39) | Learn + Play | Genre lanes, sets, performance/recital mode, expressive rubrics |
| Score/TAB composer (#40) | Create | Editor with safe editing, playback, undo/versioning |
| Composition curriculum (#41) | Create + Learn | Guided motif→piece, prompts, A/B comparison critique |
| Arrangement, playability, provenance (#42) | Create | Arrangement tools, playability checks, derivative provenance labels |
| Projects, versioning, export/print (#43) | Create + Progress | Project library, version history, MusicXML/MIDI/PDF export, print layouts |
| Unified adaptive navigation (#44) | Global | ≤30s to playable, ≤2 taps to Play, friction metrics as design targets |
| Accessibility/ergonomics/responsive controls (#45) | Global | See R8/R9; responsive score/fretboard controls |
| Portfolio, capstones, evaluation (#46) | Progress | Capstone per goal family, recorded evidence, before/after, exportable portfolio |
| Reliability/data preservation gates (#47) | Settings/Progress | Backup/restore, migration states, data export/delete, privacy dashboard |
| Tuner (current) | Practice layer | 6+ tunings, cents gauge, A4 calibration, mic permission states, reference tone |
| Fretboard mastery + SRS (current/M3) | Learn + Today | 4 modes, exact-pitch feedback, due-review queue in Today |
| Style Of (current) | Learn | 26 artist studies, search by genre/technique, original prompts |
| Teacher packet (A-platform design) | Progress | PracticePacket export (PDF/JSON/selected take), structured rubric import, accept/decline suggestion |
| Curriculum 58 lessons (current) | Learn | Lesson sequence, knowledge checks, guided studies, technique preference |

## 7. Unresolved requirements — flagged, not concealed

These have no settled design answer yet; proposals must address or explicitly defer with owner-visible rationale. None may hide behind a generic screen (Gate G4).

1. **Listening abstention UX** — how "couldn't distinguish" teaches rather than frustrates; per-route confidence display without false precision.
2. **Chord/strum verification feedback** — showing pitch-set correctness without claiming string/finger knowledge.
3. **Follow-band state communication** — locked/holding/resync states glanceable mid-play.
4. **Generative/original repertoire labeling** — provenance and quality-review status visible without stigma.
5. **BYO without score** — manual card experience that is positive without reconstructing protected material.
6. **Evidence-kind visual language** — verified/self-checked/artifact/unknown distinguishable at a glance, color-independently, both appearances.
7. **Competency graph at mastery scale** — hundreds of nodes without hairball; goal-family filtering.
8. **Score editor on compact phone** — full composition vs companion editing; what is desktop-first by design.
9. **Camera hand-checks** — not authorized; no UI may presume them.
10. **Cohort/validation surfaces** — consent, study data export; must not leak into ordinary product UI.
11. **Print/PDF appearance** — notation print stylesheet distinct from screen themes; no-blue applies.
12. **Square/foldable notation layout** — staff/TAB stacking rules at unconventional aspect ratios, to be verified with artifacts.

## 8. Token & implementation requirements (Compose)

Design tokens mandatory: color (light/dark/semantic), type scale, spacing, radius, elevation, motion durations/easing, notation metrics. Material3 theme fully overridden — no default blue, no dynamic color. Components: practice transport, score canvas, fretboard, chord diagram, evidence badge, competency node, lesson card, band controls, recording indicator. Performance budget: score scroll/transport at display refresh on Googlebook; no expensive runtime effects in practice layer.

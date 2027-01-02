# Guitar Trainer — Three Redesign Proposals (WS3)

**Constraints honored in all three:** no blue anywhere (verified programmatically: zero hues in the blue band at saturation >0.18 in any mockup file); light and dark separately designed, neither an inversion; compact/tall/square phone, foldable, tablet, Googlebook desktop (expanded layouts add rails and parallel panels, never a stretched phone); one-handed use while holding a guitar; Kotlin/Jetpack Compose feasible with design tokens, no proprietary assets, no expensive runtime effects. Roadmap basis: revised issues #18–#47 (competency graph, Today planner, listening/recording #35, score model/library, technique labs, groove/improv/genre, composer/arranger, portfolio/capstones, accessibility) plus Play/Learn/Review.

**Mockups:** [proposal-1.html](mockups/proposal-1.html) · [proposal-2.html](mockups/proposal-2.html) · [proposal-3.html](mockups/proposal-3.html) — each self-contained, showing home/practice, curriculum, guided practice, fretboard, notation/sight-reading, performance/accompaniment, progress/review in light compact, dark compact, and expanded light+dark, with realistic musical content.

**Self-assessment rubric used (demanding, 100 pts):** visual identity & hierarchy 15 · typography 10 · color (light+dark independently) 15 · IA/navigation & roadmap coverage 15 · musician-in-hand usability 15 · accessibility 10 · responsive/adaptive 10 · motion/feedback 5 · Compose feasibility/tokens 5. A = 90+ with no category below 70% of its weight. Scores below are honest self-assessments of *proposals*, not shipped product; none claims an A yet.

---

## Proposal 1 — "Score & Study": the practice book, beautifully kept

**Philosophy.** Guitar Trainer as a beautifully produced practice book that happens to listen. Editorial, calm, literate. This proposal takes the owner's white/black + serif preference most seriously and builds the identity on it: paper, ink, vermilion rubrication (the red of manuscript initials), gold for chord tones. **Emotional quality:** confidence, seriousness, quiet pride — a book you'd keep. **Research rationale:** editorial/reading products win on hierarchy, typographic rhythm and restraint; notation is already a printed-page medium, so the chrome should rhyme with the score rather than fight it.

**Color — light:** bg `#FAF7F0`, surface `#FFFFFF`, surface2 `#F1EBDD`, ink `#171410`, muted `#6B6252`, accent vermilion `#B33A1F`, accent2 gold `#8A6D1F`, line `#DDD3BE`, good `#4A6B2A`, warn `#9A6B12`, bad `#A12618`. **Dark (ink-black study, not inverted paper):** bg `#14110D`, surface `#1E1A14`, surface2 `#292219`, ink parchment `#F3EAD8`, muted `#B8A98E`, accent `#E07A4A`, accent2 `#D9B45C`, line `#3D3426`, good `#9DBE6B`, warn `#E0B45C`, bad `#E07A5F`. Semantic states never depend on blue; selection = vermilion + weight + underline.

**Typography.** Display/text serif: **Fraunces** (SIL OFL, variable, bundled) for titles and numerals; **Source Serif 4** (OFL) for lesson prose; **Inter** (OFL) only for dense UI labels, tuner readouts, tables. Notation glyphs from a SMuFL font (Bravura, OFL) in production. Serif carries identity; sans carries data.

**Layout/hierarchy.** 8pt grid, generous margins (20dp compact, 32dp expanded), hairline rules instead of heavy cards, chapter-like section heads with eyebrow labels. Density is low by design; depth via progressive disclosure ("show the theory", "show evidence").

**Navigation/IA.** Five destinations: **Today** (planner + Play), **Curriculum** (competency graph as chapters/stages), **Play** (band, repertoire, improv), **Library** (scores, BYO songs, style studies, composer projects), **Portfolio** (evidence, takes, capstones, journal). Tuner is a persistent header action, never buried. Expanded: left chapter rail + center page + right competency/evidence rail.

**Components/iconography/motion.** Ruled-list lessons with numbered medallions; evidence pills labeled by kind (measured/self-checked/human); fretboard as printed diagram with vermilion roots, gold chord tones, hollow green open strings; staff on white/parchment card in both modes for legibility. Icons: thin-line, engraved feel, custom-drawn set (no stock icon font identity). Motion: page-turn-like fades/slides ≤250ms, cue-withdrawal dimming, listening pulse; reduced-motion honored.

**Accessibility.** Ink-on-paper contrast ≥7:1 body text both modes; 48dp targets; TalkBack order follows reading order; notation always paired with note-name/TAB alternatives; left-handed fretboard mirror; color never sole carrier (shape/weight/label redundancies).

**Responsive.** Compact: single column, bottom tabs, primary action in thumb arc. Square/tall: same column, session card pinned. Foldable open/tablet: two columns (page + evidence). Googlebook: three rails, keyboard shortcuts (space = play/pause, L = listen toggle, ⌘K search), pointer hover states.

**Feature mapping.** Today planner/placement → Today; competency graph → Curriculum chapters; listening/recording → guided-practice pages with visible listening state; score model/library/import → Library with engraving view; technique labs → Curriculum stage pages with slow/step demos; groove/improv/genre → Play; composer/arranger → Library Studio section; portfolio/capstones/teacher packet → Portfolio; tuner → header; settings/accessibility → Portfolio-adjacent profile. Nothing roadmap-sized is hidden behind a generic "future" screen.

**Journeys.** *Beginner:* placement → Today → 18-min session → celebration run → portfolio take. *Returning player:* ⌘K "Wildwood" → Play → follow band → dropout bars → save take. *Advanced:* Library → score → arrangement check → composer → export.

**Implementation challenges.** Serif at small sizes (mitigate: sans for <13sp UI); Bravura notation rendering in Compose Canvas; hairline rules on low-DPI; keeping editorial calm from reading as "empty" to younger users.

**Strengths/weaknesses.** Strongest identity, best notation legibility, honors owner preference, ages well. Weakest: least "fun" at first glance; performance mode needs energy the book metaphor must borrow carefully; dense data (competency graph) strains the page metaphor.

**Self-assessment: 84/100** (identity 14/15, type 9/10, color 13/15, IA 13/15, in-hand 12/15, a11y 9/10, responsive 8/10, motion 3/5, feasibility 3/5→ tokens clean, notation font work real). Not an A: motion/feedback and performance energy underdeveloped.

---

## Proposal 2 — "Rehearsal Room": made to be played, not browsed

**Philosophy.** The app as a rehearsal room at golden hour: warm amber light, big controls, music first, menus last. Interaction philosophy is *performance-first*: Play is the home screen's center of gravity, Learn and Review orbit it. Departs from owner serif preference deliberately — rationale: this direction's job is energy and one-handed speed while holding a guitar; a grotesque sans at large sizes reads faster at arm's length on a music stand. Serif survives only in song titles/lyrics. **Emotional quality:** warmth, momentum, "one more run-through."

**Color — light (daylight rehearsal):** bg `#FFF6E8`, surface `#FFFFFF`, surface2 `#FFE9C7`, ink `#221407`, muted `#7A5C3D`, accent burnt orange `#C2510A`, accent2 `#7A4A12`, line `#EAD3AE`, good `#4F7A1E`, warn `#A66A08`, bad `#B02A18`. **Dark (evening stage, primary-feeling):** bg `#171008`, surface `#241708`, surface2 `#33200C`, ink `#FFEFD2`, muted `#C9A87A`, accent amber `#F59A23`, accent2 `#FFC65C`, line `#4A3319`, good `#A8C65C`, warn `#F2C14E`, bad `#F07A5A`.

**Typography.** **Archivo** (OFL, variable width/weight) for everything UI; **Fraunces** italic for song titles only. Numerals tabular for tempo/cents.

**Layout/hierarchy.** Big-type hierarchy (30–56sp titles), chunky rounded cards (18dp radius), one dominant action per screen, thumb-arc primary button, minimal chrome during performance (screen can go near-dark with chord cues only).

**Navigation/IA.** **Play / Learn / Review / Songs / Me** — the Play-Learn-Review loop is literally the tab bar. Play = band, improv, repertoire performance; Learn = curriculum + technique labs; Review = SRS, ear, fretboard drills; Songs = library/BYO/composer; Me = portfolio, goals, settings. Tuner: long-press Play or header chip. Expanded: Play becomes a stage view (chord chart center, band controls right, notation left).

**Components/iconography/motion.** Oversized transport controls, waveform listening indicator, dropout-bar countdown ring, cue-withdrawal fade; filled, friendly icon set with musical glyphs; motion is rhythmic — transitions land on beat subdivisions where a tempo is active, count-in animations, celebratory but brief run-through completion. Reduced-motion and "calm mode" provided.

**Accessibility.** Amber-on-charcoal and ink-on-cream both ≥7:1 for body; targets 56dp for performance controls; voice/switch access for transport; listening state conveyed by icon+text+shape, not color alone; photosensitivity-safe (no strobing pulses).

**Responsive.** Compact: bottom tabs, giant start button. Square: transport pinned bottom. Foldable: half-open = music-stand mode (chart top, controls bottom). Tablet/Googlebook: stage layout with side panels; keyboard transport (space, arrows for section cue).

**Feature mapping.** Band/improv/genre → Play; curriculum/technique/theory → Learn; SRS/ear/fretboard/sight-reading drills → Review; score library/import/composer/arranger/style studies → Songs; competency/portfolio/journal/teacher packet → Me; placement → onboarding + Me; tuner → header/long-press. Roadmap coverage complete, organized by *what the learner is doing* rather than content type.

**Journeys.** *Beginner:* open → Play → week-one song with band → Learn suggests one fix → back to Play. *Intermediate:* Review due items → Songs BYO chart → Play follow band. *Advanced:* Play trade-fours → Songs arrangement → Me capstone export.

**Implementation challenges.** Beat-synced motion timing in Compose; amber palette discipline (must not drift into warning-yellow semantics); big-type layouts with long lesson text; dark-primary feel must not make light mode feel secondary — daylight palette needs equal craft.

**Strengths/weaknesses.** Best in-hand usability and fun/payoff signaling; IA matches the learning loop; most distinctive vs competitors. Weakest: editorial depth (theory, notation study) feels less at home; risk of "gamey" if motion/celebration overdone; departs from owner typography preference.

**Self-assessment: 83/100** (identity 13/15, type 8/10, color 13/15, IA 14/15, in-hand 14/15, a11y 8/10, responsive 9/10, motion 4/5, feasibility 3/5 — beat-motion cost). Not an A: study/notation depth and light-mode parity need proof.

---

## Proposal 3 — "Luthier's Bench": tools laid out where your hands expect them

**Philosophy.** The app as a craftsman's bench: bone, walnut, olive, rust; every tool visible, spatial, and in its place. IA is *workspace*-based rather than feed- or chapter-based: you go to the Bench (today), the Fretboard (instrument), Scores (reading), Studio (creating), Journal (evidence). Best suited to the full roadmap's breadth — composer, arranger, technique labs, instrument profiles all read as bench tools. **Emotional quality:** craft, mastery, tactile calm. Serif display + sans UI splits the owner preference difference with rationale: serif for craft identity, sans for tool labels.

**Color — light (bone & daylight):** bg `#F4EFE3`, surface `#FCF9F1`, surface2 `#E7DCC4`, ink `#241C10`, muted `#71624A`, accent olive `#5C6B2F`, accent2 rust `#A0521F`, line `#D8C9A8`, good `#55702A`, warn `#96690F`, bad `#9E2F1B`. **Dark (walnut bench at night):** bg `#191410`, surface `#241C14`, surface2 `#302619`, ink `#EFE3CC`, muted `#B3A184`, accent `#A9BC6B`, accent2 `#D98E4A`, line `#443722`, good `#A9BC6B`, warn `#DDB45E`, bad `#DE7A5C`.

**Typography.** **Fraunces** (OFL) display; **Inter** (OFL) UI; tabular numerals; Bravura (OFL) notation. All bundled, no proprietary faces.

**Layout/hierarchy.** Tool-grid home with persistent instrument strip (tuning, capo, profile, handedness always visible); panels with 10dp radius and visible edges like bench trays; spatial consistency — the fretboard, transport and listening controls never move between screens.

**Navigation/IA.** **Bench / Fretboard / Scores / Studio / Journal.** Bench = Today planner + Play session; Fretboard = interactive neck, chords/scales/harmony, technique labs; Scores = notation, sight-reading, library, import; Studio = band, improv, composer, arranger, genre pathways; Journal = competency, SRS review queue, portfolio, takes, teacher packet. Expanded: bench becomes a true multi-panel workspace (score + fretboard + evidence simultaneously).

**Components/iconography/motion.** Instrument-profile strip, tray panels, engraved tool icons, fretboard as the hero component with position markers and string gauges; motion is mechanical and precise — slides like drawers, detents on sliders, no bounce. Haptics (where available) for beat and correct-answer confirmation, always optional.

**Accessibility.** Olive/rust semantics paired with icons/labels (olive vs rust is colorblind-risky alone — never sole carrier); contrast ≥7:1 body; full keyboard traversal of panels; fretboard operable by keyboard/switch with spoken note names; reduced motion = instant panel swaps.

**Responsive.** Compact: single tray stack, instrument strip collapses to chip. Foldable: two trays side by side. Tablet/Googlebook: three-panel bench, drag-to-arrange panels persisted per workspace, pointer + keyboard first-class.

**Feature mapping.** Planner/placement/session → Bench; fretboard/chords/scales/harmony/technique/fingerstyle/instrument profiles → Fretboard; notation/sight-reading/library/import/style studies → Scores; band/improv/genre/composer/arranger/recording → Studio; competency/SRS/ear-review/portfolio/capstones/journal → Journal; tuner → instrument strip everywhere. Most complete mapping of the three for advanced/mastery tiers.

**Journeys.** *Beginner:* Bench session → Fretboard chord shapes → Studio first song. *Intermediate:* Scores import BYO → Fretboard fingering check → Studio band. *Advanced:* Studio arrangement → Journal capstone evidence → teacher packet export.

**Implementation challenges.** Panel system complexity in Compose (adaptive layouts, persisted arrangements); spatial consistency discipline across 30+ roadmap features; olive/rust semantic confusion; bench metaphor could intimidate absolute beginners without a guided first-run.

**Strengths/weaknesses.** Best roadmap breadth and advanced-player efficiency; distinctive craft identity; expanded layouts are genuinely native. Weakest: beginner warmth/onboarding; most engineering surface; identity depends on execution quality of custom components.

**Self-assessment: 82/100** (identity 13/15, type 8/10, color 12/15, IA 14/15, in-hand 12/15, a11y 8/10, responsive 9/10, motion 3/5, feasibility 3/5). Not an A: beginner emotional on-ramp and color-semantics risk unresolved.

---

## Comparative note

The three differ in identity (book / rehearsal room / bench), IA (chapters / activity loop / workspaces), and interaction philosophy (read-and-practice / play-first / tool-spatial). A plausible A-grade synthesis — for adversarial review to test, not assumed here — is Proposal 1's editorial identity and notation craft, Proposal 2's Play-first loop and in-hand performance design, and Proposal 3's workspace breadth for advanced tiers, under one token system. Each proposal alone scores 82–84: strong, none yet A. The gaps are named per proposal so review can attack them concretely.

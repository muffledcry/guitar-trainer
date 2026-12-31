# Today Practice Planner — A0 Design Brief (Issue #23 / PR #52)

## 1. Purpose
Help the learner immediately answer **what to play, why now, how to play it, how long, and whether they are improving** — with real playable music within two taps, honest metrics, and durable local-first recovery.

## 2. Visual Direction (Zero-Blue Warm Acoustic Studio)
- Grounded in `Color.kt`, `Type.kt`, `Theme.kt`, and `DesignTokens.kt` (`StudioSpacing` 4/8/12/16/24/32dp).
- **Light**: Parchment `#FBF7F0`, warm paper surfaces, Espresso `#211A14`, Copper `#B5451B` primary, Amber `#8A5D19` secondary, Moss `#3D693E` positive.
- **Dark**: Studio charcoal `#171310`, readable warm text `#EDE2D6`, soft Copper `#FFB596`, Amber `#F2C078`, Sage `#A5D1A4`.
- **High Contrast**: Selectable, persistent user preference (`SharedPreferences`) using `HighContrastLightGuitarColorScheme` / `HighContrastDarkGuitarColorScheme`.
- **Zero blue** anywhere inside app surfaces, indicators, focus rings, or charts.
- **Non-color state cues**: Semantic status banners always pair icon/prefix (`✓`, `!`, `×`, `•`) with text; active beat/step uses border + bold label + indicator.

## 3. Adaptive Navigation & Layout Architecture
- **Compact (`< 600dp`, phones & folded foldables)**:
  - Fixed 5-item bottom `NavigationBar`: `Today`, `Explore`, `Lessons`, `Sheet`, `Drill` (all clearly visible, zero horizontal scrolling, every target `>= 48dp`).
  - `Tuner` and `Chords` remain 1 tap away via `InstrumentContextHeader` / `TopActionBar` / `Explore` mode switch.
  - Single-column vertical flow with `16dp` edge margins and `>= 48dp` interactive targets.
- **Intermediate (`600–839dp`, portrait tablets & square windows)**:
  - Persistent `NavigationRail` with all 7 destinations visible.
  - Responsive stacked cards with readable line lengths.
- **Expanded (`>= 840dp`, landscape tablets, unfolded foldables, desktop & Googlebook OS)**:
  - Persistent `NavigationRail` + **two-column studio layout** on `Today`:
    - **Left column (focus & play)**: `InstrumentContextHeader`, Hero `Play Now` + embedded live starter-task transport (`Count-in`, `Loop`, `Hide hints`, `Free Explore / Guided / Perform` mode chips, Backing/Guide/Click mix), and Deliberate Practice Tempo Ladder.
    - **Right column (plan & library)**: Evidence-driven recommendation rationale, Honest Active/Review/Ear/Reading/Reflection metrics, Editable Session Plan (reorder/skip/complete/resume, reflection note), 6 Original Playable Starter Tasks, and Private Local Song Cards.
- **Launch default**: `Explore` remains default launch tab until owner approves promoting `Today`.

## 4. States & Recovery
- **Proposed vs Active vs Paused vs Completed vs Discarded** session lifecycle.
- **Process-recreation recovery**: Restores interrupted session metadata, elapsed time, reflection note, and step states **without** auto-starting audible playback.
- **No-mic path**: All 6 starter tasks, count-in, backing, and deliberate practice work fully without microphone access; self-check evidence is labeled explicitly as self-check.
- **Empty/Error**: Helpful neutral empty state for private song cards; explicit inline validation for empty song title or invalid BPM.

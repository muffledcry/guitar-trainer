# Changelog

All notable changes to **Guitar Trainer** (`com.muffledcry.guitartrainer`) are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and versions align with Android `versionName` / `versionCode`.

## [Unreleased]

Tracking under **Milestone 4** (`v1.4.0 — Learning Path & Daily Practice`, umbrella [#16](https://github.com/muffledcry/guitar-trainer/issues/16)) and completed **Milestone 3** (`v1.3.0 — Spaced Repetition, Hardening & Docs`, umbrella [#4](https://github.com/muffledcry/guitar-trainer/issues/4)):

### Added
- **A0 visual foundation & Today practice planner** — [#23](https://github.com/muffledcry/guitar-trainer/issues/23):
  - Shared `StudioSpacing` tokens, high-contrast zero-blue light/dark palettes in `Color.kt`/`Theme.kt`, and reusable `InstrumentContextHeader`, `StudioTaskCard`, `StudioStatusBanner`, and `StudioPrimaryAction` components.
  - Pure Kotlin `TodayPracticePlanner` with exact 3/5/15/30/45-minute and proportional custom allocations, 6 original rights-cleared starter Play tasks across Free Explore / Guided / Perform modes, tempo ladder (`50% → 100%`), adaptive clean-repetition rubric, editable session plan (reorder/skip/complete/resume, active vs review summary), and local-only `PersonalSongCard` metadata flow.
  - Added `Today` destination in `NavigationRail` / `NavigationBar` keeping all existing destinations reachable (`Explore` remains default launch screen pending owner sign-off).
- **Persistent spaced repetition for Fretboard Mastery** — [#10](https://github.com/muffledcry/guitar-trainer/issues/10): SM-2 style per-pitch review scheduling persisted in Room (`spaced_repetition` table via non-destructive `MIGRATION_1_2`), keyed by tuning, fret range, and mastery mode, with active-scope due counts shown in `FretboardMasteryPanel` and legacy v1 JSON snapshot compatibility.
- **Transactional JSON progress import merge & deduplication** — [#11](https://github.com/muffledcry/guitar-trainer/issues/11): Added `ProgressSnapshotMerger` with schema/range validation, 2 MiB import bounds in `MainActivity`, Room `withTransaction` atomic writes, best-score/completion lesson merging, practice-log deduplication, spaced-repetition conflict resolution, explicit merge/error status messages, and BOM/oversize sheet parser tests.
- **Lint cleanup & MainActivity / printer / foldable a11y tests** — [#12](https://github.com/muffledcry/guitar-trainer/issues/12): Resolved the remaining `ObsoleteSdkInt` resource warning by moving adaptive icons from `mipmap-anydpi-v26/` to `mipmap-anydpi/` (leaving 0 code/resource warnings; dependency catalog advisories remain intentionally pinned to Gradle `8.11.1` / Kotlin `2.1.20` / SDK 35). Added `MainActivityAndPrinterTest` (`onProvideKeyboardShortcuts`, `PracticeSheetPrinter` PDF output & cancellation) and a foldable `w700dp-h840dp` accessibility/48dp test in `AdaptiveDesktopUiTest`.
- **Standalone Rhythm & Metronome Drill** — [#13](https://github.com/muffledcry/guitar-trainer/issues/13): Added `RhythmTrainer` domain engine and `RhythmDrillPanel` under `Drill → Rhythm` with written meter denominators (`4/4`, `3/4`, `5/4`, compound `6/8` with 3+3 grouping and `♩`/`♩.` tempo unit toggle, odd `7/8` with `2+2+3` / `2+3+2` / `3+2+2` grouping), monotonic nanosecond absolute-deadline scheduling with no catch-up bursts, dedicated short bounded acoustic click synthesis, single consistent session controller (clean downbeat restart on live setting changes, reset/stale-anchor safety), adaptive `FlowRow` beat indicators with border+dot accent cues for narrow screens, Tap Tempo, and honest scheduled-pulse Tap timing feedback.
- **Spaced repetition & import hardening follow-up** — [#10](https://github.com/muffledcry/guitar-trainer/issues/10), [#11](https://github.com/muffledcry/guitar-trainer/issues/11): Added strict snapshot invariant validation for `SpacedRepetitionEntity` (scope key format, bounds, streak `<=` correct, interval `<= 180`, ease `1.3..3.0`, due `>=` lastReviewed) and overflow-safe saturating `Long` arithmetic in `SpacedRepetitionScheduler`.
- **Printer cancellation & docs reconciliation** — [#9](https://github.com/muffledcry/guitar-trainer/issues/9), [#12](https://github.com/muffledcry/guitar-trainer/issues/12): Added `CancellationSignal` checks in `PracticeSheetPrinter.onWrite` and updated `AGENTS.md` to reflect Room schema `version = 2`.

## [1.3.0] — 2026-12-30 (`versionCode 4`)

Merged via [PR #1](https://github.com/muffledcry/guitar-trainer/pull/1) (consolidated with `v1.2.0`; merge commit `8e1b1fe`).

### Added
- **58 graduated lessons** preserving all 24 original lesson completion IDs, each with explicit tuning, guided exercise, tempo slider, timed staff/fretboard display, and **Plectrum (`↓`/`↑`) / Fingerstyle (`P/I/M/A`)** notation.
- **On-device Guitar Tuner** (`Tuner` tab) with 6 tuning presets (`Standard`, `Drop D`, `DADGAD`, `Half-step down`, `Open G`, `Open D`), automatic or manual string targeting, `−50¢..+50¢` gauge, `A4` calibration (`440 Hz`), and reference tone playback. Microphone audio is processed on-device only and never saved or transmitted.
- **Polyphonic MusicXML & ABC score engine** preserving concurrent voices, bracketed chords, rests, dotted values, ties, fractional rhythms, and tempo changes, with simultaneous-attack playback and `SheetStaffCanvas` rendering.
- **26 searchable Style Of guitarist studies** across classical, flamenco, blues, jazz, country, fingerstyle, bluegrass, rock, and metal with original practice prompts.
- **Expanded Ear Training** with pitch direction (higher/lower/same), interval, scale, and chord-quality modes across three difficulty levels.

### Fixed
- Explicit lesson tuning resets reliably when loading lessons into the workbench (preventing prior alternate tuning leaks).
- Replaced literal UTF-8 BOM in `SheetMusicEngine.kt:172` with escaped `'\uFEFF'` (`943ccd4`), fixing the `ByteOrderMark` Android Lint error.
- Added 2M-character sheet import limit and DTD-safe XML parsing.

### Verified
- `:app:testDebugUnitTest`: **74/74 passed** across 14 suites.
- `:app:lintDebug`: **0 errors**, 43 warnings.
- `:app:assembleDebug` (`11 MB`), `:app:assembleRelease` (`1.5 MB`, R8), `:app:bundleRelease` (`3.6 MB`) — all passed.
- Live Googlebook `app_debug` walkthrough passed; Room v1 progress (`1 / 58 Completed`) survived the upgrade.

## [1.2.0] — 2026-12-30 (`versionCode 3`)

Tracked under **Milestone 2** (closed; umbrella [#3](https://github.com/muffledcry/guitar-trainer/issues/3), sub-issues [#5](https://github.com/muffledcry/guitar-trainer/issues/5)–[#8](https://github.com/muffledcry/guitar-trainer/issues/8)), originally staged at `844adc8` inside PR #1.

### Added
- **Drill → Fretboard Mastery**: four exact-pitch modes (Staff → fret, Note name → fret, Fret → note name, Staff → note name) with configurable tuning, key, fret range, strings, natural/chromatic pool, round length, adaptive within-round review, reveal/skip, and one-use scoring logged once per completed round.
- Expanded tuning presets: **Half-step down**, **Open G**, and **Open D**.
- Keyboard-friendly string and fret selectors for mastery rounds.

### Fixed
- Removed answer leakage in legacy Sight-Reading before submission (no note-name caption, selected-pitch strip, unison list, or staff reveal).
- Exact chord pitch-class verification across all 6 advertised tunings with bounded hand span.
- Diatonic key-signature spelling (including `E#` in F# major and explicit natural cancellation).
- Complete ascending ear-training scales distinguishing Major vs Mixolydian.
- Shared staff rendering/hit-testing geometry and sheet tuning isolation from global Explore tuning.
- Guarded against incomplete or duplicate lesson quiz submissions.

## [1.1.0] — 2026-12-28 (`versionCode 2`)

Tracked under **Milestone 1** (closed; umbrella [#2](https://github.com/muffledcry/guitar-trainer/issues/2), baseline commit `2782012`).

### Added
- **Zero-blue warm acoustic palette** (terracotta copper, amber gold, sage olive, warm parchment light, espresso charcoal dark), replacing dynamic wallpaper colors.
- Expanded curriculum from **14 → 24 lessons** (Beginner to Mastery).
- **Style Of** guitarist profiles (Jonny Greenwood, Khn de Poitrine / Angine de Poitrine, The Edge, Ani DiFranco, Jimi Hendrix, Nile Rodgers, Robert Fripp, Joni Mitchell) and **Phrygian Dominant** scale.
- **Ear Training** (Identify Chord & Identify Scale/Melody).
- **Sheet Music Practice** tab with ABC/MusicXML import, 6 public-domain scores, tempo slider (`30–180 BPM` + `0.5×`/`0.75×`/`1×`), and loop/step playback.
- Lightweight custom vector icons (`GuitarIcons.kt`), reducing debug APK size from **18 MB → 11 MB (−39%)**.
- Enabled R8 minification and resource shrinking for `release` builds.

## [1.0.0] — 2026-12-28 (`versionCode 1`)

Initial Googlebook/Android build (`com.muffledcry.guitartrainer`).

### Added
- Interactive 15-fret guitar fretboard with note, degree, interval, and finger labels, zoom/scroll gestures, and horizontal scrollbar.
- Synchronized 8vb treble musical staff with key signatures, accidentals, ledger lines, and unison highlighting.
- 12 keys, 11 scales/modes, 5 CAGED positions, 7 3-Notes-Per-String patterns, 11 chord qualities, and 8 transposable progressions.
- 14 beginner-to-mastery lessons with Room v1 persistence and SAF JSON export/import.
- Pure Kotlin Karplus-Strong plucked acoustic guitar synthesizer.
- Adaptive desktop UI (`NavigationRail` + resizable split panes at `>= 600dp`, bottom `NavigationBar` at `< 600dp`), keyboard shortcuts (`Ctrl+R`, `Ctrl+P`, `F1`, `Esc`), PDF practice sheet printing, and multi-window support.

# Guitar Trainer

A Kotlin/Jetpack Compose instrument-learning app for Android and ChromeOS/Googlebook, based on Antigravity's v1.1.0 implementation.

Explore scales and chord voicings, practice progressions, follow the lesson curriculum and artist-style theory profiles, import or practice existing sheet music, and train your ear. The application preserves the warm-neutral desktop-adaptive interface and existing local Room progress.

## v1.2.0 development candidate

Open **Drill → Fretboard Mastery** to learn exact sounding pitches through four modes:

- Staff → fretboard
- Note name → fretboard
- Fretboard → note name
- Staff → note name

Configure the tuning, notation key, fret range, strings, natural/chromatic pitch pool, round length, and adaptive review. All equivalent **same-octave** positions in the chosen range are accepted; wrong octaves are incorrect. Answer once, reveal if needed, and advance. Scores, streaks, weak pitches, and the correct locations are shown after answering. Completed rounds are recorded in the existing local practice history. Adaptive weighting is within-round, not calendar-based spaced repetition.

This increment also removes answer leakage in legacy sight-reading, uses complete scale exercises in ear training, corrects key-aware note spelling and exact chord pitch classes across six tunings, synchronizes sheet fretboard interaction with the selected piece's tuning, and improves staff positioning/hit testing.

See [development findings and verification](docs/v1.2.0-development.md) and [the local Antigravity test/build handoff](docs/ANTIGRAVITY_HANDOFF.md).

## Build

Use the existing Android SDK 35 and a supported installed JDK (17 or 21), then:

```sh
./gradlew --no-daemon --no-configuration-cache :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The optional local Antigravity bridge is discovered only if present, or set with `-PantigravityBridgeAar=/absolute/path/to/antigravity-bridge.aar`. A standard checkout does not need that AAR. No signing keys or Android SDK installation are included in the repository.

## Architecture

- `domain/`: theory, scales, chords, progression/curriculum, existing sheet and ear-training exercises, exact-pitch mastery engine.
- `viewmodel/`: screen state, independent practice rounds, playback and progress-record coordination.
- `ui/`: reusable staff/fretboard components, desktop-adaptive Compose workspaces.
- `data/`: existing Room schema and local repository.
- `audio/`: existing guitar synthesis and audio player.

This is a development checkpoint, not a signed release or a completed physical-device qualification.

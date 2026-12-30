# Guitar Trainer

A Kotlin/Jetpack Compose instrument-learning app for Android and ChromeOS/Googlebook, based on Antigravity's v1.1.0 implementation.

Explore scales and chord voicings, practice progressions, follow the lesson curriculum and artist-style theory profiles, import or practice existing sheet music, and train your ear. The application preserves the warm-neutral desktop-adaptive interface and existing local Room progress.

## v1.3.0 development candidate

- **Lessons:** 58 progressively ordered lessons (all 24 original progress IDs preserved) covering guitar setup, reading, rhythm, left/right-hand skills, ear training, harmony, repertoire preparation and integrated practice. Every lesson includes an original guided study, explicit tuning, practice tempo, a timed staff/fretboard display, and a knowledge check. Pick users see down/up strokes; fingerstyle users see P/I/M/A assignments. The selected technique is retained locally across launches. Knowledge checks require 80% to mark a lesson complete; prior completion records remain unchanged.
- **Tuner:** select one of six guitar tunings, tune by microphone (automatic or manually selected string) with cents feedback, adjust A4 calibration, or hear a reference tone. The microphone is enabled only on request while the tuner is active and the app is foregrounded. Sound samples are not saved or transmitted.
- **Score practice:** MusicXML partwise and ABC import now preserve timed polyphony, written rests, dotted values, ties, fractional rhythms, and supported tempo changes. Sounded score pitches remain invariant when refingering in another tuning. The score canvas draws rhythmic noteheads, flags/dots, held voices and chord stacks; play-along synthesizes concurrent attacks and independent note lengths. Suggested sheet finger/stroke marks are practice guidance, not source-author fingerings.
- **Ear training:** pitch direction, intervals, scale identification and chord quality at three difficulty levels; lessons open the appropriate scoped practice. Sight-reading lessons select their own tuning, key and progressive fret range.
- **Style Of:** 26 searchable guitarist studies across classical, flamenco, blues, jazz, country, fingerstyle, bluegrass, rock and metal. Profiles describe technique and musical concepts; the practice prompts are original and not recordings or song transcriptions.

Supported score formats: uncompressed MusicXML (selected part, including concurrent voices) and ABC (bracketed chords, one voice). Repeat signs are read once in written order; unsupported grace/percussion material is reported. Quoted ABC chord names are labels; bracketed notes such as `[CEG]` play together. Compressed MXL, PDFs/images, audio transcription, and fully engraved score editing are not supported. Scores with notes that cannot fit the selected guitar tuning retain the exact audible pitches and explicitly show unavailable positions. The app does not assess a player's physical picking, fingering or performance accuracy.

See [v1.3.0 development notes](docs/v1.3.0-development.md) and [Antigravity handoff](docs/ANTIGRAVITY_HANDOFF.md).

## v1.2.0 (preserved foundation)

Open **Drill → Fretboard Mastery** to learn exact sounding pitches through four modes:

- Staff → fretboard
- Note name → fretboard
- Fretboard → note name
- Staff → note name

Configure the tuning, notation key, fret range, strings, natural/chromatic pitch pool, round length, and adaptive review. All equivalent **same-octave** positions in the chosen range are accepted; wrong octaves are incorrect. Answer once, reveal if needed, and advance. Scores, streaks, weak pitches, and the correct locations are shown after answering. Completed rounds are recorded in the existing local practice history. Adaptive weighting is within-round, not calendar-based spaced repetition.

This increment also removes answer leakage in legacy sight-reading, uses complete scale exercises in ear training, corrects key-aware note spelling and exact chord pitch classes across six tunings, synchronizes sheet fretboard interaction with the selected piece's tuning, and improves staff positioning/hit testing.

See [the earlier development findings and verification](docs/v1.2.0-development.md).

## Build

Use the existing Android SDK 35 and a supported installed JDK (17 or 21), then:

```sh
./gradlew --no-daemon --no-configuration-cache :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

The optional local Antigravity bridge is discovered only if present, or set with `-PantigravityBridgeAar=/absolute/path/to/antigravity-bridge.aar`. A standard checkout does not need that AAR. No signing keys or Android SDK installation are included in the repository.

## Architecture

- `domain/`: theory, scales, chords, progression/curriculum, timed sheet parser and pitch/fingering assignment, ear-training exercises, tuner and exact-pitch mastery engine.
- `viewmodel/`: screen state, independent practice rounds, playback and progress-record coordination.
- `ui/`: reusable staff/fretboard components, desktop-adaptive Compose workspaces.
- `data/`: existing Room schema and local repository.
- `audio/`: guitar synthesis and timed score player; tuner microphone and reference tone controller.

This is a development checkpoint, not a signed release or a completed physical-device qualification.

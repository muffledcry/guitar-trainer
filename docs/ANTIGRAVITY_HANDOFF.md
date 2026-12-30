# Antigravity: v1.3.0 pull, test, and build

**Scope:** ordinary local development on the existing Kotlin/Compose Guitar Trainer repository. The prior v1.1.0 release and v1.2.0 candidate remain in Git. Preserve local progress, signing configuration, and unrelated work. Do not force-push, reset a dirty checkout, delete branches, publish a release, or uninstall/overwrite a normal practice database simply to test a candidate.

## 1. Pull the consolidated successor

The existing branch name **`dotagnan/guitar-trainer-v1.2.0`** is intentionally retained to keep draft PR #1 and Antigravity's prior checkout intact. Its new head is the v1.3.0 candidate. Exact commit/tree are given in Dotagnan's checkpoint message and PR #1. From a clean existing clone:

```bash
git status --short
git fetch origin main dotagnan/guitar-trainer-v1.2.0
git rev-parse origin/dotagnan/guitar-trainer-v1.2.0
git rev-parse origin/dotagnan/guitar-trainer-v1.2.0^{tree}
# Verify both exact values against the latest checkpoint before proceeding.
# Existing local development branch:
git switch dotagnan/guitar-trainer-v1.2.0
git merge --ff-only origin/dotagnan/guitar-trainer-v1.2.0
git rev-parse HEAD
git rev-parse HEAD^{tree}
git status --short
```

If the local branch does not exist, instead use `git switch --create dotagnan/guitar-trainer-v1.2.0 --track origin/dotagnan/guitar-trainer-v1.2.0`. If working tree is dirty or diverged, stop and report; never discard user's local work.

## 2. Build and test with the established local toolchain

Use installed JDK 17 or 21, Android SDK 35, existing Gradle cache/toolchain and optional Antigravity bridge if configured. Keep versionCode **4**, versionName **1.3.0**, application ID **com.muffledcry.guitartrainer**, Room database version **1** unchanged. Do not fabricate a bridge, modify global SDK, retrieve signing keys, or publish artifacts.

```bash
java -version
./gradlew --version
./gradlew --no-daemon --no-configuration-cache :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

If the checks pass, build the normal local unsigned or previously configured release outputs:

```bash
./gradlew --no-daemon --no-configuration-cache :app:assembleRelease :app:bundleRelease
find app/build/outputs -type f \( -name '*.apk' -o -name '*.aab' \) -print -exec sha256sum {} \;
git status --short
```

Capture actual Gradle tasks, test counts, failures, lint findings, APK/AAB paths, sizes and SHA-256. The Dot cloud compiled all main/test Kotlin sources (zero diagnostics) and passed 64/64 direct JUnit development tests. The standard Gradle setup stopped at resolving AGP 8.8.2 from configured repositories; direct pinned-compilation/JVM test evidence does not establish a full Android build. If blocked locally, preserve the first actual diagnostic.

## 3. Targeted native functional acceptance (synthetic test profile)

Use existing 360dp compact phone/square display, medium tablet and Googlebook desktop layout as available. No real progress database modifications or private audio storage.

- **Lesson tuning regression:** in Explore choose Drop D, DADGAD, Half-step down; select Lesson 2 and Load on Fretboard & Staff. Confirm Standard E–A–D–G–B–e, fret range 0–4 only, natural C/D/E/F/G/A/B notes at correct physical positions (A string fret 3 = C3). Verify Lesson 1 open strings, a standard chord, progression and an intentional Drop D/DADGAD lesson. Previous selections and position windows must not leak. Confirm alternate sheet tuning does not mutate the lesson preset.
- **Tuner:** with permission denied, reference tones and explanation remain usable; no repeated prompt loop or crash. Grant mic for a synthetic test, check quiet/noise/no signal, low standard E2, Drop D D2 and high E4, sharp/flat and steady in-tune feedback, automatic/manual string distinction incl same pitch class in different octaves, A4 calibration; hear reference tone. Verify mic starts only on explicit action, reference tone pauses capture as needed, background/home/rotation/navigation stop mic and tone, return requires intentional restart; no retained audio or external data. Test actual plucked strings and report cents stability, input latency and any host/Android permission peculiarities. Do not record or share microphone samples.
- **Curriculum and technique:** 58 lessons ordered beginner → mastery, existing completion IDs still resolve. Open Lesson 2 and a fingerstyle arpeggio, chord pinch, alternate-pick rhythm and syncopation. Switch Plectrum / Fingerstyle: displayed strokes (↓/↑) and P/I/M/A correspond to exact string/fret pitches; chord groups, rests and legato indications read clearly. Exercise tempo slider, previous/next, timed listen/play-along, stop, navigation, right-hand preference persists across restart. Verify that a failed quiz remains incomplete, retry success records progress exactly once; prior progress survives.
- **Sight/ear:** lesson-specific sight-reading scopes (beginner natural notes on frets 0–4, higher tier broader), note positions/tuning correct, no answer leakage. Pitch direction higher/lower/same, intervals, chord and scale modes; compare beginner vs advanced pools; correct/incorrect reveal and practice history. Earlier Fretboard Mastery four modes, exact octave and unisons remain functional.
- **Score:** use built-in Ode to Joy, whose phrase ending is dotted quarter/eighth/half; observe notation and proportional timing at original and slowed tempo. Import a small synthetic ABC `X:1\nT:Chord timing\nM:4/4\nL:1/4\nQ:1/4=120\nK:C\n[CEG]2 z C |` and a synthetic partwise MusicXML file with a chord, tied note, rest, independent second voice and tempo change. Verify simultaneous chord attacks (not notes played one after another), separate voice durations, no reattack of ties while playing, silent rest, step/pause/loop and exact pitch positions. Change sheet tuning: pitches preserved, unavailable positions clearly noted. Confirm suggested technique labels and that playback respects score rather than creating a different arrangement. Try malformed XML and wrong file types; show useful denial; no external DTD fetch. MXL/PDF currently explicitly unsupported.
- **Style:** 26 studies, original pedagogical material only. Search by names/technique, e.g. Bonnie Raitt / slide, Wes Montgomery / octaves, Paco de Lucía / flamenco. Load distinct tuning/scale/chord presets; verify correct notes and no state leakage.
- **Layout/upgrade:** original navigation, keyboard, split and folded layouts, touch targets and warm-neutral colors. Tuner available on compact/desktop. Check staff/score labels and long lessons remain scrollable. Only if separately authorized, install over a synthetic v1.1.0/v1.2.0 profile and verify existing Room v1 data; do not clear the normal practice history.

## 4. Report

Return exact revision/tree, clean status, full compile/test/lint/build results, artifact hashes and native observations separated from cloud development evidence. No release/merge or real device install is implied by passing tests.

# Antigravity: v1.2.0 pull, verify, test, build

**Scope:** ordinary local development on the existing Guitar Trainer repository. Preserve user data, the v1.1.0 baseline, signing configuration, and any unrelated local files. Do not force-push, reset a dirty checkout, delete branches, publish a release, or install over a real progress database merely to establish a build.

## 1. Pull the exact candidate

The development branch is **`dotagnan/guitar-trainer-v1.2.0`**, directly descended from Antigravity's published v1.1.0 `27820125da3c934ac8518410da7946596d1cffed` (tree `e7f45ab9918b3e19c2e8ef420034784e8875eebf`). The exact candidate SHA and tree are supplied in Dotagnan's handoff message.

From the existing Googlebook/Android development repository:

```bash
git status --short
git fetch origin main dotagnan/guitar-trainer-v1.2.0
git rev-parse origin/dotagnan/guitar-trainer-v1.2.0
# Verify the returned SHA equals the pinned candidate. Stop if dirty or different.
git switch --create dotagnan/guitar-trainer-v1.2.0 --track origin/dotagnan/guitar-trainer-v1.2.0
git rev-parse HEAD
git rev-parse HEAD^{tree}
git status --short
```

If the local branch already exists, inspect it, switch only if clean, and fast-forward with `git merge --ff-only origin/dotagnan/guitar-trainer-v1.2.0`. Never discard or force-reconcile local work. Do not substitute the earlier independent Rust FretSight bootstrap; this is the actual Kotlin/Compose app.

## 2. Verify and build with the established local toolchain

Use the current local JDK (17 or 21), Android SDK 35, and existing Gradle cache. Keep versionCode **3**, versionName **1.2.0**, application ID **com.muffledcry.guitartrainer**, and Room database version **1**. The optional Antigravity AAR is still discovered at the previous location when present. If it is elsewhere, pass `-PantigravityBridgeAar=/absolute/path/to/antigravity-bridge.aar`. Do not fabricate a bridge file or modify system-wide SDK settings.

```bash
java -version
./gradlew --version
./gradlew --no-daemon --no-configuration-cache :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

If the development checks pass, build the normal unsigned or previously configured local release outputs (no new signing credentials or publication):

```bash
./gradlew --no-daemon --no-configuration-cache :app:assembleRelease :app:bundleRelease
find app/build/outputs -type f \( -name '*.apk' -o -name '*.aab' \) -print -exec sha256sum {} \;
git status --short
```

Record actual Gradle task results, exact test counts/failures, lint findings, APK/AAB paths, sizes and SHA-256 hashes. If a command fails, retain the first exact diagnostic and distinguish dependency/toolchain errors from source errors. Do not report unrun unit, Robolectric, lint, or build tasks as PASS.

## 3. Targeted functional acceptance (synthetic data only)

Existing tests plus the new focused tests should pass. Use a disposable test profile/emulator or the established synthetic development workspace; preserve normal practice history. Do not make real recordings.

- **Regression:** Explore, Chords, Lessons/Style Of, Sheet, legacy sight-reading and Ear Training still open. Verify complete lesson quiz logs only once; incomplete quiz does not mark a lesson complete.
- **Mastery:** Drill → Fretboard Mastery; each of four modes, range 0–5 / 0–12, selected strings, two distinct tunings, naturals/chromatic, invalid empty scope, correct/incorrect/reveal, answer-once, all equivalent same-octave fret positions, wrong octave, round completion, practice-history log once. Test resume of active round when changing navigation, rotation/resize and no new attempt when changing global tuning.
- **Answer privacy:** before legacy or mastery answers, no visible note-name captions, selected-pitch strip or unison list that gives away the answer. Check feedback afterward. Keyboard/form inputs must work if canvas selection is difficult.
- **Theory:** F# major E# spelling and E-natural cancellation; complete Major vs Mixolydian scale exercise distinguishes degree 7; alternate-tuning chord positions match the advertised pitch-class set, without invented fingering labels for adjusted shapes.
- **Staff/tuning:** high and low notes with ledger lines, accurate tap target in normal (non-quiz) use, alternate Explore tuning must not alter the selected sheet piece's own fingering/pitch.
- **Layout:** 360dp compact, 860dp medium, 1280dp+ Googlebook. Scroll the three Drill tabs and long tunings; verify touch targets and keyboard navigation, no unintended blue accents, no clipped feedback. Actual Compose/Robolectric tests should run locally; source compilation is not native UI acceptance.
- **Upgrade:** if separately authorized to install on a synthetic existing v1.1.0 database, verify update keeps the package ID and Room v1 data. Do not uninstall/clear real user data.

## 4. Handoff

Return the exact revision/tree, clean/dirty status, full test/build results, artifact digest inventory, any native visual findings and any remaining blockers. The branch is a development candidate; no merge or release is implied by a successful test or build.

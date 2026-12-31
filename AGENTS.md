# AGENTS.md — Guitar Trainer

Concise repository context and workflow guardrails for AI coding agents.

## Project Identity

- **App Name**: Guitar Trainer
- **Package / `applicationId`**: `com.muffledcry.guitartrainer`
- **Current Version**: `1.3.0` (`versionCode = 4`)
- **Platform**: Android / ChromeOS / Googlebook (Kotlin `2.1.20`, Jetpack Compose Material 3, Room `2.7.1`, AGP `8.8.2`, Gradle `8.11.1`)
- **SDK**: `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`
- **Room Schema**: `version = 2` (`GuitarTrainerDatabase`) with non-destructive `MIGRATION_1_2` (`spaced_repetition` table added) — preserve user data; never change schema destructively.

## Repository Layout

- `app/src/main/java/com/muffledcry/guitartrainer/domain/` — Pure Kotlin music theory, tuning, scales, chords, progressions, 58 lessons, 26 style studies, polyphonic ABC/MusicXML parsers, ear training, tuner math, and Fretboard Mastery engine.
- `app/src/main/java/com/muffledcry/guitartrainer/data/` — Room entities/DAOs, repository interface, JSON snapshot export/import, and in-memory test fake.
- `app/src/main/java/com/muffledcry/guitartrainer/audio/` — Karplus-Strong acoustic guitar synth, timed polyphonic score player, and on-device tuner microphone/reference tone controller.
- `app/src/main/java/com/muffledcry/guitartrainer/viewmodel/` — `GuitarTrainerViewModel` and immutable UI state (constructor-injected, JVM-testable).
- `app/src/main/java/com/muffledcry/guitartrainer/ui/` — Theme (`Color.kt`, zero-blue palette), reusable canvases (`FretboardCanvas`, `MusicalStaffCanvas`, `SheetStaffCanvas`), custom vectors (`GuitarIcons`), and adaptive screens.
- `app/src/test/` — JVM unit tests, Room in-memory Robolectric tests, and Compose UI Robolectric tests (`sdk=34` in `robolectric.properties`).
- `docs/` — Release notes and handoff checklists.

## Build & Test Commands

Always keep Gradle caches off Android shared storage (`/storage/emulated/10`) by redirecting `--project-cache-dir` to local `ext4` (`$HOME/.cache/...`) and passing `--no-watch-fs`. On low-memory VMs (`<= 4.5 GiB` RAM), run tasks **sequentially** and cap `MALLOC_ARENA_MAX=2`:

```sh
{ [ ! -f "$HOME/.cache/gradle/init.d/antigravity-low-memory.gradle" ] || export MALLOC_ARENA_MAX=2; }
./gradlew --no-daemon --no-configuration-cache --no-watch-fs \
  --project-cache-dir="$HOME/.cache/projects/$(basename "$PWD")-$(pwd -P | sha1sum | cut -c1-8)/gradle" \
  :app:testDebugUnitTest
```

Repeat sequentially for `:app:lintDebug`, `:app:assembleDebug`, `:app:assembleRelease`, and `:app:bundleRelease`.

- Optional Antigravity bridge AAR is resolved automatically if present at `/home/droid/.local/lib/antigravity/antigravity-bridge.aar`, or via `-PantigravityBridgeAar=/abs/path/to/aar`. Never copy it into `app/libs/`.
- Never fabricate APKs manually; always package via Gradle.

## Design & Policy Guardrails

1. **Zero-blue palette**: Use only the warm acoustic tokens in `ui/theme/Color.kt` (no dynamic wallpaper blue/lavender injection).
2. **Adaptive Desktop Quality**: Maintain `NavigationRail` + multi-pane layout `>= 600dp`, bottom `NavigationBar` `< 600dp`, `>= 48dp` interactive targets, and full keyboard accessibility.
3. **Privacy & Security**: Request `RECORD_AUDIO` only on explicit user action inside the Tuner screen; never record, save, or transmit microphone audio. Avoid high-risk permissions.
4. **Milestones & Docs**: Track changes via milestones → umbrella issues → sub-issues. Update `CHANGELOG.md` for user-facing changes and report exact test counts, lint errors/warnings, and artifact SHA-256 hashes on PRs.
5. **Remote Safety**: Clearly report whether changes are local-only or pushed to GitHub. Never force-push `main`, merge PRs, or publish releases without explicit user instruction.
6. **A-level design at every stage**: Read [A-platform contract](docs/roadmap/A_PLATFORM_CONTRACT.md) and [A-design/aesthetics standard](docs/roadmap/DESIGN_AESTHETICS_STANDARD.md) before implementing roadmap work. #23 establishes the shared zero-blue visual system from M4/A0; all later UI and engine issues plan/verify visible states, responsive/accessibility and actual aesthetic evidence. Each milestone needs independent design-A verdict (both reviewers ≥85, all visual dimensions ≥4 and V1 ≥4.5) plus separate musical/content/privacy/native gates. No deferring polish or closing on mockups/untested evidence. This planning guardrail does not modify rule 3; reconcile scoped approved microphone policy only in the actual reviewed #35 implementation.

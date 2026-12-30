# Contributing to Guitar Trainer

Thank you for contributing! We organize development so both humans and AI agents can trace every decision, test result, and release.

## Project Workflow

We work in three linked layers on GitHub:

1. **Milestones** represent a release or major increment (e.g., `v1.2.0`, `v1.3.0`).
2. **Umbrella Issues** sit inside a milestone and summarize the scope, goals, and verification criteria for that release or epic.
3. **Sub-Issues** are natively linked beneath their umbrella issue, each scoped to a single reviewable feature, fix, or documentation task.

### Branching & Pull Requests

- Branch from `main` using a descriptive prefix: `feat/...`, `fix/...`, `docs/...`, or `test/...`.
- Open a pull request referencing the relevant sub-issue (`Closes #<number>`) and umbrella issue.
- Keep `applicationId` (`com.muffledcry.guitartrainer`) and Room database compatibility intact. Any schema change **must** include a non-destructive Room migration and unit test.
- Never commit signing keys, API tokens, real user practice databases, or copyrighted musical transcriptions/audio.
- Do not force-push `main` or publish releases without explicit approval.

## Code & Design Standards

- **Zero-blue warm acoustic palette**: Keep UI colors within the defined `MaterialTheme.colorScheme` tokens in `ui/theme/Color.kt` (no hardcoded blue/lavender accents).
- **Adaptive layouts**: Ensure screens work cleanly at compact (`w360dp`), medium (`w860dp`), and Googlebook desktop (`w1280dp+`) widths with `>= 48dp` interactive targets and keyboard accessibility.
- **MVVM separation**: Keep pure music theory, parsers, tuner math, and mastery logic in `domain/` with zero Android UI imports. Keep `ViewModel` pure JVM-testable via constructor-injected repository and audio interfaces.
- **Unicode escapes**: Avoid literal control/BOM characters in source files; use escapes such as `'\uFEFF'` to pass Android Lint.

## Required Verification Before Merging

Run the following sequential checks (and include exact test counts & any warnings in the PR description):

```sh
./gradlew --no-daemon --no-configuration-cache :app:testDebugUnitTest
./gradlew --no-daemon --no-configuration-cache :app:lintDebug
./gradlew --no-daemon --no-configuration-cache :app:assembleDebug
```

For release candidates, also verify:

```sh
./gradlew --no-daemon --no-configuration-cache :app:assembleRelease :app:bundleRelease
```

Record artifact paths, file sizes, and SHA-256 hashes on the PR when preparing a release candidate.

## Documentation Expectations

- Update `CHANGELOG.md` whenever user-facing behavior, architecture, or version numbers change.
- Update `README.md` for new modes, supported score formats, or build requirements.
- Update `AGENTS.md` if toolchain flags, verification gates, or repository conventions evolve.

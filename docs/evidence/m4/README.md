# Guitar Trainer — M4 Consolidated Completion Evidence Index & `#23` Matrix (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issue / Parent | `#23` (parent `#16`, Milestone M4 — v1.4.0) |
| PR Status | Draft `#52` (`mergeable: true`, `mergeable_state: "clean"`, unmerged) |
| Base revision | `be6aea2ea29bcf4406474ce3fd0c92b7d0568962` (tree `5feee00f57373047d016d7a0d222e7f4bbd74882`) |
| Consolidated Debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `3e7ea8ccda9115f9a2ff535183a4a4f4cc5aefc022046ca9e4170c36f43ec9f1` |
| Automated Checks | `132/132` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Launch Destination | `Explore` (retained pending explicit owner approval of Today) |

---

## Native Googlebook Screenshots (Exact Provenance)

| File | Capture Revision | Screen / State | Viewport | Theme | Font Scale | Evidence Type |
|---|---|---|---|---|---|---|
| [`today-googlebook-6749015f-selected-override.png`](today-googlebook-6749015f-selected-override.png) | `6749015f` (`da15b1df…`) | Restored `Open-String Pulse` labeled `SELECTED · Free Explore` + 1-tap `Use recommended` | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (Lenovo Googlebook, `app_debug`) |
| [`today-googlebook-6749015f-recommended-aligned.png`](today-googlebook-6749015f-recommended-aligned.png) | `6749015f` (`da15b1df…`) | After 1-tap `Use recommended`: `RECOMMENDED · Guided`, `Em Downbeat Groove`, `60 BPM` | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (Lenovo Googlebook, `app_debug`) |
| [`today-googlebook-expanded-light.png`](today-googlebook-expanded-light.png) | `59b94555` (historical) | Today 2-pane studio (`PROPOSED`) | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (historical) |
| [`today-googlebook-active-free-explore.png`](today-googlebook-active-free-explore.png) | `59b94555` (historical) | Active `Free Explore` playback | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (historical) |
| [`today-googlebook-high-contrast.png`](today-googlebook-high-contrast.png) | `59b94555` (historical) | High-Contrast Light toggle active | `2880×1662` px | High-Contrast Light (zero-blue) | `1.0×` | **Native** (historical) |

---

## Individually Traceable Issue `#23` Acceptance Matrix

| Requirement | Implementation Reference | Verification Reference | Evidence Type | Status | Remaining Action |
|---|---|---|---|---|---|
| 3/5/15/30/45-min & custom allocations | `domain/TodayPracticePlanner.kt` (`allocateMinutes`) | `TodayPracticePlannerTest.kt` | Automated unit | **PASS** | None |
| Learner-goal-aware recommendations | `TodayPracticePlanner.kt` (`recommendTodayActivity`) + `GuitarTrainerViewModel.kt` (`syncRecommendationIfUnmodified`) | `TodaySessionIntegrationTest.kt` (`recommendationAlignment_…`) + `6749015f` native screenshots | Automated + Native | **PASS** | None |
| Explicit override + 1-tap restore | `TodayScreen.kt` (`RECOMMENDED` vs `SELECTED`) + `applyRecommendedTask()` | `6749015f` `app_debug` live walkthrough | Native | **PASS** | None |
| Integration with `#10` spaced-review scheduling | `GuitarTrainerViewModel.kt` (`masteryDueCount` ← `SpacedRepetitionScheduler.dueCount`) | `TodayPracticePlannerTest.kt`, `SpacedRepetitionSchedulerTest.kt` | Automated unit | **PASS** | None |
| Priority weakness selection using `#22` skill graph | `TodayPracticePlanner.kt` uses due count + recent assessed accuracy; full `#22` skill-graph entity is outside PR `#52` | Code audit | Source inspection | **PARTIAL** | Depends on `#22` skill graph landing |
| Reorder / skip / resume without losing progress | `TodayPracticePlanner.kt` (`reconcilePlanSteps` with stable `taskKey`) | `TodaySessionIntegrationTest.kt` | Automated unit | **PASS** | None |
| 3 consecutive clean reps & tempo ladder | `DeliberatePracticeSession` (separates consecutive streak from cumulative reps; resets on miss/rung change) | `TodayPracticePlannerTest.kt` | Automated unit | **PASS** | None |
| Active vs review vs reflection separation + ungraded sentinel | `ProgressSnapshotMerger.kt` (`UNGRADED_SCORE_SENTINEL = -1`, `UNGRADED_MODES`) + `recentPracticeAccuracy` filter | `ProgressSnapshotMergerTest.kt` + UI `grep` audit | Automated + Static | **PASS** | None |
| Background pause & elapsed-time exclusion | `GuitarTrainerViewModel.kt` (`onHostStop()` stops timer & sets `PAUSED`) + `MainActivity.kt` (`!isChangingConfigurations`) | `TodaySessionIntegrationTest.kt` (`onHostStop_pausesSessionAndExcludesBackgroundTime`) | Automated unit | **PARTIAL** | Quick native background/resume check |
| Atomic completion, retry, discard coalescing & op fencing | `GuitarTrainerViewModel.kt` (`PendingCompletion`, `discardInFlight`, `sessionOperationId`, `sessionPersistenceMutex`) + `GuitarTrainerRepository.kt` (`completeTodaySessionAtomically`) | `TodaySessionIntegrationTest.kt` (delayed discard, retry, failed completion → New plan/start/finish, process recreation before/after commit, repeated discard coalescing) | Automated unit | **PASS** | None |
| Six original playable starter tasks (3 modes) | `TodayPracticePlanner.kt` (`starterTasks`) + fractional-beat monotonic scheduler | `TodaySessionIntegrationTest.kt` + source audit below | Automated + Source | **PARTIAL** | Owner audible listening across all 6 tracks |
| Private bring-your-song local card flow | Room `personal_song_card` (`MIGRATION_2_3`) + `TodayScreen.kt` CRUD | `RoomPersistenceTest.kt` | Automated unit | **PASS** | None |
| Optional local reminders (off by default, quiet hours, days, no exact alarm) | `domain/PracticeReminder.kt`, `reminders/PracticeReminderReceiver.kt`, `AndroidManifest.xml` (`POST_NOTIFICATIONS`, non-exported receiver), collapsed card in `TodayScreen.kt` | `PracticeReminderTest.kt` (defaults off, quiet-hour midnight wrap, denied permission, day rollover) | Automated unit | **PASS** | Optional physical notification check on Android 13+ |
| Adaptive layout (compact / narrow / square / expanded / keyboard / high contrast) | `NavigationRail` + 2-pane `>= 600dp`, 5-tab compact bar `< 600dp`, `>= 48dp` targets, zero-blue warm palette, persisted high-contrast light/dark | `AdaptiveDesktopUiTest.kt`, `TodayScreenUiTest.kt`, `6749015f` native expanded | Simulated + Native | **PARTIAL** | Native compact/square/foldable/tablet/dark/150–200% font captures |
| Two independent A-rubric design reviews (`>= 85/100`, `V1 >= 4.5/5`, all `>= 4/5`) | `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md` | Pending reviewers | External review | **PARTIAL** | Two independent reviews required |

---

## Independent Source Audit of All 6 Starter Tasks

Inspected `app/src/main/java/com/muffledcry/guitartrainer/domain/TodayPracticePlanner.kt`:
1. **`starter_01_open_pulse` (`4/4`, 64 BPM, `FREE_EXPLORE`)**: Open E (`40`/`52`) & A (`45`/`57`) quarter pulse in bar 1; beats 4–8 marked `isResponseSpace = true`. Coherent.
2. **`starter_02_em_downbeats` (`4/4`, 60 BPM, `GUIDED_CHALLENGE`)**: Open Em voicing (`40,47,52,55,59,64`) on bar 1, softer upper Em on bar 2, open breathing space beats 6–8. Coherent.
3. **`starter_03_em_am_switch` (`4/4`, 56 BPM, 45–65 BPM, `GUIDED_CHALLENGE`)**: 2 bars Em → 2 bars Am (16 beats) with clear prep cues on bars 2 and 4. Coherent.
4. **`starter_04_call_response` (`4/4`, 68 BPM, `FREE_EXPLORE`)**: C–D–E–G–E–C call in C major, 2-bar open C major response space. Coherent.
5. **`starter_05_compound_six_eight` (`6/8`, 72 BPM, `GUIDED_CHALLENGE`)**: Grouped 3+3 (`countInBeats = 6`, `totalBeats = 12f`), G (`43 + 55,59,62`) on beat 1 (`0f`), B on beat 4 (`3f`), Em (`40 + 52,55,59`) on bar 2 beat 1 (`6f`), G on bar 2 beat 4 (`9f`). Coherent compound feel.
6. **`starter_06_full_study` (`3/4`, 76 BPM, `PERFORMANCE`)**: Self-contained 4-bar study in D major (I–IV–V–I): Bar 1 D major arpeggio over low D (`38`), Bar 2 G major descending (`G–F#–E` over `43`), Bar 3 A major (`E–C#–E` over `45`), Bar 4 D resolution (`50,57,62` over `38`, held 3 beats). Note: `bassMidi = 38` is low D (one whole step below standard low E string — acoustic bass/Drop-D register), musically resolving cleanly to D.

*Automated event/source audits do not substitute for human listening acceptance.*

---

## Single Consolidated Owner Acceptance Procedure

Install `GuitarTrainer-debug.apk` (SHA-256 `3e7ea8ccda9115f9a2ff535183a4a4f4cc5aefc022046ca9e4170c36f43ec9f1`) **without uninstalling or clearing storage**:

1. **Lifecycle & reminder check (~1 min)**:
   - On `Today`, start a session, switch away for ~15s, return: confirm status is **`PAUSED`** and background time was not added.
   - Optionally expand **`Local reminder (optional)`** at bottom right: confirm it starts **`Off`**, and if enabled respects quiet hours / permission prompt truthfully.
2. **6-task audible listening (~2–3 min)**:
   - Briefly listen to each task above at comfortable volume, paying special attention to **`6/8` compound accents** (strong 1, secondary 4) and the **full 4-bar D-major fingerstyle study** through the final resolving chord.
3. **Final design sign-off**: Route the archived evidence + any updated captures to two independent reviewers under `DESIGN_AESTHETICS_STANDARD.md`.

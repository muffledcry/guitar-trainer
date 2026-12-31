# Guitar Trainer — M4 Final Implementation Evidence Index & `#23` Matrix (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issue / Parent | `#23` (parent `#16`, Milestone M4 — v1.4.0); integrates minimal versioned `#22` `SkillGraph` |
| PR Status | Draft `#52` (`mergeable: true`, `mergeable_state: "clean"`, unmerged) |
| Base revision | `df47d6f133972ba914d11a22cf6a4fc602a09c16` (tree `053db891d634b50219237db7e73b9a5ec70d173c`) |
| Consolidated Debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `a2a7fa05108ec9cc30295f169ea2422f4980255c33ad02f7b3c8d27567c7de52` |
| Automated Checks | `137/137` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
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
| Versioned `SkillGraph` priority weakness (`#22` prerequisite) | `domain/SkillGraph.kt` (`GRAPH_VERSION = 1`, prerequisite-enforcing `diagnosePriorityWeakness`) wired into `TodayPracticePlanner.recommendTodayActivity` + `GuitarTrainerViewModel.recentAccuracyByMode` | `SkillGraphTest.kt` (3 tests) + `TodaySessionIntegrationTest.kt` | Automated unit | **PASS** | None (full `#22` placement UI remains separate scope on `#22`) |
| Learner-goal-aware recommendations & explicit override | `TodayScreen.kt` (`RECOMMENDED` vs `SELECTED` + `Use recommended`) + `syncRecommendationIfUnmodified()` | `TodaySessionIntegrationTest.kt` + `6749015f` native screenshots | Automated + Native | **PASS** | None |
| Integration with `#10` spaced-review scheduling | `GuitarTrainerViewModel.kt` (`masteryDueCount` ← `SpacedRepetitionScheduler.dueCount`) | `SkillGraphTest.kt`, `SpacedRepetitionSchedulerTest.kt` | Automated unit | **PASS** | None |
| Reorder / skip / resume without losing progress | `TodayPracticePlanner.kt` (`reconcilePlanSteps` with stable `taskKey`) | `TodaySessionIntegrationTest.kt` | Automated unit | **PASS** | None |
| 3 consecutive clean reps & tempo ladder | `DeliberatePracticeSession` (separates consecutive streak from cumulative reps; resets on miss/rung change) | `TodayPracticePlannerTest.kt` | Automated unit | **PASS** | None |
| Active vs review vs reflection separation + ungraded sentinel | `ProgressSnapshotMerger.kt` (`UNGRADED_SCORE_SENTINEL = -1`, `UNGRADED_MODES`) + `recentPracticeAccuracy` filter | `ProgressSnapshotMergerTest.kt` + UI static audit | Automated + Static | **PASS** | None |
| Background pause & elapsed-time exclusion | `GuitarTrainerViewModel.kt` (`onHostStop()` stops timer & sets `PAUSED`) + `MainActivity.kt` (`!isChangingConfigurations`) | `TodaySessionIntegrationTest.kt` (`onHostStop_pausesSessionAndExcludesBackgroundTime`) | Automated unit | **PARTIAL** | Quick native background/resume check |
| Atomic completion, retry, discard coalescing & op fencing | `GuitarTrainerViewModel.kt` (`PendingCompletion`, `discardInFlight`, `sessionOperationId`, `sessionPersistenceMutex`) + `GuitarTrainerRepository.kt` | `TodaySessionIntegrationTest.kt` (delayed discard, retry, failed completion → New plan/start/finish, process recreation before/after commit, repeated discard coalescing) | Automated unit | **PASS** | None |
| Six original playable starter tasks (standard tuning playable) | `TodayPracticePlanner.kt` (`starter_06_full_study` updated to open D3 `midi = 50` in standard tuning) | `SkillGraphTest.allStarterTasksStayWithinStandardTuningRange` (MIDI >= 40) + `TodaySessionIntegrationTest.kt` | Automated unit | **PARTIAL** | Owner audible listening across all 6 tracks |
| Private bring-your-song local card flow | Room `personal_song_card` (`MIGRATION_2_3`) + `TodayScreen.kt` CRUD | `RoomPersistenceTest.kt` | Automated unit | **PASS** | None |
| Local reminders (absent vs empty days, delayed delivery revalidation, channel/app availability, `TIME_SET`/`TIMEZONE_CHANGED`) | `domain/PracticeReminder.kt`, `reminders/PracticeReminderReceiver.kt`, `AndroidManifest.xml`, `TodayScreen.kt` | `PracticeReminderTest.kt` (4 tests) + `PracticeReminderPlatformTest.kt` (2 Robolectric tests) | Automated + Robolectric | **PASS** | Device reboot requires user app launch (intentional — no `RECEIVE_BOOT_COMPLETED` / background service added) |
| Adaptive layout (compact / narrow / square / expanded / keyboard / high contrast) | `NavigationRail` + 2-pane `>= 600dp`, 5-tab compact bar `< 600dp`, `>= 48dp` targets, zero-blue warm palette, persisted high-contrast light/dark | `AdaptiveDesktopUiTest.kt`, `TodayScreenUiTest.kt`, `6749015f` native expanded | Simulated + Native | **PARTIAL** | Native compact/square/foldable/tablet/dark/150%–200% font captures |
| Two independent A-rubric design reviews (`>= 85/100`, `V1 >= 4.5/5`, all `>= 4/5`) | `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md` | Pending external reviewers | External review | **PARTIAL** | Two independent reviews required |

---

## Single Consolidated Owner Acceptance Procedure

Install `GuitarTrainer-debug.apk` (SHA-256 `a2a7fa05108ec9cc30295f169ea2422f4980255c33ad02f7b3c8d27567c7de52`) **without uninstalling or clearing storage**:

1. **Lifecycle & reminder check (~1 min)**:
   - On `Today`, start a session, switch away ~15s, return: confirm **`PAUSED`** and background time excluded.
   - Optionally expand **`Local reminder (optional)`**: confirm it starts **`Off`**, respects quiet hours, and handles empty weekday selection and denied permission truthfully.
2. **6-task audible listening (~2–3 min)**:
   - Briefly listen to each starter task at comfortable volume, paying special attention to **`6/8` compound accents** (strong 1, secondary 4) and the **standard-tuning 4-bar D-major study** (open D3 bass) through the final resolving chord.
3. **Final design sign-off**: Route the archived evidence + any updated captures to two independent reviewers under `DESIGN_AESTHETICS_STANDARD.md`.

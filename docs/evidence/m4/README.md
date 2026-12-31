# Guitar Trainer — M4 Final Functional Integration Ledger & Evidence Index (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issues | `#22` (Competency graph & placement) + `#23` (Today planner), parent `#16`, Milestone M4 |
| PR Status | Draft `#52` (HOLD merge; unmerged) |
| Base revision | `0a639cec5d11a6f8b5730076a707e299c4f38681` (tree `0f41ea606048aefe7ca003682eace9d1d93574a4`) |
| Automated Checks | `149/149` unit/Robolectric tests passed (`0` failed, `0` errors, `0` skipped), `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Consolidated Debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `8da0cce25501fa53873fa524ae5af99f952613f3b59d658875941d723e3fdccc` |
| Launch Destination | `Explore` (retained pending explicit owner approval of Today) |

---

## Complete Individually Traceable Requirements Ledger (`#22` & `#23`)

| ID | Requirement | Implementation Reference | Executable Verification | Status | Remaining Action |
|---|---|---|---|---|---|
| `M4.22.1` | Full 58-lesson mapping, 0 unmapped/orphans/cycles | `SkillGraph.kt` (`GRAPH_VERSION = 2`, `auditCurriculumCoverage`) | `SkillGraphTest.auditCurriculumCoverage_…` | **PASS** | None |
| `M4.22.2` | Explicit `ReadinessPolicy` + recursive prerequisite resolution | `ReadinessPolicy`, `earliestUnmetPrerequisite(...)` | `SkillGraphTest.readinessPolicy_…`, `earliestUnmetPrerequisite_…` | **PASS** | None |
| `M4.22.3` | Independent windowed assessment logs (`[skill:ID]`) across Ear, Drill, Rhythm, Mastery | `GuitarTrainerViewModel.kt` (`earWindowCorrect`, `drillWindowCorrect`, `rhythmWindowOnBeat`, `FIND_STAFF_NOTE`→`READ.POS1` / `FIND_FRET_NOTE`→`FRET.NAV`) | `TodaySessionIntegrationTest.assessedEarProbe_emitsIndependentWindowScoresAndUpdatesPlacement` | **PASS** | None |
| `M4.22.4` | Theoretical Lesson quiz never elevates `DEMONSTRATED_ONLY` performance skill | `SkillGraph.buildSkillEvidenceMap(...)` (`onlyLessonQuiz` → `LESSON_ONLY`) | `SkillGraphTest.structuredSkillTag_beatsAmbiguousLegacyFallbackAndDetectsContradictions` | **PASS** | None |
| `M4.22.5` | Ambiguous legacy / multi-skill logs never inflate mastery | `SkillGraph.buildSkillEvidenceMap(...)` (`isAmbiguous = true`, multi-match skipped) | `SkillGraphTest.legacyKeywordAndMultiMatch_neverElevateToDemonstrated` | **PASS** | None |
| `M4.22.6` | Assessed probes feed placement; unselected familiarity != failed assessment; real `readySkillIds` | `SkillGraph.evaluatePlacement(..., assessedEvidenceBySkill)` + `GuitarTrainerViewModel.applySkillPlacement(...)` | `TodaySessionIntegrationTest.assessedEarProbe_…`, `SkillGraphTest.evaluatePlacement_…` | **PASS** | None |
| `M4.22.7` | 12-competency progress view & 4 diagnostic probe launchers | `TodayScreen.kt` (`OptionalPlacementAndProgressCard`) | Compiled + unit tests | **PARTIAL** | Fresh native screenshot of expanded card |
| `M4.23.1` | Diagnosis & exercise prescription | `SkillGraph.diagnosePriorityWeakness`, `TodayPracticePlanner.recommendTodayActivity` | `SkillGraphTest.recommendTodayActivity_…`, `TodaySessionIntegrationTest.recommendationAlignment_…` | **PASS** | None |
| `M4.23.2` | Isolation of difficult component & clean repetitions (3 consecutive at consistent level) | `DeliberatePracticeSession` (`consecutiveCleanAtCurrentLevel`, `isReadyToRejoinPhrase`) | `TodayPracticePlannerTest.kt` | **PASS** | None |
| `M4.23.3` | Tempo ladder progression & miss/rung-change reset | `TodayPracticePlanner.recordRepetitionOutcome`, `selectTodayLadderIndex` | `TodayPracticePlannerTest.kt`, `TodaySessionIntegrationTest.learningCycle_…` | **PASS** | None |
| `M4.23.4` | Evidence-gated phrase reintegration (`CLEAN_REPS` → `REJOIN_PHRASE`) + Skip/Defer outcomes | `GuitarTrainerViewModel.advanceLearningCycleStage(outcome: CycleStepOutcome)` | `TodaySessionIntegrationTest.learningCycle_enforcesCleanRepsGate_andPersistsStageAcrossRestore` | **PASS** | None |
| `M4.23.5` | Transfer to related unfamiliar task with cue withdrawal + pending-completion guard | `GuitarTrainerViewModel.launchTransferTask()` (`hideHints = true`, `PERFORMANCE`, `pendingCompletion` guard) | `TodaySessionIntegrationTest.transferAndPlacement_…`, `learningCycle_…` | **PASS** | None |
| `M4.23.6` | Learning-cycle state persistence across restart | `TodaySessionPayload.learningCycleStage` | `TodaySessionIntegrationTest.learningCycle_enforcesCleanRepsGate_andPersistsStageAcrossRestore` | **PASS** | None |
| `M4.23.7` | Retention semantics (`#10` scheduler; overdue != `RETAINED`; non-due interval>=3 & streak>=2 = `RETAINED`) | `SkillGraph.buildSkillEvidenceMap(...)`, `skillIdForScopeKey(...)` | `SkillGraphTest.overdueCard_neverEstablishesRetained_whileNonDueIntervalCardDoes`, `unknownScopeKey_…` | **PASS** | None |
| `M4.23.8` | Learner-goal protection, explicit overrides & actual vs planned time separation | `userSelectedStarterTask`, `TodayPracticePlanner.summarizeActiveVsReview`, `UNGRADED_SCORE_SENTINEL = -1` | `TodaySessionIntegrationTest.kt`, `ProgressSnapshotMergerTest.kt` | **PASS** | None |
| `M4.23.9` | Completion durability, retry, discard coalescing & background pause | `PendingCompletion`, `discardInFlight`, `sessionOperationId`, `onHostStop()` | `TodaySessionIntegrationTest.kt` | **PARTIAL** | Quick physical background/resume check |
| `M4.23.10` | Local opt-in reminders (absent vs empty days, delayed delivery, channel/app check) | `PracticeReminder.kt`, `PracticeReminderReceiver.kt`, `AndroidManifest.xml` | `PracticeReminderTest.kt`, `PracticeReminderPlatformTest.kt` | **PASS** | Reboot recovery intentional omission |
| `M4.23.11` | Six original starter tasks (standard tuning, open D3 bass in D study) | `TodayPracticePlanner.kt` (`starterTasks`) | `SkillGraphTest.allStarterTasksStayWithinStandardTuningRange` + `TodaySessionIntegrationTest.kt` | **PARTIAL** | Owner audible listening across all 6 tracks |
| `M4.23.12` | Private bring-your-song local card flow | Room `personal_song_card` (`MIGRATION_2_3`) + `TodayScreen.kt` | `RoomPersistenceTest.kt` | **PASS** | None |
| `M4.A.1` | Adaptive layouts, dark/high-contrast, 150%–200% font & keyboard | `Theme.kt`, `TodayScreen.kt`, `NavigationRail` / 5-tab bar | `AdaptiveDesktopUiTest.kt`, `TodayScreenUiTest.kt`, historical `6749015f` native PNGs | **PARTIAL** | Native compact/square/foldable/tablet/dark/scaled-font captures |
| `M4.A.2` | Two independent A-rubric design reviews (`>= 85/100`, `V1 >= 4.5/5`, all `>= 4/5`) | `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md` | Pending external reviewers | **PARTIAL** | Two independent reviews required |

---

## Single Consolidated Physical Qualification Procedure

Install `GuitarTrainer-debug.apk` (SHA-256 `8da0cce25501fa53873fa524ae5af99f952613f3b59d658875941d723e3fdccc`) **without uninstalling or clearing storage**:
1. **Lifecycle & reminders (~1 min)**: Start a session on `Today`, switch away ~15s, return (`PAUSED`, background time excluded). Expand `Local reminder (optional)` to confirm default `Off` and quiet-hours handling.
2. **Assessed probe → placement → transfer (~1 min)**: Expand `Skill path & placement (optional)`, run one quick probe (`Ear probe`, `Reading probe`, `Fretboard probe`, or `Rhythm probe`), return to `Today`, inspect the 12-competency progress list, update starting point, and tap `Try transfer task`.
3. **6-task audible listening (~2–3 min)**: Listen to all 6 starter tasks (focus on **`6/8` compound accents** and the **standard-tuning 4-bar D-major study** with open D3 bass).

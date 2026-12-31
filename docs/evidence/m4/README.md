# Guitar Trainer — M4 Completion Audit & Consolidated Requirements Ledger (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issues | `#22` (Competency graph & placement) + `#23` (Today planner), parent `#16`, Milestone M4 |
| PR Status | Draft `#52` (HOLD merge; unmerged) |
| Base revision | `7e015fb3bf3f96bba250fe36ed0b1a577c0065e2` (tree `5539c313f36b103e3b70994c2dec809eb61a637e`) |
| Automated Checks | `147/147` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Consolidated Debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `5e8cb772a1870fff8f13758b45b3e91a31a2dacb6260de17128de9e8f0a69bda` |
| Launch Destination | `Explore` (retained pending explicit owner approval of Today) |

---

## Regression Roster Reconciliation (`8671e40e` → `7e015fb3` → `HEAD`)

- **`8671e40e` baseline**: `145` tests (`SkillGraphTest` had 10).
- **`7e015fb3`**: `144` tests (`SkillGraphTest` consolidated to 9; `recommendTodayActivity_usesSkillDiagnosisAndExposesTransferTask` was accidentally dropped).
- **`HEAD` (this revision)**: **`147/147` passed** — **restored** `recommendTodayActivity_usesSkillDiagnosisAndExposesTransferTask` + added:
  - `legacyKeywordAndMultiMatch_neverElevateToDemonstrated`
  - `overdueCard_neverEstablishesRetained_whileNonDueIntervalCardDoes`
  - `readySkillIds` prerequisite-readiness assertion inside `evaluatePlacement_labelsSelfReportedDistinctlyFromDemonstratedMastery`

---

## Consolidated Requirements Ledger (`#22` & `#23`)

| ID | Requirement | Implementation Reference | Executable Verification | Status | Remaining Action |
|---|---|---|---|---|---|
| `M4.22.1` | Full 58-lesson mapping, 0 unmapped/orphans/cycles | `SkillGraph.kt` (`GRAPH_VERSION = 2`, `auditCurriculumCoverage`) | `SkillGraphTest.auditCurriculumCoverage_…` | **PASS** | None |
| `M4.22.2` | Explicit `ReadinessPolicy` + recursive prerequisite resolution | `ReadinessPolicy`, `earliestUnmetPrerequisite(...)` | `SkillGraphTest.readinessPolicy_…`, `earliestUnmetPrerequisite_…` | **PASS** | None |
| `M4.22.3` | Structured `[skill:ID]` emission at real call sites | `GuitarTrainerViewModel.kt` (`Lesson`, `Ear Training`, `Drill`, `Fretboard Mastery`) | Source verified across all 4 `recordPracticeLog` sites | **PASS** | None |
| `M4.22.4` | Ambiguous legacy/multi-skill logs never inflate mastery | `SkillGraph.buildSkillEvidenceMap(...)` | `SkillGraphTest.legacyKeywordAndMultiMatch_…` | **PASS** | None |
| `M4.22.5` | Overdue `#10` card never establishes `RETAINED`; non-due interval>=3 & streak>=2 does | `SkillGraph.buildSkillEvidenceMap(...)` | `SkillGraphTest.overdueCard_neverEstablishesRetained_…` | **PASS** | None |
| `M4.22.6` | Strict `#10` scope-key mapping (`null` for unknown, `FRET.NAV` for fretboard) | `SkillGraph.skillIdForScopeKey(...)`, `countUnmappedDueReviews(...)` | `SkillGraphTest.unknownScopeKey_…` | **PASS** | None |
| `M4.22.7` | Placement self-report separate from assessed probes; real `readySkillIds` | `SkillGraph.evaluatePlacement(...)` + `TodayScreen.kt` (4 quick probes + self-report chips) | `SkillGraphTest.evaluatePlacement_…`, `TodaySessionIntegrationTest.transferAndPlacement_…` | **PASS** | None |
| `M4.22.8` | 12-competency progress view (encountered / demonstrated / retained / due / ready) | `TodayScreen.kt` (`OptionalPlacementAndProgressCard`) | Compiled + unit tests | **PARTIAL** | Fresh native screenshot of expanded card |
| `M4.23.1` | Editable 3/5/15/30/45-min & custom durations, reorder/skip/resume | `TodayPracticePlanner.kt` (`allocateMinutes`, `reconcilePlanSteps`) | `TodayPracticePlannerTest.kt`, `TodaySessionIntegrationTest.kt` | **PASS** | None |
| `M4.23.2` | Active vs review vs reflection separation + `UNGRADED_SCORE_SENTINEL = -1` | `ProgressSnapshotMerger.kt`, `GuitarTrainerViewModel.kt` | `ProgressSnapshotMergerTest.kt` | **PASS** | None |
| `M4.23.3` | Concurrency-hardened completion, retry, discard coalescing & op fencing | `GuitarTrainerViewModel.kt` (`PendingCompletion`, `discardInFlight`, `sessionOperationId`, `Mutex`) | `TodaySessionIntegrationTest.kt` | **PASS** | None |
| `M4.23.4` | Background pause & elapsed-time exclusion | `GuitarTrainerViewModel.onHostStop()`, `MainActivity.onStop()` | `TodaySessionIntegrationTest.onHostStop_…` | **PARTIAL** | Quick physical background/resume check |
| `M4.23.5` | Local opt-in reminders (absent vs empty days, delayed delivery, channel/app check) | `PracticeReminder.kt`, `PracticeReminderReceiver.kt`, `AndroidManifest.xml` | `PracticeReminderTest.kt`, `PracticeReminderPlatformTest.kt` | **PASS** | Reboot recovery intentional omission (no boot service) |
| `M4.23.6` | Six original starter tasks (standard tuning, open D3 bass in D study) | `TodayPracticePlanner.kt` (`starterTasks`) | `SkillGraphTest.allStarterTasksStayWithinStandardTuningRange` + `TodaySessionIntegrationTest.kt` | **PARTIAL** | Owner audible listening across all 6 tracks |
| `M4.23.7` | Private bring-your-song local card flow | Room `personal_song_card` (`MIGRATION_2_3`) + `TodayScreen.kt` | `RoomPersistenceTest.kt` | **PASS** | None |
| `M4.A.1` | Adaptive layouts, dark/high-contrast, 150%–200% font & keyboard | `Theme.kt`, `TodayScreen.kt`, `NavigationRail` / 5-tab bar | `AdaptiveDesktopUiTest.kt`, `TodayScreenUiTest.kt`, historical `6749015f` native PNGs | **PARTIAL** | Native compact/square/foldable/tablet/dark/scaled-font captures |
| `M4.A.2` | Two independent A-rubric design reviews (`>= 85/100`, `V1 >= 4.5/5`, all `>= 4/5`) | `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md` | Pending external reviewers | **PARTIAL** | Two independent reviews required |

---

## Single Consolidated Physical Qualification Procedure

Install `GuitarTrainer-debug.apk` (SHA-256 `5e8cb772a1870fff8f13758b45b3e91a31a2dacb6260de17128de9e8f0a69bda`) **without uninstalling or clearing storage**:
1. **Lifecycle & reminders (~1 min)**: Start a session on `Today`, switch away ~15s, return (`PAUSED`, background time excluded). Expand `Local reminder (optional)` to confirm default `Off` and quiet-hours handling.
2. **Placement, 12-competency view & transfer (~1 min)**: Expand `Skill path & placement (optional)`, inspect all 12 competencies + quick probe buttons (`Ear probe`, `Reading probe`, `Fretboard probe`, `Rhythm probe`), update starting point, and tap `Try transfer task`.
3. **6-task audible listening (~2–3 min)**: Listen to all 6 starter tasks (focus on **`6/8` compound accents** and the **standard-tuning 4-bar D-major study** with open D3 bass).

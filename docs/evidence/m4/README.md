# Guitar Trainer — M4 Skill Graph (`#22`) & Today (`#23`) Evidence Index (Draft PR `#52`)

## Engineering Checkpoint Metadata (No New Owner APK This Turn)

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issues | `#22` (Competency graph & placement) + `#23` (Today planner), parent `#16`, Milestone M4 |
| PR Status | Draft `#52` (HOLD merge; unmerged) |
| Base revision | `24b3749ad3a0b85267a62ff5ade4658dd9c39891` (tree `e7685d5bd4c0fdbedcdfaf71dc218978b17639b6`) |
| Automated Checks | `145/145` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Owner APK | Intentionally **not** rebuilt this engineering checkpoint (last owner APK: `a2a7fa05…` from `24b3749a`) |
| Launch Destination | `Explore` (retained pending explicit owner approval of Today) |

---

## Issue `#22` Implementation Matrix

| `#22` Requirement | Implementation Reference | Verification Reference | Evidence Type | Status |
|---|---|---|---|---|
| Stable versioned skill IDs & explicit prerequisite DAG | `domain/SkillGraph.kt` (`GRAPH_VERSION = 1`, `INST.TUNE`, `READ.POS1`, `HARM.CHORD.OPEN`, `TECH.CHORD.SWITCH`, `EAR.DEGREE`, `TIME.COMPOUND`, `PERF.STUDY.D`) | `SkillGraphTest.validateGraph_realGraphIsAcyclicAndAllPrerequisitesExist` | Automated unit | **PASS** |
| Missing prerequisite, duplicate ID & cycle validation | `SkillGraph.validateGraph(...)` (3-color DFS) | `SkillGraphTest.validateGraph_detectsMissingPrerequisitesDuplicatesAndCycles` | Automated unit | **PASS** |
| Deterministic prerequisite traversal | `SkillGraph.topologicalOrder(...)` | `SkillGraphTest.topologicalOrder_placesPrerequisitesStrictlyBeforeDependents` | Automated unit | **PASS** |
| Evidence-aware prerequisite evaluation (no lesson-count proxy) | `SkillGraph.missingPrerequisites(...)` (`UNKNOWN`/`INSUFFICIENT`/`STALE`/`NEEDS_WORK` block readiness) | `SkillGraphTest.unrelatedLessonCompletion_doesNotSatisfySkillPrerequisites`, `staleAndUnknownEvidence_neverSatisfyPrerequisites` | Automated unit | **PASS** |
| Separate lesson completion from demonstrated readiness | `SkillEvidenceStatus.LESSON_ONLY` vs `DEMONSTRATED` | `SkillGraphTest.buildSkillEvidenceMap_distinguishesSpecificWeaknessesWithinSameMode` | Automated unit | **PASS** |
| Granular skill-specific diagnostic evidence | `SkillGraph.buildSkillEvidenceMap(...)` (lesson IDs + summary keywords with colon delimiter + mode fallback) | `SkillGraphTest.buildSkillEvidenceMap_distinguishesSpecificWeaknessesWithinSameMode` | Automated unit | **PASS** |
| Real `#10` spaced-review scope-to-skill mapping | `SkillGraph.skillIdForScopeKey(...)` (`STAFF_TO_FRET`/`STAFF_TO_NAME` → `READ.POS1`, `NAME_TO_FRET`/`FRET_TO_NAME` → `PERF.STUDY.D`, `EAR_TO_FRETBOARD` → `EAR.DEGREE`) | `SkillGraphTest.overdueSpacedReviews_mapToActualSkillIdentity_notHardcodedOpenChord` | Automated unit | **PASS** |
| Goal & tuning compatibility | `SkillNode.goals`, `SkillNode.supportedTunings`, filtered in `diagnosePriorityWeakness` | `SkillGraphTest.allStarterTasksStayWithinStandardTuningRange` + `evaluatePlacement_…` | Automated unit | **PASS** |
| Placement for beginners & experienced learners (no fabricated mastery) | `SkillGraph.evaluatePlacement(...)` + `GuitarTrainerViewModel.applySkillPlacement(...)` | `SkillGraphTest.evaluatePlacement_…` + `TodaySessionIntegrationTest.transferAndPlacement_…` | Automated unit | **PASS** |
| Executable transfer & learning-cycle transitions | `LearningCycleStage` (`DIAGNOSE → ISOLATE → CLEAN_REPS → REJOIN_PHRASE → TRANSFER → RETENTION_CHECK`) + `launchTransferTask()` + `advanceLearningCycleStage()` | `TodaySessionIntegrationTest.transferAndPlacement_…` + `SkillGraphTest.recommendTodayActivity_…` | Automated unit | **PASS** |
| Interactive placement & full 58-lesson skill-map UI | Engine & ViewModel ready; learner-facing placement dialog/graph screen not yet authored | Pending UI work | Not started | **PARTIAL** |

---

## Native Googlebook Screenshots (Historical Provenance)

| File | Capture Revision | Screen / State | Viewport | Theme | Evidence Type |
|---|---|---|---|---|---|
| [`today-googlebook-6749015f-selected-override.png`](today-googlebook-6749015f-selected-override.png) | `6749015f` (`da15b1df…`) | `SELECTED · Free Explore` + 1-tap `Use recommended` | `2880×1662` px | Light (zero-blue) | **Native** (Googlebook, `app_debug`) |
| [`today-googlebook-6749015f-recommended-aligned.png`](today-googlebook-6749015f-recommended-aligned.png) | `6749015f` (`da15b1df…`) | `RECOMMENDED · Guided`, `Em Downbeat Groove`, `60 BPM` | `2880×1662` px | Light (zero-blue) | **Native** (Googlebook, `app_debug`) |
| [`today-googlebook-expanded-light.png`](today-googlebook-expanded-light.png) | `59b94555` (historical) | Today 2-pane studio (`PROPOSED`) | `2880×1662` px | Light (zero-blue) | **Native** (historical) |
| [`today-googlebook-active-free-explore.png`](today-googlebook-active-free-explore.png) | `59b94555` (historical) | Active `Free Explore` playback | `2880×1662` px | Light (zero-blue) | **Native** (historical) |
| [`today-googlebook-high-contrast.png`](today-googlebook-high-contrast.png) | `59b94555` (historical) | High-Contrast Light toggle active | `2880×1662` px | High-Contrast Light | **Native** (historical) |

---

## Remaining Work Before Next Physical Qualification Candidate
1. Author lightweight, approachable learner-facing **placement & transfer UI controls** wired to `applySkillPlacement(...)` and `launchTransferTask()` in `TodayScreen.kt`.
2. Build **one** final qualification APK after that UI completes (avoiding intermediate APKs).
3. Run physical Googlebook check (background pause, local reminders, 6-task audible listening), capture missing adaptive/theme/font screenshots, and complete **two independent A-rubric design reviews** (`>= 85/100`, `V1 >= 4.5/5`, all `>= 4/5`).

# Guitar Trainer — Final Targeted Correctness Remediation & Evidence Index (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issues | `#22` (Competency graph & placement) + `#23` (Today planner), parent `#16`, Milestone M4 |
| PR Status | Draft `#52` (HOLD merge; unmerged) |
| Base revision | `6e74edcb38e9737baa0d60f4d46baff3916599cf` (tree `a1fe79a358e5ea8cf379ecccb3888bfdbc72cb14`) |
| Automated Checks | `158/158` unit/Robolectric tests passed (`0` failed, `0` errors, `0` skipped), `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Consolidated Debug APK | Prior candidate `GuitarTrainer-debug.apk` (no new APK built for placement-only increment) |
| Debug APK SHA-256 | `e540b73b5092c8484bb320de173690684d27aa6b690b0f405631aec748bdf1a9` |
| Launch Destination | `Explore` (retained pending explicit owner approval of Today) |

---

## Three Final Targeted Corrections & Counterexample Verification

1. **Per-competency & scope-isolated assessment windows (`GuitarTrainerViewModel.kt`, `RhythmTrainer.kt`)**:
   - Replaced shared `drillWindowCorrect` / `earWindowCorrect` with scoped maps `drillWindows["$skillId|$tuning|$key|$range"]` and `earWindows["$mode|$difficulty|$key|$tuning"]`.
   - Verified counterexample (`mixedReadingAndFretboardDrill_neverAttributesReadingHitsToFretboard`): 4 `FIND_STAFF_NOTE` hits + 1 `FIND_FRET_NOTE` miss last produces **0** logs (never `80% FRET.NAV`); 4 subsequent `FIND_FRET_NOTE` hits emit `[skill:FRET.NAV]` at `80%`.
   - Asymmetric meters `5/4` and `7/8` use `TimeSignature.isAsymmetric` (`TIME.PULSE`, never `TIME.COMPOUND`), verified by `asymmetricSevenEightTapWindow_neverClassifiedAsCompound`.
2. **Placement target prerequisite readiness (`SkillGraph.kt`)**:
   - `evaluatePlacement(...)` now enforces `ReadinessPolicy` via `isPrerequisiteSatisfied(...)` for strict readiness (`strictlyReadySkillIds`) and separates provisional self-reported placement eligibility (`provisionalEligibleSkillIds`) without allowing `LESSON_ONLY` to satisfy `DEMONSTRATED_ONLY` prerequisites or allowing self-report to override `NEEDS_WORK` or fabricate `DEMONSTRATED` mastery.
   - Recursive prerequisite resolution (`earliestPlacementBlocker(...)`) selects an actionable, tuning-compatible starting skill (`startingSkillId`), and `PlacementResult.rationale` distinguishes strict readiness from provisional eligibility.
   - Verified by `evaluatePlacement_resolvesBlockedGoalTargetToEarliestActionablePrerequisite`, `evaluatePlacement_lessonOnlyOnDemonstratedOnlyPrereqRemainsStrictlyUnmet`, `evaluatePlacement_lessonOnlyOnLessonOrDemonstratedPrereqIsSatisfied`, `evaluatePlacement_selfReportPermitsProvisionalPlacementWithoutChangingMastery`, `evaluatePlacement_failedAssessmentNotOverriddenBySelfReport`, and `evaluatePlacement_recursiveResolutionSelectsActionableTuningCompatibleSkill`.
3. **Complete learning-cycle outcomes & controls (`SkillGraph.kt`, `GuitarTrainerViewModel.kt`, `TodayScreen.kt`)**:
   - Added `CycleStepOutcome.LEARNER_CONFIRMED` and `REPEATED`, persisted `learningCycleOutcomes` in `TodaySessionPayload`, guarded `launchTransferTask()` against `SessionStatus.ACTIVE`, and surfaced `Confirm step` / `Repeat` / `Skip` / `Defer` buttons in `TodayScreen.kt`.
   - Verified by `learningCycle_persistsOutcomesRepeatSkipDefer_andBlocksTransferDuringActiveSession`.

---

## Single Consolidated Physical Qualification Procedure

Install `GuitarTrainer-debug.apk` (SHA-256 `e540b73b5092c8484bb320de173690684d27aa6b690b0f405631aec748bdf1a9`) **without uninstalling or clearing storage**:
1. **Lifecycle & reminders (~1 min)**: Start a session on `Today`, switch away ~15s, return (`PAUSED`, background time excluded). Expand `Local reminder (optional)` to confirm default `Off` and quiet-hours handling.
2. **Placement, 12-competency view, cycle outcomes & transfer (~1 min)**: Expand `Skill path & placement (optional)`, run one quick probe, return to `Today`, test `Confirm step` / `Repeat` / `Skip` / `Defer`, and tap `Try transfer task`.
3. **6-task audible listening (~2–3 min)**: Listen to all 6 starter tasks (focus on **`6/8` compound accents** and the **standard-tuning 4-bar D-major study** with open D3 bass).

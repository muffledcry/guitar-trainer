# Guitar Trainer — M4 Competency Architecture (`#22`) & Today (`#23`) Evidence Index (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issues | `#22` (Competency graph & placement) + `#23` (Today planner), parent `#16`, Milestone M4 |
| PR Status | Draft `#52` (HOLD merge; unmerged) |
| Base revision | `8671e40e53cb24e6c347aa66465b580b86628263` (tree `99d6c7777715a04760e212096f9f7912307e9bab`) |
| Automated Checks | `144/144` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Consolidated Debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `2e9be34cbafa56434cd4e698b06e891f8f9068ee734d5d31d51e312db736b9a3` |
| Launch Destination | `Explore` (retained pending explicit owner approval of Today) |

> **Test count note:** Previous run reported 145 tests (`SkillGraphTest` had 10). In this revision `SkillGraphTest` was refactored into 9 stronger tests adding full 58-lesson coverage auditing, `ReadinessPolicy` enforcement, recursive `earliestUnmetPrerequisite`, structured `[skill:ID]` tags, ambiguous legacy fallback, contradictory results, unknown `#10` scopes, and `SELF_REPORTED` placement — **144/144 passed**, zero assertions weakened.

---

## Curriculum Competency Coverage Report (`SkillGraph.GRAPH_VERSION = 2`)

Verified programmatically by `SkillGraphTest.auditCurriculumCoverage_mapsAll58CatalogLessonsWithZeroUnmappedOrOrphans`:
- **Total `LessonCatalog.allLessons`**: **58**
- **Mapped lessons**: **58 / 58 (100%)**
- **Unmapped lessons**: **0**
- **Unknown lesson references**: **0**
- **Orphan competencies**: **0**
- **Graph errors (duplicates / missing prerequisites / cycles)**: **0**

| Competency ID | Domain | Stage | Prerequisites | Readiness Policy | Lessons Mapped |
|---|---|---|---|---|---:|
| `INST.TUNE` | Instrument & tuning | 1 | — | `LESSON_OR_DEMONSTRATED` | 1 |
| `TECH.FRET.RH` | Technique | 1 | `INST.TUNE` | `LESSON_OR_DEMONSTRATED` | 6 |
| `READ.POS1` | Reading | 1 | `INST.TUNE` | `DEMONSTRATED_ONLY` | 8 |
| `TIME.PULSE` | Rhythm | 1 | `INST.TUNE` | `LESSON_OR_DEMONSTRATED` | 6 |
| `HARM.CHORD.OPEN` | Chords | 1 | `INST.TUNE`, `TECH.FRET.RH` | `LESSON_OR_DEMONSTRATED` | 4 |
| `EAR.DEGREE` | Ear training | 1 | `INST.TUNE` | `DEMONSTRATED_ONLY` | 7 |
| `FRET.NAV` | Fretboard | 2 | `READ.POS1` | `DEMONSTRATED_ONLY` | 6 |
| `SCALES.IMPROV` | Scales & improvisation | 2 | `HARM.CHORD.OPEN`, `EAR.DEGREE` | `DEMONSTRATED_ONLY` | 5 |
| `TIME.COMPOUND` | Rhythm | 2 | `TIME.PULSE` | `DEMONSTRATED_ONLY` | 3 |
| `TECH.FINGERSTYLE` | Fingerstyle | 2 | `TECH.FRET.RH`, `TIME.PULSE` | `DEMONSTRATED_ONLY` | 4 |
| `HARM.THEORY` | Harmony & theory | 3 | `HARM.CHORD.OPEN`, `SCALES.IMPROV` | `DEMONSTRATED_ONLY` | 5 |
| `PERF.REPERTOIRE` | Repertoire & performance | 3 | `HARM.CHORD.OPEN`, `TECH.FINGERSTYLE`, `TIME.COMPOUND` | `DEMONSTRATED_ONLY` | 3 |

---

## Issue `#22` Implementation Matrix

| Requirement | Implementation Reference | Verification Reference | Status |
|---|---|---|---|
| Full 58-lesson mapping & coverage audit | `domain/SkillGraph.kt` (`auditCurriculumCoverage`) | `SkillGraphTest.auditCurriculumCoverage_…` | **PASS** |
| Explicit `ReadinessPolicy` per competency | `ReadinessPolicy.LESSON_OR_DEMONSTRATED` vs `DEMONSTRATED_ONLY` | `SkillGraphTest.readinessPolicy_…` | **PASS** |
| Recursive prerequisite resolution | `SkillGraph.earliestUnmetPrerequisite(...)` | `SkillGraphTest.earliestUnmetPrerequisite_…` | **PASS** |
| Structured `[skill:ID]` attribution + conservative legacy fallback | `buildSkillEvidenceMap(...)` (`AMBIGUOUS`, `isAmbiguous`, contradictory `92%+50% → NEEDS_WORK`) | `SkillGraphTest.structuredSkillTag_…` | **PASS** |
| Strict `#10` scope-key mapping (`null` for unknown, `FRET.NAV` for fretboard) | `SkillGraph.skillIdForScopeKey(...)`, `countUnmappedDueReviews(...)` | `SkillGraphTest.unknownScopeKey_…` | **PASS** |
| Self-report placement distinct from demonstrated mastery | `SkillGraph.evaluatePlacement(...)` (`SELF_REPORTED`) + `TodayScreen.kt` `OptionalPlacementAndProgressCard` | `SkillGraphTest.evaluatePlacement_…`, `TodaySessionIntegrationTest.transferAndPlacement_…` | **PASS** |
| Learner-facing transfer action | `OptionalPlacementAndProgressCard` (`Try transfer task`) → `GuitarTrainerViewModel.launchTransferTask()` | `TodaySessionIntegrationTest.transferAndPlacement_…` | **PASS** |

---

## Historical Native Googlebook Screenshots

| File | Capture Revision | Screen / State | Viewport | Theme | Evidence Type |
|---|---|---|---|---|---|
| [`today-googlebook-6749015f-selected-override.png`](today-googlebook-6749015f-selected-override.png) | `6749015f` (`da15b1df…`) | `SELECTED · Free Explore` + `Use recommended` | `2880×1662` px | Light (zero-blue) | **Native** (Googlebook, `app_debug`) |
| [`today-googlebook-6749015f-recommended-aligned.png`](today-googlebook-6749015f-recommended-aligned.png) | `6749015f` (`da15b1df…`) | `RECOMMENDED · Guided`, `Em Downbeat Groove`, `60 BPM` | `2880×1662` px | Light (zero-blue) | **Native** (Googlebook, `app_debug`) |
| [`today-googlebook-expanded-light.png`](today-googlebook-expanded-light.png) | `59b94555` (historical) | Today 2-pane studio (`PROPOSED`) | `2880×1662` px | Light (zero-blue) | **Native** (historical) |
| [`today-googlebook-active-free-explore.png`](today-googlebook-active-free-explore.png) | `59b94555` (historical) | Active `Free Explore` playback | `2880×1662` px | Light (zero-blue) | **Native** (historical) |
| [`today-googlebook-high-contrast.png`](today-googlebook-high-contrast.png) | `59b94555` (historical) | High-Contrast Light toggle active | `2880×1662` px | High-Contrast Light | **Native** (historical) |

---

## Final Physical Qualification Procedure

Install `GuitarTrainer-debug.apk` (SHA-256 `2e9be34cbafa56434cd4e698b06e891f8f9068ee734d5d31d51e312db736b9a3`) **without uninstalling or clearing storage**:
1. **Today lifecycle & reminder check (~1 min)**: Start a session, background ~15s, return (`PAUSED`, no background time added). Expand `Local reminder (optional)` to verify default `Off` and quiet-hours behavior.
2. **Placement & transfer check (~1 min)**: Expand `Skill path & placement (optional)`, confirm `X/58 lessons · 12 competencies`, update starting point, and tap `Try transfer task`.
3. **6-task audible listening (~2–3 min)**: Listen to all 6 starter tasks (focus on `6/8` compound accents and the standard-tuning 4-bar D-major study with open D3 bass).
4. **Independent design reviews**: Two independent reviewers (`>= 85/100` each, `V1 >= 4.5/5`, every dimension `>= 4/5`) remain required before merge.

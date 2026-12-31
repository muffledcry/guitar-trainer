# Guitar Trainer — M4 Acceptance Evidence Index & `#23` Matrix (Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issue / Parent | `#23` (parent `#16`, Milestone M4 — v1.4.0) |
| PR | Draft `#52` (`mergeable: true`, `mergeable_state: "clean"`, unmerged) |
| Base revision | `6749015f34d36ed232b27898e0d84818d9a8f941` (tree `75e7ac92e56c1a0e715e94bd50bb7a8c888a0afe`) |
| Consolidated debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `467d4b37113e9dd0a05af374b4383992d483fbbc23cf40607b7f92ffe37671fc` |
| Automated checks | `127/127` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Launch destination | `Explore` (retained pending owner approval of Today) |

> [!NOTE]
> **Persistence boundary honesty:** Total storage failure (where Room itself rejects every write) cannot persist an un-written completion across full process termination without durable storage. This revision prevents `New plan` / `Start session` / repeated `Finish` from replacing or overwriting an unresolved in-memory `PendingCompletion`, retains explicit `Retry save` and truthful unsaved status, and restores from the **last durable Room row** on process recreation (verified both before and after atomic commit without duplicate history insertion).

---

## Native Googlebook Screenshots (Archived with Exact Provenance)

All screenshots contain synthetic/default local learner state (no sensitive user data).

| File | Provenance Revision | Screen / State | Viewport | Theme | Font Scale | Evidence Type |
|---|---|---|---|---|---|---|
| [`today-googlebook-6749015f-selected-override.png`](today-googlebook-6749015f-selected-override.png) | `6749015f` (`da15b1df…`) | Restored `Open-String Pulse` labeled `SELECTED · Free Explore` with 1-tap `Use recommended: Em Downbeat Groove` | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (Lenovo Googlebook, `app_debug`) |
| [`today-googlebook-6749015f-recommended-aligned.png`](today-googlebook-6749015f-recommended-aligned.png) | `6749015f` (`da15b1df…`) | After clicking `Use recommended`: `RECOMMENDED · Guided`, `Em Downbeat Groove`, `60 BPM`, aligned rationale | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (Lenovo Googlebook, `app_debug`) |
| [`today-googlebook-expanded-light.png`](today-googlebook-expanded-light.png) | `59b94555` (historical) | Today 2-pane studio (`PROPOSED` state) | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (historical; predates hero alignment fix) |
| [`today-googlebook-active-free-explore.png`](today-googlebook-active-free-explore.png) | `59b94555` (historical) | Active `Free Explore` playback | `2880×1662` px | Warm neutral light (zero-blue) | `1.0×` | **Native** (historical) |
| [`today-googlebook-high-contrast.png`](today-googlebook-high-contrast.png) | `59b94555` (historical) | High-Contrast Light theme toggle active | `2880×1662` px | High-Contrast Light (zero-blue) | `1.0×` | **Native** (historical) |

---

## Criterion-by-Criterion Issue `#23` Acceptance Matrix

| Criterion | Status | Evidence / Gap |
|---|---|---|
| Editable 3/5/15/30/45-min & custom durations | **PASS** | `TodayPracticePlanner.buildPlan(...)` + unit tests for exact allocations and proportional custom budgets. |
| Warm-up, spaced review, technique, ear/reading, repertoire, reflection phases | **PASS** | All phases represented in `TodayPlanStep` with active vs review vs reflection summary separation. |
| Reuse `#10` due scheduling (no competing mastery system) | **PASS** | `SpacedRepetitionScheduler.dueCount(...)` feeds `masteryDueCount` and `recommendTodayActivity(...)`. |
| Learner goal, recent accuracy & forgotten-skill adaptation | **PASS** | Deterministic `recommendTodayActivity(...)` + `userSelectedStarterTask` alignment/override tests. |
| Reorder / skip / resume without losing progress | **PASS** | Stable `taskKey` historical preservation in `reconcilePlanSteps(...)` + unit tests. |
| Slow/isolated practice, 3 consecutive clean reps, tempo ladder, rejoin phrase | **PASS** | `DeliberatePracticeSession` separates consecutive clean streak from cumulative reps; resets on miss/rung change. |
| Active practice vs review separation (no punitive streak; ungraded sentinel) | **PASS** | `UNGRADED_SCORE_SENTINEL = -1` restricted to `"Today Session"` & `"Free Explore"`; never displayed raw in UI; excluded from `recentPracticeAccuracy`. |
| Background pause, elapsed-time exclusion & explicit resume | **PARTIAL** | Verified via deterministic test `onHostStop_pausesSessionAndExcludesBackgroundTime` + `!isChangingConfigurations` guard; native Googlebook backgrounding check pending owner confirmation. |
| Atomic completion, retry & no-overwrite across New plan/start/finish | **PASS** | `PendingCompletion` guards block replacement until flush succeeds; adversarial tests cover failed completion → New plan → start/finish, retry, process recreation before/after commit, and exactly-once history. |
| Six original playable starter tasks (3 modes: Free Explore / Guided / Perform) | **PARTIAL** | All 6 executable sequences + fractional-beat scheduler + independent mix/loop/hide-hints implemented & instrumented-tested; **human audible listening** across all 6 tasks remains open. |
| Bring-your-song private local card flow | **PASS** | Room `personal_song_card` entity (`MIGRATION_2_3`), local-only CRUD UI in `TodayScreen.kt` (no fetching or protected content). |
| Optional local opt-in reminder (quiet hours, off by default) | **NOT IMPLEMENTED** | Not yet built; explicitly reported rather than silently deferred. |
| Adaptive keyboard, compact/square/expanded/tablet/foldable layout & themes | **PARTIAL** | Zero-blue tokens, high-contrast light/dark persisted, 5-tab compact bar + `NavigationRail` + 2-pane expanded, Robolectric simulated checks pass; native screenshots for compact/foldable/tablet/dark/scaled-font still pending. |
| A0 design catalog & two independent A-rubric reviews (`>= 85/100`, `V1 >= 4.5/5`, all `>= 4/5`) | **PARTIAL** | Design tokens, `StudioComponents.kt`, and `docs/TODAY_DESIGN_BRIEF.md` complete; **two independent design reviews remain required**. |

---

## Consolidated 6-Task Audible Listening Walkthrough (Owner Check)

Automated tests verify event dispatch, count-in clicks, fractional-beat scheduling, and cancellation — **they do not establish musical listening quality**. Please listen briefly (~2–3 min total) to each starter task at comfortable volume:

1. **Open-String Pulse** (`4/4`): Verify count-in, open-string reference pitch, space on bar 2, steady click/backing balance, clean Stop.
2. **Em Downbeat Groove** (`4/4`): Verify Em voicing coherence, beat-1 downbeat feel, Guide/Backing/Click toggle independence, Loop wrap.
3. **Em–Am Two-Bar Change** (`4/4`, 45–65 BPM): Verify smooth chord transition every two bars, tempo slider responsiveness without stale ticks.
4. **Call & Response Phrase** (`4/4`): Verify call motif clarity and open space for learner answer; confirm `Free Explore` stays ungraded.
5. **Compound Groove (`6/8`)**: **Specifically verify reliable compound accent grouping** (strong beat 1, secondary beat 4, lighter subdivisions) and pitch choice.
6. **Complete Fingerstyle Study**: **Listen to the full study end-to-end** (not only opening bars) in slow/loop and `Perform` mode; note any clipping, jarring transitions, or unnatural click balance.

---

## Honest Preliminary Self-Assessment (NOT Independent Acceptance)

Per `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md`, two independent assessments scoring **>= 85/100** (`V1 >= 4.5/5`, every dimension `>= 4/5`, target `>= 90/100`) are required. No independent design acceptance is claimed.

| Dimension | Weight | Preliminary Engineering Notes |
|---|---:|---|
| V1 — Visual craft | 30 | Warm-neutral zero-blue studio palette confirmed live on `2880×1662` Googlebook screenshots (`6749015f`). |
| V2 — Hierarchy & organization | 20 | `SELECTED` vs `RECOMMENDED` alignment & 1-tap restore verified live via `app_debug`. |
| V3 — Musical visualization | 20 | 6 playable starter tasks implemented; complete audible listening check remains open. |
| V4 — Interaction quality | 15 | Completion durability, retry UX, `>= 48dp` targets, and background pause logic verified by 127/127 tests. |
| V5 — Adaptive experience | 15 | Expanded Googlebook native evidence captured; compact/square/foldable/tablet/dark/scaled-font captures remain pending. |

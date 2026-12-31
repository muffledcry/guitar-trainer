# Guitar Trainer — M4 Visual & Adaptive Evidence Index (`#23` / Draft PR `#52`)

## Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issue / Parent | `#23` (parent `#16`, Milestone M4 — v1.4.0) |
| PR | Draft `#52` (HOLD for merge; unmerged) |
| Screenshot capture revision | `59b945551e5909a90c0a2c1071c6a5b73b59544a` (tree `0c594e96777ffbb8a5c7644e73cbfcb68cb356e3`) |
| Updated debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `4cf68e4f86487b2e62bafd0d9de445e155f86128d6da1bd262f71ccc6300e476` |
| Automated checks (current HEAD) | `122/122` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Launch destination | `Explore` (retained pending owner approval of Today) |

> [!NOTE]
> The three native Googlebook PNGs below were captured from the live installed build at `59b94555` (tree `0c594e96777ffbb8a5c7644e73cbfcb68cb356e3`). This revision (`HEAD`) updates recommendation alignment so unmodified `PROPOSED` sessions match the recommended hero task (`SELECTED` vs `RECOMMENDED` badge + 1-tap restore button), serializes Room persistence with a `Mutex`, enforces atomic completion idempotency (`UNGRADED_SCORE_SENTINEL = -1`), and guards `onStop()` against configuration changes. Fresh native screenshots after installing the updated APK remain a single consolidated owner/device checkpoint.

---

## Reviewer-Accessible Native Screenshots

All screenshots contain synthetic/default local learner state and no sensitive user data.

| File | Screen / State | Viewport | Theme | Font Scale | Evidence Type | Known Limitations |
|---|---|---|---|---|---|---|
| [`today-googlebook-expanded-light.png`](today-googlebook-expanded-light.png) | Today 2-pane studio (`PROPOSED` state) | `2880x1662` px (expanded) | Warm neutral light (zero-blue) | Default (`1.0×`) | **Native** (Lenovo Googlebook) | Captured prior to `userSelectedStarterTask` alignment tweak; showed `Open-String Pulse` hero alongside `Em Downbeat Groove` rationale (fixed in current HEAD). |
| [`today-googlebook-active-free-explore.png`](today-googlebook-active-free-explore.png) | Active `Free Explore` starter-task playback | `2880x1662` px (expanded) | Warm neutral light (zero-blue) | Default (`1.0×`) | **Native** (Lenovo Googlebook) | Audio dispatch/transport state verified; human listening across all 6 starter tasks remains open. |
| [`today-googlebook-high-contrast.png`](today-googlebook-high-contrast.png) | Today 2-pane studio, High Contrast toggle enabled | `2880x1662` px (expanded) | High-Contrast Light (zero-blue) | Default (`1.0×`) | **Native** (Lenovo Googlebook) | Dark high-contrast native screenshot not yet captured. |

---

## Adaptive & Verification Matrix (Simulated vs. Native)

| Configuration | Evidence Type | Result / Coverage |
|---|---|---|
| Native Googlebook expanded window (`2880×1662`) | **Native** (`app_debug`) | Rendered cleanly in light & high-contrast; 2-pane layout, live `Free Explore` playback, Room `MIGRATION_2_3` preserved `1 / 58 Completed`. |
| Compact phone / conventional phone | **Simulated** (Robolectric `sdk=34` Compose UI tests) | Fixed 5-item compact bottom `NavigationBar` (`>= 48dp` targets), `More Options` access for secondary tools (`Tuner`, `Chords`). No native phone screenshot yet. |
| Tall & narrow phone (`320dp` width) | **Simulated** (Robolectric `AdaptiveDesktopUiTest`) | Rhythm `7/8` chip & layout resilience verified without overflow. |
| Square / vertically constrained window | **Simulated** (Robolectric `TodayScreenUiTest`) | Controls reachable via scrolling (`performScrollTo().assertIsDisplayed()`). |
| Folded / unfolded foldable | **Not natively tested** | State continuity guarded in `MainActivity.onStop()` (`!isChangingConfigurations`); no physical foldable screenshot yet. |
| Portrait / landscape tablet | **Simulated** (width/height breakpoints `600dp` / `840dp`) | `NavigationRail` + 2-pane layout verified via tests; no physical tablet screenshot yet. |
| Increased font scale / dark theme | **Partial** | Theme tokens & High-Contrast dark/light schemes implemented and persisted via `SharedPreferences`; native dark/scaled screenshots pending. |

---

## Honest Preliminary Self-Assessment (NOT Independent Acceptance)

Per `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md`, independent acceptance requires **two independent reviewers** each scoring **>= 85/100** (every dimension `>= 4/5`, `V1 >= 4.5/5`, target `>= 90/100`). This table is a preliminary engineering self-check only:

| Dimension | Weight | Status / Honest Notes |
|---|---:|---|
| V1 — Visual craft | 30 | Warm-neutral zero-blue palette, refined studio typography & spacing implemented; needs independent review and updated screenshot after alignment fix. |
| V2 — Hierarchy & organization | 20 | Recommendation/selection mismatch fixed in HEAD (`RECOMMENDED` vs `SELECTED`); Today still has multiple visible controls that could benefit from reviewer critique on progressive disclosure. |
| V3 — Musical visualization | 20 | All 6 starter tasks playable with count-in, backing/guide/click toggles, fractional-beat scheduling; listening verification across all 6 tracks still open. |
| V4 — Interaction quality | 15 | `>= 48dp` targets, non-destructive `Mutex`-serialized persistence, atomic completion, config-change playback preservation. |
| V5 — Adaptive experience | 15 | Expanded Googlebook native evidence captured; compact, square, foldable, tablet, dark, and scaled-font visual captures are still simulated or pending. |

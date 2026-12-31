# Guitar Trainer — M4 Acceptance Candidate Evidence Index (`#23` / Draft PR `#52`)

## Frozen Candidate Metadata

| Field | Value |
|---|---|
| Repository | `muffledcry/guitar-trainer` |
| Branch | `feat/today-planner-a0` |
| Issue / Parent | `#23` (parent `#16`, Milestone M4 — v1.4.0) |
| PR | Draft `#52` (HOLD for merge; unmerged) |
| Base revision | `11928122cbcd521e56985750c9a8a7259af07496` (tree `6eb51ef0b8a2b47162220068c7634ee2175daa04`) |
| Historical native screenshot capture revision | `59b945551e5909a90c0a2c1071c6a5b73b59544a` (tree `0c594e96777ffbb8a5c7644e73cbfcb68cb356e3`) |
| Consolidated debug APK | `GuitarTrainer-debug.apk` (12 MB) |
| Debug APK SHA-256 | `da15b1dfbff535c8db7d8ab32f26fa224fcc413ba7b6168055405fe736c18267` |
| Automated checks | `125/125` unit/Robolectric tests passed, `0` lint errors, `0` code/resource warnings (`42` version-catalog advisories, `7` info) |
| Launch destination | `Explore` (retained pending acceptance of Today) |

> [!NOTE]
> The three native Googlebook PNGs below were captured at `59b94555` (tree `0c594e96777ffbb8a5c7644e73cbfcb68cb356e3`) and are retained as **historical native evidence**. They predate the `RECOMMENDED`/`SELECTED` hero alignment fix (`11928122`) and the lifecycle/durable-completion freeze (`HEAD`). Fresh native verification via `app_debug` and screenshot capture will happen in **one consolidated installation** of `GuitarTrainer-debug.apk` (`da15b1df…`).

---

## Historical Native Screenshots (`59b94555`)

All screenshots contain synthetic/default local learner state and no sensitive user data.

| File | Screen / State | Viewport | Theme | Font Scale | Evidence Type | Known Limitations |
|---|---|---|---|---|---|---|
| [`today-googlebook-expanded-light.png`](today-googlebook-expanded-light.png) | Today 2-pane studio (`PROPOSED` state) | `2880x1662` px (expanded) | Warm neutral light (zero-blue) | Default (`1.0×`) | **Native** (Lenovo Googlebook, historical `59b94555`) | Predates `userSelectedStarterTask` hero alignment fix (`11928122`). |
| [`today-googlebook-active-free-explore.png`](today-googlebook-active-free-explore.png) | Active `Free Explore` starter-task playback | `2880x1662` px (expanded) | Warm neutral light (zero-blue) | Default (`1.0×`) | **Native** (Lenovo Googlebook, historical `59b94555`) | Audio dispatch/transport verified; human listening across all 6 starter tasks remains open. |
| [`today-googlebook-high-contrast.png`](today-googlebook-high-contrast.png) | Today 2-pane studio, High Contrast enabled | `2880x1662` px (expanded) | High-Contrast Light (zero-blue) | Default (`1.0×`) | **Native** (Lenovo Googlebook, historical `59b94555`) | Dark high-contrast native screenshot not yet captured. |

---

## Adaptive & Verification Matrix

| Configuration | Evidence Type | Status |
|---|---|---|
| Native Googlebook expanded window (`2880×1662`) | **Native** (`app_debug` at `59b94555`) | Historical capture present; targeted re-check pending single install of `da15b1df…`. |
| Compact phone / conventional phone | **Simulated** (Robolectric `sdk=34` Compose UI tests) | Fixed 5-item compact bottom `NavigationBar` (`>= 48dp` targets), `More Options` for secondary tools. Screenshot pending. |
| Tall & narrow phone (`320dp` width) | **Simulated** (Robolectric `AdaptiveDesktopUiTest`) | Rhythm `7/8` chip & layout resilience verified. Screenshot pending. |
| Square / vertically constrained window | **Simulated** (Robolectric `TodayScreenUiTest`) | Controls reachable via scrolling (`performScrollTo().assertIsDisplayed()`). Screenshot pending. |
| Folded / unfolded foldable | **Not natively tested** | `onStop()` guarded with `!isChangingConfigurations`; no foldable screenshot yet. |
| Portrait / landscape tablet | **Simulated** (`600dp` / `840dp` breakpoints) | `NavigationRail` + 2-pane layout verified via tests. Screenshot pending. |
| Dark theme / high contrast / increased font scale | **Partial** | Themes implemented & persisted; light high-contrast verified natively at `59b94555`. Dark & scaled-font screenshots pending. |

---

## Short Consolidated Owner Acceptance Activity (After Single Install)

Install `GuitarTrainer-debug.apk` (SHA-256 `da15b1dfbff535c8db7d8ab32f26fa224fcc413ba7b6168055405fe736c18267`) **without uninstalling or clearing storage**.

1. **Today alignment & lifecycle check (~1 min)**:
   - Open `Today`: confirm hero badge says `RECOMMENDED` and matches the rationale.
   - Pick a different starter task: confirm badge switches to `SELECTED` and `Use recommended` restores it.
   - Start a session, background the app briefly, return: confirm the session paused cleanly (`PAUSED`) and did not count background time.
2. **Brief audible check of all 6 starter tasks (~2 min)**:
   - Play a bar or two of each starter task, noting any obvious pitch, rhythm, count-in, or backing issues (especially **compound meter** and the **full fingerstyle study**).

---

## Honest Preliminary Self-Assessment (NOT Independent Acceptance)

Per `docs/roadmap/DESIGN_AESTHETICS_STANDARD.md`, independent acceptance requires **two independent reviewers** each scoring **>= 85/100** (every dimension `>= 4/5`, `V1 >= 4.5/5`, target `>= 90/100`). This is an engineering self-check only:

| Dimension | Weight | Status / Notes |
|---|---:|---|
| V1 — Visual craft | 30 | Warm-neutral zero-blue studio palette & tokens complete; needs fresh candidate screenshot + independent review. |
| V2 — Hierarchy & organization | 20 | `RECOMMENDED` vs `SELECTED` alignment resolved; secondary controls accessible without competing hero banners. |
| V3 — Musical visualization | 20 | 6 playable starter tasks with fractional-beat monotonic scheduler; human listening across all 6 tracks remains open. |
| V4 — Interaction quality | 15 | Background pause timing fixed, `PendingCompletion` retry path wired to `Retry save` banner, `>= 48dp` targets, atomic idempotency. |
| V5 — Adaptive experience | 15 | Breakpoints & simulated tests passing; native screenshots for compact/square/foldable/tablet/dark/scaled-font remain open. |

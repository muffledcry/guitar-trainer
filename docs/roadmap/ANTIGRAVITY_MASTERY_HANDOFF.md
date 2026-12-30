# Antigravity handoff: Guitar Trainer mastery planning and future implementation

This is **revision 2 of the planning-only increment**, following Corbeau's evaluation and Stephen's approval of bounded secure listening and recording. Original audit main `309518c4fd498f9e489aa3ca2eb5925b1107db8c` is historical; #51 now merged and #4/#13 closed. Use current [product strategy](PRODUCT_STRATEGY.md), [audio policy](AUDIO_PRIVACY_POLICY.md) and [learning validation](LEARNING_VALIDATION.md). No app code, dependency, data migration, release or main branch behavior is changed. The live 32 new issues (#16–#47) exist already, are open, and are body-linked under the six umbrella issues (#16–#21). The connected GitHub issue tool supports assigning an existing milestone but does not create milestones or attach native sub-issues. The available cloud browser and CLI were signed out. Therefore the intended milestone definitions and native parent/child registration are pinned in [native-registration.json](native-registration.json); do not recreate the existing issues. #35 is now v1.4/#16 (marker M4.5), removed from v1.6/#18; use only this revised manifest, not old archives. Native tool refuses a conflicting parent/milestone rather than automatically reparenting. If the old manifest was already applied, stop and reconcile the one changed relationship explicitly before registration.

## Register native GitHub metadata (one-time, repeat-safe)

Use Antigravity's already authenticated `gh` CLI against **muffledcry/guitar-trainer**, not a new token or sign-in workaround. API references: [milestones](https://docs.github.com/en/rest/issues/milestones) and [sub-issues](https://docs.github.com/en/rest/issues/sub-issues). The script is read-only by default; it verifies repository, exact issue numbers/database IDs, titles, permanent marker and intended relationships, including conflicts with existing milestone/parent. On explicit `--apply` it creates only the six missing intended milestones, assigns the 32 known issues and attaches the 26 existing children without replacing a different parent or milestone. It does not create or close issues, change bodies/labels, delete data, edit branches, release, or print credentials. If anything differs, stop and reconcile manually; re-run dry-run after any uncertain result.

Fetch the pinned documentation PR revision without modifying ongoing local development or checking out/resetting main. Extract just these planning files to a new stage (substitute the exact revision from the PR/checkpoint for `REV`):

```bash
set -euo pipefail
git fetch origin dotagnan/mastery-roadmap
REV='REPLACE_WITH_PINNED_COMMIT_SHA'
test "$(git cat-file -t "$REV")" = commit
stage=$(mktemp -d)
git archive "$REV" docs/roadmap docs/repertoire tools/register_mastery_roadmap.py tools/validate_repertoire_catalog.py tests/test_mastery_planning_tools.py | tar -xf - -C "$stage"
cd "$stage"
python3 -B -m unittest discover -s tests -v
python3 -I -B tools/validate_repertoire_catalog.py
gh auth status -h github.com
python3 -I -B tools/register_mastery_roadmap.py
# After reviewing the dry-run counts and no conflicts, with the owner's existing task authorization:
python3 -I -B tools/register_mastery_roadmap.py --apply
python3 -I -B tools/register_mastery_roadmap.py
```

Initial intended counts: 6 milestones, 32 assignments, 26 native sub-issue links. Identical existing values are skipped, partial earlier confirmed progress may reduce planned counts. After verification the final default dry run should plan 0/0/0. Keep #4 and its existing v1.3.0 milestone and issues #10–#13 untouched. No changes to existing baseline issue states by this script. Report exact actual milestone numbers, issue assignment and relationship readback; do not call the metadata complete until verified. Earlier planning revision had 11 offline fake-API tests and JSON Schema check passed. Re-run against this revised manifest, report current exact results separately; not a live registration or app build until actually performed.

## Implement next — M4 first, vertical slice

Read the [six updated specifications](specifications/README.md) and live issue bodies, plus [product strategy](PRODUCT_STRATEGY.md). Don't create a new giant post-v2 milestone. Implement musical payoff and independent learning early: #22 learner goals/first twelve lessons (30 target), profile and beginner technique thin slice; #23 Today/Play Now, simple original play-alongs/personal song cards, optional habits; #24 production/ear/sight transfer; #25 evidence and independent learning checks; #35 secure foreground local listening and deliberate recording. Integrate in small coherent slices, evidence alongside source. A user can learn without teacher, mic, account or catalog license; no fake measurement. First owner-testable slice should produce real music before advanced engine work. Follow #44/#45 interaction and accessibility constraints from the first M4 screen.

Before any new microphone capture path is exposed, include the exact scoped AGENTS.md guardrail reconciliation in [audio policy](AUDIO_PRIVACY_POLICY.md) in the implementation branch. The owner has approved secure/efficient local microphone and recording, not background/network/camera, automatic saving, cloud sync, teacher sharing or production release. Keep current app behavior until tested. See #35 for explicit storage, session lifecycle, latency, abuse/privacy and confidence tests. Permission denial must not block learning. No raw captures from Tuner/Listen; Record Take explicitly Save/Discard, private files and selected export only.

After M4's coherent coach experience, #26–30 deliver learner-visible score/library/player slices starting with private user-provided or vetted PD/independently authored simple music. [Catalog](../repertoire/public-domain-catalog.json) is metadata only, zero approved assets. Verify source edition/rights and actual transcription; no auto-fetch or reconstruct protected material. A user's song card works without a score, and exact user-supplied notes can be practiced privately. No licensing spend, new paid service, external communication or commercial distribution authorized. #31–34 deepen technique and qualified feedback, #36–39 deeper music-making, #40–43 creation, #44–47 integrated usability/mastery. 
Run [milestone learning checks](LEARNING_VALIDATION.md) at each stage, no required teacher. Independent content and rights review, automated tests, native functional acceptance, learning observations and signed/release approval separately. Report candidate stop line and remaining tasks; don't mark unfinished scope completed. Public release or scope defer requires owner decision. No Android build is needed for this documentation/issue-register PR.

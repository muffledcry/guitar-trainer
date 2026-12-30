# Antigravity handoff: Guitar Trainer mastery planning and future implementation

This is a **planning-only** increment of audited main `309518c4fd498f9e489aa3ca2eb5925b1107db8c`. No app code, dependency, data migration, release or main branch behavior is changed. The live 32 new issues (#16–#47) exist already, are open, and are body-linked under the six umbrella issues (#16–#21). The connected GitHub issue tool supports assigning an existing milestone but does not create milestones or attach native sub-issues. The available cloud browser and CLI were signed out. Therefore the intended milestone definitions and native parent/child registration are pinned in [native-registration.json](native-registration.json); do not recreate the existing issues.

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

Initial intended counts: 6 milestones, 32 assignments, 26 native sub-issue links. Identical existing values are skipped, partial earlier confirmed progress may reduce planned counts. After verification the final default dry run should plan 0/0/0. Keep #4 and its existing v1.3.0 milestone and issues #10–#13 untouched. Existing PR #15 remains separate. Report exact actual milestone numbers, issue assignment and relationship readback; do not call the metadata complete until verified. Test evidence here: 11 offline planning-tool tests passed against fake API behavior and metadata validation, Draft 2020-12 JSON Schema check passed; not a live GitHub registration test or app build.

## Implement next

**Expanded research handoff (2026-12-30):** Read the [six milestone specifications](specifications/README.md) and the current live issue bodies before implementing. All 32 have been expanded with required content, pedagogical sequencing, examples, measurable criteria, edge cases and tests. The scope minima are implementation requirements, not claims of educational efficacy. The native-registration script does not modify issue bodies, and the existing manifest is still valid. Start with #22's full stage/skill sequence and actual lesson authoring, #23's practice plans and #24's sight/ear progression. Do not substitute generic placeholders for specified content or invent a new pedagogical program from the issue titles. Use original basic exercises or rights-cleared historical editions only. The expansion changes planning documentation/issue bodies, not app code or qualification status.

1. Review [mastery roadmap](MASTERY_ROADMAP.md) and all linked acceptance criteria. Finish the ongoing v1.3 hardening scope as appropriate; then take #22/#23 (competency graph, Today practice) and design #26 lossless score model before renderer/complex import changes. Continue learning science-informed source development by milestone, preserving warm-neutral UI, current workflows, data and tests.
2. Start #29 rights/provenance audit and [public-domain catalog](../repertoire/public-domain-catalog.json). Read [ingestion instructions](../repertoire/README.md). Use only the exact eligible historical edition identified after rights/date verification; no automatic downloads or copying from modern editions/recordings. Worrall and Horetzky pilots have source-specific machine-readable LilyPond/MIDI metadata; convert through reviewed offline workflow to faithful MusicXML/ABC. No auto-import; all 31 records are metadata-only, zero approved assets. Hold entries remain excluded. Do not infer rights from a title or app historical label.
3. Preserve the microphone-only-Tuner/no-retention policy as written in AGENTS.md until a separate owner decision for #35. Do not execute a release, sign or merge merely because the roadmap exists.

No Android build is needed for this documentation/issue-register PR. App milestones must still pass native device and regression gates when their code exists.

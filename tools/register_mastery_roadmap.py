#!/usr/bin/env python3
"""Register native GitHub milestone/child metadata for existing roadmap issues.

Dry run by default. Does NOT create issues, close/reopen, change bodies/labels,
force any ref, or replace a different parent/milestone. Uses the caller's
already authenticated gh CLI; never reads or prints token material.
"""
import argparse
import json
import pathlib
import re
import subprocess
import sys

REPO = "muffledcry/guitar-trainer"
ROOT = f"repos/{REPO}"
VERSION = "2026-03-10"
MANIFEST = pathlib.Path(__file__).resolve().parents[1] / "docs/roadmap/native-registration.json"


class Conflict(RuntimeError):
    pass


class GitHub:
    def request(self, method, path, data=None, missing_ok=False):
        # Only documented official API; no shell interpolation or auth extraction.
        argv = ["gh", "api", "--hostname", "github.com", "--method", method,
                "-H", "Accept: application/vnd.github+json",
                "-H", f"X-GitHub-Api-Version: {VERSION}", path]
        if data is not None:
            argv += ["--input", "-"]
        try:
            res = subprocess.run(argv, input=json.dumps(data) if data is not None else None,
                                 text=True, capture_output=True, timeout=60, check=False)
        except (OSError, subprocess.TimeoutExpired) as exc:
            raise Conflict(f"gh invocation unavailable/timed out at {method} {path}") from exc
        if res.returncode:
            if missing_ok and method == "GET" and "HTTP 404" in res.stderr:
                return None
            # Do not echo arbitrary CLI logs or potential secrets. Writes may
            # have succeeded despite a lost response: stop, re-read on rerun.
            raise Conflict(f"GitHub failed at {method} {path} (exit {res.returncode}); inspect or rerun dry-run.")
        try:
            return json.loads(res.stdout)
        except json.JSONDecodeError as exc:
            raise Conflict(f"Non-JSON GitHub response from {method} {path}") from exc

    def list_pages(self, path):
        sep = "&" if "?" in path else "?"
        out = []
        for page in range(1, 51):
            values = self.request("GET", f"{path}{sep}per_page=100&page={page}")
            if not isinstance(values, list):
                raise Conflict(f"Expected list: {path}")
            out.extend(values)
            if len(values) < 100:
                return out
        raise Conflict(f"Pagination bound exceeded: {path}")


def load_manifest():
    with MANIFEST.open(encoding="utf-8") as src:
        manifest = json.load(src)
    validate_manifest(manifest)
    return manifest


def validate_manifest(manifest):
    if manifest.get("schema_version") != 1 or manifest.get("repository") != REPO:
        raise Conflict("Wrong manifest/repository.")
    groups = manifest.get("milestones", [])
    if len(groups) != 6:
        raise Conflict("Expected six new milestone groups.")
    seen = set()
    ids = set()
    titles = set()
    keys = set()
    children = 0
    for group in groups:
        if not re.fullmatch(r"M[4-9]", group["key"]) or group["key"] in keys or group["title"] in titles:
            raise Conflict("Duplicate or invalid roadmap group.")
        keys.add(group["key"])
        titles.add(group["title"])
        child_refs = group["children"]
        if not child_refs:
            raise Conflict("Roadmap group has no child issues.")
        children += len(child_refs)
        for ref in [group["umbrella"], *child_refs]:
            if (type(ref["number"]) is not int or type(ref["id"]) is not int or
                    ref["number"] < 16 or ref["id"] <= 0 or ref["number"] in seen or ref["id"] in ids or
                    not ref["title"] or not re.fullmatch(r"<!-- guitar-mastery-roadmap:M[4-9](?:\.[1-9])? -->", ref["marker"])):
                raise Conflict("Invalid or duplicate issue identity/marker.")
            seen.add(ref["number"])
            ids.add(ref["id"])
    if children != 26 or len(seen) != 32:
        raise Conflict("Expected 6 umbrellas and 26 existing children.")


def get_issue(api, ref):
    item = api.request("GET", f"{ROOT}/issues/{ref['number']}")
    if (item.get("number") != ref["number"] or item.get("id") != ref["id"] or
            item.get("title") != ref["title"] or ref["marker"] not in (item.get("body") or "") or
            item.get("repository_url") != f"https://api.github.com/{ROOT}" or "pull_request" in item):
        raise Conflict(f"Issue #{ref['number']} identity/title/marker changed; stop.")
    return item


def find_milestone(api, group):
    milestones = api.list_pages(f"{ROOT}/milestones?state=all")
    same = [m for m in milestones if m.get("title") == group["title"]]
    version = group["title"].split(" — ", 1)[0]
    similar = [m for m in milestones if m.get("title", "").startswith(version) and m.get("title") != group["title"]]
    if similar or len(same) > 1:
        raise Conflict(f"Ambiguous existing milestone title for {version}; reconcile before writing.")
    if same and same[0].get("state") != "open":
        raise Conflict(f"Milestone {group['title']} is closed; do not reopen automatically.")
    return same[0] if same else None


def check_assignment(item, milestone, ref):
    actual = item.get("milestone")
    if actual is not None:
        if milestone is None or actual.get("number") != milestone.get("number") or actual.get("title") != milestone.get("title"):
            raise Conflict(f"Issue #{ref['number']} already belongs to a different milestone.")
        return True
    return False


def parent_for(api, child, expected):
    parent = api.request("GET", f"{ROOT}/issues/{child['number']}/parent", missing_ok=True)
    if parent is not None and (
            parent.get("id") != expected["id"] or parent.get("number") != expected["number"] or
            parent.get("repository_url") != f"https://api.github.com/{ROOT}"):
        raise Conflict(f"Issue #{child['number']} has a different parent; never reparent automatically.")
    return parent is not None


def inspect_group(api, group):
    milestone = find_milestone(api, group)
    umbrella = group["umbrella"]
    parent = get_issue(api, umbrella)
    if any(f"#{ref['number']}" not in (parent.get("body") or "") for ref in group["children"]):
        raise Conflict(f"Umbrella #{umbrella['number']} is missing a registered child checklist reference.")
    # Confirm the child endpoint is available; verify both forward and reverse
    # relationship directions. Unplanned children aren't removed by this tool.
    existing = api.list_pages(f"{ROOT}/issues/{umbrella['number']}/sub_issues")
    existing_ids = {item["id"] for item in existing}
    assigned = {}
    linked = {}
    for ref in [umbrella, *group["children"]]:
        item = get_issue(api, ref)
        assigned[ref["number"]] = check_assignment(item, milestone, ref)
        if ref != umbrella:
            linked[ref["number"]] = parent_for(api, ref, umbrella)
            if linked[ref["number"]] != (ref["id"] in existing_ids):
                raise Conflict(f"Inconsistent existing parent/child listing for #{ref['number']}.")
    return milestone, assigned, linked


def register(api, manifest, apply=False, output=print):
    validate_manifest(manifest)
    # Verify authenticated account and exact repository before any mutation.
    account = api.request("GET", "user")
    repo = api.request("GET", ROOT)
    if not account.get("login") or repo.get("full_name") != REPO:
        raise Conflict("Authenticated GitHub CLI or exact repository unavailable.")
    groups = manifest["milestones"]
    # Preflight ALL groups first, before any remote write.
    plan = [inspect_group(api, group) for group in groups]
    planned = {
        "milestones": sum(m is None for m, _, _ in plan),
        "assignments": sum(not n for _, assignments, _ in plan for n in assignments.values()),
        "links": sum(not n for _, _, links in plan for n in links.values())
    }
    for group, (milestone, assignments, links) in zip(groups, plan):
        output(f"{group['key']}: {group['title']} | "
               f"milestone {'#' + str(milestone['number']) if milestone else 'create'}; "
               f"assign {sum(not x for x in assignments.values())}; link {sum(not x for x in links.values())}")
    output(f"PLANNED {json.dumps(planned, sort_keys=True)}")
    if not apply:
        output("DRY RUN: no remote writes.")
        return planned

    written = {"milestones": 0, "assignments": 0, "links": 0}
    for group in groups:
        # Recheck prior observations before writes; no destructive retry or
        # replace_parent. Partial confirmed progress is safe to resume.
        milestone, _, _ = inspect_group(api, group)
        if milestone is None:
            milestone = api.request("POST", f"{ROOT}/milestones", {
                "title": group["title"], "description": group["description"], "state": "open"})
            if milestone.get("title") != group["title"] or milestone.get("state") != "open":
                raise Conflict("Unexpected created milestone response.")
            written["milestones"] += 1
        umbrella = group["umbrella"]
        for ref in [umbrella, *group["children"]]:
            item = get_issue(api, ref)
            if not check_assignment(item, milestone, ref):
                item = api.request("PATCH", f"{ROOT}/issues/{ref['number']}", {"milestone": milestone["number"]})
                if not check_assignment(item, milestone, ref):
                    raise Conflict(f"Milestone write not confirmed for #{ref['number']}.")
                written["assignments"] += 1
            if ref == umbrella:
                continue
            if not parent_for(api, ref, umbrella):
                api.request("POST", f"{ROOT}/issues/{umbrella['number']}/sub_issues",
                            {"sub_issue_id": ref["id"], "replace_parent": False})
                if not parent_for(api, ref, umbrella):
                    raise Conflict(f"Parent relation not confirmed for #{ref['number']}.")
                written["links"] += 1
    # Read back every milestone and parent relationship.
    for group in groups:
        milestone, assignments, links = inspect_group(api, group)
        if milestone is None or not all(assignments.values()) or not all(links.values()):
            raise Conflict("Post-write readback incomplete; rerun dry-run before retrying.")
        output(f"VERIFIED milestone #{milestone['number']} -> umbrella #{group['umbrella']['number']} + {len(links)} children")
    output(f"WRITTEN {json.dumps(written, sort_keys=True)}; VERIFIED 6 milestones, 32 assignments, 26 links.")
    return written


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true", help="Apply only missing milestone and parent metadata after checks.")
    args = parser.parse_args()
    try:
        register(GitHub(), load_manifest(), apply=args.apply)
    except (Conflict, KeyError, ValueError, OSError) as exc:
        print(f"STOP: {exc}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

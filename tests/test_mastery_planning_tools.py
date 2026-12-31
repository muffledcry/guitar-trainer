"""Offline fake-API tests: no GitHub credentials, network or repository writes."""
import copy
import importlib.util
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
def module(name):
    spec = importlib.util.spec_from_file_location(name, ROOT / "tools" / (name + ".py"))
    mod = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(mod)
    return mod

registration = module("register_mastery_roadmap")
validator = module("validate_repertoire_catalog")
MANIFEST = json.loads((ROOT / "docs/roadmap/native-registration.json").read_text(encoding="utf-8"))
CATALOG = json.loads((ROOT / "docs/repertoire/public-domain-catalog.json").read_text(encoding="utf-8"))


class FakeGitHub:
    def __init__(self):
        self.writes = []
        self.milestones = [{"number": 3, "title": "v1.3.0 — Spaced Repetition, Hardening & Docs", "state": "open"}]
        self.issues = {}
        self.parents = {}
        for group in MANIFEST["milestones"]:
            for ref in [group["umbrella"], *group["children"]]:
                item = {"number": ref["number"], "id": ref["id"], "title": ref["title"],
                        "body": ref["marker"], "repository_url": "https://api.github.com/" + registration.ROOT,
                        "milestone": None, "state": "open"}
                if ref == group["umbrella"]:
                    item["body"] += "\n" + " ".join(f"#{c['number']}" for c in group["children"])
                self.issues[ref["number"]] = item

    def list_pages(self, path):
        if path == registration.ROOT + "/milestones?state=all":
            return copy.deepcopy(self.milestones)
        if path.endswith("/sub_issues"):
            parent = int(path.split("/")[-2])
            return [copy.deepcopy(self.issues[n]) for n, p in self.parents.items() if p == parent]
        raise AssertionError(path)

    def request(self, method, path, data=None, missing_ok=False):
        if method != "GET":
            self.writes.append((method, path, copy.deepcopy(data)))
        if method == "GET" and path == "user":
            return {"login": "synthetic"}
        if method == "GET" and path == registration.ROOT:
            return {"full_name": registration.REPO}
        if method == "POST" and path == registration.ROOT + "/milestones":
            item = {"number": 4 + len(self.milestones), **data}
            self.milestones.append(item)
            return copy.deepcopy(item)
        if "/issues/" in path:
            number = int(path.split("/issues/")[1].split("/")[0])
            if method == "GET" and path.endswith("/parent"):
                p = self.parents.get(number)
                return copy.deepcopy(self.issues[p]) if p else None
            if method == "GET":
                return copy.deepcopy(self.issues[number])
            if method == "PATCH":
                self.issues[number]["milestone"] = next(copy.deepcopy(m) for m in self.milestones if m["number"] == data["milestone"])
                return copy.deepcopy(self.issues[number])
            if method == "POST" and path.endswith("/sub_issues"):
                child = next(n for n, i in self.issues.items() if i["id"] == data["sub_issue_id"])
                if child in self.parents or data["replace_parent"] is not False:
                    raise AssertionError("unsafe link request")
                self.parents[child] = number
                return copy.deepcopy(self.issues[number])
        raise AssertionError((method, path))


class RegistrationTests(unittest.TestCase):
    def run_register(self, api, apply=False):
        return registration.register(api, MANIFEST, apply=apply, output=lambda _: None)

    def test_dry_run_does_not_write(self):
        api = FakeGitHub()
        self.assertEqual(self.run_register(api), {"milestones": 6, "assignments": 32, "links": 26})
        self.assertEqual(api.writes, [])

    def test_apply_and_idempotent_rerun(self):
        api = FakeGitHub()
        self.assertEqual(self.run_register(api, True), {"milestones": 6, "assignments": 32, "links": 26})
        self.assertEqual(len(api.writes), 64)
        self.assertEqual(self.run_register(api, True), {"milestones": 0, "assignments": 0, "links": 0})
        self.assertEqual(len(api.writes), 64)
        self.assertEqual(api.milestones[0]["number"], 3)

    def test_different_parent_denied_before_mutation(self):
        api = FakeGitHub()
        api.parents[22] = 17
        with self.assertRaises(registration.Conflict):
            self.run_register(api, True)
        self.assertEqual(api.writes, [])

    def test_conflicting_milestone_denied_before_mutation(self):
        api = FakeGitHub()
        api.issues[22]["milestone"] = api.milestones[0]
        with self.assertRaises(registration.Conflict):
            self.run_register(api, True)
        self.assertEqual(api.writes, [])

    def test_changed_issue_marker_denied_before_mutation(self):
        api = FakeGitHub()
        api.issues[47]["body"] = "Unrelated work"
        with self.assertRaises(registration.Conflict):
            self.run_register(api, True)
        self.assertEqual(api.writes, [])

    def test_duplicate_version_title_denied_without_writing(self):
        api = FakeGitHub()
        api.milestones.append({"number": 4, "title": "v1.4.0 — alternative plan", "state": "open"})
        with self.assertRaises(registration.Conflict):
            self.run_register(api, True)
        self.assertEqual(api.writes, [])

    def test_resumes_partial_metadata_not_issue_state(self):
        api = FakeGitHub()
        group = MANIFEST["milestones"][0]
        milestone = {"number": 5, "title": group["title"], "state": "open"}
        api.milestones.append(milestone)
        api.issues[16]["milestone"] = milestone
        api.issues[22]["milestone"] = milestone
        api.issues[22]["state"] = "closed"
        api.parents[22] = 16
        # Fake API avoids colliding with the manually created number.
        api.milestones.append({"number": 4, "title": "unrelated work", "state": "open"})
        self.assertEqual(self.run_register(api, True), {"milestones": 5, "assignments": 30, "links": 25})
        self.assertEqual(api.issues[22]["state"], "closed")


class CatalogTests(unittest.TestCase):
    def test_exact_research_catalog_metadata_counts(self):
        self.assertEqual(validator.validate(CATALOG), {"entries": 31, "hold": 2,
                                                        "digital_candidates": 6, "distribution_approved": 0})

    def test_no_source_payload_or_approval(self):
        for key, value in [("distribution_approved", True), ("approved_territories", ["US"])]:
            data = copy.deepcopy(CATALOG)
            data["entries"][0]["rights"][key] = value
            with self.assertRaises(ValueError):
                validator.validate(data)
        data = copy.deepcopy(CATALOG)
        data["entries"][0]["asset"]["path"] = "unreviewed.musicxml"
        with self.assertRaises(ValueError):
            validator.validate(data)

    def test_hold_and_source_date_cannot_be_silently_promoted(self):
        data = copy.deepcopy(CATALOG)
        data["entries"][0]["edition_year_max"] = 2001
        with self.assertRaises(ValueError):
            validator.validate(data)
        data = copy.deepcopy(CATALOG)
        next(e for e in data["entries"] if e["priority"] == "HOLD")["priority"] = "P0"
        with self.assertRaises(ValueError):
            validator.validate(data)

    def test_duplicate_ids_and_dangling_audit_link_deny(self):
        data = copy.deepcopy(CATALOG)
        data["entries"].append(copy.deepcopy(data["entries"][0]))
        with self.assertRaises(ValueError):
            validator.validate(data)
        data = copy.deepcopy(CATALOG)
        data["existing_bundled_audit"][0]["candidate_id"] = "wrong"
        with self.assertRaises(ValueError):
            validator.validate(data)


if __name__ == "__main__":
    unittest.main()

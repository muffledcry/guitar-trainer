"""Offline synthetic-only report validation regression; never real grades."""
import copy
import importlib.util
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
SPEC = importlib.util.spec_from_file_location("gate", ROOT/"tools/check_a_platform_report.py")
gate = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(gate)
PLAN = json.loads((ROOT/"docs/roadmap/a-platform-gates.json").read_text(encoding="utf-8"))
NATIVE = json.loads((ROOT/"docs/roadmap/native-registration.json").read_text(encoding="utf-8"))


def section(kind,sha="a"*64):
    p=PLAN[kind]
    return {"hard_gates":{g:{"passed":True,"evidence":["synthetic fixture ref"]} for g in p["hard_gates"]},
            "reviews":[{"reviewer":n,"independent":True,"artifact_sha256":sha,"scope_reviewed":True,
                        "scores":copy.deepcopy(p["targets"]),
                        "evidence":{d:["synthetic fixture ref"] for d in p["weights"]}}
                        for n in ("fake reviewer 1","fake reviewer 2")]}


def report(m="M4"):
    result={"schema_version":1,"milestone":m,"commit":"c"*40,"tree":"d"*40,
            "artifact_sha256":"a"*64,"milestone_scope_reviewed":True,"design":section("design")}
    if m=="M9":
        result["product"]=section("product")
        result["prior_milestone_design_refs"]={f"M{n}":["synthetic prior ref"] for n in range(4,9)}
    return result


class APlatformGateTests(unittest.TestCase):
    def check(self,r):
        return gate.check_report(r,PLAN)

    def test_correct_original_product_and_new_separate_design_plan(self):
        self.assertEqual(gate.validate_plan(PLAN,NATIVE),{"milestones":6,"issues":32,"design_required":6,
            "product_target":"90.16","design_target":"90.0"})

    def test_each_milestone_requires_design_a(self):
        for n in range(4,10):
            r=report(f"M{n}")
            self.assertEqual(self.check(r)["status"],"STRUCTURALLY_ELIGIBLE_NOT_QUALIFIED")
            r.pop("design")
            self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")

    def test_high_product_score_does_not_offset_design_failure(self):
        r=report("M9")
        for rev in r["product"]["reviews"]:
            rev["scores"]={k:5 for k in PLAN["product"]["weights"]}
        r["design"]["reviews"][0]["scores"]["V1"]=4
        self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")
        self.assertTrue(any("V1" in x for x in self.check(r)["blockers"]))

    def test_design_a_does_not_offset_product_floor_or_absent_evidence(self):
        r=report("M9")
        r["product"]["reviews"][0]["scores"]["D9"]=2
        r["product"]["hard_gates"]["actual_optional_human_review_and_ensemble"]={"passed":False,"evidence":[]}
        self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")
        self.assertTrue(any("D9" in x for x in self.check(r)["blockers"]))

    def test_hard_gate_and_missing_reference_hold(self):
        r=report()
        r["design"]["hard_gates"]["visual_identity_no_blue"]["passed"]=False
        r["design"]["reviews"][0]["evidence"]["V2"]=[]
        self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")

    def test_reused_reviewer_old_artifact_and_empty_score_hold(self):
        for variant in ("reviewer","artifact","score"):
            r=report()
            if variant=="reviewer":
                r["design"]["reviews"][1]["reviewer"]="FAKE REVIEWER 1"
            if variant=="artifact":
                r["design"]["reviews"][1]["artifact_sha256"]="b"*64
            if variant=="score":
                del r["design"]["reviews"][1]["scores"]["V3"]
            self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")

    def test_threshold_or_milestone_weakened_plan_rejected(self):
        for key in ("min","stage","mapping"):
            p=copy.deepcopy(PLAN)
            if key=="min":
                p["design"]["min_specific"]["V1"]=3.5
            if key=="stage":
                p["milestones"][0]["design_gate_required"]=False
            if key=="mapping":
                p["milestones"][0]["children"].pop()
            with self.assertRaises(ValueError):
                gate.validate_plan(p,NATIVE)

    def test_no_product_grade_before_final_or_prior_report_omission(self):
        r=report();r["product"]=section("product")
        self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")
        r=report("M9");del r["prior_milestone_design_refs"]["M6"]
        self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")

    def test_no_fake_hash_or_false_claimed_scope(self):
        r=report();r["artifact_sha256"]="0"*64;r["milestone_scope_reviewed"]=False
        self.assertEqual(self.check(r)["status"],"STRUCTURAL_HOLD")

    def test_docs_snapshots_all_32_have_specific_r3_and_design(self):
        for group in NATIVE["milestones"]:
            path=ROOT/"docs/roadmap/specifications"/(group["key"]+".md")
            parts=path.read_text(encoding="utf-8").split("\n## [#")[1:]
            self.assertEqual(len(parts),1+len(group["children"]))
            for part in parts:
                self.assertIn("Roadmap revision 3 — owner-approved A-platform and independent A design",part)
                self.assertIn("DESIGN_AESTHETICS_STANDARD.md",part)
                self.assertIn("- [ ]",part)
        m4=(ROOT/"docs/roadmap/specifications/M4.md").read_text(encoding="utf-8")
        self.assertIn("Restored explicit release checklist",m4)
        self.assertLess(m4.index("Owner of A0 visual foundation"),m4.index("v1.4.0: Secure local listening"))


if __name__=="__main__":
    unittest.main()

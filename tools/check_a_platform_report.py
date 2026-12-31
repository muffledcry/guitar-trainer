#!/usr/bin/env python3
"""Offline, fail-closed planning and report-shape checker.

Never awards an actual grade, authenticates a reviewer, evaluates UI pixels,
verifies consent/data, runs Android or permits a release. An eligible report
is a prerequisite for independent human adjudication, not a certification.
"""
import argparse
import json
import math
import re
from decimal import Decimal
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
PLAN = ROOT / "docs/roadmap/a-platform-gates.json"
REG = ROOT / "docs/roadmap/native-registration.json"
PRODUCT_WEIGHTS = {"D1":18,"D2":16,"D3":14,"D4":14,"D5":12,"D6":8,"D7":6,"D8":7,"D9":5}
DESIGN_WEIGHTS = {"V1":30,"V2":20,"V3":20,"V4":15,"V5":15}
DESIGN_HARD = ["visual_identity_no_blue","actual_contrast_and_noncolor_status","touch_focus_keyboard_talkback","responsive_window_font_hinge_and_motion","musical_visual_accuracy_and_legibility","primary_task_navigation_and_state","truthful_permission_and_error_states","native_visual_capture_and_walkthrough","no_visual_blockers_owner_acceptance"]
PRODUCT_HARD = ["original_four_stage_checks","independent_no_teacher_path","independent_no_mic_path","privacy","safety","rights_and_musical_quality","independent_learning_and_delayed_transfer","qualified_feedback_route_and_abstention","active_playing_persistence","actual_optional_human_review_and_ensemble","artifact_specific_native_and_content_evidence"]
MIN_DESIGN = {"V1": 4.5}
MIN_PRODUCT = {"D3": 4, "D4": 4, "D5": 4}


def numeric(value):
    return type(value) is int or (type(value) is float and math.isfinite(value))


def score(weights, scores):
    if not isinstance(scores, dict) or set(scores) != set(weights):
        raise ValueError("Exact score dimension set required")
    total = Decimal("0")
    for name, weight in weights.items():
        v = scores[name]
        if not numeric(v) or not 0 <= v <= 5:
            raise ValueError(f"Invalid score for {name}")
        total += Decimal(str(v)) * Decimal(weight) / 5
    return total


def validate_plan(plan, native):
    if plan.get("schema_version") != 1:
        raise ValueError("Unexpected plan schema")
    for label, weights, specific, minimum, hard in (
        ("product", PRODUCT_WEIGHTS, MIN_PRODUCT, 3.5, PRODUCT_HARD),
        ("design", DESIGN_WEIGHTS, MIN_DESIGN, 4, DESIGN_HARD),
    ):
        p = plan[label]
        if (p["weights"] != weights or sum(p["weights"].values()) != 100
                or p["pass_total"] != 85 or p["min_dimension"] != minimum
                or p["min_specific"] != specific or p["hard_gates"] != hard):
            raise ValueError(f"{label} owner-approved requirements changed")
        if score(weights, p["targets"]) != Decimal(str(p["target_total"])):
            raise ValueError(f"{label} target arithmetic wrong")
    if plan["product"]["target_total"] != 90.16 or plan["design"]["target_total"] != 90:
        raise ValueError("Planning targets changed")
    if plan["design"]["independent_reviewers_min"] != 2:
        raise ValueError("Independent design review minimum changed")
    ms = plan["milestones"]
    if [m["key"] for m in ms] != [f"M{n}" for n in range(4,10)] or len(ms) != len(native["milestones"]):
        raise ValueError("Wrong milestone set")
    expected_slices = [["A0","A1","A2"],["A3"],["A4"],["A5"],["A6"],["A7"]]
    for pos, (m, n) in enumerate(zip(ms, native["milestones"])):
        if (m["key"] != n["key"] or m["umbrella"] != n["umbrella"]["number"]
                or m["children"] != [c["number"] for c in n["children"]]
                or m.get("design_gate_required") is not True
                or m.get("final_product_grade") is not (pos == 5)
                or m["slices"] != expected_slices[pos]):
            raise ValueError("Milestone/slice identity or A-design gate drift")
    r = plan["repertoire"]
    if (r["goal_family_count"] != 6
            or r["stage_minimum_choices"] != {"Beginner":3,"Foundation":3,"Intermediate":3,"Advanced":2,"Mastery":2}
            or r["total_choice_slots"] != 78
            or r["goal_family_count"] * sum(r["stage_minimum_choices"].values()) != 78):
        raise ValueError("Repertoire choice floor drift")
    return {"milestones":len(ms), "issues":sum(1+len(m["children"]) for m in ms),
            "design_required":len(ms), "product_target":str(score(PRODUCT_WEIGHTS,plan["product"]["targets"])),
            "design_target":str(score(DESIGN_WEIGHTS,plan["design"]["targets"]))}


def evidence_refs(value):
    # References are unverified text identifiers. A human must inspect them.
    return (isinstance(value,list) and len(value)>0
        and all(isinstance(x,str) and x.strip() and x.strip().lower() not in {"tbd","none","n/a","unknown"} for x in value))


def sha(value, lengths):
    return (isinstance(value,str) and len(value) in lengths
        and re.fullmatch(r"[0-9a-f]+",value) is not None and value != "0"*len(value))


def check_section(section, plan, artifact, label):
    blockers = []
    if not isinstance(section,dict):
        return {}, [f"{label}: missing report"]
    hard = section.get("hard_gates")
    if not isinstance(hard,dict) or set(hard)!=set(plan["hard_gates"]):
        blockers.append(f"{label}: exact hard gate set missing or changed")
        hard = hard if isinstance(hard,dict) else {}
    for key in plan["hard_gates"]:
        check = hard.get(key)
        if not isinstance(check,dict) or check.get("passed") is not True or not evidence_refs(check.get("evidence")):
            blockers.append(f"{label}: missing/failed hard gate {key}")
    reviews = section.get("reviews")
    if not isinstance(reviews,list) or len(reviews)<2:
        return {}, blockers+[f"{label}: need at least two independent reviews"]
    seen = set()
    totals = {}
    for index,r in enumerate(reviews):
        if not isinstance(r,dict):
            blockers.append(f"{label}: invalid reviewer {index}")
            continue
        name = r.get("reviewer")
        if (not isinstance(name,str) or not name.strip() or name.strip().lower() in {"tbd","unknown","none"}
                or name.strip().casefold() in seen or r.get("independent") is not True
                or r.get("artifact_sha256") != artifact or r.get("scope_reviewed") is not True):
            blockers.append(f"{label}: review identity/scope/artifact missing or reused ({index})")
            continue
        seen.add(name.strip().casefold())
        scores = r.get("scores")
        refs = r.get("evidence")
        if (not isinstance(refs,dict) or set(refs)!=set(plan["weights"])
                or not all(evidence_refs(v) for v in refs.values())):
            blockers.append(f"{label}: missing per-dimension references ({name})")
        try:
            total = score(plan["weights"],scores)
        except (ValueError,TypeError):
            blockers.append(f"{label}: invalid score dimensions ({name})")
            continue
        totals[name] = str(total)
        if total < plan["pass_total"]:
            blockers.append(f"{label}: weighted threshold failed ({name})")
        for dim,v in scores.items():
            if v < max(plan["min_dimension"],plan["min_specific"].get(dim,0)):
                blockers.append(f"{label}: hard dimension floor {dim} failed ({name})")
    if len(seen)<2:
        blockers.append(f"{label}: <2 distinct claimed independent reviews")
    return totals,blockers


def check_report(report, plan):
    blockers = []
    if report.get("schema_version") != 1:
        blockers.append("Wrong report schema")
    if not sha(report.get("commit"),{40,64}) or not sha(report.get("tree"),{40,64}) or not sha(report.get("artifact_sha256"),{64}):
        blockers.append("Exact nonzero commit/tree/artifact SHA required")
    ms = next((m for m in plan["milestones"] if m["key"]==report.get("milestone")),None)
    if ms is None:
        return {"status":"STRUCTURAL_HOLD","blockers":blockers+["Unknown milestone"]}
    if report.get("milestone_scope_reviewed") is not True:
        blockers.append("Missing entire shipped milestone scope review")
    artifact = report.get("artifact_sha256")
    design, errors = check_section(report.get("design"),plan["design"],artifact,"design")
    blockers += errors
    totals = {"design":design}
    if ms["final_product_grade"]:
        pro, errors = check_section(report.get("product"),plan["product"],artifact,"product")
        totals["product"] = pro
        blockers += errors
        # Exact refs to all earlier accepted milestone reports are required,
        # but not re-used as proof of this final artifact's visual quality.
        prior = report.get("prior_milestone_design_refs")
        if (not isinstance(prior,dict) or set(prior)!={f"M{n}" for n in range(4,9)}
                or not all(evidence_refs(v) for v in prior.values())):
            blockers.append("Missing earlier milestone A-design proof references")
    elif "product" in report:
        blockers.append("Final product grade belongs at M9, not a preview")
    return {"status":"STRUCTURAL_HOLD" if blockers else "STRUCTURALLY_ELIGIBLE_NOT_QUALIFIED",
            "totals":totals,"blockers":blockers,
            "note":"Independent reviewers and owner must verify actual evidence, reviewer identity and native/content/learning/release gates. This tool does not award grades or authorize release."}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--report",type=Path,help="Check structure of actual candidate evidence report (offline)")
    args = parser.parse_args()
    try:
        plan = json.loads(PLAN.read_text(encoding="utf-8"))
        native = json.loads(REG.read_text(encoding="utf-8"))
        summary = validate_plan(plan,native)
        if args.report is None:
            print(json.dumps({"status":"PLAN_CONSISTENT_NOT_QUALIFIED","summary":summary},indent=2))
            return 0
        report = json.loads(args.report.read_text(encoding="utf-8"))
        if not isinstance(report,dict):
            raise ValueError("Report must be object")
        result = check_report(report,plan)
        print(json.dumps(result,indent=2))
        return 1 if result["blockers"] else 0
    except (ValueError,KeyError,TypeError,OSError) as err:
        print(json.dumps({"status":"STRUCTURAL_HOLD","error":str(err)}))
        return 1


if __name__ == "__main__":
    raise SystemExit(main())

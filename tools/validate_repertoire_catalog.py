#!/usr/bin/env python3
"""Offline metadata checks only. This does not clear rights or verify music."""
import json
from pathlib import Path
import re
import sys
from urllib.parse import urlparse

DEFAULT = Path(__file__).resolve().parents[1] / "docs/repertoire/public-domain-catalog.json"
STATUSES = {"transcribe_review", "transcribe_original_arrangement_review",
            "convert_review", "convert_original_arrangement_review",
            "verify_existing_abc_against_historical_score",
            "us_only_transcribe_original_arrangement_review", "hold_edition_date"}
ASSET_KEYS = {"source_sha256", "asset_sha256", "format", "path", "arrangement_credit",
              "transcription_reviewer", "rights_reviewer", "reviewed_at"}


def require(value, message):
    if not value:
        raise ValueError(message)


def validate(data):
    require(data["schema_version"] == 1 and data["policy"]["edition_year_cutoff"] == 1930
            and data["policy"]["never_import_automatically"] is True, "unexpected catalog policy")
    ids = set()
    counts = {"entries": 0, "hold": 0, "digital_candidates": 0, "distribution_approved": 0}
    entry_keys = {"id", "title", "creator", "edition_date", "edition_year_max", "date_basis", "edition",
                  "source_url", "source_ids", "source_format", "ingestion_status", "difficulty", "skills",
                  "priority", "rights", "asset", "notes"}
    for entry in data["entries"]:
        key = entry["id"]
        require(set(entry) == entry_keys, f"{key}: unexpected/missing fields")
        require(re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", key) and key not in ids, f"invalid/duplicate id: {key}")
        ids.add(key)
        for field in ("title", "creator", "edition_date", "edition", "difficulty", "notes"):
            require(isinstance(entry[field], str) and entry[field].strip(), f"{key}: missing {field}")
        url = urlparse(entry["source_url"])
        require(url.scheme == "https" and url.hostname and not url.username and not url.password,
                f"{key}: insecure/invalid source URL")
        require(isinstance(entry["source_ids"], list) and entry["source_ids"] and
                all(isinstance(i, str) and i for i in entry["source_ids"]) and
                len(set(entry["source_ids"])) == len(entry["source_ids"]), f"{key}: bad source IDs")
        require(isinstance(entry["skills"], list) and entry["skills"] and
                all(isinstance(s, str) and s for s in entry["skills"]), f"{key}: no skill tags")
        require(entry["priority"] in {"P0", "P1", "P2", "HOLD"}, f"{key}: priority")
        require(entry["source_format"] in {"historical_scan", "lilypond_midi"}, f"{key}: format")
        require(entry["ingestion_status"] in STATUSES, f"{key}: unexpected status")
        right = entry["rights"]
        require(set(right) == {"screening_status", "digital_encoding", "distribution_approved", "approved_territories"},
                f"{key}: rights fields")
        require(right["distribution_approved"] is False and right["approved_territories"] == [],
                f"{key}: research catalog cannot approve distribution")
        require(set(entry["asset"]) == ASSET_KEYS and all(v is None for v in entry["asset"].values()),
                f"{key}: research catalog cannot contain score assets")
        if entry["priority"] == "HOLD":
            require(entry["date_basis"] == "unverified" and entry["edition_year_max"] is None and
                    entry["ingestion_status"] == "hold_edition_date" and
                    right["screening_status"] == "hold_unverified_edition", f"{key}: invalid hold")
            counts["hold"] += 1
        else:
            year = entry["edition_year_max"]
            require(type(year) is int and 0 < year <= 1930 and
                    entry["date_basis"] in {"dated", "approximate", "archive_bound"}, f"{key}: ineligible date")
            require(entry["ingestion_status"] != "hold_edition_date" and
                    right["screening_status"] in {"historical_us_candidate", "historical_archive_bound_candidate",
                    "us_only_candidate"}, f"{key}: invalid screening")
        if entry["source_format"] == "lilypond_midi":
            require(entry["ingestion_status"] in {"convert_review", "convert_original_arrangement_review"},
                    f"{key}: invalid digital conversion route")
            counts["digital_candidates"] += 1
        counts["entries"] += 1
    require(ids, "empty catalog")
    audit = data["existing_bundled_audit"]
    require(len({row["id"] for row in audit}) == len(audit), "duplicate existing audit IDs")
    for row in audit:
        require(row["candidate_id"] is None or row["candidate_id"] in ids, "dangling audit candidate")
        require(row["action"], "missing audit action")
    return counts


def main():
    try:
        path = Path(sys.argv[1]) if len(sys.argv) == 2 else DEFAULT
        if len(sys.argv) > 2:
            raise ValueError("usage: validate_repertoire_catalog.py [catalog.json]")
        with path.open(encoding="utf-8") as src:
            result = validate(json.load(src))
        print(json.dumps(result, sort_keys=True))
        print("METADATA VALID ONLY; no historical/rights/notation/asset approval.")
        return 0
    except (OSError, KeyError, TypeError, ValueError) as exc:
        print(f"INVALID: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())

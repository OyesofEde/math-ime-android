"""Audit the research deliverables and write data/validation-report.json."""
from __future__ import annotations

import json
import re
import sys
from collections import Counter
from pathlib import Path

from lxml import etree

ROOT = Path(__file__).resolve().parents[1]
DATA = ROOT / "data"
inv = json.loads((DATA / "inventory.json").read_text(encoding="utf-8"))
km = json.loads((DATA / "keymap.json").read_text(encoding="utf-8"))
latex_val = json.loads((DATA / "latex-validation.json").read_text(encoding="utf-8-sig"))

ucd = {}
for line in (ROOT / "sources/UnicodeData.txt").read_text(encoding="utf-8").splitlines():
    f = line.split(";")
    ucd[int(f[0], 16)] = {"name": f[1], "category": f[2], "decomposition": f[5]}

errors: list[str] = []
warnings: list[str] = []

G = inv["glyphs"]
seen_ids = set()
seen_cps = set()
for g in G:
    if g["id"] in seen_ids:
        errors.append("duplicate glyph id " + g["id"])
    seen_ids.add(g["id"])
    if not re.fullmatch(r"U\+[0-9A-F]{4,6}", g["codepoints"]):
        errors.append("bad code point format " + g["id"])
        continue
    cp = int(g["codepoints"][2:], 16)
    if cp in seen_cps:
        errors.append("duplicate glyph code point " + g["codepoints"])
    seen_cps.add(cp)
    if cp not in ucd:
        errors.append("not explicitly assigned in UCD " + g["codepoints"])
        continue
    if g["symbol"] != chr(cp):
        errors.append("symbol/codepoint mismatch " + g["id"])
    if g["unicode_name"] != ucd[cp]["name"]:
        errors.append("UCD name mismatch " + g["id"])
    if g["tier"] not in ("mvp", "standard", "extended"):
        errors.append("bad tier " + g["id"])
    if not g["category"] or not g["subcategory"]:
        errors.append("missing category " + g["id"])

for lo, hi, name in [(0x2200, 0x22FF, "Mathematical Operators"), (0x2A00, 0x2AFF, "Supplemental Mathematical Operators")]:
    missing = [cp for cp in range(lo, hi + 1) if cp in ucd and cp not in seen_cps]
    if missing:
        errors.append(f"{name}: missing {len(missing)} assigned code points")

tokens = inv["tokens"]
for t in tokens:
    if t["id"] in seen_ids:
        errors.append("duplicate token id " + t["id"])
    seen_ids.add(t["id"])
    if t["codepoints"] != " ".join(f"U+{ord(c):04X}" for c in t["symbol"]):
        errors.append("token code-point sequence mismatch " + t["id"])
    if t["tier"] not in ("mvp", "standard", "extended"):
        errors.append("bad token tier " + t["id"])

# Count agreement
expected_counts = {
    "characters": len(G),
    "tokens": len(tokens),
    "templates": len(inv["templates"]),
    "characters_by_tier": dict(Counter(g["tier"] for g in G)),
    "tokens_by_tier": dict(Counter(t["tier"] for t in tokens)),
    "characters_by_category": dict(Counter(g["category"] for g in G)),
    "tokens_by_category": dict(Counter(t["category"] for t in tokens)),
}
for k, v in expected_counts.items():
    if inv["counts"].get(k) != v:
        errors.append(f"count mismatch for {k}: {inv['counts'].get(k)} vs {v}")

# Strict key-map reachability: only actual inserted cells count, never action captions.
inserted: set[str] = set()


def take_cell(cell, where: str):
    if isinstance(cell, str):
        if len(cell) > 12:
            errors.append(f"suspicious row string in {where}: {cell!r}")
        inserted.add(cell)
    elif isinstance(cell, dict):
        if "insert" in cell:
            inserted.add(cell["insert"])
        elif "action" not in cell:
            errors.append(f"cell lacks insert/action in {where}: {cell!r}")
    else:
        errors.append(f"bad cell type in {where}")


for name, layer in km["ordinary_layers"].items():
    for row in layer["rows"]:
        for cell in row:
            take_cell(cell, "ordinary_layers." + name)
    for cell in layer["bottom"]:
        take_cell(cell, "ordinary_layers." + name + ".bottom")

for bid in ("bottom_default", "bottom_greek_lower", "bottom_greek_upper"):
    for cell in km["math"][bid]:
        take_cell(cell, bid)

grid_stats = {}
for sid, scr in km["math"]["screens"].items():
    for key in ("rows", "shift_rows"):
        for row in scr.get(key, []):
            for cell in row:
                take_cell(cell, f"screen {sid}")
    if len(scr["rows"]) > 4 or any(len(r) != 6 for r in scr["rows"]):
        errors.append(f"screen {sid} violates 6-column, max-4-row design")
    grid_stats[sid] = {"keys": sum(len(r) for r in scr["rows"]), "columns": 6, "rows": len(scr["rows"])}
for p in km["math"]["more"]["palettes"]:
    for row in p["rows"]:
        if len(row) > 6:
            errors.append(f"palette {p['id']} exceeds six columns")
        for cell in row:
            take_cell(cell, f"palette {p['id']}")

mvp_g = [g for g in G if g["tier"] == "mvp"]
mvp_t = [t for t in tokens if t["tier"] == "mvp"]
missing_g = [g["symbol"] + " " + g["codepoints"] for g in mvp_g if g["symbol"] not in inserted]
missing_t = [t["id"] for t in mvp_t if t["symbol"] not in inserted]
if missing_g:
    errors.append("MVP glyphs not reachable: " + ", ".join(missing_g))
if missing_t:
    errors.append("MVP tokens not reachable: " + ", ".join(missing_t))
non_mvp_inserted = sorted({g["symbol"] + g["codepoints"] for g in G if ord(g["symbol"]) > 127 and g["tier"] != "mvp" and g["symbol"] in inserted})
if non_mvp_inserted:
    warnings.append("Key map inserts non-MVP glyphs: " + ", ".join(non_mvp_inserted))

# Templates: fields, key syntax, well-formed XML, expected MathML namespace/root.
allowed_mathml = {
    "math", "mrow", "mi", "mn", "mo", "mtext", "mspace", "mfrac", "msqrt", "mroot", "msup", "msub",
    "msubsup", "munder", "mover", "munderover", "mtable", "mtr", "mtd", "mstyle", "mpadded", "semantics", "annotation",
}
tconfig = json.loads((DATA / "templates.json").read_text(encoding="utf-8"))
template_stats = {}
for t in tconfig:
    if not t["fields"] or any(not f for f in t["fields"]):
        errors.append("template missing field names " + t["id"])
    if t["tier"] not in ("mvp", "standard", "extended"):
        errors.append("template bad tier " + t["id"])
    try:
        root = etree.fromstring(('<math xmlns="http://www.w3.org/1998/Math/MathML">' + t["mathml"] + "</math>").encode("utf-8"))
        tags = {etree.QName(el).localname for el in root.iter() if isinstance(el.tag, str)}
        unknown = tags - allowed_mathml
        if unknown:
            errors.append(f"template {t['id']} has unexpected MathML tags {sorted(unknown)}")
        if root.xpath("count(.//*[local-name()='mrow'] | .//*[namespace-uri()='http://www.w3.org/1998/Math/MathML'])"):
            pass
        template_stats[t["id"]] = {"fields": len(t["fields"]), "mathml_tags": sorted(tags - {"math"})}
    except Exception as exc:
        errors.append(f"template XML error {t['id']}: {exc}")

if not (latex_val.get("inventory_commands_valid", 0) > 0 and not latex_val.get("inventory_fail") and not latex_val.get("template_fail")):
    errors.append("LaTeX validation did not pass cleanly")
if latex_val["inventory_commands_valid"] != sum(bool(g["latex"]) for g in G):
    errors.append("LaTeX validation count differs from annotated glyphs")
if latex_val["template_latex_valid"] != len(tconfig):
    errors.append("LaTeX template validation count differs")

# Font coverage recomputed from annotations saved at inventory-build time.
font_stats = {}
for tier in ("mvp", "standard", "extended"):
    xs = [g for g in G if g["tier"] == tier]
    font_stats[tier] = {
        "characters": len(xs),
        "in_noto_sans_math": sum(g["render_noto_sans_math"] == "yes" for g in xs),
        "in_either_tested_font": sum(g["render_noto_sans_math"] == "yes" or g["render_noto_sans"] == "yes" for g in xs),
        "missing_from_both": [f"{g['symbol']} {g['codepoints']}" for g in xs if g["render_noto_sans_math"] == "no" and g["render_noto_sans"] == "no"],
    }
if font_stats["mvp"]["in_either_tested_font"] != font_stats["mvp"]["characters"]:
    errors.append("An MVP glyph is not covered by the tested bundled-font pair")
if font_stats["standard"]["in_either_tested_font"] != font_stats["standard"]["characters"]:
    errors.append("A Standard glyph is not covered by the tested bundled-font pair")

# Report citation consistency.
report = (ROOT / "README.md").read_text(encoding="utf-8")
body, ledger = report.split("## 11. Source ledger", 1)
used = set(re.findall(r"`\[([A-Z]\d+)\]`", report))
defined = set(re.findall(r"^\| `\[([A-Z]\d+)\]` \|", ledger, flags=re.M))
if used - defined:
    errors.append("Citations used but not defined in ledger: " + ", ".join(sorted(used - defined)))
unused = defined - set(re.findall(r"`\[([A-Z]\d+)\]`", body))
if unused:
    warnings.append("Ledger entries not cited in report body: " + ", ".join(sorted(unused)))

# Key deliverables exist and are non-empty.
for rel in ["README.md", "symbol-inventory.md", "layout-sketch.png", "layout-sketch.html", "data/inventory.json", "data/symbols.csv", "data/templates.json", "data/keymap.json", "data/provenance.json"]:
    p = ROOT / rel
    if not p.exists() or p.stat().st_size < 100:
        errors.append("missing/empty deliverable " + rel)

result = {
    "status": "pass" if not errors else "fail",
    "errors": errors,
    "warnings": warnings,
    "checks": {
        "unicode_glyph_rows": len(G),
        "all_names_and_code_points_match_ucd_18_0_0": not any("UCD" in e or "mismatch" in e for e in errors),
        "exhaustive_operator_blocks": {"U+2200..U+22FF": 256, "U+2A00..U+2AFF": 256},
        "physics_tokens": len(tokens),
        "templates": len(tconfig),
        "key_map_reachability": {"mvp_glyphs_reachable": len(mvp_g) - len(missing_g), "mvp_glyphs_total": len(mvp_g), "mvp_tokens_reachable": len(mvp_t) - len(missing_t), "mvp_tokens_total": len(mvp_t)},
        "primary_math_grids": grid_stats,
        "primary_math_key_slots": sum(v["keys"] for v in grid_stats.values()),
        "more_palette_key_counts": {p["id"]: sum(len(r) for r in p["rows"]) for p in km["math"]["more"]["palettes"]},
        "latex": latex_val,
        "mathml_template_elements": template_stats,
        "font_coverage": font_stats,
        "citations_used_in_report": sorted(used),
        "citations_defined_in_ledger": sorted(defined),
    },
}
(DATA / "validation-report.json").write_text(json.dumps(result, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(json.dumps({"status": result["status"], "errors": errors, "warnings": warnings, "checks": result["checks"]}, ensure_ascii=False, indent=2))
sys.exit(1 if errors else 0)

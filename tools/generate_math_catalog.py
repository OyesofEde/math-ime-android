"""Generate typed Kotlin key tables from the reviewed research keymap.

Input : data/keymap.json (copied from math-ime-research/data/keymap.json)
Output: app/src/main/java/com/mathime/keyboard/catalog/GeneratedMathCatalog.kt

Only the primary math screens/tabs are emitted in v0.1.0. The generator is
deterministic, checks the 6-column design invariant, and never invents a
symbol: every glyph/token comes from the approved keymap JSON.
"""
from __future__ import annotations

import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "data/keymap.json"
OUT = ROOT / "app/src/main/java/com/mathime/keyboard/catalog/GeneratedMathCatalog.kt"


def kt(value: str) -> str:
    # JSON string syntax is valid Kotlin for these escapes; escape Kotlin's $ template marker.
    return json.dumps(value, ensure_ascii=False).replace("$", r"\$")


def rows_literal(rows: list[list[str]], indent: str = "        ") -> str:
    lines = ["listOf("]
    for row in rows:
        lines.append(indent + "    listOf(" + ", ".join(kt(v) for v in row) + "),")
    lines.append(indent + ")")
    return "\n".join(lines)


def main() -> None:
    raw = SOURCE.read_bytes()
    data = json.loads(raw.decode("utf-8"))
    math = data["math"]
    tabs = math["tabs"]
    screens = math["screens"]
    assert [t["id"] for t in tabs] == ["basics", "greek", "sets_logic", "calculus", "physics", "more"]
    for tab_id in ["basics", "greek", "sets_logic", "calculus", "physics"]:
        rows = screens[tab_id]["rows"]
        assert len(rows) <= 4 and all(len(r) == 6 for r in rows)
        assert all(isinstance(v, str) and v for r in rows for v in r)
    greek_upper = screens["greek"]["shift_rows"]
    assert len(greek_upper) == len(screens["greek"]["rows"])
    assert all(len(r) == 6 for r in greek_upper)
    assert all(a != b for rl, ru in zip(screens["greek"]["rows"], greek_upper) for a, b in zip(rl, ru))
    palettes = math["more"]["palettes"]
    assert [p["id"] for p in palettes] == ["powers_super", "powers_sub", "linear", "fractions", "number_sets"]
    for pal in palettes:
        assert 1 <= len(pal["rows"]) <= 4 and all(1 <= len(r) <= 6 for r in pal["rows"])
        assert all(isinstance(v, str) and v for r in pal["rows"] for v in r)

    lines = [
        "// GENERATED FILE — do not edit by hand.",
        "// Source: data/keymap.json (approved research keymap).",
        f"// Source SHA-256: {hashlib.sha256(raw).hexdigest()}",
        "// Regenerate: python tools/generate_math_catalog.py",
        "package com.mathime.keyboard.catalog",
        "",
        "internal data class GeneratedTab(",
        "    val id: String,",
        "    val glyph: String,",
        "    val label: String,",
        "    val accessibleName: String",
        ")",
        "",
        "internal object GeneratedMathCatalog {",
        f"    const val SOURCE_SHA256 = {kt(hashlib.sha256(raw).hexdigest())}",
        "",
        "    val tabs: List<GeneratedTab> = listOf(",
    ]
    for t in tabs:
        lines.append("        GeneratedTab(" + ", ".join(kt(t[k]) for k in ("id", "glyph", "label", "accessible_name")) + "),")
    lines += ["    )", ""]
    lines += ["    val morePalettes: List<GeneratedPalette> = listOf("]
    for pal in palettes:
        lines += [
            "        GeneratedPalette(",
            f"            id = {kt(pal['id'])},",
            f"            label = {kt(pal['label'])},",
            f"            title = {kt(pal['title'])},",
            "            rows = " + rows_literal(pal["rows"], "            ") + ",",
            "        ),",
        ]
    lines += ["    )", ""]
    for tab_id in ["basics", "greek", "sets_logic", "calculus", "physics"]:
        lines.append(f"    val {tab_id}: List<List<String>> =")
        lines.append(rows_literal(screens[tab_id]["rows"]))
        lines.append("")
    lines.append("    val greekUpper: List<List<String>> =")
    lines.append(rows_literal(greek_upper))
    lines += ["}", ""]
    # Insert GeneratedPalette declaration before the object.
    decl_index = lines.index("internal object GeneratedMathCatalog {")
    lines[decl_index:decl_index] = [
        "internal data class GeneratedPalette(",
        "    val id: String,",
        "    val label: String,",
        "    val title: String,",
        "    val rows: List<List<String>>",
        ")",
        "",
    ]
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text("\n".join(lines), encoding="utf-8")
    print(f"wrote {OUT.relative_to(ROOT)} from {SOURCE.relative_to(ROOT)} ({len(raw)} bytes)")


if __name__ == "__main__":
    main()

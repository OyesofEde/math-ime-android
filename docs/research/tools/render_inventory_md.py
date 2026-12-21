"""Render the machine-readable inventory as a grouped, human-readable appendix."""
from __future__ import annotations

import json
from collections import OrderedDict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
inv = json.loads((ROOT / "data/inventory.json").read_text(encoding="utf-8"))
TIER_ORDER = {"mvp": 0, "standard": 1, "extended": 2}


def md_code(text: str) -> str:
    # GFM tables split on | even when it is inside a code span unless escaped.
    return "`" + text.replace("|", "\\|").replace("`", "\\`") + "`"


def tier_label(t: str) -> str:
    return {"mvp": "**MVP**", "standard": "Std", "extended": "Ext"}[t]


lines = [
    "# Mathematical IME — complete symbol inventory v1.0",
    "",
    "Generated from [`data/inventory.json`](data/inventory.json) by `tools/render_inventory_md.py`. "
    "The machine-readable files are the source of truth; this appendix is the human-readable grouped view.",
    "",
    "- **Unicode data:** UCD **18.0.0** — character names, code points, assigned status and decompositions come directly from the downloaded `UnicodeData.txt`.",
    "- **LaTeX annotations:** KaTeX `src/symbols.ts` + `src/macros.ts` (pinned commit for `symbols.ts`: `9de4b3de…`, 2026-05-08), locally parsed by KaTeX 0.19.1.",
    "- **MathML annotations:** W3C **MathML Core** Candidate Recommendation Snapshot, 24 June 2025; operator-dictionary matches are marked only where the character actually occurs in Appendix B.",
    "- **Font coverage:** cmap checks against Noto Sans Math Regular and Noto Sans variable, both fetched from the official Google Fonts repository on 2026-12-18. Coverage is for **our keycaps**, not a guarantee about any other app.",
    "",
    "## Tiers",
    "",
    "| Tier | Meaning | Characters | Physics tokens |",
    "|---|---|---:|---:|",
    f"| **MVP** | First release: primary pages, Greek case toggle, and the small More palettes specified in the key map. | {inv['counts']['characters_by_tier']['mvp']} | {inv['counts']['tokens_by_tier']['mvp']} |",
    f"| Standard | Next wave after usability testing; also sensible long-press alternates and search results. | {inv['counts']['characters_by_tier']['standard']} | {inv['counts']['tokens_by_tier']['standard']} |",
    f"| Extended | Long-tail browse/search/import; not loaded onto primary key pages. | {inv['counts']['characters_by_tier']['extended']} | {inv['counts']['tokens_by_tier']['extended']} |",
    "",
    f"**Totals:** {inv['counts']['characters']} single-code-point character entries, {inv['counts']['tokens']} multi-character or conventional physics tokens, {inv['counts']['templates']} structured templates.",
    "",
    "### Coverage statement (what “complete” means here)",
    "",
    "The inventory is **complete for the defined keyboard scope**, not a wholesale dump of every Unicode code point:",
    "",
    "- **Exhaustive:** all 256 assigned characters in `U+2200–U+22FF` Mathematical Operators and all 256 assigned characters in `U+2A00–U+2AFF` Supplemental Mathematical Operators; this is why many rare variants appear as Extended.",
    "- **Curated and complete for common notation:** Greek letters used in mathematics/physics (modern upper/lower plus variants and archaic letters from the Greek and Coptic block), arrows, geometry, fractions, super/subscripts, letterlike symbols.",
    "- **Tokens:** NIST CODATA 2022 constants selected for student physics and BIPM SI base/derived/prefix/accepted non-SI unit symbols; units like `kg` are strings, not single code points.",
    "- **Templates:** 17 common structures with Unicode-linear, LaTeX and Presentation MathML encodings.",
    "- **Deliberately out of scope for v1 inventory:** polytonic Greek Extended (233 assigned code points, mostly accent/dialect orthography), bulk Mathematical Alphanumeric Symbols (997 styled letter/digit code points — font risk and semantically redundant), Arabic Mathematical Alphabetic Symbols, APL, ancient Greek musical notation, Z-notation/obscure operator variants outside the two exhaustive blocks. These are not needed for a student math/physics IME and would balloon the key surface.",
    "",
    "> A LaTeX value is emitted only for commands that exist in the scraped KaTeX map and passed a real local KaTeX 0.19.1 parse. "
    "A missing LaTeX value means “no simple no-argument KaTeX mapping was established”, not “Unicode has no meaning”. "
    "Some mappings are intentionally TeX-like rather than one-to-one by visual shape: notably KaTeX maps `\\epsilon` to U+03F5 ϵ and `\\varepsilon` to U+03B5 ε; `\\phi` to U+03D5 ϕ and `\\varphi` to U+03C6 φ.",
    "",
]

GLYPH_CATEGORIES = [
    ("Greek letters", "Greek & Coptic letters for math/physics. Greek Extended polytonic is excluded; accented Coptic code points in the same block are excluded."),
    ("Operators", "Arithmetic, delimiters, circle/squared/tensor operators, ellipses. Each character has one primary category; the key map cross-links ⊕ and ⊗ into the More → Linear algebra palette and uses ⊕ on the Sets & Logic page as XOR."),
    ("Relations", "Equality, order, similarity, proportionality and arrow notation (including logic arrows)."),
    ("Set theory", "Membership, inclusion, set operations, number sets and transfinite symbols."),
    ("Logic", "Connectives, quantifiers, proof/entailment, modal and truth symbols."),
    ("Calculus", "Differential/vector operators, increment, infinity, primes and named letterlike symbols."),
    ("Integrals", "Integral signs and integral extensions included from the exhaustive math-operator blocks."),
    ("Summations & products", "Large n-ary summation/product symbols and related operator variants."),
    ("Linear algebra", "Inner-product/norm bars, angle brackets, adjoint, matrix/operator symbols and products where primary."),
    ("Geometry", "Angles, degree, perpendicular/parallel, shapes and circle measures."),
    ("Physics — constants", "Letterlike constant glyphs in the character table. Conventional constants that are plain letters or subscripted strings are in the Physics token table below."),
    ("Superscripts & subscripts", "Unicode superscript/subscript digits, signs, parentheses and available modifier letters. Coverage is sparse by Unicode design: no subscript capital B/A/N, no subscript arrows."),
    ("Fractions", "ASCII and Unicode fraction slash plus precomposed vulgar fractions. These are numeric glyphs, not arbitrary fraction layout."),
    ("Roots", "Radical signs only; structured roots are templates."),
]

# Include any category not in the explicit order defensively.
all_cats = list(OrderedDict.fromkeys(g["category"] for g in inv["glyphs"]))
GLYPH_CATEGORIES += [(c, "") for c in all_cats if c not in {x[0] for x in GLYPH_CATEGORIES}]

for cat, blurb in GLYPH_CATEGORIES:
    rows = [g for g in inv["glyphs"] if g["category"] == cat]
    if not rows:
        continue
    rows.sort(key=lambda g: (TIER_ORDER[g["tier"]], g["subcategory"], int(g["codepoints"][2:], 16)))
    counts = {t: sum(g["tier"] == t for g in rows) for t in TIER_ORDER}
    lines += [
        f"## {cat} — {len(rows)} entries",
        "",
        blurb,
        "",
        f"**Tier split:** MVP {counts['mvp']} · Standard {counts['standard']} · Extended {counts['extended']}.",
        "",
        "| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |",
        "|---:|---|---|---|---|---|",
    ]
    for g in rows:
        latex = md_code(g["latex"]) if g["latex"] else "—"
        lines.append(
            f"| {md_code(g['symbol'])} | `{g['codepoints']}` | {g['unicode_name']} | {g['subcategory']} | {tier_label(g['tier'])} | {latex} |"
        )
    lines.append("")

lines += [
    "## Physics — constants (tokens)",
    "",
    "Symbols follow NIST CODATA 2022 (wall chart NIST SP 961, May 2024; ASCII listing downloaded from NIST). The keyboard inserts symbols only; it does not assert measured values. Plain ASCII letters are intentional for constants whose conventional symbol is just that letter.",
    "",
    "| Token | Inserts (plain Unicode) | Code points inserted | Constant | Tier | Note |",
    "|---:|---|---|---|---|---|",
]
for t in inv["tokens"]:
    if t["category"] == "Physics — constants":
        note = t["note"].replace("|", "\\|") or "—"
        lines.append(f"| {md_code(t['symbol'])} | {md_code(t['symbol'])} | `{t['codepoints']}` | {t['unicode_name']} | {tier_label(t['tier'])} | {note} |")

lines += [
    "",
    "## Physics — units and prefixes (tokens)",
    "",
    "SI data comes from the BIPM SI Brochure, 9th edition (2019), English version 4.01, June 2026: Table 2 (7 base units), Table 4 (derived units with special names), Table 7 (24 prefixes) and Table 8 (accepted non-SI units). Prefixes are included because a unit key such as Ω must be combinable with μ, k, M, etc.",
    "",
    "| Inserts | Code points | Unit / prefix | Group | Tier | Note |",
    "|---:|---|---|---|---|---|",
]
order = {"SI prefixes (BIPM Table 7)": 0, "SI base units (BIPM Table 2)": 1, "SI derived units with special names (BIPM Table 4)": 2, "Accepted non-SI units (BIPM Table 8)": 3}
tokens_sorted = sorted([t for t in inv["tokens"] if t["category"] == "Physics — units"], key=lambda t: (order.get(t["subcategory"], 9), TIER_ORDER[t["tier"]], t["id"]))
for t in tokens_sorted:
    note = t["note"].replace("|", "\\|") or "—"
    lines.append(f"| {md_code(t['symbol'])} | `{t['codepoints']}` | {t['unicode_name']} | {t['subcategory']} | {tier_label(t['tier'])} | {note} |")

lines += [
    "",
    "## Structured templates — not single glyphs",
    "",
    "A template is a **structure**, not a keycap character. The table shows what each output model can express. The IME's plain-text MVP uses only the linear forms; it does not claim to draw stacked fractions or matrices. Full records with placeholder fields are in [`data/templates.json`](data/templates.json). The MathML strings below are well-formed Presentation MathML fragments validated as XML; that is not a claim that any particular Android app renders them.",
    "",
    "| Template | Fields | Unicode plain-text linear form | LaTeX | Tier |",
    "|---|---|---|---|---|",
]
for t in inv["templates"]:
    fields = ", ".join(t["fields"])
    lines.append(f"| {t['name']} | {fields} | {md_code(t['unicode_linear'])} | {md_code(t['latex'])} | {tier_label(t['tier'])} |")

lines += [
    "",
    "## Font coverage of the curated characters",
    "",
    "| Tier | Characters | Present in Noto Sans Math | Present in at least one of Noto Sans Math / Noto Sans | Still missing from both tested fonts |",
    "|---|---:|---:|---:|---|",
]
for tier in ("mvp", "standard", "extended"):
    rows = [g for g in inv["glyphs"] if g["tier"] == tier]
    nm = sum(g["render_noto_sans_math"] == "yes" for g in rows)
    either = sum(g["render_noto_sans_math"] == "yes" or g["render_noto_sans"] == "yes" for g in rows)
    missing = " ".join(f"{md_code(g['symbol'])} `{g['codepoints']}`" for g in rows if g["render_noto_sans_math"] == "no" and g["render_noto_sans"] == "no") or "none"
    lines.append(f"| {tier.title()} | {len(rows)} | {nm} | {either} | {missing} |")
lines += [
    "",
    "Coverage was measured from the `cmap` tables of the two downloaded font files, not inferred from font marketing. "
    "The five misses are all Extended long-tail characters; one is a layout modifier (₏), one is a rare sector sign (⌔), and three are very new Unicode subscript letters (₝ ₞ ₟). "
    "They are not on MVP screens. Coverage in our keycap font says nothing about glyph coverage in a target app.",
    "",
]

(ROOT / "symbol-inventory.md").write_text("\n".join(lines), encoding="utf-8")
print(f"wrote symbol-inventory.md ({len(lines):,} lines)")

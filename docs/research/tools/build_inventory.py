"""Build the audited symbol inventory from saved primary sources.

Inputs (all saved under math-ime-research/sources):
  * UnicodeData.txt, Blocks.txt (UCD 18.0.0)
  * KaTeX src/symbols.ts (LaTeX command support snapshot)
  * saved MathML Core HTML (operator dictionary)
  * Noto Sans / Noto Sans Math TTF cmaps (keycap self-rendering coverage)

Outputs: data/inventory.json, data/symbols.csv, data/templates.json,
data/templates.csv, data/provenance.json
"""
from __future__ import annotations

import ast
import csv
import glob
import hashlib
import html
import json
import re
import warnings
from collections import Counter, OrderedDict, defaultdict
from pathlib import Path

from bs4 import BeautifulSoup
from fontTools.ttLib import TTFont

ROOT = Path(__file__).resolve().parents[1]
SRC = ROOT / "sources"
DATA = ROOT / "data"
DATA.mkdir(exist_ok=True)


# ---------------------------------------------------------------------------
# Primary-source readers
# ---------------------------------------------------------------------------
def read_ucd():
    rows = {}
    for line in (SRC / "UnicodeData.txt").read_text(encoding="utf-8").splitlines():
        f = line.split(";")
        cp = int(f[0], 16)
        rows[cp] = {
            "name": f[1],
            "category": f[2],
            "combining": f[3],
            "decomposition": f[5],
            "decomposition_type": f[5].split(">", 1)[0].lstrip("<") if f[5].startswith("<") else "",
        }
    return rows


UCD = read_ucd()


def read_katex():
    src = (SRC / "raw.githubusercontent.com_KaTeX_KaTeX_main_src_symbols.ts").read_text(encoding="utf-8")
    pattern = re.compile(
        r'defineSymbol\(\s*math\s*,\s*\w+\s*,\s*\w+\s*,\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"'
    )
    result: dict[str, list[str]] = defaultdict(list)
    for literal, command in pattern.findall(src):
        try:
            with warnings.catch_warnings():
                warnings.simplefilter("ignore", SyntaxWarning)
                char = ast.literal_eval('"' + literal + '"')
                cmd = ast.literal_eval('"' + command + '"')
        except Exception:
            continue
        if cmd.startswith("\\") and char and cmd not in result[char]:
            result[char].append(cmd)
    # Additional no-argument character mappings defined as macros in macros.ts.
    macro_src = (SRC / "raw.githubusercontent.com_KaTeX_KaTeX_main_src_macros.ts").read_text(encoding="utf-8")
    for literal, cmd in re.findall(
        r'defineMacro\("((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\)', macro_src
    ):
        try:
            with warnings.catch_warnings():
                warnings.simplefilter("ignore", SyntaxWarning)
                char = ast.literal_eval('"' + literal + '"')
                command = ast.literal_eval('"' + cmd + '"')
        except Exception:
            continue
        if len(char) == 1 and command.startswith("\\") and command not in result[char]:
            result[char].append(command)
    overrides = {
        "≠": r"\neq",
        "∉": r"\notin",
        "ℕ": r"\mathbb{N}",
        "ℤ": r"\mathbb{Z}",
        "ℚ": r"\mathbb{Q}",
        "ℝ": r"\mathbb{R}",
        "ℂ": r"\mathbb{C}",
        "ℍ": r"\mathbb{H}",
        "ℙ": r"\mathbb{P}",
    }
    preferred = {
        "≤": r"\leq", "≥": r"\geq", "≈": r"\approx", "≃": r"\simeq", "≅": r"\cong",
        "≡": r"\equiv", "≪": r"\ll", "≫": r"\gg", "∼": r"\sim", "∝": r"\propto",
        "∈": r"\in", "∋": r"\ni", "∅": r"\emptyset", "⊂": r"\subset", "⊃": r"\supset",
        "⊆": r"\subseteq", "⊇": r"\supseteq", "∪": r"\cup", "∩": r"\cap",
        "×": r"\times", "÷": r"\div", "±": r"\pm", "∓": r"\mp", "·": r"\cdot",
        "→": r"\to", "←": r"\leftarrow", "↔": r"\leftrightarrow",
        "⇒": r"\Rightarrow", "⇐": r"\Leftarrow", "⇔": r"\Leftrightarrow",
        "↦": r"\mapsto", "∞": r"\infty", "∑": r"\sum", "∏": r"\prod",
        "∂": r"\partial", "∇": r"\nabla", "√": r"\sqrt{x}", "∠": r"\angle",
        "⊥": r"\perp", "∥": r"\parallel", "△": r"\triangle", "□": r"\square",
        "…": r"\ldots", "⋯": r"\cdots", "⋮": r"\vdots", "⋱": r"\ddots",
        "∀": r"\forall", "∃": r"\exists", "∄": r"\nexists", "∧": r"\wedge",
        "∨": r"\vee", "¬": r"\neg", "⊕": r"\oplus", "⊗": r"\otimes",
        "⊙": r"\odot", "∘": r"\circ", "∗": r"\ast", "⋆": r"\star",
        "∖": r"\setminus", "ℏ": r"\hbar", "ℓ": r"\ell", "ℵ": r"\aleph",
        "℘": r"\wp", "ℜ": r"\Re", "ℑ": r"\Im", "℃": r"{^\circ}C",
    }
    for ch, cmd in overrides.items():
        if cmd not in result[ch]:
            result[ch].insert(0, cmd)
    return result, preferred


KATEX, KATEX_PREFERRED = read_katex()


def read_mathml_dictionary():
    fn = glob.glob(str(SRC / "www.w3.org_TR_mathml-core*"))[0]
    soup = BeautifulSoup(Path(fn).read_text(encoding="utf-8", errors="replace"), "lxml")
    # Appendix B.1 compressed/plain operator dictionary is the last large table.
    table = max(soup.find_all("table"), key=lambda t: len(t.find_all("tr")))
    entries = {}
    for tr in table.find_all("tr")[1:]:
        cells = tr.find_all(["td", "th"])
        if len(cells) < 6:
            continue
        txt = " ".join(cells[0].stripped_strings)
        cps = [int(x, 16) for x in re.findall(r"U\+([0-9A-Fa-f]{4,6})", txt)]
        if len(cps) != 1:
            continue
        cp = cps[0]
        form = " ".join(cells[2].stripped_strings).strip()
        props = " ".join(cells[5].stripped_strings).strip()
        item = entries.setdefault(cp, {"forms": [], "properties": []})
        if form and form not in item["forms"]:
            item["forms"].append(form)
        if props and props != "N/A" and props not in item["properties"]:
            item["properties"].append(props)
    return entries


MATHML_OPS = read_mathml_dictionary()


def load_cmap(path):
    return set(TTFont(str(path)).getBestCmap().keys())


CMAP_MATH = load_cmap(SRC / "notosansmath_NotoSansMath-Regular.ttf")
CMAP_SANS = load_cmap(SRC / "notosans_NotoSans-Variable.ttf")


# ---------------------------------------------------------------------------
# Inventory helpers
# ---------------------------------------------------------------------------
ROWS: "OrderedDict[str, dict]" = OrderedDict()
GLYPH_INDEX: dict[int, str] = {}


def add_char(cp: int, category: str, subcategory: str, tier: str, note: str = "", latex: str | None = None):
    if cp not in UCD:
        raise KeyError(f"U+{cp:04X} is not an assigned, explicitly listed UCD record")
    if cp in GLYPH_INDEX:
        raise ValueError(f"U+{cp:04X} added twice: {GLYPH_INDEX[cp]}")
    ch = chr(cp)
    u = UCD[cp]
    slug = f"{category.lower().replace(' & ', '-').replace(' — ', '-').replace(' ', '-')}.U{cp:04X}"
    commands = list(KATEX.get(ch, []))
    chosen = latex if latex is not None else KATEX_PREFERRED.get(ch) or (commands[0] if commands else "")
    row = OrderedDict(
        id=slug,
        kind="character",
        category=category,
        subcategory=subcategory,
        symbol=ch,
        codepoints=f"U+{cp:04X}",
        unicode_name=u["name"],
        unicode_version="18.0.0",
        tier=tier,
        latex=chosen,
        latex_alternatives="; ".join(c for c in commands if c != chosen),
        mathml_operator_forms=" ".join(MATHML_OPS.get(cp, {}).get("forms", [])),
        mathml_operator_properties=" ".join(MATHML_OPS.get(cp, {}).get("properties", [])),
        render_noto_sans_math="yes" if cp in CMAP_MATH else "no",
        render_noto_sans="yes" if cp in CMAP_SANS else "no",
        note=note,
    )
    ROWS[slug] = row
    GLYPH_INDEX[cp] = slug
    return slug


def add_many(cps, category, subcategory, tier, note=""):
    for cp in cps:
        add_char(cp, category, subcategory, tier, note)


def cps(s: str):
    return [ord(c) for c in s]


# ---------------------------------------------------------------------------
# 1. Greek letters for mathematics and physics (modern + mathematical variants)
# ---------------------------------------------------------------------------
GREEK_LOWER = "αβγδεζηθικλμνξοπρστυφχψω"
GREEK_UPPER = "ΑΒΓΔΕΖΗΘΙΚΛΜΝΞΟΠΡΣΤΥΦΧΨΩ"
for ch in GREEK_LOWER:
    add_char(ord(ch), "Greek letters", "Lowercase (standard)", "mvp")
for ch in GREEK_UPPER:
    add_char(ord(ch), "Greek letters", "Uppercase (standard)", "mvp")
add_char(0x00AC, "Logic", "Negation", "mvp", "NOT SIGN; also used in set-builder notation.")
GREEK_STANDARD_VARIANTS = {
    0x03C2: ("Final sigma", "standard", "Word-final lowercase sigma; not a second form of ordinary σ."),
    0x03D1: ("Variant lowercase", "standard", "GREEK THETA SYMBOL; KaTeX maps \\vartheta here."),
    0x03D5: ("Variant lowercase", "standard", "GREEK PHI SYMBOL; KaTeX maps \\phi here."),
    0x03D6: ("Variant lowercase", "standard", "GREEK PI SYMBOL (varpi)."),
    0x03F0: ("Variant lowercase", "standard", "GREEK KAPPA SYMBOL (varkappa)."),
    0x03F1: ("Variant lowercase", "standard", "GREEK RHO SYMBOL (varrho)."),
    0x03F5: ("Variant lowercase", "standard", "GREEK LUNATE EPSILON SYMBOL; KaTeX maps \\epsilon here."),
}
for cp, (sub, tier, note) in GREEK_STANDARD_VARIANTS.items():
    add_char(cp, "Greek letters", sub, tier, note)
GREEK_EXTENDED_VARIANTS = {
    0x03D0: "GREEK BETA SYMBOL",
    0x03D2: "GREEK UPSILON WITH HOOK SYMBOL",
    0x03D7: "GREEK KAI SYMBOL",
    0x03F4: "GREEK CAPITAL THETA SYMBOL",
    0x03F6: "GREEK REVERSED LUNATE EPSILON SYMBOL",
}
for cp, note in GREEK_EXTENDED_VARIANTS.items():
    add_char(cp, "Greek letters", "Extended symbol variants", "extended", note)
# Other Greek-script letters (archaic and epigraphic) in the Greek and Coptic block.
EXCLUDE_GREEK = {cp for cp in list(range(0x0370, 0x0400)) if cp in UCD and (
    "COPTIC" in UCD[cp]["name"] or "WITH TONOS" in UCD[cp]["name"] or "WITH DIALYTIKA" in UCD[cp]["name"]
)}
for cp in range(0x0370, 0x0400):
    if cp not in UCD or cp in GLYPH_INDEX or cp in EXCLUDE_GREEK:
        continue
    if UCD[cp]["category"] in ("Lu", "Ll") and UCD[cp]["name"].startswith("GREEK"):
        add_char(cp, "Greek letters", "Archaic / epigraphic (long tail)", "extended")


# ---------------------------------------------------------------------------
# 2. Core operators, relations, sets, logic, calculus, geometry from U+2200 block
# ---------------------------------------------------------------------------
E = "extended"; S = "standard"; M = "mvp"


def operator_block(cp):
    """Assign one primary group to every assigned U+2200..U+22FF symbol."""
    if cp in (0x2200, 0x2203, 0x2204, 0x220E, 0x2227, 0x2228, 0x2234, 0x2235):
        return ("Logic", "Quantifiers, connectives, proof", M)
    if cp in (0x2201, 0x2205, 0x2208, 0x2209, 0x220A, 0x220B, 0x220C, 0x220D, 0x2216,
              0x2229, 0x222A, 0x2282, 0x2283, 0x2284, 0x2285, 0x2286, 0x2287,
              0x2288, 0x2289, 0x228A, 0x228B, 0x228C, 0x228D, 0x228E, 0x22C2, 0x22C3,
              0x22D0, 0x22D1, 0x22D2, 0x22D3, 0x22F2, 0x22F3, 0x22F4, 0x22F5, 0x22F6,
              0x22F7, 0x22F8, 0x22F9, 0x22FA, 0x22FB, 0x22FC, 0x22FD, 0x22FE, 0x22FF):
        return ("Set theory", "Sets, membership, union/intersection", E)
    if cp == 0x2202 or cp == 0x2207:
        return ("Calculus", "Differential / vector operators", M)
    if cp == 0x2206:
        return ("Calculus", "Difference / increment operator", M)
    if cp == 0x221E:
        return ("Calculus", "Constants and limits", M)
    if cp == 0x223F:
        return ("Calculus", "Special function symbols", E)
    if cp == 0x220F or cp == 0x2210 or cp == 0x2211:
        return ("Summations & products", "Large n-ary operators", M if cp in (0x220F, 0x2210, 0x2211) else S)
    if cp in (0x2212, 0x2213, 0x2214, 0x2215, 0x2217, 0x2218, 0x2219, 0x2238, 0x223E,
              0x2240, 0x2293, 0x2294, 0x2295, 0x2296, 0x2298, 0x2299, 0x229A, 0x229B,
              0x229C, 0x229D, 0x229E, 0x229F, 0x22A0, 0x22A1, 0x22C4, 0x22C5, 0x22C6,
              0x22C7, 0x22C8, 0x22C9, 0x22CA, 0x22CB, 0x22CC, 0x22EE, 0x22EF, 0x22F0, 0x22F1):
        return ("Operators", "Arithmetic, products, circles and ellipses", E)
    if cp == 0x221A or cp == 0x221B or cp == 0x221C:
        return ("Roots", "Radical signs", M if cp == 0x221A else S)
    if 0x222B <= cp <= 0x2233:
        return ("Integrals", "Integral signs", E)
    if cp in (0x221D,):
        return ("Relations", "Proportionality and equality variants", M)
    if 0x221F <= cp <= 0x2222 or cp in (0x2225, 0x2226, 0x22A5, 0x22BE, 0x22BF):
        return ("Geometry", "Angles, parallel/perpendicular, shapes", E)
    if cp in (0x2223, 0x2224):
        return ("Relations", "Divisibility and order", S)
    if cp in (0x22A2, 0x22A3, 0x22A4, 0x22A6, 0x22A7, 0x22A8, 0x22A9, 0x22AA,
              0x22AB, 0x22AC, 0x22AD, 0x22AE, 0x22AF, 0x22BB, 0x22BC, 0x22BD,
              0x22CE, 0x22CF):
        return ("Logic", "Proof, entailment, modal and connective variants", E)
    if cp == 0x22B9 or cp == 0x22BA:
        return ("Linear algebra", "Matrix and operator symbols", E)
    if cp in (0x2297,):
        return ("Operators", "Tensor, direct-sum and circle operators", S)
    # The remainder of U+2200..22FF is overwhelmingly relation symbols.
    return ("Relations", "Equality, order, similarity and relation variants", E)


MVP_2200_OVERRIDES = {
    0x2220, 0x2225, 0x2227, 0x2228, 0x2229, 0x222A, 0x2216, 0x221A, 0x221D, 0x221E,
    0x2200, 0x2202, 0x2203, 0x2204, 0x2205, 0x2207, 0x2208, 0x2209, 0x220B, 0x220F,
    0x2211, 0x2212, 0x2234, 0x2235, 0x222B, 0x222C, 0x222D, 0x222E, 0x2260, 0x2261,
    0x2248, 0x2245, 0x2264, 0x2265, 0x226A, 0x226B, 0x223C, 0x2282, 0x2283, 0x2286,
    0x2287, 0x2284, 0x2285, 0x228A, 0x228B, 0x2225, 0x22A5, 0x2295, 0x2297,
}
STANDARD_2200_OVERRIDES = {
    0x2201, 0x220C, 0x220E, 0x2213, 0x2215, 0x2217, 0x2218, 0x221B, 0x221C, 0x222F, 0x2230,
    0x221F, 0x2221, 0x2223, 0x2224, 0x2226, 0x2236, 0x2237, 0x2243, 0x2244, 0x2246, 0x2247,
    0x2249, 0x224A, 0x224B, 0x224C, 0x224D, 0x2250, 0x2251, 0x2252, 0x2253, 0x2254, 0x2255,
    0x2256, 0x2257, 0x2258, 0x2259, 0x225A, 0x225B, 0x225C, 0x225D, 0x225E, 0x225F, 0x2262,
    0x2263, 0x2266, 0x2267, 0x2268, 0x2269, 0x226C, 0x226D, 0x226E, 0x226F, 0x2270, 0x2271,
    0x2272, 0x2273, 0x2276, 0x2277, 0x227A, 0x227B, 0x227C, 0x227D, 0x227E, 0x227F, 0x2280,
    0x2281, 0x228F, 0x2290, 0x2291, 0x2292, 0x2297, 0x2299, 0x22A2, 0x22A4, 0x22A8, 0x22B0,
    0x22B1, 0x22B2, 0x22B3, 0x22B4, 0x22B5, 0x22C0, 0x22C1, 0x22C2, 0x22C3, 0x22C6, 0x22D0,
    0x22D1, 0x22D6, 0x22D7, 0x22D8, 0x22D9, 0x22DA, 0x22DB, 0x22EE, 0x22EF, 0x22A5, 0x22BF,
    0x2297, 0x2295,
}
for cp in range(0x2200, 0x2300):
    cat, sub, tier = operator_block(cp)
    if cp in MVP_2200_OVERRIDES:
        tier = M
    elif cp in STANDARD_2200_OVERRIDES:
        tier = S
    # Add selected operator-block values not already present in specialist blocks.
    if cp == 0x2212 and cp not in GLYPH_INDEX:
        add_char(cp, "Operators", "Arithmetic", M)
    elif cp in GLYPH_INDEX:
        continue
    else:
        add_char(cp, cat, sub, tier)

# ASCII keyboard operators are already on the normal layers. Record them explicitly.
for cp, cat, sub in [
    (0x002B, "Operators", "ASCII arithmetic fallback"),
    (0x002D, "Operators", "ASCII hyphen-minus (fallback, not the typographic minus)"),
    (0x002A, "Operators", "ASCII asterisk (fallback)"),
    (0x002F, "Fractions", "ASCII solidus (linear fraction)"),
    (0x005E, "Operators", "ASCII caret (linear exponentiation)"),
    (0x005F, "Superscripts & subscripts", "ASCII underscore (linear subscript fallback)"),
]:
    add_char(cp, cat, sub, M, latex=chr(cp) if chr(cp) not in ("^", "_") else "")
for cp, name in [(0x003D, "ASCII equals sign (fallback)"), (0x003C, "ASCII less-than sign (fallback)"), (0x003E, "ASCII greater-than sign (fallback)")]:
    add_char(cp, "Relations", name, M, latex=chr(cp))


# ---------------------------------------------------------------------------
# 3. Hand-selected extra operators, delimiters and large operators
# ---------------------------------------------------------------------------
EXTRA_OPERATORS = {
    0x00B1: ("Operators", "Arithmetic", M, "Plus-or-minus sign."),
    0x00B7: ("Operators", "Multiplication / unit dot", M, "MIDDLE DOT; commonly used between unit symbols."),
    0x00D7: ("Operators", "Arithmetic", M, "Multiplication sign, not the letter x."),
    0x00F7: ("Operators", "Arithmetic", M, "Division sign / obelus."),
    0x22C5: ("Operators", "Multiplication", M, "DOT OPERATOR; distinct from U+00B7 middle dot."),
    0x2044: ("Fractions", "Fraction slash", M, "FRACTION SLASH for typographic fractions."),
    0x2140: ("Summations & products", "Letterlike n-ary summation", E, "Double-struck n-ary summation, not ordinary ∑."),
    0x2320: ("Integrals", "Integral pieces", E, "Top half integral; layout piece, not recommended as a typed operator."),
    0x2321: ("Integrals", "Integral pieces", E, "Bottom half integral; layout piece, not recommended as a typed operator."),
}
for cp, (cat, sub, tier, note) in EXTRA_OPERATORS.items():
    if cp not in GLYPH_INDEX:
        add_char(cp, cat, sub, tier, note)

# Delimiters (normal ASCII punctuation and typographic mathematical delimiters)
for ch, sub in [("(", "Parentheses"), (")", "Parentheses"), ("[", "Square brackets"), ("]", "Square brackets"),
                ("{", "Braces"), ("}", "Braces"), ("|", "Vertical bar")]:
    add_char(ord(ch), "Operators", "Delimiters — " + sub, M, latex=ch if ch not in "{}" else "")
for cp, sub, tier, note in [
    (0x2016, "Norms / double bar", M, "DOUBLE VERTICAL LINE; norm or parallel bars."),
    (0x27E8, "Angle brackets (inner product)", M, "Mathematical left angle bracket."),
    (0x27E9, "Angle brackets (inner product)", M, "Mathematical right angle bracket."),
    (0x27E6, "White square brackets", E, "Mathematical left white square bracket."),
    (0x27E7, "White square brackets", E, "Mathematical right white square bracket."),
    (0x27EA, "Double angle brackets", E, ""),
    (0x27EB, "Double angle brackets", E, ""),
    (0x2308, "Ceiling", S, "LEFT CEILING."),
    (0x2309, "Ceiling", S, "RIGHT CEILING."),
    (0x230A, "Floor", S, "LEFT FLOOR."),
    (0x230B, "Floor", S, "RIGHT FLOOR."),
    (0x27C2, "Perpendicular variant", S, "PERPENDICULAR; distinct from ⊥ U+22A5."),
]:
    cat = "Geometry" if cp == 0x27C2 else "Linear algebra" if cp in (0x2016, 0x27E8, 0x27E9) else "Operators"
    add_char(cp, cat, "Delimiters — " + sub if cat == "Operators" else sub, tier, note)

# Extra calculus / analysis symbols and prime marks
for cp, sub, tier, note in [
    (0x2032, "Primes / derivatives", M, "PRIME; also angular minute."),
    (0x2033, "Primes / derivatives", S, "DOUBLE PRIME; also angular second."),
    (0x2034, "Primes / derivatives", S, "TRIPLE PRIME."),
    (0x2035, "Primes / derivatives", E, "REVERSED PRIME."),
    (0x2036, "Primes / derivatives", E, "REVERSED DOUBLE PRIME."),
    (0x2037, "Primes / derivatives", E, "REVERSED TRIPLE PRIME."),
    (0x2057, "Primes / derivatives", E, "QUADRUPLE PRIME."),
    (0x210E, "Named constants in letterlike block", S, "PLANCK CONSTANT glyph; usually plain italic h is enough."),
    (0x210F, "Named constants in letterlike block", M, "PLANCK CONSTANT OVER TWO PI (reduced Planck constant, h-bar)."),
    (0x2113, "Letterlike symbols used in analysis", M, "SCRIPT SMALL L; often a length or Lagrangian density symbol."),
    (0x2118, "Letterlike symbols used in analysis", E, "SCRIPT CAPITAL P; Weierstrass elliptic function / power-set usage."),
    (0x212F, "Letterlike symbols used in analysis", E, "SCRIPT SMALL E; sometimes Euler's number."),
    (0x2107, "Named constants in letterlike block", E, "EULER CONSTANT glyph; not a replacement for ordinary e."),
    (0x2135, "Transfinite / cardinal symbols", S, "ALEF SYMBOL."),
    (0x2136, "Transfinite / cardinal symbols", E, "BET SYMBOL."),
    (0x2137, "Transfinite / cardinal symbols", E, "GIMEL SYMBOL."),
    (0x2138, "Transfinite / cardinal symbols", E, "DALET SYMBOL."),
    (0x2102, "Number sets (blackboard bold)", M, "DOUBLE-STRUCK CAPITAL C."),
    (0x210D, "Number sets (blackboard bold)", S, "DOUBLE-STRUCK CAPITAL H."),
    (0x2115, "Number sets (blackboard bold)", M, "DOUBLE-STRUCK CAPITAL N."),
    (0x2119, "Number sets (blackboard bold)", S, "DOUBLE-STRUCK CAPITAL P."),
    (0x211A, "Number sets (blackboard bold)", M, "DOUBLE-STRUCK CAPITAL Q."),
    (0x211D, "Number sets (blackboard bold)", M, "DOUBLE-STRUCK CAPITAL R."),
    (0x2124, "Number sets (blackboard bold)", M, "DOUBLE-STRUCK CAPITAL Z."),
    (0x2111, "Re / Im operator glyphs", E, "BLACK-LETTER CAPITAL I; real/imaginary-part usage."),
    (0x211C, "Re / Im operator glyphs", E, "BLACK-LETTER CAPITAL R."),
]:
    if cp in GLYPH_INDEX:
        continue
    cat = "Set theory" if cp in (0x2102, 0x210D, 0x2115, 0x2119, 0x211A, 0x211D, 0x2124, 0x2135, 0x2136, 0x2137, 0x2138) else "Physics — constants" if cp in (0x210E, 0x210F, 0x2107) else "Linear algebra" if cp in (0x2111, 0x211C) else "Calculus"
    add_char(cp, cat, sub, tier, note)


# ---------------------------------------------------------------------------
# 4. Arrows (all Sm arrows in U+2190..21FF plus long arrows U+27F0..27FF)
# ---------------------------------------------------------------------------
for cp in list(range(0x2190, 0x2200)) + list(range(0x27F0, 0x2800)):
    if cp in UCD and UCD[cp]["category"] == "Sm" and cp not in GLYPH_INDEX:
        if cp in (0x2190, 0x2191, 0x2192, 0x2193, 0x2194, 0x2195, 0x21A6, 0x21D0, 0x21D1, 0x21D2, 0x21D3, 0x21D4):
            tier = M
        elif cp in (0x2196, 0x2197, 0x2198, 0x2199, 0x219A, 0x219B, 0x21A9, 0x21AA, 0x21BA, 0x21BB,
                    0x21BC, 0x21BD, 0x21BE, 0x21BF, 0x21C0, 0x21C1, 0x21C2, 0x21C3, 0x21C4, 0x21C6,
                    0x21CB, 0x21CC, 0x21CD, 0x21CE, 0x21CF, 0x21DA, 0x21DB, 0x27F5, 0x27F6, 0x27F7,
                    0x27F8, 0x27F9, 0x27FA, 0x27FC, 0x27F0, 0x27F1, 0x27F2, 0x27F3):
            tier = S
        else:
            tier = E
        sub = "Long arrows" if cp >= 0x27F0 else "Basic and variant arrows"
        add_char(cp, "Relations", "Arrows — " + sub, tier, "Arrow category; used for mappings, limits, implications and logic.")

# U+2195 is a common vertical arrow but its General Category is So, not Sm.
add_char(0x2195, "Relations", "Arrows — Basic and variant arrows", M, "UP DOWN ARROW; used for vertical mappings and swings.")
for cp in (0x21BA, 0x21BB):
    if cp not in GLYPH_INDEX:
        add_char(cp, "Relations", "Arrows — Rotation arrows", M, "Rotation / orientation arrow; General Category So.")
    else:
        ROWS[GLYPH_INDEX[cp]]["tier"] = M
for cp in (0x222F, 0x2230):
    ROWS[GLYPH_INDEX[cp]]["tier"] = M


# ---------------------------------------------------------------------------
# 5. Geometry shapes and technical symbols
# ---------------------------------------------------------------------------
GEO = {
    0x00B0: ("Angle / degree", M, "DEGREE SIGN."),
    0x2300: ("Circle measures", S, "DIAMETER SIGN."),
    0x2312: ("Circle measures", S, "ARC."),
    0x2313: ("Circle measures", E, "SEGMENT."),
    0x2314: ("Circle measures", E, "SECTOR."),
    0x25B3: ("Triangles and quadrilaterals", M, "WHITE UP-POINTING TRIANGLE; triangle notation."),
    0x25A1: ("Triangles and quadrilaterals", S, "WHITE SQUARE; quadrilateral/square notation."),
    0x25AD: ("Triangles and quadrilaterals", E, "WHITE RECTANGLE."),
    0x25B1: ("Triangles and quadrilaterals", E, "WHITE PARALLELOGRAM."),
    0x25C7: ("Triangles and quadrilaterals", S, "WHITE DIAMOND; also modal possibility."),
    0x25BD: ("Triangles and quadrilaterals", E, "WHITE DOWN-POINTING TRIANGLE."),
    0x25B7: ("Triangles and quadrilaterals", E, "WHITE RIGHT-POINTING TRIANGLE."),
    0x25C1: ("Triangles and quadrilaterals", E, "WHITE LEFT-POINTING TRIANGLE."),
    0x25CB: ("Circles and polygons", S, "WHITE CIRCLE; circle notation."),
    0x25CF: ("Circles and polygons", E, "BLACK CIRCLE."),
    0x25EF: ("Circles and polygons", E, "LARGE CIRCLE."),
    0x25CA: ("Circles and polygons", E, "LOZENGE."),
    0x25B2: ("Triangles and quadrilaterals", E, "BLACK UP-POINTING TRIANGLE."),
    0x25A0: ("Triangles and quadrilaterals", E, "BLACK SQUARE."),
    0x25C6: ("Triangles and quadrilaterals", E, "BLACK DIAMOND."),
    0x25E6: ("Miscellaneous geometry", E, "WHITE BULLET."),
}
for cp, (sub, tier, note) in GEO.items():
    if cp in GLYPH_INDEX:
        continue
    add_char(cp, "Geometry", sub, tier, note)

# Perpendicular, parallel and triangle/top signs already added from U+2200. Promote tiers.
for cp in (0x2225, 0x22A5):
    if cp in GLYPH_INDEX:
        ROWS[GLYPH_INDEX[cp]]["tier"] = M
for cp in (0x22BF, 0x27C2, 0x2226):
    if cp in GLYPH_INDEX:
        ROWS[GLYPH_INDEX[cp]]["tier"] = S


# ---------------------------------------------------------------------------
# 6. Fractions and number forms
# ---------------------------------------------------------------------------
VULGAR = "¼½¾⅐⅑⅒⅓⅔⅕⅖⅗⅘⅙⅚⅛⅜⅝⅞⅟↉"
for ch in VULGAR:
    cp = ord(ch)
    tier = M if ch in "¼½¾⅓⅔" else S if ch in "⅕⅖⅗⅘⅙⅚⅛⅜⅝⅞" else E
    add_char(cp, "Fractions", "Precomposed vulgar fractions", tier,
             "Single glyph with only the encoded numeric value; not a general fraction template.")


# ---------------------------------------------------------------------------
# 7. Superscripts and subscripts
# ---------------------------------------------------------------------------
# Standard superscript digits live partly in Latin-1 Supplement.
for cp in [0x00B2, 0x00B3, 0x00B9] + list(range(0x2070, 0x2080)):
    if cp in UCD:
        add_char(cp, "Superscripts & subscripts", "Superscript digits and operators", M)
for cp in range(0x2080, 0x208F):
    if cp in UCD:
        add_char(cp, "Superscripts & subscripts", "Subscript digits and operators", M)
add_char(0x208F, "Superscripts & subscripts", "Modifier letter outside the ordinary subscript series", E,
         "MODIFIER LETTER HIGH AND LOW VERTICAL LINE; in the block but not a subscript digit, sign, or letter.")
for cp in range(0x2090, 0x209D):
    if cp in UCD:
        if cp == 0x2094:
            continue
        add_char(cp, "Superscripts & subscripts", "Subscript Latin letters", S,
                 "Useful for indices and some physics symbols; not every capital letter has a subscript form.")
for cp in (0x209D, 0x209E, 0x209F, 0x2094):
    if cp in UCD:
        add_char(cp, "Superscripts & subscripts", "Newer / phonetic subscript letters", E,
                 "Unicode 18.0.0 names come from the downloaded UCD; not covered by the current Noto fonts tested here.")
for cp in (0x1D62, 0x1D63, 0x1D64, 0x1D65, 0x2C7C):
    add_char(cp, "Superscripts & subscripts", "Subscript Latin letters", S,
             "Located outside the Superscripts and Subscripts block (Phonetic Extensions / Latin Extended-C).")
for cp in range(0x1D66, 0x1D6B):
    add_char(cp, "Superscripts & subscripts", "Subscript Greek letters", E,
             "Located in Phonetic Extensions; sparse and font-dependent.")
# Modifier letters with a Unicode <super> mapping in Phonetic Extensions.
for cp in range(0x1D2C, 0x1D62):
    if cp in UCD and UCD[cp]["decomposition_type"] == "super":
        tier = M if cp == 0x1D40 else S if cp == 0x1D34 else E
        note = "MODIFIER LETTER CAPITAL T; widely used for matrix transpose Aᵀ." if cp == 0x1D40 else "Modifier letter with <super> compatibility mapping; rendering varies."
        add_char(cp, "Superscripts & subscripts", "Superscript Latin/Greek modifier letters", tier, note)


# ---------------------------------------------------------------------------
# 8. Linear algebra special symbols
# ---------------------------------------------------------------------------
for cp, sub, tier, note in [
    (0x2020, "Dagger / adjoint", M, "DAGGER; Hermitian adjoint, conjugate transpose, or footnote mark."),
    (0x2021, "Dagger / adjoint", E, "DOUBLE DAGGER."),
    (0x2297, "Products and sums", M, ""),
    (0x2295, "Products and sums", M, ""),
    (0x2299, "Products and sums", S, "Hadamard/entrywise product usage varies by author."),
    (0x22B9, "Matrix and operator symbols", E, "HERMITIAN CONJUGATE MATRIX."),
    (0x22BA, "Matrix and operator symbols", E, "INTERCALATE."),
    (0x2A2F, "Products and sums", S, "VECTOR OR CROSS PRODUCT; × U+00D7 is the usual school glyph."),
    (0x25A1, "Logic / modal glyphs shared with geometry", S, "WHITE SQUARE; box/modal necessity in logic."),
    (0x25C7, "Logic / modal glyphs shared with geometry", S, "WHITE DIAMOND; modal possibility."),
    (0x2111, "Re / Im operator glyphs", S, "BLACK-LETTER CAPITAL I."),
    (0x211C, "Re / Im operator glyphs", S, "BLACK-LETTER CAPITAL R."),
]:
    if cp in GLYPH_INDEX:
        # Dual-use characters stay in their primary group; record the alias note.
        row = ROWS[GLYPH_INDEX[cp]]
        if note:
            row["note"] = (row["note"] + " " if row["note"] else "") + note
        if tier == M:
            row["tier"] = M
        elif tier == S and row["tier"] == E:
            row["tier"] = S
        continue
    add_char(cp, "Linear algebra", sub, tier, note)


# ---------------------------------------------------------------------------
# 9. Supplemental Mathematical Operators (U+2A00..2AFF) as long-tail variants
# ---------------------------------------------------------------------------
def supplemental_group(name):
    n = name.upper()
    if "INTEGRAL" in n or "INTEGRATION" in n:
        return ("Integrals", "Supplemental integral operators", E)
    if "N-ARY" in n or "SUMMATION" in n or "PRODUCT" in n or "COPRODUCT" in n:
        return ("Summations & products", "Supplemental large operators", E)
    if any(k in n for k in ("SUBSET", "SUPERSET", "ELEMENT OF", "CONTAINS", "UNION", "INTERSECTION", "MULTISET", "SET", "PITCHFORK", "OPEN BOX", "CLOSED")):
        return ("Set theory", "Supplemental set-relation variants", E)
    if any(k in n for k in ("LOGICAL", "AND", " OR", "XOR", "NAND", "NOR", "TACK", "TURNSTILE", "PROVES", "FORCES", "MODELS", "ASSERTION", "NOT ", "NEGAT", "TRUE")):
        return ("Logic", "Supplemental logic and proof operators", E)
    if any(k in n for k in ("LESS-THAN", "GREATER-THAN", "EQUALS", "EQUAL TO", "PRECEDES", "SUCCEEDS", "EQUIVALENT", "SIMILAR", "IDENTICAL", "APPROXIMATE", "CONGRUENT", "PROPORTIONAL", "BETWEEN", "RELATION", "IMAGE OF", "ORIGINAL OF", "DIVIDES")):
        return ("Relations", "Supplemental relation variants", E)
    if "ANGLE" in n or "TRIANGLE" in n or "DIAMETER" in n:
        return ("Geometry", "Supplemental geometry symbols", E)
    return ("Operators", "Supplemental operator variants", E)


for cp in range(0x2A00, 0x2B00):
    if cp in UCD and cp not in GLYPH_INDEX:
        cat, sub, tier = supplemental_group(UCD[cp]["name"])
        add_char(cp, cat, sub, tier)


# ---------------------------------------------------------------------------
# 10. Physics tokens (constants and units): multi-character keys/snippets.
#     These are conventional symbols, not claims that every one is one code point.
# ---------------------------------------------------------------------------
TOKENS: "OrderedDict[str, dict]" = OrderedDict()


def add_token(token_id: str, category: str, subcategory: str, name: str, display: str, tier: str, source: str, note: str = ""):
    seq = " ".join(f"U+{ord(c):04X}" for c in display)
    token = OrderedDict(
        id=token_id, kind="token", category=category, subcategory=subcategory, symbol=display,
        codepoints=seq, unicode_name=name, unicode_version="", tier=tier, latex="", latex_alternatives="",
        mathml_operator_forms="", mathml_operator_properties="",
        render_noto_sans_math="n/a", render_noto_sans="n/a", note=note, source=source,
    )
    TOKENS[token_id] = token


PHYS_NIST = "NIST CODATA 2022 wall chart (NIST SP 961, May 2024)"
PHYS_NIST_SHORT = "NIST CODATA 2022"
CONSTANTS = [
    ("const.c", "speed of light in vacuum", "c", "mvp", "Exact; SI defining constant."),
    ("const.G", "Newtonian constant of gravitation", "G", "mvp", ""),
    ("const.h", "Planck constant", "h", "mvp", "Exact; SI defining constant."),
    ("const.hbar", "reduced Planck constant", "ℏ", "mvp", "U+210F; NIST prints h-bar."),
    ("const.e", "elementary charge", "e", "mvp", "Exact; SI defining constant."),
    ("const.alpha", "fine-structure constant", "α", "mvp", ""),
    ("const.eps0", "vacuum electric permittivity", "ε₀", "mvp", "Plain Unicode ε + subscript ₀."),
    ("const.mu0", "vacuum magnetic permeability", "μ₀", "mvp", "Plain Unicode μ + subscript ₀."),
    ("const.kB", "Boltzmann constant", "k_B", "mvp", "ASCII fallback k_B: Unicode has no subscript capital B."),
    ("const.NA", "Avogadro constant", "N_A", "mvp", "ASCII fallback N_A: Unicode has no subscript capital A."),
    ("const.R", "molar gas constant", "R", "mvp", ""),
    ("const.me", "electron mass", "mₑ", "mvp", "m + U+2091 subscript e."),
    ("const.mp", "proton mass", "mₚ", "mvp", "m + U+209A subscript p."),
    ("const.a0", "Bohr radius", "a₀", "mvp", "a + subscript ₀."),
    ("const.mn", "neutron mass", "mₙ", "standard", "m + U+2099 subscript n."),
    ("const.F", "Faraday constant", "F", "standard", ""),
    ("const.sigma", "Stefan–Boltzmann constant", "σ", "standard", ""),
    ("const.Rinf", "Rydberg constant", "R∞", "standard", "ASCII baseline infinity is the conventional linear form; LaTeX: R_\\infty."),
    ("const.muB", "Bohr magneton", "μ_B", "standard", "ASCII fallback: Unicode has no subscript capital B."),
    ("const.muN", "nuclear magneton", "μ_N", "standard", "ASCII fallback: Unicode has no subscript capital N."),
    ("const.Phi0", "magnetic flux quantum", "Φ₀", "standard", ""),
    ("const.invalpha", "inverse fine-structure constant", "α⁻¹", "standard", "α + superscript minus + superscript one."),
    ("const.mAlpha", "alpha particle mass", "m_α", "extended", "ASCII fallback; Unicode has no subscript Greek alpha."),
    ("const.Kcd", "luminous efficacy of monochromatic radiation of frequency 540 THz", "K_cd", "extended", "ASCII fallback for subscript cd."),
]
for tid, name, display, tier, note in CONSTANTS:
    add_token(tid, "Physics — constants", "Common constants and symbols", name, display, tier, PHYS_NIST, note)

# SI prefixes from BIPM Table 7 / NIST; μ is printed as the Greek small mu in our keyboard.
PREFIXES = [
    ("Q", "quetta", "10^30", "extended"), ("R", "ronna", "10^27", "extended"),
    ("Y", "yotta", "10^24", "standard"), ("Z", "zetta", "10^21", "extended"),
    ("E", "exa", "10^18", "extended"), ("P", "peta", "10^15", "standard"),
    ("T", "tera", "10^12", "standard"), ("G", "giga", "10^9", "standard"),
    ("M", "mega", "10^6", "standard"), ("k", "kilo", "10^3", "standard"),
    ("h", "hecto", "10^2", "standard"), ("da", "deca", "10^1", "standard"),
    ("d", "deci", "10^-1", "standard"), ("c", "centi", "10^-2", "standard"),
    ("m", "milli", "10^-3", "standard"), ("μ", "micro", "10^-6", "mvp"),
    ("n", "nano", "10^-9", "standard"), ("p", "pico", "10^-12", "standard"),
    ("f", "femto", "10^-15", "standard"), ("a", "atto", "10^-18", "extended"),
    ("z", "zepto", "10^-21", "extended"), ("y", "yocto", "10^-24", "extended"),
    ("r", "ronto", "10^-27", "extended"), ("q", "quecto", "10^-30", "extended"),
]
for symbol, name, factor, tier in PREFIXES:
    note = "Use Greek μ U+03BC; MICRO SIGN U+00B5 is a compatibility duplicate." if name == "micro" else f"SI prefix {name}, factor {factor}."
    add_token("prefix." + name, "Physics — units", "SI prefixes (BIPM Table 7)", name + " prefix", symbol, tier, "BIPM SI Brochure (9th ed., v4.01, June 2026), Table 7", note)

# SI base units (BIPM Table 2)
BASE_UNITS = [("s", "second", "time"), ("m", "metre", "length"), ("kg", "kilogram", "mass"),
              ("A", "ampere", "electric current"), ("K", "kelvin", "thermodynamic temperature"),
              ("mol", "mole", "amount of substance"), ("cd", "candela", "luminous intensity")]
for symbol, name, qty in BASE_UNITS:
    add_token("unit." + name, "Physics — units", "SI base units (BIPM Table 2)", name + " (" + qty + ")", symbol, "standard", "BIPM SI Brochure (9th ed., v4.01, June 2026), Table 2")

# SI derived units with special names (BIPM Table 4)
DERIVED = [("rad", "radian"), ("sr", "steradian"), ("Hz", "hertz"), ("N", "newton"), ("Pa", "pascal"),
           ("J", "joule"), ("W", "watt"), ("C", "coulomb"), ("V", "volt"), ("F", "farad"), ("Ω", "ohm"),
           ("S", "siemens"), ("Wb", "weber"), ("T", "tesla"), ("H", "henry"), ("°C", "degree Celsius"),
           ("lm", "lumen"), ("lx", "lux"), ("Bq", "becquerel"), ("Gy", "gray"), ("Sv", "sievert"), ("kat", "katal")]
MVP_UNIT_TOKENS = {"Ω", "°C", "Hz", "N", "J", "Pa", "W", "V", "eV"}
for symbol, name in DERIVED:
    tier = "mvp" if symbol in MVP_UNIT_TOKENS - {"eV"} else "standard"
    note = "Canonical Greek capital omega Ω U+03A9 (NFC of OHM SIGN U+2126)." if symbol == "Ω" else "Typographic sequence: degree sign + C; not the single ℃ compatibility glyph." if symbol == "°C" else ""
    add_token("unit." + name, "Physics — units", "SI derived units with special names (BIPM Table 4)", name, symbol, tier, "BIPM SI Brochure (9th ed., v4.01, June 2026), Table 4", note)

# Accepted non-SI units useful in student physics (BIPM Table 8)
NON_SI = [("min", "minute"), ("h", "hour"), ("d", "day"), ("°", "degree"), ("′", "minute of arc"), ("″", "second of arc"),
          ("Å", "angstrom"), ("ha", "hectare"), ("a", "are"), ("b", "barn"), ("l", "litre (lowercase el)"), ("L", "litre (capital L)"),
          ("t", "tonne"), ("bar", "bar"), ("Da", "dalton"), ("au", "astronomical unit"), ("eV", "electronvolt"),
          ("Np", "neper"), ("B", "bel"), ("dB", "decibel"), ("var", "var"), ("Gal", "gal"), ("u", "unified atomic mass unit")]
for i, (symbol, name) in enumerate(NON_SI):
    if symbol in ("°", "′", "″"):
        tier = "mvp" if symbol == "°" else "standard"
    elif symbol in ("Å", "eV"):
        tier = "mvp"
    else:
        tier = "standard" if symbol in ("min", "h", "d", "L", "t", "bar", "Da", "au", "u") else "extended"
    note = "U+00C5 LATIN CAPITAL LETTER A WITH RING ABOVE; U+212B ANGSTROM SIGN is canonically equivalent and not a separate key." if symbol == "Å" else "Unicode plain-text symbol is a sequence." if len(symbol) > 1 and symbol not in ("eV", "Da", "au", "Gal", "min", "bar", "var", "dB", "Np") else ""
    add_token(f"unit.nonsi.{i:02d}", "Physics — units", "Accepted non-SI units (BIPM Table 8)", name, symbol, tier, "BIPM SI Brochure (9th ed., v4.01, June 2026), Table 8", note)


# ---------------------------------------------------------------------------
# 11. Structured templates: Unicode linear, LaTeX and Presentation MathML
# ---------------------------------------------------------------------------
TEMPLATES = [
    dict(id="tpl.fraction", name="Fraction", group="Fractions", fields=["numerator", "denominator"], unicode_linear="(a)/(b)", latex=r"\frac{a}{b}", mathml="<mfrac><mi>a</mi><mi>b</mi></mfrac>", tier="standard", ime_note="Unicode plain text cannot stack arbitrary fractions; a/b or (a)/(b) is the honest linear fallback. LaTeX mode can insert \\frac{}{} and place the caret in the first field, but placeholder-to-placeholder navigation needs an IME composing-state design or a LaTeX-aware host."),
    dict(id="tpl.power", name="Power / superscript", group="Powers & indices", fields=["base", "exponent"], unicode_linear="x² or xⁿ (single-character exponents); x^(n+1) otherwise", latex=r"x^{n}", mathml="<msup><mi>x</mi><mi>n</mi></msup>", tier="mvp", ime_note="MVP inserts single precomposed superscript digits/letters. General exponent uses linear ^(...) in Unicode mode; full placeholder navigation is deferred."),
    dict(id="tpl.subscript", name="Subscript", group="Powers & indices", fields=["base", "index"], unicode_linear="xᵢ or x₁ (available index glyphs); x_(i+1) otherwise", latex=r"x_{i}", mathml="<msub><mi>x</mi><mi>i</mi></msub>", tier="mvp", ime_note="MVP inserts single precomposed subscript digits and available letters. Missing subscripts (for example capital B in k_B) are not faked."),
    dict(id="tpl.sqrt", name="Square root", group="Roots", fields=["radicand"], unicode_linear="√(x+1)", latex=r"\sqrt{x+1}", mathml="<msqrt><mrow><mi>x</mi><mo>+</mo><mn>1</mn></mrow></msqrt>", tier="mvp", ime_note="MVP key inserts √( as an opening scaffold; the user types the radicand and closes ). No structural placeholder tracking is claimed."),
    dict(id="tpl.nthroot", name="nth root", group="Roots", fields=["index", "radicand"], unicode_linear="ⁿ√x or root_n(x) when the index is not superscriptable", latex=r"\sqrt[n]{x}", mathml="<mroot><mi>x</mi><mi>n</mi></mroot>", tier="standard", ime_note="In MathML mroot the first child is the radicand and the second is the index. Plain text is linear only."),
    dict(id="tpl.integral_definite", name="Definite integral", group="Integrals", fields=["lower", "upper", "integrand", "variable"], unicode_linear="∫ₐᵇ f(x) dx", latex=r"\int_{a}^{b} f(x)\,dx", mathml="<mrow><msubsup><mo>∫</mo><mi>a</mi><mi>b</mi></msubsup><mi>f</mi><mrow><mo>(</mo><mi>x</mi><mo>)</mo></mrow><mspace width=\"0.167em\"/><mi>d</mi><mi>x</mi></mrow>", tier="standard", ime_note="Plain-text limits are attached linearly with Unicode sub/superscripts where available. Limit boxes and tall integral signs need LaTeX or MathML rendering."),
    dict(id="tpl.integral_indefinite", name="Indefinite integral", group="Integrals", fields=["integrand", "variable"], unicode_linear="∫ f(x) dx", latex=r"\int f(x)\,dx", mathml="<mrow><mo>∫</mo><mi>f</mi><mrow><mo>(</mo><mi>x</mi><mo>)</mo></mrow><mspace width=\"0.167em\"/><mi>d</mi><mi>x</mi></mrow>", tier="mvp", ime_note="MVP key inserts ∫; dx is ordinary typing plus multiplication dot if desired."),
    dict(id="tpl.sum", name="Summation with limits", group="Summations & products", fields=["index", "lower", "upper", "summand"], unicode_linear="∑ᵢ₌₁ⁿ aᵢ", latex=r"\sum_{i=1}^{n} a_i", mathml="<munderover><mo>∑</mo><mrow><mi>i</mi><mo>=</mo><mn>1</mn></mrow><mi>n</mi></munderover><msub><mi>a</mi><mi>i</mi></msub>", tier="standard", ime_note="MVP provides ∑ and superscript/subscript glyphs; automatic alignment under/above is not possible in general plain text."),
    dict(id="tpl.product", name="Product with limits", group="Summations & products", fields=["index", "lower", "upper", "factor"], unicode_linear="∏ᵢ₌₁ⁿ aᵢ", latex=r"\prod_{i=1}^{n} a_i", mathml="<munderover><mo>∏</mo><mrow><mi>i</mi><mo>=</mo><mn>1</mn></mrow><mi>n</mi></munderover><msub><mi>a</mi><mi>i</mi></msub>", tier="standard", ime_note="" ),
    dict(id="tpl.derivative", name="Ordinary and partial derivatives", group="Calculus", fields=["numerator", "denominator"], unicode_linear="df/dx and ∂f/∂x", latex=r"\frac{df}{dx},\quad \frac{\partial f}{\partial x}", mathml="<mrow><mfrac><mrow><mi>d</mi><mi>f</mi></mrow><mrow><mi>d</mi><mi>x</mi></mrow></mfrac><mo>,</mo><mfrac><mrow><mo>∂</mo><mi>f</mi></mrow><mrow><mo>∂</mo><mi>x</mi></mrow></mfrac></mrow>", tier="standard", ime_note="MVP provides ∂ and prime marks; stacked Leibniz notation is a template."),
    dict(id="tpl.limit", name="Limit", group="Calculus", fields=["variable", "approach", "expression"], unicode_linear="lim(x→0) f(x) or lim_{x→0} f(x)", latex=r"\lim_{x \to 0} f(x)", mathml="<mrow><munder><mo>lim</mo><mrow><mi>x</mi><mo>→</mo><mn>0</mn></mrow></munder><mi>f</mi><mrow><mo>(</mo><mi>x</mi><mo>)</mo></mrow></mrow>", tier="standard", ime_note="Unicode has no subscript arrow, so a typeset limit is not a single-line Unicode construct. The underscore-brace form is readable plain-text notation, not rendered layout."),
    dict(id="tpl.matrix2", name="2×2 matrix", group="Linear algebra", fields=["a11", "a12", "a21", "a22"], unicode_linear="[a b; c d]  (row separator ;)", latex=r"\begin{pmatrix} a & b \\ c & d \end{pmatrix}", mathml="<mrow><mo>[</mo><mtable><mtr><mtd><mi>a</mi></mtd><mtd><mi>b</mi></mtd></mtr><mtr><mtd><mi>c</mi></mtd><mtd><mi>d</mi></mtd></mtr></mtable><mo>]</mo></mrow>", tier="standard", ime_note="No 2-D layout in plain text; bracket-semicolon is standard linear notation. LaTeX/MathML preserve structure only for renderers that understand them."),
    dict(id="tpl.vector_column", name="Column vector", group="Linear algebra", fields=["x", "y", "z"], unicode_linear="[x; y; z]", latex=r"\begin{pmatrix} x \\ y \\ z \end{pmatrix}", mathml="<mrow><mo>[</mo><mtable><mtr><mtd><mi>x</mi></mtd></mtr><mtr><mtd><mi>y</mi></mtd></mtr><mtr><mtd><mi>z</mi></mtd></mtr></mtable><mo>]</mo></mrow>", tier="standard", ime_note="Column vector in linear row notation."),
    dict(id="tpl.determinant", name="2×2 determinant", group="Linear algebra", fields=["a", "b", "c", "d"], unicode_linear="det [a b; c d]", latex=r"\begin{vmatrix} a & b \\ c & d \end{vmatrix}", mathml="<mrow><mo>|</mo><mtable><mtr><mtd><mi>a</mi></mtd><mtd><mi>b</mi></mtd></mtr><mtr><mtd><mi>c</mi></mtd><mtd><mi>d</mi></mtd></mtr></mtable><mo>|</mo></mrow>", tier="standard", ime_note="" ),
    dict(id="tpl.cases", name="Piecewise cases", group="Templates", fields=["value1", "condition1", "value2", "condition2"], unicode_linear="{ a if x ≥ 0; b if x < 0 }", latex=r"\begin{cases} a & x \ge 0 \\ b & x < 0 \end{cases}", mathml="<mrow><mo>{</mo><mtable><mtr><mtd><mi>a</mi></mtd><mtd><mrow><mi>x</mi><mo>≥</mo><mn>0</mn></mrow></mtd></mtr><mtr><mtd><mi>b</mi></mtd><mtd><mrow><mi>x</mi><mo>&lt;</mo><mn>0</mn></mrow></mtd></mtr></mtable></mrow>", tier="standard", ime_note="2-D brace layout requires LaTeX or MathML."),
    dict(id="tpl.transpose", name="Matrix transpose / inverse", group="Linear algebra", fields=["matrix"], unicode_linear="Aᵀ; A⁻¹; A†", latex=r"A^{T};\quad A^{-1};\quad A^{\dagger}", mathml="<mrow><msup><mi>A</mi><mi>T</mi></msup><mo>;</mo><msup><mi>A</mi><mrow><mo>−</mo><mn>1</mn></mrow></msup><mo>;</mo><msup><mi>A</mi><mo>†</mo></msup></mrow>", tier="standard", ime_note="Available as single Unicode modifier/subscript glyphs; these are linear text, not stretchy matrix operators."),
    dict(id="tpl.vector_arrow", name="Vector arrow accent", group="Linear algebra", fields=["v"], unicode_linear="x⃗ (x + combining U+20D7)", latex=r"\vec{x}", mathml="<mover accent=\"true\"><mi>x</mi><mo>→</mo></mover>", tier="extended", ime_note="Combining-mark placement depends on target shaping and font. Defer until device tests; use bold/arrow-free notation or LaTeX \\vec where supported."),
]


# ---------------------------------------------------------------------------
# Attribute provenance and exports
# ---------------------------------------------------------------------------
def token_or_glyph_rows():
    return list(ROWS.values()) + list(TOKENS.values())


for r in ROWS.values():
    sources = ["UCD18"]
    if r["latex"] or r["latex_alternatives"]:
        sources.append("KATEX_SYMBOLS")
    if r["mathml_operator_forms"]:
        sources.append("MATHML_CORE_DICT")
    r["sources"] = ";".join(sources)

for r in TOKENS.values():
    r["sources"] = "UCD18;" + ("NIST_CODATA_2022" if r["category"] == "Physics — constants" else "BIPM_SI_2026")

csv_fields = ["id", "kind", "category", "subcategory", "symbol", "codepoints", "unicode_name", "unicode_version",
              "tier", "latex", "latex_alternatives", "mathml_operator_forms", "mathml_operator_properties",
              "render_noto_sans_math", "render_noto_sans", "note", "sources"]
all_rows = token_or_glyph_rows()
with (DATA / "symbols.csv").open("w", encoding="utf-8-sig", newline="") as fh:
    w = csv.DictWriter(fh, fieldnames=csv_fields, extrasaction="ignore")
    w.writeheader()
    w.writerows(all_rows)

with (DATA / "templates.csv").open("w", encoding="utf-8-sig", newline="") as fh:
    w = csv.DictWriter(fh, fieldnames=["id", "group", "name", "fields", "unicode_linear", "latex", "mathml", "tier", "ime_note"], extrasaction="ignore")
    w.writeheader()
    for t in TEMPLATES:
        t2 = dict(t); t2["fields"] = " | ".join(t["fields"]); w.writerow(t2)


def sha256(path: Path) -> str:
    h = hashlib.sha256()
    with path.open("rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


provenance = {
    "generated_by": "tools/build_inventory.py",
    "unicode_primary_file": "https://www.unicode.org/Public/UCD/latest/ucd/UnicodeData.txt",
    "unicode_blocks_file": "https://www.unicode.org/Public/UCD/latest/ucd/Blocks.txt",
    "unicode_version_from_ReadMe": "18.0.0",
    "note": "Names, assigned status and decompositions come from UnicodeData.txt. The host Python unicodedata version is not used.",
    "katex_symbols_source": "https://raw.githubusercontent.com/KaTeX/KaTeX/main/src/symbols.ts",
    "katex_symbols_commit": "9de4b3de47d33c685a99ce2eee9a643f28ed59bf",
    "katex_commit_date": "2026-05-08T08:45:29Z",
    "katex_symbols_url_pinned": "https://raw.githubusercontent.com/KaTeX/KaTeX/9de4b3de47d33c685a99ce2eee9a643f28ed59bf/src/symbols.ts",
    "katex_macros_url": "https://raw.githubusercontent.com/KaTeX/KaTeX/main/src/macros.ts",
    "mathml_core_url": "https://www.w3.org/TR/mathml-core/",
    "mathml_core_status": "W3C Candidate Recommendation Snapshot 24 June 2025",
    "mathml4_url": "https://www.w3.org/TR/mathml4/",
    "mathml4_status": "W3C Working Draft 17 December 2026",
    "noto_sans_math_url": "https://raw.githubusercontent.com/google/fonts/main/ofl/notosansmath/NotoSansMath-Regular.ttf",
    "noto_sans_url": "https://raw.githubusercontent.com/google/fonts/main/ofl/notosans/NotoSans%5Bwdth%2Cwght%5D.ttf",
    "files": {p.name: {"bytes": p.stat().st_size, "sha256": sha256(p)} for p in [
        SRC / "UnicodeData.txt", SRC / "Blocks.txt", SRC / "Raw.githubusercontent.com_KaTeX_KaTeX_main_src_symbols.ts".lower()
    ] if p.exists()},
    "counts": {
        "characters": len(ROWS),
        "tokens": len(TOKENS),
        "templates": len(TEMPLATES),
        "characters_by_tier": dict(Counter(r["tier"] for r in ROWS.values())),
        "tokens_by_tier": dict(Counter(r["tier"] for r in TOKENS.values())),
        "characters_by_category": dict(Counter(r["category"] for r in ROWS.values())),
        "tokens_by_category": dict(Counter(r["category"] for r in TOKENS.values())),
        "mathml_operator_dictionary_unique_chars": len(MATHML_OPS),
        "inventory_characters_in_mathml_dictionary": sum(1 for r in ROWS.values() if r["mathml_operator_forms"]),
    },
}
# Repair exact saved KaTeX filename for checksum manifest.
katex_saved = SRC / "raw.githubusercontent.com_KaTeX_KaTeX_main_src_symbols.ts"
provenance["files"] = {p.name: {"bytes": p.stat().st_size, "sha256": sha256(p)} for p in [
    SRC / "UnicodeData.txt", SRC / "Blocks.txt", katex_saved,
    SRC / "notosansmath_NotoSansMath-Regular.ttf", SRC / "notosans_NotoSans-Variable.ttf",
]}

(DATA / "provenance.json").write_text(json.dumps(provenance, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
(DATA / "templates.json").write_text(json.dumps(TEMPLATES, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

inventory = OrderedDict(
    meta=OrderedDict(
        title="Android-first mathematical IME — symbol inventory v1.0",
        unicode_version="18.0.0",
        tiers=OrderedDict(
            mvp="Directly exposed or trivially reachable (case toggle) in the recommended first release.",
            standard="Second-wave symbols: ship after MVP usability testing or offer through a secondary sheet.",
            extended="Long-tail inventory for search/browse/import; not loaded onto primary key pages.",
        ),
        scope="Curated keyboard inventory covering modern Greek for math/physics, all assigned characters in U+2200–22FF and U+2A00–2AFF, selected arrows, geometry, fractions, super/subscripts, letterlike symbols, physics tokens and structured templates. Not a dump of every Unicode mathematical alphanumeric or polytonic Greek codepoint.",
    ),
    counts=provenance["counts"],
    glyphs=list(ROWS.values()),
    tokens=list(TOKENS.values()),
    templates=TEMPLATES,
)
(DATA / "inventory.json").write_text(json.dumps(inventory, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

print(json.dumps(provenance["counts"], ensure_ascii=False, indent=2))

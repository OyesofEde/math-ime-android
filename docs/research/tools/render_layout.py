"""Render the proposed phone keyboard layout as an HTML design sheet.

The sheet is a layout study, not a screenshot of a built Android app.
It is driven by data/keymap.json so the picture cannot drift from the spec.
"""
from __future__ import annotations

import html
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
km = json.loads((ROOT / "data/keymap.json").read_text(encoding="utf-8"))


def esc(s: str) -> str:
    return html.escape(s, quote=True)


ICON_SHIFT = """<svg class="ico" viewBox="0 0 24 24" aria-hidden="true"><path d="M12 4 4.5 12H9v7h6v-7h4.5Z" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/></svg>"""
ICON_BACK = """<svg class="ico" viewBox="0 0 28 24" aria-hidden="true"><path d="M10 5h13a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H10l-6.5-7Z" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linejoin="round"/><path d="m14 9 6 6m0-6-6 6" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/></svg>"""
ICON_RETURN = """<svg class="ico" viewBox="0 0 28 24" aria-hidden="true"><path d="M23 6v7H8m0 0 5-5m-5 5 5 5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>"""
ICON_SPACE = """<svg class="ico" viewBox="0 0 34 24" aria-hidden="true"><path d="M7 10v5h20v-5" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/></svg>"""


def action_label(a: str, label: str) -> str:
    if a == "shift":
        return ICON_SHIFT
    if a == "backspace":
        return ICON_BACK
    if a == "return":
        return ICON_RETURN
    if a == "space":
        return ICON_SPACE
    return esc(label)


def cell_html(cell, extra_class: str = "", icon_font: bool = False) -> str:
    if isinstance(cell, str):
        return f'<div class="key text {extra_class}">{esc(cell)}</div>'
    if "insert" in cell:
        val = cell["insert"]
        cls = "text" if icon_font else "math"
        return f'<div class="key {cls} {extra_class}">{esc(val)}</div>'
    a = cell.get("action", "")
    label = action_label(a, cell.get("label", ""))
    classes = ["key", "action"]
    if a.startswith("mode:"):
        classes += ["modekey", "text"]
    elif a in ("shift", "backspace", "return", "space"):
        classes += ["control"]
    if a == "greek_case":
        classes += ["casekey", "text", "case-accent"]
    if a == "mode:math":
        classes += ["sumkey"]
    if a == "return":
        classes += ["returnkey"]
    if cell.get("active"):
        classes += ["active"]
    return f'<div class="{" ".join(classes)}">{label}</div>'


def bottom_html(cells, greek_upper=False, icon_font=False) -> str:
    parts = []
    for c in cells:
        if isinstance(c, dict) and c.get("action") == "greek_case":
            cls = "text"
            parts.append(f'<div class="key action casekey {cls} case-accent">{esc(c["label"])}</div>')
        elif isinstance(c, dict) and c.get("action") == "space":
            parts.append('<div class="key action control spacekey">' + ICON_SPACE + "</div>")
        else:
            parts.append(cell_html(c, icon_font=True))
    return '<div class="bottom-row">' + "".join(parts) + "</div>"


TAB_SHORT = {"basics": "Basics", "greek": "Greek", "sets_logic": "Sets + Logic", "calculus": "Calculus", "physics": "Physics", "more": "More"}


def tab_rail(active: str) -> str:
    out = ['<div class="tabrail">']
    for t in km["math"]["tabs"]:
        cls = "tab active" if t["id"] == active else "tab"
        out.append(f'<div class="{cls}"><span class="tabglyph">{esc(t["glyph"])}</span><span class="tablabel">{esc(TAB_SHORT[t["id"]])}</span></div>')
    out.append("</div>")
    return "".join(out)


def math_grid(rows, key_class: str = "") -> str:
    rows_html = []
    for row in rows:
        cells = []
        for val in row:
            cells.append(f'<div class="key math {key_class}">{esc(val)}</div>')
        rows_html.append('<div class="row six">' + "".join(cells) + "</div>")
    return "".join(rows_html)


def greek_grid(rows, upper_rows) -> str:
    # Show lowercase large with the matching uppercase as a small corner legend.
    rows_html = []
    for ri, row in enumerate(rows):
        cells = []
        for ci, val in enumerate(row):
            up = upper_rows[ri][ci]
            cells.append(f'<div class="key math greekkey"><span class="main">{esc(val)}</span><span class="corner">{esc(up)}</span></div>')
        rows_html.append('<div class="row six">' + "".join(cells) + "</div>")
    return "".join(rows_html)


def abc_html() -> str:
    lower = km["ordinary_layers"]["letters_lower"]
    rows_html = []
    for i, row in enumerate(lower["rows"]):
        cells = []
        if i == 2:
            cells.append(cell_html(row[0]))
            for v in row[1:-1]:
                cells.append(cell_html(v))
            cells.append(cell_html(row[-1]))
            rows_html.append('<div class="row qwerty row3">' + "".join(cells) + "</div>")
        else:
            for c in row:
                cells.append(cell_html(c))
            rows_html.append(f'<div class="row qwerty row{i+1}">' + "".join(cells) + "</div>")
    return '<div class="ime light">' + "".join(rows_html) + bottom_html(lower["bottom"]) + "</div>"


def numbers_html() -> str:
    layer = km["ordinary_layers"]["numbers"]
    rows_html = []
    for row in layer["rows"]:
        rows_html.append('<div class="row tencol">' + "".join(cell_html(c) for c in row) + "</div>")
    return '<div class="ime light numbersime">' + "".join(rows_html) + bottom_html(layer["bottom"]) + "</div>"


def math_html(tab: str) -> str:
    if tab == "more":
        # Show the superscripts palette inside More.
        p = next(x for x in km["math"]["more"]["palettes"] if x["id"] == "powers_super")
        toggle = '<div class="palettebar"><div class="palette-pill active">xⁿ</div><div class="palette-pill">xₙ</div><div class="palette-note">More / powers</div></div>'
        return '<div class="ime dark">' + tab_rail("more") + toggle + math_grid(p["rows"]) + bottom_html(km["math"]["bottom_default"], icon_font=True) + "</div>"
    scr = km["math"]["screens"][tab]
    bottom = km["math"]["bottom_greek_lower"] if tab == "greek" else km["math"]["bottom_default"]
    if tab == "greek":
        grid = greek_grid(scr["rows"], scr["shift_rows"])
        return '<div class="ime dark">' + tab_rail(tab) + grid + bottom_html(bottom) + "</div>"
    grid = math_grid(scr["rows"])
    return '<div class="ime dark">' + tab_rail(tab) + grid + bottom_html(bottom, icon_font=True) + "</div>"


cards = [
    ("01", "LETTERS", "Ordinary writing stays first-class", "QWERTY, common punctuation, and a persistent orange ∑ key that opens the math layer. Shift lurks where thumbs expect it.", abc_html()),
    ("02", "NUMBERS & PUNCTUATION", "Digits one tap away", "?123 exposes digits and high-frequency punctuation: brackets, equals, fraction slash, quotes, question and exclamation marks. A second page holds rarer ASCII signs.", numbers_html()),
    ("03", "BASICS", "Daily operators, no solver", "Arithmetic, comparison and approximation, then roots and geometry quick keys. π is one tap away under α.", math_html("basics")),
    ("04", "GREEK", "One case toggle, same positions", "Lowercase α–ω is shown. Small corner glyphs preview the capital. Tap Αα and the same 24 positions become uppercase.", math_html("greek")),
    ("05", "SETS & LOGIC", "Grouped by meaning", "Membership and set operations lead; connectives, quantifiers, proof marks and implication arrows follow. ⊕ is a deliberate cross-link to linear algebra.", math_html("sets_logic")),
    ("06", "CALCULUS & ANALYSIS", "Big operators and mappings", "Derivatives and differences; sums, products and integrals; mapping and rotation arrows. This inserts notation — it does not evaluate or typeset it.", math_html("calculus")),
    ("07", "PHYSICS", "Constants and units as strings", "ε₀ and mₚ use real Unicode subscripts. k_B and N_A are honest plain-text fallbacks: Unicode has no subscript capital B or A.", math_html("physics")),
    ("08", "MORE → POWERS", "Superscripts; xₙ toggles subscripts", "The More tab opens compact palettes: powers, linear algebra, fractions and number sets. It never hides a sole path to a basic sign behind a long-press.", math_html("more")),
]


cards_html = []
for idx, name, deck, body, preview in cards:
    cards_html.append(f"""
      <article class="card">
        <header class="cardhead"><span class="num">{idx}</span><div><h2>{esc(name)}</h2><p>{esc(deck)}</p></div></header>
        {preview}
        <p class="caption">{esc(body)}</p>
      </article>""")

CSS = r"""
@font-face{font-family:'NotoMath';src:url('sources/notosansmath_NotoSansMath-Regular.ttf') format('truetype');font-weight:400;font-style:normal;}
@font-face{font-family:'NotoSans';src:url('sources/notosans_NotoSans-Variable.ttf') format('truetype');font-weight:100 900;font-style:normal;}
:root{--paper:#ece7dc;--card:#f6f2e9;--ink:#152b33;--muted:#52636a;--accent:#e45635;--teal:#126c64;--key:#fcfaf3;--edge:#152b33;--soft:#c9d8d1;--bar:#142a32;--line:#c7c1b2;}
*{box-sizing:border-box;}
html,body{margin:0;padding:0;background:var(--paper);color:var(--ink);font-family:'NotoSans',sans-serif;}
body{width:1640px;}
.sheet{padding:54px 56px 42px;position:relative;overflow:hidden;}
.sheet:before{content:"";position:absolute;left:56px;right:56px;top:0;height:7px;background:var(--ink);}
header.top{display:flex;justify-content:space-between;align-items:flex-end;border-bottom:2px solid var(--ink);padding-bottom:24px;margin-bottom:34px;}
.brandline{font-size:13px;letter-spacing:.16em;font-weight:750;text-transform:uppercase;margin-bottom:16px;color:var(--teal);}
h1{font-size:66px;line-height:.98;letter-spacing:-.035em;margin:0 0 18px;font-weight:780;max-width:980px;}
.sub{font-size:19px;line-height:1.45;color:var(--muted);max-width:915px;margin:0;font-weight:450;}
.legend{display:grid;grid-template-columns:auto auto;gap:10px 22px;font-size:12px;font-weight:650;letter-spacing:.03em;padding-bottom:4px;min-width:255px;}
.leg{display:flex;align-items:center;gap:9px;white-space:nowrap;}
.swatch{width:25px;height:19px;border-radius:5px;border:1.5px solid var(--ink);display:inline-block;}
.swatch.insert{background:var(--key);}
.swatch.action{background:var(--soft);}
.swatch.math{background:var(--accent);border-color:var(--accent);}
.grid{display:grid;grid-template-columns:repeat(4,1fr);gap:32px 30px;align-items:start;}
.card{min-width:0;}
.cardhead{display:flex;align-items:flex-start;gap:11px;height:66px;margin-bottom:11px;}
.num{font-size:12px;line-height:20px;font-weight:800;letter-spacing:.06em;color:var(--accent);min-width:24px;border-top:2px solid var(--accent);padding-top:2px;}
h2{font-size:16px;line-height:1.15;letter-spacing:.055em;margin:0 0 5px;font-weight:780;text-transform:uppercase;}
.cardhead p{font-size:14px;letter-spacing:-.005em;color:var(--muted);margin:0;font-weight:500;}
.ime{width:340px;border:2px solid var(--ink);border-radius:21px;overflow:hidden;box-shadow:0 3px 0 var(--ink);position:relative;}
.ime.light{background:#dad5c8;padding-top:4px;}
.ime.dark{background:#d7d2c5;}
.tabrail{display:grid;grid-template-columns:repeat(6,1fr);height:49px;background:var(--bar);color:#f7f3e8;}
.tab{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:1px;border-right:1px solid #2e444b;line-height:1;}
.tab:last-child{border-right:none;}
.tabglyph{font-family:'NotoMath','NotoSans';font-size:20px;line-height:21px;}
.tablabel{font-size:8.2px;font-weight:650;letter-spacing:.015em;opacity:.88;white-space:nowrap;}
.tab.active{background:var(--accent);color:#fffdf5;}
.palettebar{height:34px;display:flex;align-items:center;gap:6px;padding:4px 8px 3px;background:#203941;}
.palette-pill{font-family:'NotoMath','NotoSans';font-size:17px;line-height:24px;padding:0 12px;border-radius:6px;border:1.2px solid #f5f0e5;color:#f5f0e5;background:transparent;}
.palette-pill.active{background:#f5f0e5;color:var(--ink);border-color:#f5f0e5;}
.palette-note{margin-left:auto;color:#c4d2ce;font-size:9px;font-weight:650;letter-spacing:.1em;text-transform:uppercase;padding-right:3px;}
.row{display:flex;}
.row.six{justify-content:center;gap:8px;padding:0 3px;margin-top:7px;}
.row.six:last-of-type{margin-bottom:7px;}
.row.qwerty{gap:4px;padding:0 4px;margin-top:4px;}
.row.qwerty.row2{margin-top:6px;}
.row.qwerty.row3{margin-top:6px;margin-bottom:5px;display:grid;grid-template-columns:1.42fr repeat(7,1fr) 1.42fr;}
.row.tencol{display:grid;grid-template-columns:repeat(10,1fr);gap:4px;padding:0 4px;margin-top:4px;}
.ime.light .row:first-child{margin-top:1px;}
.key{height:45px;min-width:0;border:1.5px solid var(--ink);border-radius:9px;background:var(--key);display:flex;align-items:center;justify-content:center;color:var(--ink);font-weight:500;flex:1 1 0;overflow:hidden;position:relative;box-shadow:0 2px 0 rgba(21,43,51,.22);}
.row.six .key{flex:0 0 49px;width:49px;}
.key.math{font-family:'NotoMath','NotoSans';font-size:26px;line-height:1;font-weight:400;padding-bottom:1px;}
.key.text{font-family:'NotoSans',sans-serif;font-size:19px;line-height:1;}
.row.tencol .key{height:40px;border-radius:7px;font-size:17px;box-shadow:0 1.5px 0 rgba(21,43,51,.2);}
.row.qwerty .key{height:43px;border-radius:8px;}
.key.action{background:#d4e0d9;color:var(--ink);}
.key.control{background:#d4e0d9;}
.key.modekey{font-weight:670;}
.key.sumkey{background:var(--accent);border-color:var(--ink);color:#fffdf5;font-family:'NotoMath','NotoSans';font-size:26px;font-weight:400;padding-bottom:0;}
.key.returnkey{background:var(--ink);color:#fffdf6;border-color:var(--ink);}
.key.active{background:#f9caba;border-color:var(--ink);}
.key.case-accent{background:#f5c7b6;font-weight:700;letter-spacing:-.03em;}
.bottom-row{display:flex;gap:6px;padding:0 3px 6px;}
.ime.light .bottom-row{padding-bottom:6px;}
.bottom-row .key{height:44px;flex:1 1 0;font-size:15px;font-weight:650;border-radius:9px;}
.bottom-row .key.spacekey{flex:2.15 1 0;background:#eeecdf;}
.bottom-row .key.control{flex:1.15 1 0;}
.bottom-row .key:first-child{flex:1.03 1 0;}
.numbersime .bottom-row{padding-top:0;}
.numbersime .bottom-row .key:first-child{flex:1 1 0;}
.numbersime .bottom-row .key:nth-child(2){flex:1.15 1 0;}
.numbersime .bottom-row .key.spacekey{flex:3.2 1 0;}
.numbersime .bottom-row .key.control{flex:1 1 0;}
.ico{height:24px;width:auto;display:block;color:currentColor;}
.spacekey .ico{width:34px;}
.greekkey{position:relative;}
.greekkey .main{font-size:26px;line-height:1;}
.greekkey .corner{position:absolute;top:4px;right:6px;font-size:9px;line-height:1;color:var(--teal);opacity:.9;}
.caption{font-size:13px;line-height:1.43;color:var(--muted);margin:14px 0 0;padding-top:0;max-width:340px;font-weight:470;}
footer{margin-top:38px;border-top:2px solid var(--ink);padding-top:20px;display:grid;grid-template-columns:repeat(4,1fr);gap:24px;}
.stat strong{display:block;font-size:31px;line-height:1;font-weight:780;letter-spacing:-.035em;margin-bottom:7px;color:var(--ink);}
.stat strong em{font-style:normal;color:var(--accent);}
.stat span{font-size:12.5px;line-height:1.4;color:var(--muted);display:block;max-width:250px;}
.fin{display:flex;justify-content:space-between;font-size:10px;letter-spacing:.075em;text-transform:uppercase;font-weight:650;color:var(--muted);margin-top:27px;border-top:1px solid var(--line);padding-top:12px;}
"""

HTML = f"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=1640">
<title>Math IME — MVP layout study</title>
<style>{CSS}</style>
</head>
<body>
<main class="sheet">
  <header class="top">
    <div>
      <div class="brandline">Android IME · Layout study 01 · Unicode plain text</div>
      <h1>Math symbols, without leaving the sentence.</h1>
      <p class="sub">A math-first keyboard still has to be a good text keyboard. These wireframes specify the proposed phone layout, key by key, before any Android code is written.</p>
    </div>
    <div class="legend" aria-label="Legend">
      <div class="leg"><span class="swatch insert"></span>Inserts text</div>
      <div class="leg"><span class="swatch action"></span>Mode or editing action</div>
      <div class="leg"><span class="swatch math"></span>Math entry point</div>
    </div>
  </header>
  <section class="grid">
    {''.join(cards_html)}
  </section>
  <footer>
    <div class="stat"><strong><em>6</em> tabs</strong><span>All visible at once on a 360 dp-wide phone. Every tab is at least 48 dp tall and about 60 dp wide.</span></div>
    <div class="stat"><strong>24 <em>keys</em></strong><span>Maximum on a primary math page: six columns by four rows, grouped by notation family.</span></div>
    <div class="stat"><strong>48 <em>dp</em></strong><span>Minimum hit-target height for symbol keys. At 360 dp with 8 dp gaps, six columns are about 52 dp wide.</span></div>
    <div class="stat"><strong><em>0</em> network</strong><span>MVP target: no INTERNET permission, no accounts, no input history, no analytics SDK, no clipboard writes.</span></div>
  </footer>
  <div class="fin"><span>Design specification · not a screenshot of a built app</span><span>UCD 18.0.0 · BIPM / NIST symbol sources · Kotlin InputMethodService target</span></div>
</main>
</body>
</html>
"""
(ROOT / "layout-sketch.html").write_text(HTML, encoding="utf-8")
print("wrote layout-sketch.html", len(HTML), "chars")

# Mathematical IME — complete symbol inventory v1.0

Generated from [`data/inventory.json`](data/inventory.json) by `tools/render_inventory_md.py`. The machine-readable files are the source of truth; this appendix is the human-readable grouped view.

- **Unicode data:** UCD **18.0.0** — character names, code points, assigned status and decompositions come directly from the downloaded `UnicodeData.txt`.
- **LaTeX annotations:** KaTeX `src/symbols.ts` + `src/macros.ts` (pinned commit for `symbols.ts`: `9de4b3de…`, 2026-05-08), locally parsed by KaTeX 0.19.1.
- **MathML annotations:** W3C **MathML Core** Candidate Recommendation Snapshot, 24 June 2025; operator-dictionary matches are marked only where the character actually occurs in Appendix B.
- **Font coverage:** cmap checks against Noto Sans Math Regular and Noto Sans variable, both fetched from the official Google Fonts repository on 2026-12-18. Coverage is for **our keycaps**, not a guarantee about any other app.

## Tiers

| Tier | Meaning | Characters | Physics tokens |
|---|---|---:|---:|
| **MVP** | First release: primary pages, Greek case toggle, and the small More palettes specified in the key map. | 185 | 26 |
| Standard | Next wave after usability testing; also sensible long-press alternates and search results. | 164 | 54 |
| Extended | Long-tail browse/search/import; not loaded onto primary key pages. | 519 | 20 |

**Totals:** 868 single-code-point character entries, 100 multi-character or conventional physics tokens, 17 structured templates.

### Coverage statement (what “complete” means here)

The inventory is **complete for the defined keyboard scope**, not a wholesale dump of every Unicode code point:

- **Exhaustive:** all 256 assigned characters in `U+2200–U+22FF` Mathematical Operators and all 256 assigned characters in `U+2A00–U+2AFF` Supplemental Mathematical Operators; this is why many rare variants appear as Extended.
- **Curated and complete for common notation:** Greek letters used in mathematics/physics (modern upper/lower plus variants and archaic letters from the Greek and Coptic block), arrows, geometry, fractions, super/subscripts, letterlike symbols.
- **Tokens:** NIST CODATA 2022 constants selected for student physics and BIPM SI base/derived/prefix/accepted non-SI unit symbols; units like `kg` are strings, not single code points.
- **Templates:** 17 common structures with Unicode-linear, LaTeX and Presentation MathML encodings.
- **Deliberately out of scope for v1 inventory:** polytonic Greek Extended (233 assigned code points, mostly accent/dialect orthography), bulk Mathematical Alphanumeric Symbols (997 styled letter/digit code points — font risk and semantically redundant), Arabic Mathematical Alphabetic Symbols, APL, ancient Greek musical notation, Z-notation/obscure operator variants outside the two exhaustive blocks. These are not needed for a student math/physics IME and would balloon the key surface.

> A LaTeX value is emitted only for commands that exist in the scraped KaTeX map and passed a real local KaTeX 0.19.1 parse. A missing LaTeX value means “no simple no-argument KaTeX mapping was established”, not “Unicode has no meaning”. Some mappings are intentionally TeX-like rather than one-to-one by visual shape: notably KaTeX maps `\epsilon` to U+03F5 ϵ and `\varepsilon` to U+03B5 ε; `\phi` to U+03D5 ϕ and `\varphi` to U+03C6 φ.

## Greek letters — 94 entries

Greek & Coptic letters for math/physics. Greek Extended polytonic is excluded; accented Coptic code points in the same block are excluded.

**Tier split:** MVP 48 · Standard 7 · Extended 39.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `α` | `U+03B1` | GREEK SMALL LETTER ALPHA | Lowercase (standard) | **MVP** | `\alpha` |
| `β` | `U+03B2` | GREEK SMALL LETTER BETA | Lowercase (standard) | **MVP** | `\beta` |
| `γ` | `U+03B3` | GREEK SMALL LETTER GAMMA | Lowercase (standard) | **MVP** | `\gamma` |
| `δ` | `U+03B4` | GREEK SMALL LETTER DELTA | Lowercase (standard) | **MVP** | `\delta` |
| `ε` | `U+03B5` | GREEK SMALL LETTER EPSILON | Lowercase (standard) | **MVP** | `\varepsilon` |
| `ζ` | `U+03B6` | GREEK SMALL LETTER ZETA | Lowercase (standard) | **MVP** | `\zeta` |
| `η` | `U+03B7` | GREEK SMALL LETTER ETA | Lowercase (standard) | **MVP** | `\eta` |
| `θ` | `U+03B8` | GREEK SMALL LETTER THETA | Lowercase (standard) | **MVP** | `\theta` |
| `ι` | `U+03B9` | GREEK SMALL LETTER IOTA | Lowercase (standard) | **MVP** | `\iota` |
| `κ` | `U+03BA` | GREEK SMALL LETTER KAPPA | Lowercase (standard) | **MVP** | `\kappa` |
| `λ` | `U+03BB` | GREEK SMALL LETTER LAMDA | Lowercase (standard) | **MVP** | `\lambda` |
| `μ` | `U+03BC` | GREEK SMALL LETTER MU | Lowercase (standard) | **MVP** | `\mu` |
| `ν` | `U+03BD` | GREEK SMALL LETTER NU | Lowercase (standard) | **MVP** | `\nu` |
| `ξ` | `U+03BE` | GREEK SMALL LETTER XI | Lowercase (standard) | **MVP** | `\xi` |
| `ο` | `U+03BF` | GREEK SMALL LETTER OMICRON | Lowercase (standard) | **MVP** | `\omicron` |
| `π` | `U+03C0` | GREEK SMALL LETTER PI | Lowercase (standard) | **MVP** | `\pi` |
| `ρ` | `U+03C1` | GREEK SMALL LETTER RHO | Lowercase (standard) | **MVP** | `\rho` |
| `σ` | `U+03C3` | GREEK SMALL LETTER SIGMA | Lowercase (standard) | **MVP** | `\sigma` |
| `τ` | `U+03C4` | GREEK SMALL LETTER TAU | Lowercase (standard) | **MVP** | `\tau` |
| `υ` | `U+03C5` | GREEK SMALL LETTER UPSILON | Lowercase (standard) | **MVP** | `\upsilon` |
| `φ` | `U+03C6` | GREEK SMALL LETTER PHI | Lowercase (standard) | **MVP** | `\varphi` |
| `χ` | `U+03C7` | GREEK SMALL LETTER CHI | Lowercase (standard) | **MVP** | `\chi` |
| `ψ` | `U+03C8` | GREEK SMALL LETTER PSI | Lowercase (standard) | **MVP** | `\psi` |
| `ω` | `U+03C9` | GREEK SMALL LETTER OMEGA | Lowercase (standard) | **MVP** | `\omega` |
| `Α` | `U+0391` | GREEK CAPITAL LETTER ALPHA | Uppercase (standard) | **MVP** | — |
| `Β` | `U+0392` | GREEK CAPITAL LETTER BETA | Uppercase (standard) | **MVP** | — |
| `Γ` | `U+0393` | GREEK CAPITAL LETTER GAMMA | Uppercase (standard) | **MVP** | `\Gamma` |
| `Δ` | `U+0394` | GREEK CAPITAL LETTER DELTA | Uppercase (standard) | **MVP** | `\Delta` |
| `Ε` | `U+0395` | GREEK CAPITAL LETTER EPSILON | Uppercase (standard) | **MVP** | — |
| `Ζ` | `U+0396` | GREEK CAPITAL LETTER ZETA | Uppercase (standard) | **MVP** | — |
| `Η` | `U+0397` | GREEK CAPITAL LETTER ETA | Uppercase (standard) | **MVP** | — |
| `Θ` | `U+0398` | GREEK CAPITAL LETTER THETA | Uppercase (standard) | **MVP** | `\Theta` |
| `Ι` | `U+0399` | GREEK CAPITAL LETTER IOTA | Uppercase (standard) | **MVP** | — |
| `Κ` | `U+039A` | GREEK CAPITAL LETTER KAPPA | Uppercase (standard) | **MVP** | — |
| `Λ` | `U+039B` | GREEK CAPITAL LETTER LAMDA | Uppercase (standard) | **MVP** | `\Lambda` |
| `Μ` | `U+039C` | GREEK CAPITAL LETTER MU | Uppercase (standard) | **MVP** | — |
| `Ν` | `U+039D` | GREEK CAPITAL LETTER NU | Uppercase (standard) | **MVP** | — |
| `Ξ` | `U+039E` | GREEK CAPITAL LETTER XI | Uppercase (standard) | **MVP** | `\Xi` |
| `Ο` | `U+039F` | GREEK CAPITAL LETTER OMICRON | Uppercase (standard) | **MVP** | — |
| `Π` | `U+03A0` | GREEK CAPITAL LETTER PI | Uppercase (standard) | **MVP** | `\Pi` |
| `Ρ` | `U+03A1` | GREEK CAPITAL LETTER RHO | Uppercase (standard) | **MVP** | — |
| `Σ` | `U+03A3` | GREEK CAPITAL LETTER SIGMA | Uppercase (standard) | **MVP** | `\Sigma` |
| `Τ` | `U+03A4` | GREEK CAPITAL LETTER TAU | Uppercase (standard) | **MVP** | — |
| `Υ` | `U+03A5` | GREEK CAPITAL LETTER UPSILON | Uppercase (standard) | **MVP** | `\Upsilon` |
| `Φ` | `U+03A6` | GREEK CAPITAL LETTER PHI | Uppercase (standard) | **MVP** | `\Phi` |
| `Χ` | `U+03A7` | GREEK CAPITAL LETTER CHI | Uppercase (standard) | **MVP** | — |
| `Ψ` | `U+03A8` | GREEK CAPITAL LETTER PSI | Uppercase (standard) | **MVP** | `\Psi` |
| `Ω` | `U+03A9` | GREEK CAPITAL LETTER OMEGA | Uppercase (standard) | **MVP** | `\Omega` |
| `ς` | `U+03C2` | GREEK SMALL LETTER FINAL SIGMA | Final sigma | Std | `\varsigma` |
| `ϑ` | `U+03D1` | GREEK THETA SYMBOL | Variant lowercase | Std | `\vartheta` |
| `ϕ` | `U+03D5` | GREEK PHI SYMBOL | Variant lowercase | Std | `\phi` |
| `ϖ` | `U+03D6` | GREEK PI SYMBOL | Variant lowercase | Std | `\varpi` |
| `ϰ` | `U+03F0` | GREEK KAPPA SYMBOL | Variant lowercase | Std | `\varkappa` |
| `ϱ` | `U+03F1` | GREEK RHO SYMBOL | Variant lowercase | Std | `\varrho` |
| `ϵ` | `U+03F5` | GREEK LUNATE EPSILON SYMBOL | Variant lowercase | Std | `\epsilon` |
| `Ͱ` | `U+0370` | GREEK CAPITAL LETTER HETA | Archaic / epigraphic (long tail) | Ext | — |
| `ͱ` | `U+0371` | GREEK SMALL LETTER HETA | Archaic / epigraphic (long tail) | Ext | — |
| `Ͳ` | `U+0372` | GREEK CAPITAL LETTER ARCHAIC SAMPI | Archaic / epigraphic (long tail) | Ext | — |
| `ͳ` | `U+0373` | GREEK SMALL LETTER ARCHAIC SAMPI | Archaic / epigraphic (long tail) | Ext | — |
| `Ͷ` | `U+0376` | GREEK CAPITAL LETTER PAMPHYLIAN DIGAMMA | Archaic / epigraphic (long tail) | Ext | — |
| `ͷ` | `U+0377` | GREEK SMALL LETTER PAMPHYLIAN DIGAMMA | Archaic / epigraphic (long tail) | Ext | — |
| `ͻ` | `U+037B` | GREEK SMALL REVERSED LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `ͼ` | `U+037C` | GREEK SMALL DOTTED LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `ͽ` | `U+037D` | GREEK SMALL REVERSED DOTTED LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `Ϳ` | `U+037F` | GREEK CAPITAL LETTER YOT | Archaic / epigraphic (long tail) | Ext | — |
| `Ϗ` | `U+03CF` | GREEK CAPITAL KAI SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `ϓ` | `U+03D3` | GREEK UPSILON WITH ACUTE AND HOOK SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `ϔ` | `U+03D4` | GREEK UPSILON WITH DIAERESIS AND HOOK SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `Ϙ` | `U+03D8` | GREEK LETTER ARCHAIC KOPPA | Archaic / epigraphic (long tail) | Ext | — |
| `ϙ` | `U+03D9` | GREEK SMALL LETTER ARCHAIC KOPPA | Archaic / epigraphic (long tail) | Ext | — |
| `Ϛ` | `U+03DA` | GREEK LETTER STIGMA | Archaic / epigraphic (long tail) | Ext | — |
| `ϛ` | `U+03DB` | GREEK SMALL LETTER STIGMA | Archaic / epigraphic (long tail) | Ext | — |
| `Ϝ` | `U+03DC` | GREEK LETTER DIGAMMA | Archaic / epigraphic (long tail) | Ext | — |
| `ϝ` | `U+03DD` | GREEK SMALL LETTER DIGAMMA | Archaic / epigraphic (long tail) | Ext | `\digamma` |
| `Ϟ` | `U+03DE` | GREEK LETTER KOPPA | Archaic / epigraphic (long tail) | Ext | — |
| `ϟ` | `U+03DF` | GREEK SMALL LETTER KOPPA | Archaic / epigraphic (long tail) | Ext | — |
| `Ϡ` | `U+03E0` | GREEK LETTER SAMPI | Archaic / epigraphic (long tail) | Ext | — |
| `ϡ` | `U+03E1` | GREEK SMALL LETTER SAMPI | Archaic / epigraphic (long tail) | Ext | — |
| `ϲ` | `U+03F2` | GREEK LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `ϳ` | `U+03F3` | GREEK LETTER YOT | Archaic / epigraphic (long tail) | Ext | — |
| `Ϸ` | `U+03F7` | GREEK CAPITAL LETTER SHO | Archaic / epigraphic (long tail) | Ext | — |
| `ϸ` | `U+03F8` | GREEK SMALL LETTER SHO | Archaic / epigraphic (long tail) | Ext | — |
| `Ϲ` | `U+03F9` | GREEK CAPITAL LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `Ϻ` | `U+03FA` | GREEK CAPITAL LETTER SAN | Archaic / epigraphic (long tail) | Ext | — |
| `ϻ` | `U+03FB` | GREEK SMALL LETTER SAN | Archaic / epigraphic (long tail) | Ext | — |
| `ϼ` | `U+03FC` | GREEK RHO WITH STROKE SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `Ͻ` | `U+03FD` | GREEK CAPITAL REVERSED LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `Ͼ` | `U+03FE` | GREEK CAPITAL DOTTED LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `Ͽ` | `U+03FF` | GREEK CAPITAL REVERSED DOTTED LUNATE SIGMA SYMBOL | Archaic / epigraphic (long tail) | Ext | — |
| `ϐ` | `U+03D0` | GREEK BETA SYMBOL | Extended symbol variants | Ext | — |
| `ϒ` | `U+03D2` | GREEK UPSILON WITH HOOK SYMBOL | Extended symbol variants | Ext | — |
| `ϗ` | `U+03D7` | GREEK KAI SYMBOL | Extended symbol variants | Ext | — |
| `ϴ` | `U+03F4` | GREEK CAPITAL THETA SYMBOL | Extended symbol variants | Ext | — |
| `϶` | `U+03F6` | GREEK REVERSED LUNATE EPSILON SYMBOL | Extended symbol variants | Ext | — |

## Operators — 109 entries

Arithmetic, delimiters, circle/squared/tensor operators, ellipses. Each character has one primary category; the key map cross-links ⊕ and ⊗ into the More → Linear algebra palette and uses ⊕ on the Sets & Logic page as XOR.

**Tier split:** MVP 18 · Standard 12 · Extended 79.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `+` | `U+002B` | PLUS SIGN | ASCII arithmetic fallback | **MVP** | `+` |
| `*` | `U+002A` | ASTERISK | ASCII asterisk (fallback) | **MVP** | `*` |
| `^` | `U+005E` | CIRCUMFLEX ACCENT | ASCII caret (linear exponentiation) | **MVP** | — |
| `-` | `U+002D` | HYPHEN-MINUS | ASCII hyphen-minus (fallback, not the typographic minus) | **MVP** | `-` |
| `±` | `U+00B1` | PLUS-MINUS SIGN | Arithmetic | **MVP** | `\pm` |
| `×` | `U+00D7` | MULTIPLICATION SIGN | Arithmetic | **MVP** | `\times` |
| `÷` | `U+00F7` | DIVISION SIGN | Arithmetic | **MVP** | `\div` |
| `−` | `U+2212` | MINUS SIGN | Arithmetic | **MVP** | — |
| `⊕` | `U+2295` | CIRCLED PLUS | Arithmetic, products, circles and ellipses | **MVP** | `\oplus` |
| `{` | `U+007B` | LEFT CURLY BRACKET | Delimiters — Braces | **MVP** | — |
| `}` | `U+007D` | RIGHT CURLY BRACKET | Delimiters — Braces | **MVP** | — |
| `(` | `U+0028` | LEFT PARENTHESIS | Delimiters — Parentheses | **MVP** | `(` |
| `)` | `U+0029` | RIGHT PARENTHESIS | Delimiters — Parentheses | **MVP** | `)` |
| `[` | `U+005B` | LEFT SQUARE BRACKET | Delimiters — Square brackets | **MVP** | `[` |
| `]` | `U+005D` | RIGHT SQUARE BRACKET | Delimiters — Square brackets | **MVP** | `]` |
| `\|` | `U+007C` | VERTICAL LINE | Delimiters — Vertical bar | **MVP** | `\|` |
| `·` | `U+00B7` | MIDDLE DOT | Multiplication / unit dot | **MVP** | `\cdot` |
| `⊗` | `U+2297` | CIRCLED TIMES | Tensor, direct-sum and circle operators | **MVP** | `\otimes` |
| `∓` | `U+2213` | MINUS-OR-PLUS SIGN | Arithmetic, products, circles and ellipses | Std | `\mp` |
| `∕` | `U+2215` | DIVISION SLASH | Arithmetic, products, circles and ellipses | Std | — |
| `∗` | `U+2217` | ASTERISK OPERATOR | Arithmetic, products, circles and ellipses | Std | `\ast` |
| `∘` | `U+2218` | RING OPERATOR | Arithmetic, products, circles and ellipses | Std | `\circ` |
| `⊙` | `U+2299` | CIRCLED DOT OPERATOR | Arithmetic, products, circles and ellipses | Std | `\odot` |
| `⋆` | `U+22C6` | STAR OPERATOR | Arithmetic, products, circles and ellipses | Std | `\star` |
| `⋮` | `U+22EE` | VERTICAL ELLIPSIS | Arithmetic, products, circles and ellipses | Std | `\vdots` |
| `⋯` | `U+22EF` | MIDLINE HORIZONTAL ELLIPSIS | Arithmetic, products, circles and ellipses | Std | `\cdots` |
| `⌈` | `U+2308` | LEFT CEILING | Delimiters — Ceiling | Std | `\lceil` |
| `⌉` | `U+2309` | RIGHT CEILING | Delimiters — Ceiling | Std | `\rceil` |
| `⌊` | `U+230A` | LEFT FLOOR | Delimiters — Floor | Std | `\lfloor` |
| `⌋` | `U+230B` | RIGHT FLOOR | Delimiters — Floor | Std | `\rfloor` |
| `∔` | `U+2214` | DOT PLUS | Arithmetic, products, circles and ellipses | Ext | `\dotplus` |
| `∙` | `U+2219` | BULLET OPERATOR | Arithmetic, products, circles and ellipses | Ext | `\bullet` |
| `∸` | `U+2238` | DOT MINUS | Arithmetic, products, circles and ellipses | Ext | — |
| `∾` | `U+223E` | INVERTED LAZY S | Arithmetic, products, circles and ellipses | Ext | — |
| `≀` | `U+2240` | WREATH PRODUCT | Arithmetic, products, circles and ellipses | Ext | `\wr` |
| `⊓` | `U+2293` | SQUARE CAP | Arithmetic, products, circles and ellipses | Ext | `\sqcap` |
| `⊔` | `U+2294` | SQUARE CUP | Arithmetic, products, circles and ellipses | Ext | `\sqcup` |
| `⊖` | `U+2296` | CIRCLED MINUS | Arithmetic, products, circles and ellipses | Ext | `\ominus` |
| `⊘` | `U+2298` | CIRCLED DIVISION SLASH | Arithmetic, products, circles and ellipses | Ext | `\oslash` |
| `⊚` | `U+229A` | CIRCLED RING OPERATOR | Arithmetic, products, circles and ellipses | Ext | `\circledcirc` |
| `⊛` | `U+229B` | CIRCLED ASTERISK OPERATOR | Arithmetic, products, circles and ellipses | Ext | `\circledast` |
| `⊜` | `U+229C` | CIRCLED EQUALS | Arithmetic, products, circles and ellipses | Ext | — |
| `⊝` | `U+229D` | CIRCLED DASH | Arithmetic, products, circles and ellipses | Ext | `\circleddash` |
| `⊞` | `U+229E` | SQUARED PLUS | Arithmetic, products, circles and ellipses | Ext | `\boxplus` |
| `⊟` | `U+229F` | SQUARED MINUS | Arithmetic, products, circles and ellipses | Ext | `\boxminus` |
| `⊠` | `U+22A0` | SQUARED TIMES | Arithmetic, products, circles and ellipses | Ext | `\boxtimes` |
| `⊡` | `U+22A1` | SQUARED DOT OPERATOR | Arithmetic, products, circles and ellipses | Ext | `\boxdot` |
| `⋄` | `U+22C4` | DIAMOND OPERATOR | Arithmetic, products, circles and ellipses | Ext | `\diamond` |
| `⋅` | `U+22C5` | DOT OPERATOR | Arithmetic, products, circles and ellipses | Ext | `\cdotp` |
| `⋇` | `U+22C7` | DIVISION TIMES | Arithmetic, products, circles and ellipses | Ext | `\divideontimes` |
| `⋈` | `U+22C8` | BOWTIE | Arithmetic, products, circles and ellipses | Ext | `\bowtie` |
| `⋉` | `U+22C9` | LEFT NORMAL FACTOR SEMIDIRECT PRODUCT | Arithmetic, products, circles and ellipses | Ext | `\ltimes` |
| `⋊` | `U+22CA` | RIGHT NORMAL FACTOR SEMIDIRECT PRODUCT | Arithmetic, products, circles and ellipses | Ext | `\rtimes` |
| `⋋` | `U+22CB` | LEFT SEMIDIRECT PRODUCT | Arithmetic, products, circles and ellipses | Ext | `\leftthreetimes` |
| `⋌` | `U+22CC` | RIGHT SEMIDIRECT PRODUCT | Arithmetic, products, circles and ellipses | Ext | `\rightthreetimes` |
| `⋰` | `U+22F0` | UP RIGHT DIAGONAL ELLIPSIS | Arithmetic, products, circles and ellipses | Ext | — |
| `⋱` | `U+22F1` | DOWN RIGHT DIAGONAL ELLIPSIS | Arithmetic, products, circles and ellipses | Ext | `\ddots` |
| `⟪` | `U+27EA` | MATHEMATICAL LEFT DOUBLE ANGLE BRACKET | Delimiters — Double angle brackets | Ext | — |
| `⟫` | `U+27EB` | MATHEMATICAL RIGHT DOUBLE ANGLE BRACKET | Delimiters — Double angle brackets | Ext | — |
| `⟦` | `U+27E6` | MATHEMATICAL LEFT WHITE SQUARE BRACKET | Delimiters — White square brackets | Ext | `\llbracket` |
| `⟧` | `U+27E7` | MATHEMATICAL RIGHT WHITE SQUARE BRACKET | Delimiters — White square brackets | Ext | `\rrbracket` |
| `⨊` | `U+2A0A` | MODULO TWO SUM | Supplemental operator variants | Ext | — |
| `⨐` | `U+2A10` | CIRCULATION FUNCTION | Supplemental operator variants | Ext | — |
| `⨝` | `U+2A1D` | JOIN | Supplemental operator variants | Ext | — |
| `⨟` | `U+2A1F` | Z NOTATION SCHEMA COMPOSITION | Supplemental operator variants | Ext | — |
| `⨠` | `U+2A20` | Z NOTATION SCHEMA PIPING | Supplemental operator variants | Ext | — |
| `⨡` | `U+2A21` | Z NOTATION SCHEMA PROJECTION | Supplemental operator variants | Ext | — |
| `⨢` | `U+2A22` | PLUS SIGN WITH SMALL CIRCLE ABOVE | Supplemental operator variants | Ext | — |
| `⨣` | `U+2A23` | PLUS SIGN WITH CIRCUMFLEX ACCENT ABOVE | Supplemental operator variants | Ext | — |
| `⨤` | `U+2A24` | PLUS SIGN WITH TILDE ABOVE | Supplemental operator variants | Ext | — |
| `⨥` | `U+2A25` | PLUS SIGN WITH DOT BELOW | Supplemental operator variants | Ext | — |
| `⨦` | `U+2A26` | PLUS SIGN WITH TILDE BELOW | Supplemental operator variants | Ext | — |
| `⨧` | `U+2A27` | PLUS SIGN WITH SUBSCRIPT TWO | Supplemental operator variants | Ext | — |
| `⨩` | `U+2A29` | MINUS SIGN WITH COMMA ABOVE | Supplemental operator variants | Ext | — |
| `⨪` | `U+2A2A` | MINUS SIGN WITH DOT BELOW | Supplemental operator variants | Ext | — |
| `⨫` | `U+2A2B` | MINUS SIGN WITH FALLING DOTS | Supplemental operator variants | Ext | — |
| `⨬` | `U+2A2C` | MINUS SIGN WITH RISING DOTS | Supplemental operator variants | Ext | — |
| `⨭` | `U+2A2D` | PLUS SIGN IN LEFT HALF CIRCLE | Supplemental operator variants | Ext | — |
| `⨮` | `U+2A2E` | PLUS SIGN IN RIGHT HALF CIRCLE | Supplemental operator variants | Ext | — |
| `⨰` | `U+2A30` | MULTIPLICATION SIGN WITH DOT ABOVE | Supplemental operator variants | Ext | — |
| `⨱` | `U+2A31` | MULTIPLICATION SIGN WITH UNDERBAR | Supplemental operator variants | Ext | — |
| `⨴` | `U+2A34` | MULTIPLICATION SIGN IN LEFT HALF CIRCLE | Supplemental operator variants | Ext | — |
| `⨵` | `U+2A35` | MULTIPLICATION SIGN IN RIGHT HALF CIRCLE | Supplemental operator variants | Ext | — |
| `⨶` | `U+2A36` | CIRCLED MULTIPLICATION SIGN WITH CIRCUMFLEX ACCENT | Supplemental operator variants | Ext | — |
| `⨷` | `U+2A37` | MULTIPLICATION SIGN IN DOUBLE CIRCLE | Supplemental operator variants | Ext | — |
| `⨸` | `U+2A38` | CIRCLED DIVISION SIGN | Supplemental operator variants | Ext | — |
| `⩡` | `U+2A61` | SMALL VEE WITH UNDERBAR | Supplemental operator variants | Ext | — |
| `⩤` | `U+2A64` | Z NOTATION DOMAIN ANTIRESTRICTION | Supplemental operator variants | Ext | — |
| `⩥` | `U+2A65` | Z NOTATION RANGE ANTIRESTRICTION | Supplemental operator variants | Ext | — |
| `⩨` | `U+2A68` | TRIPLE HORIZONTAL BAR WITH DOUBLE VERTICAL STROKE | Supplemental operator variants | Ext | — |
| `⩩` | `U+2A69` | TRIPLE HORIZONTAL BAR WITH TRIPLE VERTICAL STROKE | Supplemental operator variants | Ext | — |
| `⩪` | `U+2A6A` | TILDE OPERATOR WITH DOT ABOVE | Supplemental operator variants | Ext | — |
| `⩫` | `U+2A6B` | TILDE OPERATOR WITH RISING DOTS | Supplemental operator variants | Ext | — |
| `⩴` | `U+2A74` | DOUBLE COLON EQUAL | Supplemental operator variants | Ext | `\Coloneqq` |
| `⪪` | `U+2AAA` | SMALLER THAN | Supplemental operator variants | Ext | — |
| `⪫` | `U+2AAB` | LARGER THAN | Supplemental operator variants | Ext | — |
| `⫝̸` | `U+2ADC` | FORKING | Supplemental operator variants | Ext | — |
| `⫝` | `U+2ADD` | NONFORKING | Supplemental operator variants | Ext | — |
| `⫡` | `U+2AE1` | PERPENDICULAR WITH S | Supplemental operator variants | Ext | — |
| `⫦` | `U+2AE6` | LONG DASH FROM LEFT MEMBER OF DOUBLE VERTICAL | Supplemental operator variants | Ext | — |
| `⫯` | `U+2AEF` | VERTICAL LINE WITH CIRCLE ABOVE | Supplemental operator variants | Ext | — |
| `⫰` | `U+2AF0` | VERTICAL LINE WITH CIRCLE BELOW | Supplemental operator variants | Ext | — |
| `⫲` | `U+2AF2` | PARALLEL WITH HORIZONTAL STROKE | Supplemental operator variants | Ext | — |
| `⫳` | `U+2AF3` | PARALLEL WITH TILDE OPERATOR | Supplemental operator variants | Ext | — |
| `⫵` | `U+2AF5` | TRIPLE VERTICAL BAR WITH HORIZONTAL STROKE | Supplemental operator variants | Ext | — |
| `⫶` | `U+2AF6` | TRIPLE COLON OPERATOR | Supplemental operator variants | Ext | — |
| `⫼` | `U+2AFC` | LARGE TRIPLE VERTICAL BAR OPERATOR | Supplemental operator variants | Ext | — |
| `⫽` | `U+2AFD` | DOUBLE SOLIDUS OPERATOR | Supplemental operator variants | Ext | — |
| `⫾` | `U+2AFE` | WHITE VERTICAL BAR | Supplemental operator variants | Ext | — |

## Relations — 211 entries

Equality, order, similarity, proportionality and arrow notation (including logic arrows).

**Tier split:** MVP 24 · Standard 86 · Extended 101.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `=` | `U+003D` | EQUALS SIGN | ASCII equals sign (fallback) | **MVP** | `=` |
| `>` | `U+003E` | GREATER-THAN SIGN | ASCII greater-than sign (fallback) | **MVP** | `>` |
| `<` | `U+003C` | LESS-THAN SIGN | ASCII less-than sign (fallback) | **MVP** | `<` |
| `←` | `U+2190` | LEFTWARDS ARROW | Arrows — Basic and variant arrows | **MVP** | `\leftarrow` |
| `↑` | `U+2191` | UPWARDS ARROW | Arrows — Basic and variant arrows | **MVP** | `\uparrow` |
| `→` | `U+2192` | RIGHTWARDS ARROW | Arrows — Basic and variant arrows | **MVP** | `\to` |
| `↓` | `U+2193` | DOWNWARDS ARROW | Arrows — Basic and variant arrows | **MVP** | `\downarrow` |
| `↔` | `U+2194` | LEFT RIGHT ARROW | Arrows — Basic and variant arrows | **MVP** | `\leftrightarrow` |
| `↕` | `U+2195` | UP DOWN ARROW | Arrows — Basic and variant arrows | **MVP** | `\updownarrow` |
| `↦` | `U+21A6` | RIGHTWARDS ARROW FROM BAR | Arrows — Basic and variant arrows | **MVP** | `\mapsto` |
| `⇒` | `U+21D2` | RIGHTWARDS DOUBLE ARROW | Arrows — Basic and variant arrows | **MVP** | `\Rightarrow` |
| `⇔` | `U+21D4` | LEFT RIGHT DOUBLE ARROW | Arrows — Basic and variant arrows | **MVP** | `\Leftrightarrow` |
| `↺` | `U+21BA` | ANTICLOCKWISE OPEN CIRCLE ARROW | Arrows — Rotation arrows | **MVP** | `\circlearrowleft` |
| `↻` | `U+21BB` | CLOCKWISE OPEN CIRCLE ARROW | Arrows — Rotation arrows | **MVP** | `\circlearrowright` |
| `∼` | `U+223C` | TILDE OPERATOR | Equality, order, similarity and relation variants | **MVP** | `\sim` |
| `≅` | `U+2245` | APPROXIMATELY EQUAL TO | Equality, order, similarity and relation variants | **MVP** | `\cong` |
| `≈` | `U+2248` | ALMOST EQUAL TO | Equality, order, similarity and relation variants | **MVP** | `\approx` |
| `≠` | `U+2260` | NOT EQUAL TO | Equality, order, similarity and relation variants | **MVP** | `\neq` |
| `≡` | `U+2261` | IDENTICAL TO | Equality, order, similarity and relation variants | **MVP** | `\equiv` |
| `≤` | `U+2264` | LESS-THAN OR EQUAL TO | Equality, order, similarity and relation variants | **MVP** | `\leq` |
| `≥` | `U+2265` | GREATER-THAN OR EQUAL TO | Equality, order, similarity and relation variants | **MVP** | `\geq` |
| `≪` | `U+226A` | MUCH LESS-THAN | Equality, order, similarity and relation variants | **MVP** | `\ll` |
| `≫` | `U+226B` | MUCH GREATER-THAN | Equality, order, similarity and relation variants | **MVP** | `\gg` |
| `∝` | `U+221D` | PROPORTIONAL TO | Proportionality and equality variants | **MVP** | `\propto` |
| `↚` | `U+219A` | LEFTWARDS ARROW WITH STROKE | Arrows — Basic and variant arrows | Std | `\nleftarrow` |
| `↛` | `U+219B` | RIGHTWARDS ARROW WITH STROKE | Arrows — Basic and variant arrows | Std | `\nrightarrow` |
| `⇎` | `U+21CE` | LEFT RIGHT DOUBLE ARROW WITH STROKE | Arrows — Basic and variant arrows | Std | `\nLeftrightarrow` |
| `⇏` | `U+21CF` | RIGHTWARDS DOUBLE ARROW WITH STROKE | Arrows — Basic and variant arrows | Std | `\nRightarrow` |
| `⟰` | `U+27F0` | UPWARDS QUADRUPLE ARROW | Arrows — Long arrows | Std | — |
| `⟱` | `U+27F1` | DOWNWARDS QUADRUPLE ARROW | Arrows — Long arrows | Std | — |
| `⟲` | `U+27F2` | ANTICLOCKWISE GAPPED CIRCLE ARROW | Arrows — Long arrows | Std | — |
| `⟳` | `U+27F3` | CLOCKWISE GAPPED CIRCLE ARROW | Arrows — Long arrows | Std | — |
| `⟵` | `U+27F5` | LONG LEFTWARDS ARROW | Arrows — Long arrows | Std | `\longleftarrow` |
| `⟶` | `U+27F6` | LONG RIGHTWARDS ARROW | Arrows — Long arrows | Std | `\longrightarrow` |
| `⟷` | `U+27F7` | LONG LEFT RIGHT ARROW | Arrows — Long arrows | Std | `\longleftrightarrow` |
| `⟸` | `U+27F8` | LONG LEFTWARDS DOUBLE ARROW | Arrows — Long arrows | Std | `\Longleftarrow` |
| `⟹` | `U+27F9` | LONG RIGHTWARDS DOUBLE ARROW | Arrows — Long arrows | Std | `\Longrightarrow` |
| `⟺` | `U+27FA` | LONG LEFT RIGHT DOUBLE ARROW | Arrows — Long arrows | Std | `\Longleftrightarrow` |
| `⟼` | `U+27FC` | LONG RIGHTWARDS ARROW FROM BAR | Arrows — Long arrows | Std | `\longmapsto` |
| `∣` | `U+2223` | DIVIDES | Divisibility and order | Std | `\mid` |
| `∤` | `U+2224` | DOES NOT DIVIDE | Divisibility and order | Std | `\nmid` |
| `∶` | `U+2236` | RATIO | Equality, order, similarity and relation variants | Std | — |
| `∷` | `U+2237` | PROPORTION | Equality, order, similarity and relation variants | Std | `\dblcolon` |
| `≃` | `U+2243` | ASYMPTOTICALLY EQUAL TO | Equality, order, similarity and relation variants | Std | `\simeq` |
| `≄` | `U+2244` | NOT ASYMPTOTICALLY EQUAL TO | Equality, order, similarity and relation variants | Std | — |
| `≆` | `U+2246` | APPROXIMATELY BUT NOT ACTUALLY EQUAL TO | Equality, order, similarity and relation variants | Std | `\ncong` |
| `≇` | `U+2247` | NEITHER APPROXIMATELY NOR ACTUALLY EQUAL TO | Equality, order, similarity and relation variants | Std | — |
| `≉` | `U+2249` | NOT ALMOST EQUAL TO | Equality, order, similarity and relation variants | Std | — |
| `≊` | `U+224A` | ALMOST EQUAL OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\approxeq` |
| `≋` | `U+224B` | TRIPLE TILDE | Equality, order, similarity and relation variants | Std | — |
| `≌` | `U+224C` | ALL EQUAL TO | Equality, order, similarity and relation variants | Std | — |
| `≍` | `U+224D` | EQUIVALENT TO | Equality, order, similarity and relation variants | Std | `\asymp` |
| `≐` | `U+2250` | APPROACHES THE LIMIT | Equality, order, similarity and relation variants | Std | `\doteq` |
| `≑` | `U+2251` | GEOMETRICALLY EQUAL TO | Equality, order, similarity and relation variants | Std | `\doteqdot` |
| `≒` | `U+2252` | APPROXIMATELY EQUAL TO OR THE IMAGE OF | Equality, order, similarity and relation variants | Std | `\fallingdotseq` |
| `≓` | `U+2253` | IMAGE OF OR APPROXIMATELY EQUAL TO | Equality, order, similarity and relation variants | Std | `\risingdotseq` |
| `≔` | `U+2254` | COLON EQUALS | Equality, order, similarity and relation variants | Std | `\coloneqq` |
| `≕` | `U+2255` | EQUALS COLON | Equality, order, similarity and relation variants | Std | `\eqqcolon` |
| `≖` | `U+2256` | RING IN EQUAL TO | Equality, order, similarity and relation variants | Std | `\eqcirc` |
| `≗` | `U+2257` | RING EQUAL TO | Equality, order, similarity and relation variants | Std | `\circeq` |
| `≘` | `U+2258` | CORRESPONDS TO | Equality, order, similarity and relation variants | Std | — |
| `≙` | `U+2259` | ESTIMATES | Equality, order, similarity and relation variants | Std | `\html@mathml{\stackrel{\tiny\wedge}{=}}{\mathrel{\char\`≘}}` |
| `≚` | `U+225A` | EQUIANGULAR TO | Equality, order, similarity and relation variants | Std | `\html@mathml{\stackrel{\tiny\vee}{=}}{\mathrel{\char\`≚}}` |
| `≛` | `U+225B` | STAR EQUALS | Equality, order, similarity and relation variants | Std | — |
| `≜` | `U+225C` | DELTA EQUAL TO | Equality, order, similarity and relation variants | Std | `\triangleq` |
| `≝` | `U+225D` | EQUAL TO BY DEFINITION | Equality, order, similarity and relation variants | Std | — |
| `≞` | `U+225E` | MEASURED BY | Equality, order, similarity and relation variants | Std | — |
| `≟` | `U+225F` | QUESTIONED EQUAL TO | Equality, order, similarity and relation variants | Std | `\html@mathml{\stackrel{\tiny?}{=}}{\mathrel{\char\`≟}}` |
| `≢` | `U+2262` | NOT IDENTICAL TO | Equality, order, similarity and relation variants | Std | — |
| `≣` | `U+2263` | STRICTLY EQUIVALENT TO | Equality, order, similarity and relation variants | Std | — |
| `≦` | `U+2266` | LESS-THAN OVER EQUAL TO | Equality, order, similarity and relation variants | Std | `\leqq` |
| `≧` | `U+2267` | GREATER-THAN OVER EQUAL TO | Equality, order, similarity and relation variants | Std | `\geqq` |
| `≨` | `U+2268` | LESS-THAN BUT NOT EQUAL TO | Equality, order, similarity and relation variants | Std | `\lneqq` |
| `≩` | `U+2269` | GREATER-THAN BUT NOT EQUAL TO | Equality, order, similarity and relation variants | Std | `\gneqq` |
| `≬` | `U+226C` | BETWEEN | Equality, order, similarity and relation variants | Std | `\between` |
| `≭` | `U+226D` | NOT EQUIVALENT TO | Equality, order, similarity and relation variants | Std | — |
| `≮` | `U+226E` | NOT LESS-THAN | Equality, order, similarity and relation variants | Std | `\nless` |
| `≯` | `U+226F` | NOT GREATER-THAN | Equality, order, similarity and relation variants | Std | `\ngtr` |
| `≰` | `U+2270` | NEITHER LESS-THAN NOR EQUAL TO | Equality, order, similarity and relation variants | Std | `\nleq` |
| `≱` | `U+2271` | NEITHER GREATER-THAN NOR EQUAL TO | Equality, order, similarity and relation variants | Std | `\ngeq` |
| `≲` | `U+2272` | LESS-THAN OR EQUIVALENT TO | Equality, order, similarity and relation variants | Std | `\lesssim` |
| `≳` | `U+2273` | GREATER-THAN OR EQUIVALENT TO | Equality, order, similarity and relation variants | Std | `\gtrsim` |
| `≶` | `U+2276` | LESS-THAN OR GREATER-THAN | Equality, order, similarity and relation variants | Std | `\lessgtr` |
| `≷` | `U+2277` | GREATER-THAN OR LESS-THAN | Equality, order, similarity and relation variants | Std | `\gtrless` |
| `≺` | `U+227A` | PRECEDES | Equality, order, similarity and relation variants | Std | `\prec` |
| `≻` | `U+227B` | SUCCEEDS | Equality, order, similarity and relation variants | Std | `\succ` |
| `≼` | `U+227C` | PRECEDES OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\preccurlyeq` |
| `≽` | `U+227D` | SUCCEEDS OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\succcurlyeq` |
| `≾` | `U+227E` | PRECEDES OR EQUIVALENT TO | Equality, order, similarity and relation variants | Std | `\precsim` |
| `≿` | `U+227F` | SUCCEEDS OR EQUIVALENT TO | Equality, order, similarity and relation variants | Std | `\succsim` |
| `⊀` | `U+2280` | DOES NOT PRECEDE | Equality, order, similarity and relation variants | Std | `\nprec` |
| `⊁` | `U+2281` | DOES NOT SUCCEED | Equality, order, similarity and relation variants | Std | `\nsucc` |
| `⊏` | `U+228F` | SQUARE IMAGE OF | Equality, order, similarity and relation variants | Std | `\sqsubset` |
| `⊐` | `U+2290` | SQUARE ORIGINAL OF | Equality, order, similarity and relation variants | Std | `\sqsupset` |
| `⊑` | `U+2291` | SQUARE IMAGE OF OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\sqsubseteq` |
| `⊒` | `U+2292` | SQUARE ORIGINAL OF OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\sqsupseteq` |
| `⊰` | `U+22B0` | PRECEDES UNDER RELATION | Equality, order, similarity and relation variants | Std | — |
| `⊱` | `U+22B1` | SUCCEEDS UNDER RELATION | Equality, order, similarity and relation variants | Std | — |
| `⊲` | `U+22B2` | NORMAL SUBGROUP OF | Equality, order, similarity and relation variants | Std | `\vartriangleleft` |
| `⊳` | `U+22B3` | CONTAINS AS NORMAL SUBGROUP | Equality, order, similarity and relation variants | Std | `\vartriangleright` |
| `⊴` | `U+22B4` | NORMAL SUBGROUP OF OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\unlhd` |
| `⊵` | `U+22B5` | CONTAINS AS NORMAL SUBGROUP OR EQUAL TO | Equality, order, similarity and relation variants | Std | `\unrhd` |
| `⋀` | `U+22C0` | N-ARY LOGICAL AND | Equality, order, similarity and relation variants | Std | `\bigwedge` |
| `⋁` | `U+22C1` | N-ARY LOGICAL OR | Equality, order, similarity and relation variants | Std | `\bigvee` |
| `⋖` | `U+22D6` | LESS-THAN WITH DOT | Equality, order, similarity and relation variants | Std | `\lessdot` |
| `⋗` | `U+22D7` | GREATER-THAN WITH DOT | Equality, order, similarity and relation variants | Std | `\gtrdot` |
| `⋘` | `U+22D8` | VERY MUCH LESS-THAN | Equality, order, similarity and relation variants | Std | `\lll` |
| `⋙` | `U+22D9` | VERY MUCH GREATER-THAN | Equality, order, similarity and relation variants | Std | `\ggg` |
| `⋚` | `U+22DA` | LESS-THAN EQUAL TO OR GREATER-THAN | Equality, order, similarity and relation variants | Std | `\lesseqgtr` |
| `⋛` | `U+22DB` | GREATER-THAN EQUAL TO OR LESS-THAN | Equality, order, similarity and relation variants | Std | `\gtreqless` |
| `↠` | `U+21A0` | RIGHTWARDS TWO HEADED ARROW | Arrows — Basic and variant arrows | Ext | `\twoheadrightarrow` |
| `↣` | `U+21A3` | RIGHTWARDS ARROW WITH TAIL | Arrows — Basic and variant arrows | Ext | `\rightarrowtail` |
| `↮` | `U+21AE` | LEFT RIGHT ARROW WITH STROKE | Arrows — Basic and variant arrows | Ext | `\nleftrightarrow` |
| `⇴` | `U+21F4` | RIGHT ARROW WITH SMALL CIRCLE | Arrows — Basic and variant arrows | Ext | — |
| `⇵` | `U+21F5` | DOWNWARDS ARROW LEFTWARDS OF UPWARDS ARROW | Arrows — Basic and variant arrows | Ext | — |
| `⇶` | `U+21F6` | THREE RIGHTWARDS ARROWS | Arrows — Basic and variant arrows | Ext | — |
| `⇷` | `U+21F7` | LEFTWARDS ARROW WITH VERTICAL STROKE | Arrows — Basic and variant arrows | Ext | — |
| `⇸` | `U+21F8` | RIGHTWARDS ARROW WITH VERTICAL STROKE | Arrows — Basic and variant arrows | Ext | — |
| `⇹` | `U+21F9` | LEFT RIGHT ARROW WITH VERTICAL STROKE | Arrows — Basic and variant arrows | Ext | — |
| `⇺` | `U+21FA` | LEFTWARDS ARROW WITH DOUBLE VERTICAL STROKE | Arrows — Basic and variant arrows | Ext | — |
| `⇻` | `U+21FB` | RIGHTWARDS ARROW WITH DOUBLE VERTICAL STROKE | Arrows — Basic and variant arrows | Ext | — |
| `⇼` | `U+21FC` | LEFT RIGHT ARROW WITH DOUBLE VERTICAL STROKE | Arrows — Basic and variant arrows | Ext | — |
| `⇽` | `U+21FD` | LEFTWARDS OPEN-HEADED ARROW | Arrows — Basic and variant arrows | Ext | — |
| `⇾` | `U+21FE` | RIGHTWARDS OPEN-HEADED ARROW | Arrows — Basic and variant arrows | Ext | — |
| `⇿` | `U+21FF` | LEFT RIGHT OPEN-HEADED ARROW | Arrows — Basic and variant arrows | Ext | — |
| `⟴` | `U+27F4` | RIGHT ARROW WITH CIRCLED PLUS | Arrows — Long arrows | Ext | — |
| `⟻` | `U+27FB` | LONG LEFTWARDS ARROW FROM BAR | Arrows — Long arrows | Ext | — |
| `⟽` | `U+27FD` | LONG LEFTWARDS DOUBLE ARROW FROM BAR | Arrows — Long arrows | Ext | — |
| `⟾` | `U+27FE` | LONG RIGHTWARDS DOUBLE ARROW FROM BAR | Arrows — Long arrows | Ext | — |
| `⟿` | `U+27FF` | LONG RIGHTWARDS SQUIGGLE ARROW | Arrows — Long arrows | Ext | — |
| `∹` | `U+2239` | EXCESS | Equality, order, similarity and relation variants | Ext | `\eqcolon` |
| `∺` | `U+223A` | GEOMETRIC PROPORTION | Equality, order, similarity and relation variants | Ext | — |
| `∻` | `U+223B` | HOMOTHETIC | Equality, order, similarity and relation variants | Ext | — |
| `∽` | `U+223D` | REVERSED TILDE | Equality, order, similarity and relation variants | Ext | `\backsim` |
| `≁` | `U+2241` | NOT TILDE | Equality, order, similarity and relation variants | Ext | `\nsim` |
| `≂` | `U+2242` | MINUS TILDE | Equality, order, similarity and relation variants | Ext | `\eqsim` |
| `≎` | `U+224E` | GEOMETRICALLY EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | `\Bumpeq` |
| `≏` | `U+224F` | DIFFERENCE BETWEEN | Equality, order, similarity and relation variants | Ext | `\bumpeq` |
| `≴` | `U+2274` | NEITHER LESS-THAN NOR EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | — |
| `≵` | `U+2275` | NEITHER GREATER-THAN NOR EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | — |
| `≸` | `U+2278` | NEITHER LESS-THAN NOR GREATER-THAN | Equality, order, similarity and relation variants | Ext | — |
| `≹` | `U+2279` | NEITHER GREATER-THAN NOR LESS-THAN | Equality, order, similarity and relation variants | Ext | — |
| `⊶` | `U+22B6` | ORIGINAL OF | Equality, order, similarity and relation variants | Ext | `\origof` |
| `⊷` | `U+22B7` | IMAGE OF | Equality, order, similarity and relation variants | Ext | `\imageof` |
| `⊸` | `U+22B8` | MULTIMAP | Equality, order, similarity and relation variants | Ext | `\multimap` |
| `⋍` | `U+22CD` | REVERSED TILDE EQUALS | Equality, order, similarity and relation variants | Ext | `\backsimeq` |
| `⋔` | `U+22D4` | PITCHFORK | Equality, order, similarity and relation variants | Ext | `\pitchfork` |
| `⋕` | `U+22D5` | EQUAL AND PARALLEL TO | Equality, order, similarity and relation variants | Ext | — |
| `⋜` | `U+22DC` | EQUAL TO OR LESS-THAN | Equality, order, similarity and relation variants | Ext | — |
| `⋝` | `U+22DD` | EQUAL TO OR GREATER-THAN | Equality, order, similarity and relation variants | Ext | — |
| `⋞` | `U+22DE` | EQUAL TO OR PRECEDES | Equality, order, similarity and relation variants | Ext | `\curlyeqprec` |
| `⋟` | `U+22DF` | EQUAL TO OR SUCCEEDS | Equality, order, similarity and relation variants | Ext | `\curlyeqsucc` |
| `⋠` | `U+22E0` | DOES NOT PRECEDE OR EQUAL | Equality, order, similarity and relation variants | Ext | `\npreceq` |
| `⋡` | `U+22E1` | DOES NOT SUCCEED OR EQUAL | Equality, order, similarity and relation variants | Ext | `\nsucceq` |
| `⋢` | `U+22E2` | NOT SQUARE IMAGE OF OR EQUAL TO | Equality, order, similarity and relation variants | Ext | — |
| `⋣` | `U+22E3` | NOT SQUARE ORIGINAL OF OR EQUAL TO | Equality, order, similarity and relation variants | Ext | — |
| `⋤` | `U+22E4` | SQUARE IMAGE OF OR NOT EQUAL TO | Equality, order, similarity and relation variants | Ext | — |
| `⋥` | `U+22E5` | SQUARE ORIGINAL OF OR NOT EQUAL TO | Equality, order, similarity and relation variants | Ext | — |
| `⋦` | `U+22E6` | LESS-THAN BUT NOT EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | `\lnsim` |
| `⋧` | `U+22E7` | GREATER-THAN BUT NOT EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | `\gnsim` |
| `⋨` | `U+22E8` | PRECEDES BUT NOT EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | `\precnsim` |
| `⋩` | `U+22E9` | SUCCEEDS BUT NOT EQUIVALENT TO | Equality, order, similarity and relation variants | Ext | `\succnsim` |
| `⋪` | `U+22EA` | NOT NORMAL SUBGROUP OF | Equality, order, similarity and relation variants | Ext | `\ntriangleleft` |
| `⋫` | `U+22EB` | DOES NOT CONTAIN AS NORMAL SUBGROUP | Equality, order, similarity and relation variants | Ext | `\ntriangleright` |
| `⋬` | `U+22EC` | NOT NORMAL SUBGROUP OF OR EQUAL TO | Equality, order, similarity and relation variants | Ext | `\ntrianglelefteq` |
| `⋭` | `U+22ED` | DOES NOT CONTAIN AS NORMAL SUBGROUP OR EQUAL | Equality, order, similarity and relation variants | Ext | `\ntrianglerighteq` |
| `⨾` | `U+2A3E` | Z NOTATION RELATIONAL COMPOSITION | Supplemental relation variants | Ext | — |
| `⩦` | `U+2A66` | EQUALS SIGN WITH DOT BELOW | Supplemental relation variants | Ext | — |
| `⩧` | `U+2A67` | IDENTICAL WITH DOT ABOVE | Supplemental relation variants | Ext | — |
| `⩬` | `U+2A6C` | SIMILAR MINUS SIMILAR | Supplemental relation variants | Ext | — |
| `⩭` | `U+2A6D` | CONGRUENT WITH DOT ABOVE | Supplemental relation variants | Ext | — |
| `⩮` | `U+2A6E` | EQUALS WITH ASTERISK | Supplemental relation variants | Ext | — |
| `⩯` | `U+2A6F` | ALMOST EQUAL TO WITH CIRCUMFLEX ACCENT | Supplemental relation variants | Ext | — |
| `⩱` | `U+2A71` | EQUALS SIGN ABOVE PLUS SIGN | Supplemental relation variants | Ext | — |
| `⩲` | `U+2A72` | PLUS SIGN ABOVE EQUALS SIGN | Supplemental relation variants | Ext | — |
| `⩳` | `U+2A73` | EQUALS SIGN ABOVE TILDE OPERATOR | Supplemental relation variants | Ext | — |
| `⩵` | `U+2A75` | TWO CONSECUTIVE EQUALS SIGNS | Supplemental relation variants | Ext | — |
| `⩶` | `U+2A76` | THREE CONSECUTIVE EQUALS SIGNS | Supplemental relation variants | Ext | — |
| `⩸` | `U+2A78` | EQUIVALENT WITH FOUR DOTS ABOVE | Supplemental relation variants | Ext | — |
| `⩹` | `U+2A79` | LESS-THAN WITH CIRCLE INSIDE | Supplemental relation variants | Ext | — |
| `⩺` | `U+2A7A` | GREATER-THAN WITH CIRCLE INSIDE | Supplemental relation variants | Ext | — |
| `⩻` | `U+2A7B` | LESS-THAN WITH QUESTION MARK ABOVE | Supplemental relation variants | Ext | — |
| `⩼` | `U+2A7C` | GREATER-THAN WITH QUESTION MARK ABOVE | Supplemental relation variants | Ext | — |
| `⪋` | `U+2A8B` | LESS-THAN ABOVE DOUBLE-LINE EQUAL ABOVE GREATER-THAN | Supplemental relation variants | Ext | `\lesseqqgtr` |
| `⪌` | `U+2A8C` | GREATER-THAN ABOVE DOUBLE-LINE EQUAL ABOVE LESS-THAN | Supplemental relation variants | Ext | `\gtreqqless` |
| `⪏` | `U+2A8F` | LESS-THAN ABOVE SIMILAR ABOVE GREATER-THAN | Supplemental relation variants | Ext | — |
| `⪐` | `U+2A90` | GREATER-THAN ABOVE SIMILAR ABOVE LESS-THAN | Supplemental relation variants | Ext | — |
| `⪑` | `U+2A91` | LESS-THAN ABOVE GREATER-THAN ABOVE DOUBLE-LINE EQUAL | Supplemental relation variants | Ext | — |
| `⪒` | `U+2A92` | GREATER-THAN ABOVE LESS-THAN ABOVE DOUBLE-LINE EQUAL | Supplemental relation variants | Ext | — |
| `⪓` | `U+2A93` | LESS-THAN ABOVE SLANTED EQUAL ABOVE GREATER-THAN ABOVE SLANTED EQUAL | Supplemental relation variants | Ext | — |
| `⪔` | `U+2A94` | GREATER-THAN ABOVE SLANTED EQUAL ABOVE LESS-THAN ABOVE SLANTED EQUAL | Supplemental relation variants | Ext | — |
| `⪟` | `U+2A9F` | SIMILAR ABOVE LESS-THAN ABOVE EQUALS SIGN | Supplemental relation variants | Ext | — |
| `⪠` | `U+2AA0` | SIMILAR ABOVE GREATER-THAN ABOVE EQUALS SIGN | Supplemental relation variants | Ext | — |
| `⪡` | `U+2AA1` | DOUBLE NESTED LESS-THAN | Supplemental relation variants | Ext | — |
| `⪢` | `U+2AA2` | DOUBLE NESTED GREATER-THAN | Supplemental relation variants | Ext | — |
| `⪣` | `U+2AA3` | DOUBLE NESTED LESS-THAN WITH UNDERBAR | Supplemental relation variants | Ext | — |
| `⪤` | `U+2AA4` | GREATER-THAN OVERLAPPING LESS-THAN | Supplemental relation variants | Ext | — |
| `⪥` | `U+2AA5` | GREATER-THAN BESIDE LESS-THAN | Supplemental relation variants | Ext | — |
| `⪮` | `U+2AAE` | EQUALS SIGN WITH BUMPY ABOVE | Supplemental relation variants | Ext | — |
| `⪯` | `U+2AAF` | PRECEDES ABOVE SINGLE-LINE EQUALS SIGN | Supplemental relation variants | Ext | `\preceq` |
| `⪰` | `U+2AB0` | SUCCEEDS ABOVE SINGLE-LINE EQUALS SIGN | Supplemental relation variants | Ext | `\succeq` |
| `⪳` | `U+2AB3` | PRECEDES ABOVE EQUALS SIGN | Supplemental relation variants | Ext | — |
| `⪴` | `U+2AB4` | SUCCEEDS ABOVE EQUALS SIGN | Supplemental relation variants | Ext | — |
| `⪷` | `U+2AB7` | PRECEDES ABOVE ALMOST EQUAL TO | Supplemental relation variants | Ext | `\precapprox` |
| `⪸` | `U+2AB8` | SUCCEEDS ABOVE ALMOST EQUAL TO | Supplemental relation variants | Ext | `\succapprox` |
| `⪻` | `U+2ABB` | DOUBLE PRECEDES | Supplemental relation variants | Ext | — |
| `⪼` | `U+2ABC` | DOUBLE SUCCEEDS | Supplemental relation variants | Ext | — |
| `⫴` | `U+2AF4` | TRIPLE VERTICAL BAR BINARY RELATION | Supplemental relation variants | Ext | — |
| `⫷` | `U+2AF7` | TRIPLE NESTED LESS-THAN | Supplemental relation variants | Ext | — |
| `⫸` | `U+2AF8` | TRIPLE NESTED GREATER-THAN | Supplemental relation variants | Ext | — |
| `⫻` | `U+2AFB` | TRIPLE SOLIDUS BINARY RELATION | Supplemental relation variants | Ext | — |

## Set theory — 106 entries

Membership, inclusion, set operations, number sets and transfinite symbols.

**Tier split:** MVP 20 · Standard 9 · Extended 77.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `ℂ` | `U+2102` | DOUBLE-STRUCK CAPITAL C | Number sets (blackboard bold) | **MVP** | `\mathbb{C}` |
| `ℕ` | `U+2115` | DOUBLE-STRUCK CAPITAL N | Number sets (blackboard bold) | **MVP** | `\mathbb{N}` |
| `ℚ` | `U+211A` | DOUBLE-STRUCK CAPITAL Q | Number sets (blackboard bold) | **MVP** | `\mathbb{Q}` |
| `ℝ` | `U+211D` | DOUBLE-STRUCK CAPITAL R | Number sets (blackboard bold) | **MVP** | `\mathbb{R}` |
| `ℤ` | `U+2124` | DOUBLE-STRUCK CAPITAL Z | Number sets (blackboard bold) | **MVP** | `\mathbb{Z}` |
| `∅` | `U+2205` | EMPTY SET | Sets, membership, union/intersection | **MVP** | `\emptyset` |
| `∈` | `U+2208` | ELEMENT OF | Sets, membership, union/intersection | **MVP** | `\in` |
| `∉` | `U+2209` | NOT AN ELEMENT OF | Sets, membership, union/intersection | **MVP** | `\notin` |
| `∋` | `U+220B` | CONTAINS AS MEMBER | Sets, membership, union/intersection | **MVP** | `\ni` |
| `∖` | `U+2216` | SET MINUS | Sets, membership, union/intersection | **MVP** | `\setminus` |
| `∩` | `U+2229` | INTERSECTION | Sets, membership, union/intersection | **MVP** | `\cap` |
| `∪` | `U+222A` | UNION | Sets, membership, union/intersection | **MVP** | `\cup` |
| `⊂` | `U+2282` | SUBSET OF | Sets, membership, union/intersection | **MVP** | `\subset` |
| `⊃` | `U+2283` | SUPERSET OF | Sets, membership, union/intersection | **MVP** | `\supset` |
| `⊄` | `U+2284` | NOT A SUBSET OF | Sets, membership, union/intersection | **MVP** | — |
| `⊅` | `U+2285` | NOT A SUPERSET OF | Sets, membership, union/intersection | **MVP** | — |
| `⊆` | `U+2286` | SUBSET OF OR EQUAL TO | Sets, membership, union/intersection | **MVP** | `\subseteq` |
| `⊇` | `U+2287` | SUPERSET OF OR EQUAL TO | Sets, membership, union/intersection | **MVP** | `\supseteq` |
| `⊊` | `U+228A` | SUBSET OF WITH NOT EQUAL TO | Sets, membership, union/intersection | **MVP** | `\subsetneq` |
| `⊋` | `U+228B` | SUPERSET OF WITH NOT EQUAL TO | Sets, membership, union/intersection | **MVP** | `\supsetneq` |
| `ℍ` | `U+210D` | DOUBLE-STRUCK CAPITAL H | Number sets (blackboard bold) | Std | `\mathbb{H}` |
| `ℙ` | `U+2119` | DOUBLE-STRUCK CAPITAL P | Number sets (blackboard bold) | Std | `\mathbb{P}` |
| `∁` | `U+2201` | COMPLEMENT | Sets, membership, union/intersection | Std | `\complement` |
| `∌` | `U+220C` | DOES NOT CONTAIN AS MEMBER | Sets, membership, union/intersection | Std | `\notni` |
| `⋂` | `U+22C2` | N-ARY INTERSECTION | Sets, membership, union/intersection | Std | `\bigcap` |
| `⋃` | `U+22C3` | N-ARY UNION | Sets, membership, union/intersection | Std | `\bigcup` |
| `⋐` | `U+22D0` | DOUBLE SUBSET | Sets, membership, union/intersection | Std | `\Subset` |
| `⋑` | `U+22D1` | DOUBLE SUPERSET | Sets, membership, union/intersection | Std | `\Supset` |
| `ℵ` | `U+2135` | ALEF SYMBOL | Transfinite / cardinal symbols | Std | `\aleph` |
| `∊` | `U+220A` | SMALL ELEMENT OF | Sets, membership, union/intersection | Ext | — |
| `∍` | `U+220D` | SMALL CONTAINS AS MEMBER | Sets, membership, union/intersection | Ext | `\backepsilon` |
| `⊈` | `U+2288` | NEITHER A SUBSET OF NOR EQUAL TO | Sets, membership, union/intersection | Ext | `\nsubseteq` |
| `⊉` | `U+2289` | NEITHER A SUPERSET OF NOR EQUAL TO | Sets, membership, union/intersection | Ext | `\nsupseteq` |
| `⊌` | `U+228C` | MULTISET | Sets, membership, union/intersection | Ext | — |
| `⊍` | `U+228D` | MULTISET MULTIPLICATION | Sets, membership, union/intersection | Ext | — |
| `⊎` | `U+228E` | MULTISET UNION | Sets, membership, union/intersection | Ext | `\uplus` |
| `⋒` | `U+22D2` | DOUBLE INTERSECTION | Sets, membership, union/intersection | Ext | `\Cap` |
| `⋓` | `U+22D3` | DOUBLE UNION | Sets, membership, union/intersection | Ext | `\Cup` |
| `⋲` | `U+22F2` | ELEMENT OF WITH LONG HORIZONTAL STROKE | Sets, membership, union/intersection | Ext | — |
| `⋳` | `U+22F3` | ELEMENT OF WITH VERTICAL BAR AT END OF HORIZONTAL STROKE | Sets, membership, union/intersection | Ext | — |
| `⋴` | `U+22F4` | SMALL ELEMENT OF WITH VERTICAL BAR AT END OF HORIZONTAL STROKE | Sets, membership, union/intersection | Ext | — |
| `⋵` | `U+22F5` | ELEMENT OF WITH DOT ABOVE | Sets, membership, union/intersection | Ext | — |
| `⋶` | `U+22F6` | ELEMENT OF WITH OVERBAR | Sets, membership, union/intersection | Ext | — |
| `⋷` | `U+22F7` | SMALL ELEMENT OF WITH OVERBAR | Sets, membership, union/intersection | Ext | — |
| `⋸` | `U+22F8` | ELEMENT OF WITH UNDERBAR | Sets, membership, union/intersection | Ext | — |
| `⋹` | `U+22F9` | ELEMENT OF WITH TWO HORIZONTAL STROKES | Sets, membership, union/intersection | Ext | — |
| `⋺` | `U+22FA` | CONTAINS WITH LONG HORIZONTAL STROKE | Sets, membership, union/intersection | Ext | — |
| `⋻` | `U+22FB` | CONTAINS WITH VERTICAL BAR AT END OF HORIZONTAL STROKE | Sets, membership, union/intersection | Ext | — |
| `⋼` | `U+22FC` | SMALL CONTAINS WITH VERTICAL BAR AT END OF HORIZONTAL STROKE | Sets, membership, union/intersection | Ext | — |
| `⋽` | `U+22FD` | CONTAINS WITH OVERBAR | Sets, membership, union/intersection | Ext | — |
| `⋾` | `U+22FE` | SMALL CONTAINS WITH OVERBAR | Sets, membership, union/intersection | Ext | — |
| `⋿` | `U+22FF` | Z NOTATION BAG MEMBERSHIP | Sets, membership, union/intersection | Ext | — |
| `⩀` | `U+2A40` | INTERSECTION WITH DOT | Supplemental set-relation variants | Ext | — |
| `⩁` | `U+2A41` | UNION WITH MINUS SIGN | Supplemental set-relation variants | Ext | — |
| `⩂` | `U+2A42` | UNION WITH OVERBAR | Supplemental set-relation variants | Ext | — |
| `⩃` | `U+2A43` | INTERSECTION WITH OVERBAR | Supplemental set-relation variants | Ext | — |
| `⩄` | `U+2A44` | INTERSECTION WITH LOGICAL AND | Supplemental set-relation variants | Ext | — |
| `⩅` | `U+2A45` | UNION WITH LOGICAL OR | Supplemental set-relation variants | Ext | — |
| `⩆` | `U+2A46` | UNION ABOVE INTERSECTION | Supplemental set-relation variants | Ext | — |
| `⩇` | `U+2A47` | INTERSECTION ABOVE UNION | Supplemental set-relation variants | Ext | — |
| `⩈` | `U+2A48` | UNION ABOVE BAR ABOVE INTERSECTION | Supplemental set-relation variants | Ext | — |
| `⩉` | `U+2A49` | INTERSECTION ABOVE BAR ABOVE UNION | Supplemental set-relation variants | Ext | — |
| `⩊` | `U+2A4A` | UNION BESIDE AND JOINED WITH UNION | Supplemental set-relation variants | Ext | — |
| `⩋` | `U+2A4B` | INTERSECTION BESIDE AND JOINED WITH INTERSECTION | Supplemental set-relation variants | Ext | — |
| `⩌` | `U+2A4C` | CLOSED UNION WITH SERIFS | Supplemental set-relation variants | Ext | — |
| `⩍` | `U+2A4D` | CLOSED INTERSECTION WITH SERIFS | Supplemental set-relation variants | Ext | — |
| `⩎` | `U+2A4E` | DOUBLE SQUARE INTERSECTION | Supplemental set-relation variants | Ext | — |
| `⩏` | `U+2A4F` | DOUBLE SQUARE UNION | Supplemental set-relation variants | Ext | — |
| `⪦` | `U+2AA6` | LESS-THAN CLOSED BY CURVE | Supplemental set-relation variants | Ext | — |
| `⪧` | `U+2AA7` | GREATER-THAN CLOSED BY CURVE | Supplemental set-relation variants | Ext | — |
| `⪨` | `U+2AA8` | LESS-THAN CLOSED BY CURVE ABOVE SLANTED EQUAL | Supplemental set-relation variants | Ext | — |
| `⪩` | `U+2AA9` | GREATER-THAN CLOSED BY CURVE ABOVE SLANTED EQUAL | Supplemental set-relation variants | Ext | — |
| `⪽` | `U+2ABD` | SUBSET WITH DOT | Supplemental set-relation variants | Ext | — |
| `⪾` | `U+2ABE` | SUPERSET WITH DOT | Supplemental set-relation variants | Ext | — |
| `⪿` | `U+2ABF` | SUBSET WITH PLUS SIGN BELOW | Supplemental set-relation variants | Ext | — |
| `⫀` | `U+2AC0` | SUPERSET WITH PLUS SIGN BELOW | Supplemental set-relation variants | Ext | — |
| `⫁` | `U+2AC1` | SUBSET WITH MULTIPLICATION SIGN BELOW | Supplemental set-relation variants | Ext | — |
| `⫂` | `U+2AC2` | SUPERSET WITH MULTIPLICATION SIGN BELOW | Supplemental set-relation variants | Ext | — |
| `⫃` | `U+2AC3` | SUBSET OF OR EQUAL TO WITH DOT ABOVE | Supplemental set-relation variants | Ext | — |
| `⫄` | `U+2AC4` | SUPERSET OF OR EQUAL TO WITH DOT ABOVE | Supplemental set-relation variants | Ext | — |
| `⫅` | `U+2AC5` | SUBSET OF ABOVE EQUALS SIGN | Supplemental set-relation variants | Ext | `\subseteqq` |
| `⫆` | `U+2AC6` | SUPERSET OF ABOVE EQUALS SIGN | Supplemental set-relation variants | Ext | `\supseteqq` |
| `⫇` | `U+2AC7` | SUBSET OF ABOVE TILDE OPERATOR | Supplemental set-relation variants | Ext | — |
| `⫈` | `U+2AC8` | SUPERSET OF ABOVE TILDE OPERATOR | Supplemental set-relation variants | Ext | — |
| `⫉` | `U+2AC9` | SUBSET OF ABOVE ALMOST EQUAL TO | Supplemental set-relation variants | Ext | — |
| `⫊` | `U+2ACA` | SUPERSET OF ABOVE ALMOST EQUAL TO | Supplemental set-relation variants | Ext | — |
| `⫋` | `U+2ACB` | SUBSET OF ABOVE NOT EQUAL TO | Supplemental set-relation variants | Ext | `\subsetneqq` |
| `⫌` | `U+2ACC` | SUPERSET OF ABOVE NOT EQUAL TO | Supplemental set-relation variants | Ext | `\supsetneqq` |
| `⫍` | `U+2ACD` | SQUARE LEFT OPEN BOX OPERATOR | Supplemental set-relation variants | Ext | — |
| `⫎` | `U+2ACE` | SQUARE RIGHT OPEN BOX OPERATOR | Supplemental set-relation variants | Ext | — |
| `⫏` | `U+2ACF` | CLOSED SUBSET | Supplemental set-relation variants | Ext | — |
| `⫐` | `U+2AD0` | CLOSED SUPERSET | Supplemental set-relation variants | Ext | — |
| `⫑` | `U+2AD1` | CLOSED SUBSET OR EQUAL TO | Supplemental set-relation variants | Ext | — |
| `⫒` | `U+2AD2` | CLOSED SUPERSET OR EQUAL TO | Supplemental set-relation variants | Ext | — |
| `⫓` | `U+2AD3` | SUBSET ABOVE SUPERSET | Supplemental set-relation variants | Ext | — |
| `⫔` | `U+2AD4` | SUPERSET ABOVE SUBSET | Supplemental set-relation variants | Ext | — |
| `⫕` | `U+2AD5` | SUBSET ABOVE SUBSET | Supplemental set-relation variants | Ext | — |
| `⫖` | `U+2AD6` | SUPERSET ABOVE SUPERSET | Supplemental set-relation variants | Ext | — |
| `⫗` | `U+2AD7` | SUPERSET BESIDE SUBSET | Supplemental set-relation variants | Ext | — |
| `⫘` | `U+2AD8` | SUPERSET BESIDE AND JOINED BY DASH WITH SUBSET | Supplemental set-relation variants | Ext | — |
| `⫙` | `U+2AD9` | ELEMENT OF OPENING DOWNWARDS | Supplemental set-relation variants | Ext | — |
| `⫚` | `U+2ADA` | PITCHFORK WITH TEE TOP | Supplemental set-relation variants | Ext | — |
| `⫛` | `U+2ADB` | TRANSVERSAL INTERSECTION | Supplemental set-relation variants | Ext | — |
| `ℶ` | `U+2136` | BET SYMBOL | Transfinite / cardinal symbols | Ext | `\beth` |
| `ℷ` | `U+2137` | GIMEL SYMBOL | Transfinite / cardinal symbols | Ext | `\gimel` |
| `ℸ` | `U+2138` | DALET SYMBOL | Transfinite / cardinal symbols | Ext | `\daleth` |

## Logic — 101 entries

Connectives, quantifiers, proof/entailment, modal and truth symbols.

**Tier split:** MVP 8 · Standard 4 · Extended 89.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `¬` | `U+00AC` | NOT SIGN | Negation | **MVP** | `\neg` |
| `∀` | `U+2200` | FOR ALL | Quantifiers, connectives, proof | **MVP** | `\forall` |
| `∃` | `U+2203` | THERE EXISTS | Quantifiers, connectives, proof | **MVP** | `\exists` |
| `∄` | `U+2204` | THERE DOES NOT EXIST | Quantifiers, connectives, proof | **MVP** | `\nexists` |
| `∧` | `U+2227` | LOGICAL AND | Quantifiers, connectives, proof | **MVP** | `\wedge` |
| `∨` | `U+2228` | LOGICAL OR | Quantifiers, connectives, proof | **MVP** | `\vee` |
| `∴` | `U+2234` | THEREFORE | Quantifiers, connectives, proof | **MVP** | `\therefore` |
| `∵` | `U+2235` | BECAUSE | Quantifiers, connectives, proof | **MVP** | `\because` |
| `⊢` | `U+22A2` | RIGHT TACK | Proof, entailment, modal and connective variants | Std | `\vdash` |
| `⊤` | `U+22A4` | DOWN TACK | Proof, entailment, modal and connective variants | Std | `\top` |
| `⊨` | `U+22A8` | TRUE | Proof, entailment, modal and connective variants | Std | `\vDash` |
| `∎` | `U+220E` | END OF PROOF | Quantifiers, connectives, proof | Std | — |
| `⊣` | `U+22A3` | LEFT TACK | Proof, entailment, modal and connective variants | Ext | `\dashv` |
| `⊦` | `U+22A6` | ASSERTION | Proof, entailment, modal and connective variants | Ext | — |
| `⊧` | `U+22A7` | MODELS | Proof, entailment, modal and connective variants | Ext | — |
| `⊩` | `U+22A9` | FORCES | Proof, entailment, modal and connective variants | Ext | `\Vdash` |
| `⊪` | `U+22AA` | TRIPLE VERTICAL BAR RIGHT TURNSTILE | Proof, entailment, modal and connective variants | Ext | `\Vvdash` |
| `⊫` | `U+22AB` | DOUBLE VERTICAL BAR DOUBLE RIGHT TURNSTILE | Proof, entailment, modal and connective variants | Ext | — |
| `⊬` | `U+22AC` | DOES NOT PROVE | Proof, entailment, modal and connective variants | Ext | `\nvdash` |
| `⊭` | `U+22AD` | NOT TRUE | Proof, entailment, modal and connective variants | Ext | `\nvDash` |
| `⊮` | `U+22AE` | DOES NOT FORCE | Proof, entailment, modal and connective variants | Ext | `\nVdash` |
| `⊯` | `U+22AF` | NEGATED DOUBLE VERTICAL BAR DOUBLE RIGHT TURNSTILE | Proof, entailment, modal and connective variants | Ext | `\nVDash` |
| `⊻` | `U+22BB` | XOR | Proof, entailment, modal and connective variants | Ext | `\veebar` |
| `⊼` | `U+22BC` | NAND | Proof, entailment, modal and connective variants | Ext | `\barwedge` |
| `⊽` | `U+22BD` | NOR | Proof, entailment, modal and connective variants | Ext | — |
| `⋎` | `U+22CE` | CURLY LOGICAL OR | Proof, entailment, modal and connective variants | Ext | `\curlyvee` |
| `⋏` | `U+22CF` | CURLY LOGICAL AND | Proof, entailment, modal and connective variants | Ext | `\curlywedge` |
| `⨇` | `U+2A07` | TWO LOGICAL AND OPERATOR | Supplemental logic and proof operators | Ext | — |
| `⨈` | `U+2A08` | TWO LOGICAL OR OPERATOR | Supplemental logic and proof operators | Ext | — |
| `⩑` | `U+2A51` | LOGICAL AND WITH DOT ABOVE | Supplemental logic and proof operators | Ext | — |
| `⩒` | `U+2A52` | LOGICAL OR WITH DOT ABOVE | Supplemental logic and proof operators | Ext | — |
| `⩓` | `U+2A53` | DOUBLE LOGICAL AND | Supplemental logic and proof operators | Ext | — |
| `⩔` | `U+2A54` | DOUBLE LOGICAL OR | Supplemental logic and proof operators | Ext | — |
| `⩕` | `U+2A55` | TWO INTERSECTING LOGICAL AND | Supplemental logic and proof operators | Ext | — |
| `⩖` | `U+2A56` | TWO INTERSECTING LOGICAL OR | Supplemental logic and proof operators | Ext | — |
| `⩗` | `U+2A57` | SLOPING LARGE OR | Supplemental logic and proof operators | Ext | — |
| `⩘` | `U+2A58` | SLOPING LARGE AND | Supplemental logic and proof operators | Ext | — |
| `⩙` | `U+2A59` | LOGICAL OR OVERLAPPING LOGICAL AND | Supplemental logic and proof operators | Ext | — |
| `⩚` | `U+2A5A` | LOGICAL AND WITH MIDDLE STEM | Supplemental logic and proof operators | Ext | — |
| `⩛` | `U+2A5B` | LOGICAL OR WITH MIDDLE STEM | Supplemental logic and proof operators | Ext | — |
| `⩜` | `U+2A5C` | LOGICAL AND WITH HORIZONTAL DASH | Supplemental logic and proof operators | Ext | — |
| `⩝` | `U+2A5D` | LOGICAL OR WITH HORIZONTAL DASH | Supplemental logic and proof operators | Ext | — |
| `⩞` | `U+2A5E` | LOGICAL AND WITH DOUBLE OVERBAR | Supplemental logic and proof operators | Ext | `\doublebarwedge` |
| `⩟` | `U+2A5F` | LOGICAL AND WITH UNDERBAR | Supplemental logic and proof operators | Ext | — |
| `⩠` | `U+2A60` | LOGICAL AND WITH DOUBLE UNDERBAR | Supplemental logic and proof operators | Ext | — |
| `⩢` | `U+2A62` | LOGICAL OR WITH DOUBLE OVERBAR | Supplemental logic and proof operators | Ext | — |
| `⩣` | `U+2A63` | LOGICAL OR WITH DOUBLE UNDERBAR | Supplemental logic and proof operators | Ext | — |
| `⩰` | `U+2A70` | APPROXIMATELY EQUAL OR EQUAL TO | Supplemental logic and proof operators | Ext | — |
| `⩷` | `U+2A77` | EQUALS SIGN WITH TWO DOTS ABOVE AND TWO DOTS BELOW | Supplemental logic and proof operators | Ext | — |
| `⩽` | `U+2A7D` | LESS-THAN OR SLANTED EQUAL TO | Supplemental logic and proof operators | Ext | `\leqslant` |
| `⩾` | `U+2A7E` | GREATER-THAN OR SLANTED EQUAL TO | Supplemental logic and proof operators | Ext | `\geqslant` |
| `⩿` | `U+2A7F` | LESS-THAN OR SLANTED EQUAL TO WITH DOT INSIDE | Supplemental logic and proof operators | Ext | — |
| `⪀` | `U+2A80` | GREATER-THAN OR SLANTED EQUAL TO WITH DOT INSIDE | Supplemental logic and proof operators | Ext | — |
| `⪁` | `U+2A81` | LESS-THAN OR SLANTED EQUAL TO WITH DOT ABOVE | Supplemental logic and proof operators | Ext | — |
| `⪂` | `U+2A82` | GREATER-THAN OR SLANTED EQUAL TO WITH DOT ABOVE | Supplemental logic and proof operators | Ext | — |
| `⪃` | `U+2A83` | LESS-THAN OR SLANTED EQUAL TO WITH DOT ABOVE RIGHT | Supplemental logic and proof operators | Ext | — |
| `⪄` | `U+2A84` | GREATER-THAN OR SLANTED EQUAL TO WITH DOT ABOVE LEFT | Supplemental logic and proof operators | Ext | — |
| `⪅` | `U+2A85` | LESS-THAN OR APPROXIMATE | Supplemental logic and proof operators | Ext | `\lessapprox` |
| `⪆` | `U+2A86` | GREATER-THAN OR APPROXIMATE | Supplemental logic and proof operators | Ext | `\gtrapprox` |
| `⪇` | `U+2A87` | LESS-THAN AND SINGLE-LINE NOT EQUAL TO | Supplemental logic and proof operators | Ext | `\lneq` |
| `⪈` | `U+2A88` | GREATER-THAN AND SINGLE-LINE NOT EQUAL TO | Supplemental logic and proof operators | Ext | `\gneq` |
| `⪉` | `U+2A89` | LESS-THAN AND NOT APPROXIMATE | Supplemental logic and proof operators | Ext | `\lnapprox` |
| `⪊` | `U+2A8A` | GREATER-THAN AND NOT APPROXIMATE | Supplemental logic and proof operators | Ext | `\gnapprox` |
| `⪍` | `U+2A8D` | LESS-THAN ABOVE SIMILAR OR EQUAL | Supplemental logic and proof operators | Ext | — |
| `⪎` | `U+2A8E` | GREATER-THAN ABOVE SIMILAR OR EQUAL | Supplemental logic and proof operators | Ext | — |
| `⪕` | `U+2A95` | SLANTED EQUAL TO OR LESS-THAN | Supplemental logic and proof operators | Ext | `\eqslantless` |
| `⪖` | `U+2A96` | SLANTED EQUAL TO OR GREATER-THAN | Supplemental logic and proof operators | Ext | `\eqslantgtr` |
| `⪗` | `U+2A97` | SLANTED EQUAL TO OR LESS-THAN WITH DOT INSIDE | Supplemental logic and proof operators | Ext | — |
| `⪘` | `U+2A98` | SLANTED EQUAL TO OR GREATER-THAN WITH DOT INSIDE | Supplemental logic and proof operators | Ext | — |
| `⪙` | `U+2A99` | DOUBLE-LINE EQUAL TO OR LESS-THAN | Supplemental logic and proof operators | Ext | — |
| `⪚` | `U+2A9A` | DOUBLE-LINE EQUAL TO OR GREATER-THAN | Supplemental logic and proof operators | Ext | — |
| `⪛` | `U+2A9B` | DOUBLE-LINE SLANTED EQUAL TO OR LESS-THAN | Supplemental logic and proof operators | Ext | — |
| `⪜` | `U+2A9C` | DOUBLE-LINE SLANTED EQUAL TO OR GREATER-THAN | Supplemental logic and proof operators | Ext | — |
| `⪝` | `U+2A9D` | SIMILAR OR LESS-THAN | Supplemental logic and proof operators | Ext | — |
| `⪞` | `U+2A9E` | SIMILAR OR GREATER-THAN | Supplemental logic and proof operators | Ext | — |
| `⪬` | `U+2AAC` | SMALLER THAN OR EQUAL TO | Supplemental logic and proof operators | Ext | — |
| `⪭` | `U+2AAD` | LARGER THAN OR EQUAL TO | Supplemental logic and proof operators | Ext | — |
| `⪱` | `U+2AB1` | PRECEDES ABOVE SINGLE-LINE NOT EQUAL TO | Supplemental logic and proof operators | Ext | — |
| `⪲` | `U+2AB2` | SUCCEEDS ABOVE SINGLE-LINE NOT EQUAL TO | Supplemental logic and proof operators | Ext | — |
| `⪵` | `U+2AB5` | PRECEDES ABOVE NOT EQUAL TO | Supplemental logic and proof operators | Ext | `\precneqq` |
| `⪶` | `U+2AB6` | SUCCEEDS ABOVE NOT EQUAL TO | Supplemental logic and proof operators | Ext | `\succneqq` |
| `⪹` | `U+2AB9` | PRECEDES ABOVE NOT ALMOST EQUAL TO | Supplemental logic and proof operators | Ext | `\precnapprox` |
| `⪺` | `U+2ABA` | SUCCEEDS ABOVE NOT ALMOST EQUAL TO | Supplemental logic and proof operators | Ext | `\succnapprox` |
| `⫞` | `U+2ADE` | SHORT LEFT TACK | Supplemental logic and proof operators | Ext | — |
| `⫟` | `U+2ADF` | SHORT DOWN TACK | Supplemental logic and proof operators | Ext | — |
| `⫠` | `U+2AE0` | SHORT UP TACK | Supplemental logic and proof operators | Ext | — |
| `⫢` | `U+2AE2` | VERTICAL BAR TRIPLE RIGHT TURNSTILE | Supplemental logic and proof operators | Ext | — |
| `⫣` | `U+2AE3` | DOUBLE VERTICAL BAR LEFT TURNSTILE | Supplemental logic and proof operators | Ext | — |
| `⫤` | `U+2AE4` | VERTICAL BAR DOUBLE LEFT TURNSTILE | Supplemental logic and proof operators | Ext | — |
| `⫥` | `U+2AE5` | DOUBLE VERTICAL BAR DOUBLE LEFT TURNSTILE | Supplemental logic and proof operators | Ext | — |
| `⫧` | `U+2AE7` | SHORT DOWN TACK WITH OVERBAR | Supplemental logic and proof operators | Ext | — |
| `⫨` | `U+2AE8` | SHORT UP TACK WITH UNDERBAR | Supplemental logic and proof operators | Ext | — |
| `⫩` | `U+2AE9` | SHORT UP TACK ABOVE SHORT DOWN TACK | Supplemental logic and proof operators | Ext | — |
| `⫪` | `U+2AEA` | DOUBLE DOWN TACK | Supplemental logic and proof operators | Ext | — |
| `⫫` | `U+2AEB` | DOUBLE UP TACK | Supplemental logic and proof operators | Ext | — |
| `⫬` | `U+2AEC` | DOUBLE STROKE NOT SIGN | Supplemental logic and proof operators | Ext | — |
| `⫭` | `U+2AED` | REVERSED DOUBLE STROKE NOT SIGN | Supplemental logic and proof operators | Ext | — |
| `⫮` | `U+2AEE` | DOES NOT DIVIDE WITH REVERSED NEGATION SLASH | Supplemental logic and proof operators | Ext | — |
| `⫱` | `U+2AF1` | DOWN TACK WITH CIRCLE BELOW | Supplemental logic and proof operators | Ext | — |
| `⫹` | `U+2AF9` | DOUBLE-LINE SLANTED LESS-THAN OR EQUAL TO | Supplemental logic and proof operators | Ext | — |
| `⫺` | `U+2AFA` | DOUBLE-LINE SLANTED GREATER-THAN OR EQUAL TO | Supplemental logic and proof operators | Ext | — |

## Calculus — 15 entries

Differential/vector operators, increment, infinity, primes and named letterlike symbols.

**Tier split:** MVP 6 · Standard 2 · Extended 7.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `∞` | `U+221E` | INFINITY | Constants and limits | **MVP** | `\infty` |
| `∆` | `U+2206` | INCREMENT | Difference / increment operator | **MVP** | — |
| `∂` | `U+2202` | PARTIAL DIFFERENTIAL | Differential / vector operators | **MVP** | `\partial` |
| `∇` | `U+2207` | NABLA | Differential / vector operators | **MVP** | `\nabla` |
| `ℓ` | `U+2113` | SCRIPT SMALL L | Letterlike symbols used in analysis | **MVP** | `\ell` |
| `′` | `U+2032` | PRIME | Primes / derivatives | **MVP** | `\prime` |
| `″` | `U+2033` | DOUBLE PRIME | Primes / derivatives | Std | — |
| `‴` | `U+2034` | TRIPLE PRIME | Primes / derivatives | Std | — |
| `℘` | `U+2118` | SCRIPT CAPITAL P | Letterlike symbols used in analysis | Ext | `\wp` |
| `ℯ` | `U+212F` | SCRIPT SMALL E | Letterlike symbols used in analysis | Ext | — |
| `‵` | `U+2035` | REVERSED PRIME | Primes / derivatives | Ext | `\backprime` |
| `‶` | `U+2036` | REVERSED DOUBLE PRIME | Primes / derivatives | Ext | — |
| `‷` | `U+2037` | REVERSED TRIPLE PRIME | Primes / derivatives | Ext | — |
| `⁗` | `U+2057` | QUADRUPLE PRIME | Primes / derivatives | Ext | — |
| `∿` | `U+223F` | SINE WAVE | Special function symbols | Ext | — |

## Integrals — 28 entries

Integral signs and integral extensions included from the exhaustive math-operator blocks.

**Tier split:** MVP 6 · Standard 0 · Extended 22.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `∫` | `U+222B` | INTEGRAL | Integral signs | **MVP** | `\int` |
| `∬` | `U+222C` | DOUBLE INTEGRAL | Integral signs | **MVP** | `\iint` |
| `∭` | `U+222D` | TRIPLE INTEGRAL | Integral signs | **MVP** | `\iiint` |
| `∮` | `U+222E` | CONTOUR INTEGRAL | Integral signs | **MVP** | `\oint` |
| `∯` | `U+222F` | SURFACE INTEGRAL | Integral signs | **MVP** | `\oiint` |
| `∰` | `U+2230` | VOLUME INTEGRAL | Integral signs | **MVP** | `\oiiint` |
| `⌠` | `U+2320` | TOP HALF INTEGRAL | Integral pieces | Ext | — |
| `⌡` | `U+2321` | BOTTOM HALF INTEGRAL | Integral pieces | Ext | — |
| `∱` | `U+2231` | CLOCKWISE INTEGRAL | Integral signs | Ext | — |
| `∲` | `U+2232` | CLOCKWISE CONTOUR INTEGRAL | Integral signs | Ext | — |
| `∳` | `U+2233` | ANTICLOCKWISE CONTOUR INTEGRAL | Integral signs | Ext | — |
| `⨋` | `U+2A0B` | SUMMATION WITH INTEGRAL | Supplemental integral operators | Ext | — |
| `⨌` | `U+2A0C` | QUADRUPLE INTEGRAL OPERATOR | Supplemental integral operators | Ext | — |
| `⨍` | `U+2A0D` | FINITE PART INTEGRAL | Supplemental integral operators | Ext | — |
| `⨎` | `U+2A0E` | INTEGRAL WITH DOUBLE STROKE | Supplemental integral operators | Ext | — |
| `⨏` | `U+2A0F` | INTEGRAL AVERAGE WITH SLASH | Supplemental integral operators | Ext | — |
| `⨑` | `U+2A11` | ANTICLOCKWISE INTEGRATION | Supplemental integral operators | Ext | — |
| `⨒` | `U+2A12` | LINE INTEGRATION WITH RECTANGULAR PATH AROUND POLE | Supplemental integral operators | Ext | — |
| `⨓` | `U+2A13` | LINE INTEGRATION WITH SEMICIRCULAR PATH AROUND POLE | Supplemental integral operators | Ext | — |
| `⨔` | `U+2A14` | LINE INTEGRATION NOT INCLUDING THE POLE | Supplemental integral operators | Ext | — |
| `⨕` | `U+2A15` | INTEGRAL AROUND A POINT OPERATOR | Supplemental integral operators | Ext | — |
| `⨖` | `U+2A16` | QUATERNION INTEGRAL OPERATOR | Supplemental integral operators | Ext | — |
| `⨗` | `U+2A17` | INTEGRAL WITH LEFTWARDS ARROW WITH HOOK | Supplemental integral operators | Ext | — |
| `⨘` | `U+2A18` | INTEGRAL WITH TIMES SIGN | Supplemental integral operators | Ext | — |
| `⨙` | `U+2A19` | INTEGRAL WITH INTERSECTION | Supplemental integral operators | Ext | — |
| `⨚` | `U+2A1A` | INTEGRAL WITH UNION | Supplemental integral operators | Ext | — |
| `⨛` | `U+2A1B` | INTEGRAL WITH OVERBAR | Supplemental integral operators | Ext | — |
| `⨜` | `U+2A1C` | INTEGRAL WITH UNDERBAR | Supplemental integral operators | Ext | — |

## Summations & products — 19 entries

Large n-ary summation/product symbols and related operator variants.

**Tier split:** MVP 3 · Standard 0 · Extended 16.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `∏` | `U+220F` | N-ARY PRODUCT | Large n-ary operators | **MVP** | `\prod` |
| `∐` | `U+2210` | N-ARY COPRODUCT | Large n-ary operators | **MVP** | `\coprod` |
| `∑` | `U+2211` | N-ARY SUMMATION | Large n-ary operators | **MVP** | `\sum` |
| `⅀` | `U+2140` | DOUBLE-STRUCK N-ARY SUMMATION | Letterlike n-ary summation | Ext | — |
| `⨀` | `U+2A00` | N-ARY CIRCLED DOT OPERATOR | Supplemental large operators | Ext | `\bigodot` |
| `⨁` | `U+2A01` | N-ARY CIRCLED PLUS OPERATOR | Supplemental large operators | Ext | `\bigoplus` |
| `⨂` | `U+2A02` | N-ARY CIRCLED TIMES OPERATOR | Supplemental large operators | Ext | `\bigotimes` |
| `⨃` | `U+2A03` | N-ARY UNION OPERATOR WITH DOT | Supplemental large operators | Ext | — |
| `⨄` | `U+2A04` | N-ARY UNION OPERATOR WITH PLUS | Supplemental large operators | Ext | `\biguplus` |
| `⨅` | `U+2A05` | N-ARY SQUARE INTERSECTION OPERATOR | Supplemental large operators | Ext | — |
| `⨆` | `U+2A06` | N-ARY SQUARE UNION OPERATOR | Supplemental large operators | Ext | `\bigsqcup` |
| `⨉` | `U+2A09` | N-ARY TIMES OPERATOR | Supplemental large operators | Ext | — |
| `⨲` | `U+2A32` | SEMIDIRECT PRODUCT WITH BOTTOM CLOSED | Supplemental large operators | Ext | — |
| `⨳` | `U+2A33` | SMASH PRODUCT | Supplemental large operators | Ext | — |
| `⨼` | `U+2A3C` | INTERIOR PRODUCT | Supplemental large operators | Ext | — |
| `⨽` | `U+2A3D` | RIGHTHAND INTERIOR PRODUCT | Supplemental large operators | Ext | — |
| `⨿` | `U+2A3F` | AMALGAMATION OR COPRODUCT | Supplemental large operators | Ext | `\amalg` |
| `⩐` | `U+2A50` | CLOSED UNION WITH SERIFS AND SMASH PRODUCT | Supplemental large operators | Ext | — |
| `⫿` | `U+2AFF` | N-ARY WHITE VERTICAL BAR | Supplemental large operators | Ext | — |

## Linear algebra — 10 entries

Inner-product/norm bars, angle brackets, adjoint, matrix/operator symbols and products where primary.

**Tier split:** MVP 4 · Standard 3 · Extended 3.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `⟨` | `U+27E8` | MATHEMATICAL LEFT ANGLE BRACKET | Angle brackets (inner product) | **MVP** | `\langle` |
| `⟩` | `U+27E9` | MATHEMATICAL RIGHT ANGLE BRACKET | Angle brackets (inner product) | **MVP** | `\rangle` |
| `†` | `U+2020` | DAGGER | Dagger / adjoint | **MVP** | `\dag` |
| `‖` | `U+2016` | DOUBLE VERTICAL LINE | Norms / double bar | **MVP** | — |
| `⨯` | `U+2A2F` | VECTOR OR CROSS PRODUCT | Products and sums | Std | — |
| `ℑ` | `U+2111` | BLACK-LETTER CAPITAL I | Re / Im operator glyphs | Std | `\Im` |
| `ℜ` | `U+211C` | BLACK-LETTER CAPITAL R | Re / Im operator glyphs | Std | `\Re` |
| `‡` | `U+2021` | DOUBLE DAGGER | Dagger / adjoint | Ext | `\ddag` |
| `⊹` | `U+22B9` | HERMITIAN CONJUGATE MATRIX | Matrix and operator symbols | Ext | — |
| `⊺` | `U+22BA` | INTERCALATE | Matrix and operator symbols | Ext | `\intercal` |

## Geometry — 36 entries

Angles, degree, perpendicular/parallel, shapes and circle measures.

**Tier split:** MVP 5 · Standard 10 · Extended 21.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `°` | `U+00B0` | DEGREE SIGN | Angle / degree | **MVP** | `\degree` |
| `∠` | `U+2220` | ANGLE | Angles, parallel/perpendicular, shapes | **MVP** | `\angle` |
| `∥` | `U+2225` | PARALLEL TO | Angles, parallel/perpendicular, shapes | **MVP** | `\parallel` |
| `⊥` | `U+22A5` | UP TACK | Angles, parallel/perpendicular, shapes | **MVP** | `\perp` |
| `△` | `U+25B3` | WHITE UP-POINTING TRIANGLE | Triangles and quadrilaterals | **MVP** | `\triangle` |
| `∟` | `U+221F` | RIGHT ANGLE | Angles, parallel/perpendicular, shapes | Std | — |
| `∡` | `U+2221` | MEASURED ANGLE | Angles, parallel/perpendicular, shapes | Std | `\measuredangle` |
| `∦` | `U+2226` | NOT PARALLEL TO | Angles, parallel/perpendicular, shapes | Std | `\nparallel` |
| `⊿` | `U+22BF` | RIGHT TRIANGLE | Angles, parallel/perpendicular, shapes | Std | — |
| `⌀` | `U+2300` | DIAMETER SIGN | Circle measures | Std | — |
| `⌒` | `U+2312` | ARC | Circle measures | Std | — |
| `○` | `U+25CB` | WHITE CIRCLE | Circles and polygons | Std | — |
| `⟂` | `U+27C2` | PERPENDICULAR | Perpendicular variant | Std | `\perp` |
| `□` | `U+25A1` | WHITE SQUARE | Triangles and quadrilaterals | Std | `\square` |
| `◇` | `U+25C7` | WHITE DIAMOND | Triangles and quadrilaterals | Std | — |
| `∢` | `U+2222` | SPHERICAL ANGLE | Angles, parallel/perpendicular, shapes | Ext | `\sphericalangle` |
| `⊾` | `U+22BE` | RIGHT ANGLE WITH ARC | Angles, parallel/perpendicular, shapes | Ext | — |
| `⌓` | `U+2313` | SEGMENT | Circle measures | Ext | — |
| `⌔` | `U+2314` | SECTOR | Circle measures | Ext | — |
| `◊` | `U+25CA` | LOZENGE | Circles and polygons | Ext | `\lozenge` |
| `●` | `U+25CF` | BLACK CIRCLE | Circles and polygons | Ext | — |
| `◯` | `U+25EF` | LARGE CIRCLE | Circles and polygons | Ext | `\bigcirc` |
| `◦` | `U+25E6` | WHITE BULLET | Miscellaneous geometry | Ext | — |
| `⨞` | `U+2A1E` | LARGE LEFT TRIANGLE OPERATOR | Supplemental geometry symbols | Ext | — |
| `⨨` | `U+2A28` | PLUS SIGN WITH BLACK TRIANGLE | Supplemental geometry symbols | Ext | — |
| `⨹` | `U+2A39` | PLUS SIGN IN TRIANGLE | Supplemental geometry symbols | Ext | — |
| `⨺` | `U+2A3A` | MINUS SIGN IN TRIANGLE | Supplemental geometry symbols | Ext | — |
| `⨻` | `U+2A3B` | MULTIPLICATION SIGN IN TRIANGLE | Supplemental geometry symbols | Ext | — |
| `■` | `U+25A0` | BLACK SQUARE | Triangles and quadrilaterals | Ext | `\blacksquare` |
| `▭` | `U+25AD` | WHITE RECTANGLE | Triangles and quadrilaterals | Ext | — |
| `▱` | `U+25B1` | WHITE PARALLELOGRAM | Triangles and quadrilaterals | Ext | — |
| `▲` | `U+25B2` | BLACK UP-POINTING TRIANGLE | Triangles and quadrilaterals | Ext | `\blacktriangle` |
| `▷` | `U+25B7` | WHITE RIGHT-POINTING TRIANGLE | Triangles and quadrilaterals | Ext | — |
| `▽` | `U+25BD` | WHITE DOWN-POINTING TRIANGLE | Triangles and quadrilaterals | Ext | `\triangledown` |
| `◁` | `U+25C1` | WHITE LEFT-POINTING TRIANGLE | Triangles and quadrilaterals | Ext | — |
| `◆` | `U+25C6` | BLACK DIAMOND | Triangles and quadrilaterals | Ext | — |

## Physics — constants — 3 entries

Letterlike constant glyphs in the character table. Conventional constants that are plain letters or subscripted strings are in the Physics token table below.

**Tier split:** MVP 1 · Standard 1 · Extended 1.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `ℏ` | `U+210F` | PLANCK CONSTANT OVER TWO PI | Named constants in letterlike block | **MVP** | `\hbar` |
| `ℎ` | `U+210E` | PLANCK CONSTANT | Named constants in letterlike block | Std | — |
| `ℇ` | `U+2107` | EULER CONSTANT | Named constants in letterlike block | Ext | — |

## Superscripts & subscripts — 111 entries

Unicode superscript/subscript digits, signs, parentheses and available modifier letters. Coverage is sparse by Unicode design: no subscript capital B/A/N, no subscript arrows.

**Tier split:** MVP 34 · Standard 18 · Extended 59.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `_` | `U+005F` | LOW LINE | ASCII underscore (linear subscript fallback) | **MVP** | — |
| `₀` | `U+2080` | SUBSCRIPT ZERO | Subscript digits and operators | **MVP** | — |
| `₁` | `U+2081` | SUBSCRIPT ONE | Subscript digits and operators | **MVP** | — |
| `₂` | `U+2082` | SUBSCRIPT TWO | Subscript digits and operators | **MVP** | — |
| `₃` | `U+2083` | SUBSCRIPT THREE | Subscript digits and operators | **MVP** | — |
| `₄` | `U+2084` | SUBSCRIPT FOUR | Subscript digits and operators | **MVP** | — |
| `₅` | `U+2085` | SUBSCRIPT FIVE | Subscript digits and operators | **MVP** | — |
| `₆` | `U+2086` | SUBSCRIPT SIX | Subscript digits and operators | **MVP** | — |
| `₇` | `U+2087` | SUBSCRIPT SEVEN | Subscript digits and operators | **MVP** | — |
| `₈` | `U+2088` | SUBSCRIPT EIGHT | Subscript digits and operators | **MVP** | — |
| `₉` | `U+2089` | SUBSCRIPT NINE | Subscript digits and operators | **MVP** | — |
| `₊` | `U+208A` | SUBSCRIPT PLUS SIGN | Subscript digits and operators | **MVP** | — |
| `₋` | `U+208B` | SUBSCRIPT MINUS | Subscript digits and operators | **MVP** | — |
| `₌` | `U+208C` | SUBSCRIPT EQUALS SIGN | Subscript digits and operators | **MVP** | — |
| `₍` | `U+208D` | SUBSCRIPT LEFT PARENTHESIS | Subscript digits and operators | **MVP** | — |
| `₎` | `U+208E` | SUBSCRIPT RIGHT PARENTHESIS | Subscript digits and operators | **MVP** | — |
| `ᵀ` | `U+1D40` | MODIFIER LETTER CAPITAL T | Superscript Latin/Greek modifier letters | **MVP** | — |
| `²` | `U+00B2` | SUPERSCRIPT TWO | Superscript digits and operators | **MVP** | — |
| `³` | `U+00B3` | SUPERSCRIPT THREE | Superscript digits and operators | **MVP** | — |
| `¹` | `U+00B9` | SUPERSCRIPT ONE | Superscript digits and operators | **MVP** | — |
| `⁰` | `U+2070` | SUPERSCRIPT ZERO | Superscript digits and operators | **MVP** | — |
| `ⁱ` | `U+2071` | SUPERSCRIPT LATIN SMALL LETTER I | Superscript digits and operators | **MVP** | — |
| `⁴` | `U+2074` | SUPERSCRIPT FOUR | Superscript digits and operators | **MVP** | — |
| `⁵` | `U+2075` | SUPERSCRIPT FIVE | Superscript digits and operators | **MVP** | — |
| `⁶` | `U+2076` | SUPERSCRIPT SIX | Superscript digits and operators | **MVP** | — |
| `⁷` | `U+2077` | SUPERSCRIPT SEVEN | Superscript digits and operators | **MVP** | — |
| `⁸` | `U+2078` | SUPERSCRIPT EIGHT | Superscript digits and operators | **MVP** | — |
| `⁹` | `U+2079` | SUPERSCRIPT NINE | Superscript digits and operators | **MVP** | — |
| `⁺` | `U+207A` | SUPERSCRIPT PLUS SIGN | Superscript digits and operators | **MVP** | — |
| `⁻` | `U+207B` | SUPERSCRIPT MINUS | Superscript digits and operators | **MVP** | — |
| `⁼` | `U+207C` | SUPERSCRIPT EQUALS SIGN | Superscript digits and operators | **MVP** | — |
| `⁽` | `U+207D` | SUPERSCRIPT LEFT PARENTHESIS | Superscript digits and operators | **MVP** | — |
| `⁾` | `U+207E` | SUPERSCRIPT RIGHT PARENTHESIS | Superscript digits and operators | **MVP** | — |
| `ⁿ` | `U+207F` | SUPERSCRIPT LATIN SMALL LETTER N | Superscript digits and operators | **MVP** | — |
| `ᵢ` | `U+1D62` | LATIN SUBSCRIPT SMALL LETTER I | Subscript Latin letters | Std | — |
| `ᵣ` | `U+1D63` | LATIN SUBSCRIPT SMALL LETTER R | Subscript Latin letters | Std | — |
| `ᵤ` | `U+1D64` | LATIN SUBSCRIPT SMALL LETTER U | Subscript Latin letters | Std | — |
| `ᵥ` | `U+1D65` | LATIN SUBSCRIPT SMALL LETTER V | Subscript Latin letters | Std | — |
| `ₐ` | `U+2090` | LATIN SUBSCRIPT SMALL LETTER A | Subscript Latin letters | Std | — |
| `ₑ` | `U+2091` | LATIN SUBSCRIPT SMALL LETTER E | Subscript Latin letters | Std | — |
| `ₒ` | `U+2092` | LATIN SUBSCRIPT SMALL LETTER O | Subscript Latin letters | Std | — |
| `ₓ` | `U+2093` | LATIN SUBSCRIPT SMALL LETTER X | Subscript Latin letters | Std | — |
| `ₕ` | `U+2095` | LATIN SUBSCRIPT SMALL LETTER H | Subscript Latin letters | Std | — |
| `ₖ` | `U+2096` | LATIN SUBSCRIPT SMALL LETTER K | Subscript Latin letters | Std | — |
| `ₗ` | `U+2097` | LATIN SUBSCRIPT SMALL LETTER L | Subscript Latin letters | Std | — |
| `ₘ` | `U+2098` | LATIN SUBSCRIPT SMALL LETTER M | Subscript Latin letters | Std | — |
| `ₙ` | `U+2099` | LATIN SUBSCRIPT SMALL LETTER N | Subscript Latin letters | Std | — |
| `ₚ` | `U+209A` | LATIN SUBSCRIPT SMALL LETTER P | Subscript Latin letters | Std | — |
| `ₛ` | `U+209B` | LATIN SUBSCRIPT SMALL LETTER S | Subscript Latin letters | Std | — |
| `ₜ` | `U+209C` | LATIN SUBSCRIPT SMALL LETTER T | Subscript Latin letters | Std | — |
| `ⱼ` | `U+2C7C` | LATIN SUBSCRIPT SMALL LETTER J | Subscript Latin letters | Std | — |
| `ᴴ` | `U+1D34` | MODIFIER LETTER CAPITAL H | Superscript Latin/Greek modifier letters | Std | — |
| `₏` | `U+208F` | MODIFIER LETTER HIGH AND LOW VERTICAL LINE | Modifier letter outside the ordinary subscript series | Ext | — |
| `ₔ` | `U+2094` | LATIN SUBSCRIPT SMALL LETTER SCHWA | Newer / phonetic subscript letters | Ext | — |
| `₝` | `U+209D` | LATIN SUBSCRIPT SMALL LETTER W | Newer / phonetic subscript letters | Ext | — |
| `₞` | `U+209E` | LATIN SUBSCRIPT SMALL LETTER Y | Newer / phonetic subscript letters | Ext | — |
| `₟` | `U+209F` | LATIN SUBSCRIPT SMALL LETTER Z | Newer / phonetic subscript letters | Ext | — |
| `ᵦ` | `U+1D66` | GREEK SUBSCRIPT SMALL LETTER BETA | Subscript Greek letters | Ext | — |
| `ᵧ` | `U+1D67` | GREEK SUBSCRIPT SMALL LETTER GAMMA | Subscript Greek letters | Ext | — |
| `ᵨ` | `U+1D68` | GREEK SUBSCRIPT SMALL LETTER RHO | Subscript Greek letters | Ext | — |
| `ᵩ` | `U+1D69` | GREEK SUBSCRIPT SMALL LETTER PHI | Subscript Greek letters | Ext | — |
| `ᵪ` | `U+1D6A` | GREEK SUBSCRIPT SMALL LETTER CHI | Subscript Greek letters | Ext | — |
| `ᴬ` | `U+1D2C` | MODIFIER LETTER CAPITAL A | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴭ` | `U+1D2D` | MODIFIER LETTER CAPITAL AE | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴮ` | `U+1D2E` | MODIFIER LETTER CAPITAL B | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴰ` | `U+1D30` | MODIFIER LETTER CAPITAL D | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴱ` | `U+1D31` | MODIFIER LETTER CAPITAL E | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴲ` | `U+1D32` | MODIFIER LETTER CAPITAL REVERSED E | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴳ` | `U+1D33` | MODIFIER LETTER CAPITAL G | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴵ` | `U+1D35` | MODIFIER LETTER CAPITAL I | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴶ` | `U+1D36` | MODIFIER LETTER CAPITAL J | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴷ` | `U+1D37` | MODIFIER LETTER CAPITAL K | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴸ` | `U+1D38` | MODIFIER LETTER CAPITAL L | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴹ` | `U+1D39` | MODIFIER LETTER CAPITAL M | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴺ` | `U+1D3A` | MODIFIER LETTER CAPITAL N | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴼ` | `U+1D3C` | MODIFIER LETTER CAPITAL O | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴽ` | `U+1D3D` | MODIFIER LETTER CAPITAL OU | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴾ` | `U+1D3E` | MODIFIER LETTER CAPITAL P | Superscript Latin/Greek modifier letters | Ext | — |
| `ᴿ` | `U+1D3F` | MODIFIER LETTER CAPITAL R | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵁ` | `U+1D41` | MODIFIER LETTER CAPITAL U | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵂ` | `U+1D42` | MODIFIER LETTER CAPITAL W | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵃ` | `U+1D43` | MODIFIER LETTER SMALL A | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵄ` | `U+1D44` | MODIFIER LETTER SMALL TURNED A | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵅ` | `U+1D45` | MODIFIER LETTER SMALL ALPHA | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵆ` | `U+1D46` | MODIFIER LETTER SMALL TURNED AE | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵇ` | `U+1D47` | MODIFIER LETTER SMALL B | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵈ` | `U+1D48` | MODIFIER LETTER SMALL D | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵉ` | `U+1D49` | MODIFIER LETTER SMALL E | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵊ` | `U+1D4A` | MODIFIER LETTER SMALL SCHWA | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵋ` | `U+1D4B` | MODIFIER LETTER SMALL OPEN E | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵌ` | `U+1D4C` | MODIFIER LETTER SMALL TURNED OPEN E | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵍ` | `U+1D4D` | MODIFIER LETTER SMALL G | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵏ` | `U+1D4F` | MODIFIER LETTER SMALL K | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵐ` | `U+1D50` | MODIFIER LETTER SMALL M | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵑ` | `U+1D51` | MODIFIER LETTER SMALL ENG | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵒ` | `U+1D52` | MODIFIER LETTER SMALL O | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵓ` | `U+1D53` | MODIFIER LETTER SMALL OPEN O | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵔ` | `U+1D54` | MODIFIER LETTER SMALL TOP HALF O | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵕ` | `U+1D55` | MODIFIER LETTER SMALL BOTTOM HALF O | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵖ` | `U+1D56` | MODIFIER LETTER SMALL P | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵗ` | `U+1D57` | MODIFIER LETTER SMALL T | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵘ` | `U+1D58` | MODIFIER LETTER SMALL U | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵙ` | `U+1D59` | MODIFIER LETTER SMALL SIDEWAYS U | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵚ` | `U+1D5A` | MODIFIER LETTER SMALL TURNED M | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵛ` | `U+1D5B` | MODIFIER LETTER SMALL V | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵜ` | `U+1D5C` | MODIFIER LETTER SMALL AIN | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵝ` | `U+1D5D` | MODIFIER LETTER SMALL BETA | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵞ` | `U+1D5E` | MODIFIER LETTER SMALL GREEK GAMMA | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵟ` | `U+1D5F` | MODIFIER LETTER SMALL DELTA | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵠ` | `U+1D60` | MODIFIER LETTER SMALL GREEK PHI | Superscript Latin/Greek modifier letters | Ext | — |
| `ᵡ` | `U+1D61` | MODIFIER LETTER SMALL CHI | Superscript Latin/Greek modifier letters | Ext | — |

## Fractions — 22 entries

ASCII and Unicode fraction slash plus precomposed vulgar fractions. These are numeric glyphs, not arbitrary fraction layout.

**Tier split:** MVP 7 · Standard 10 · Extended 5.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `/` | `U+002F` | SOLIDUS | ASCII solidus (linear fraction) | **MVP** | `/` |
| `⁄` | `U+2044` | FRACTION SLASH | Fraction slash | **MVP** | — |
| `¼` | `U+00BC` | VULGAR FRACTION ONE QUARTER | Precomposed vulgar fractions | **MVP** | — |
| `½` | `U+00BD` | VULGAR FRACTION ONE HALF | Precomposed vulgar fractions | **MVP** | — |
| `¾` | `U+00BE` | VULGAR FRACTION THREE QUARTERS | Precomposed vulgar fractions | **MVP** | — |
| `⅓` | `U+2153` | VULGAR FRACTION ONE THIRD | Precomposed vulgar fractions | **MVP** | — |
| `⅔` | `U+2154` | VULGAR FRACTION TWO THIRDS | Precomposed vulgar fractions | **MVP** | — |
| `⅕` | `U+2155` | VULGAR FRACTION ONE FIFTH | Precomposed vulgar fractions | Std | — |
| `⅖` | `U+2156` | VULGAR FRACTION TWO FIFTHS | Precomposed vulgar fractions | Std | — |
| `⅗` | `U+2157` | VULGAR FRACTION THREE FIFTHS | Precomposed vulgar fractions | Std | — |
| `⅘` | `U+2158` | VULGAR FRACTION FOUR FIFTHS | Precomposed vulgar fractions | Std | — |
| `⅙` | `U+2159` | VULGAR FRACTION ONE SIXTH | Precomposed vulgar fractions | Std | — |
| `⅚` | `U+215A` | VULGAR FRACTION FIVE SIXTHS | Precomposed vulgar fractions | Std | — |
| `⅛` | `U+215B` | VULGAR FRACTION ONE EIGHTH | Precomposed vulgar fractions | Std | — |
| `⅜` | `U+215C` | VULGAR FRACTION THREE EIGHTHS | Precomposed vulgar fractions | Std | — |
| `⅝` | `U+215D` | VULGAR FRACTION FIVE EIGHTHS | Precomposed vulgar fractions | Std | — |
| `⅞` | `U+215E` | VULGAR FRACTION SEVEN EIGHTHS | Precomposed vulgar fractions | Std | — |
| `⅐` | `U+2150` | VULGAR FRACTION ONE SEVENTH | Precomposed vulgar fractions | Ext | — |
| `⅑` | `U+2151` | VULGAR FRACTION ONE NINTH | Precomposed vulgar fractions | Ext | — |
| `⅒` | `U+2152` | VULGAR FRACTION ONE TENTH | Precomposed vulgar fractions | Ext | — |
| `⅟` | `U+215F` | FRACTION NUMERATOR ONE | Precomposed vulgar fractions | Ext | — |
| `↉` | `U+2189` | VULGAR FRACTION ZERO THIRDS | Precomposed vulgar fractions | Ext | — |

## Roots — 3 entries

Radical signs only; structured roots are templates.

**Tier split:** MVP 1 · Standard 2 · Extended 0.

| Symbol | Code point | Unicode name | Subcategory | Tier | KaTeX / LaTeX |
|---:|---|---|---|---|---|
| `√` | `U+221A` | SQUARE ROOT | Radical signs | **MVP** | `\sqrt{x}` |
| `∛` | `U+221B` | CUBE ROOT | Radical signs | Std | — |
| `∜` | `U+221C` | FOURTH ROOT | Radical signs | Std | — |

## Physics — constants (tokens)

Symbols follow NIST CODATA 2022 (wall chart NIST SP 961, May 2024; ASCII listing downloaded from NIST). The keyboard inserts symbols only; it does not assert measured values. Plain ASCII letters are intentional for constants whose conventional symbol is just that letter.

| Token | Inserts (plain Unicode) | Code points inserted | Constant | Tier | Note |
|---:|---|---|---|---|---|
| `c` | `c` | `U+0063` | speed of light in vacuum | **MVP** | Exact; SI defining constant. |
| `G` | `G` | `U+0047` | Newtonian constant of gravitation | **MVP** | — |
| `h` | `h` | `U+0068` | Planck constant | **MVP** | Exact; SI defining constant. |
| `ℏ` | `ℏ` | `U+210F` | reduced Planck constant | **MVP** | U+210F; NIST prints h-bar. |
| `e` | `e` | `U+0065` | elementary charge | **MVP** | Exact; SI defining constant. |
| `α` | `α` | `U+03B1` | fine-structure constant | **MVP** | — |
| `ε₀` | `ε₀` | `U+03B5 U+2080` | vacuum electric permittivity | **MVP** | Plain Unicode ε + subscript ₀. |
| `μ₀` | `μ₀` | `U+03BC U+2080` | vacuum magnetic permeability | **MVP** | Plain Unicode μ + subscript ₀. |
| `k_B` | `k_B` | `U+006B U+005F U+0042` | Boltzmann constant | **MVP** | ASCII fallback k_B: Unicode has no subscript capital B. |
| `N_A` | `N_A` | `U+004E U+005F U+0041` | Avogadro constant | **MVP** | ASCII fallback N_A: Unicode has no subscript capital A. |
| `R` | `R` | `U+0052` | molar gas constant | **MVP** | — |
| `mₑ` | `mₑ` | `U+006D U+2091` | electron mass | **MVP** | m + U+2091 subscript e. |
| `mₚ` | `mₚ` | `U+006D U+209A` | proton mass | **MVP** | m + U+209A subscript p. |
| `a₀` | `a₀` | `U+0061 U+2080` | Bohr radius | **MVP** | a + subscript ₀. |
| `mₙ` | `mₙ` | `U+006D U+2099` | neutron mass | Std | m + U+2099 subscript n. |
| `F` | `F` | `U+0046` | Faraday constant | Std | — |
| `σ` | `σ` | `U+03C3` | Stefan–Boltzmann constant | Std | — |
| `R∞` | `R∞` | `U+0052 U+221E` | Rydberg constant | Std | ASCII baseline infinity is the conventional linear form; LaTeX: R_\infty. |
| `μ_B` | `μ_B` | `U+03BC U+005F U+0042` | Bohr magneton | Std | ASCII fallback: Unicode has no subscript capital B. |
| `μ_N` | `μ_N` | `U+03BC U+005F U+004E` | nuclear magneton | Std | ASCII fallback: Unicode has no subscript capital N. |
| `Φ₀` | `Φ₀` | `U+03A6 U+2080` | magnetic flux quantum | Std | — |
| `α⁻¹` | `α⁻¹` | `U+03B1 U+207B U+00B9` | inverse fine-structure constant | Std | α + superscript minus + superscript one. |
| `m_α` | `m_α` | `U+006D U+005F U+03B1` | alpha particle mass | Ext | ASCII fallback; Unicode has no subscript Greek alpha. |
| `K_cd` | `K_cd` | `U+004B U+005F U+0063 U+0064` | luminous efficacy of monochromatic radiation of frequency 540 THz | Ext | ASCII fallback for subscript cd. |

## Physics — units and prefixes (tokens)

SI data comes from the BIPM SI Brochure, 9th edition (2019), English version 4.01, June 2026: Table 2 (7 base units), Table 4 (derived units with special names), Table 7 (24 prefixes) and Table 8 (accepted non-SI units). Prefixes are included because a unit key such as Ω must be combinable with μ, k, M, etc.

| Inserts | Code points | Unit / prefix | Group | Tier | Note |
|---:|---|---|---|---|---|
| `μ` | `U+03BC` | micro prefix | SI prefixes (BIPM Table 7) | **MVP** | Use Greek μ U+03BC; MICRO SIGN U+00B5 is a compatibility duplicate. |
| `c` | `U+0063` | centi prefix | SI prefixes (BIPM Table 7) | Std | SI prefix centi, factor 10^-2. |
| `da` | `U+0064 U+0061` | deca prefix | SI prefixes (BIPM Table 7) | Std | SI prefix deca, factor 10^1. |
| `d` | `U+0064` | deci prefix | SI prefixes (BIPM Table 7) | Std | SI prefix deci, factor 10^-1. |
| `f` | `U+0066` | femto prefix | SI prefixes (BIPM Table 7) | Std | SI prefix femto, factor 10^-15. |
| `G` | `U+0047` | giga prefix | SI prefixes (BIPM Table 7) | Std | SI prefix giga, factor 10^9. |
| `h` | `U+0068` | hecto prefix | SI prefixes (BIPM Table 7) | Std | SI prefix hecto, factor 10^2. |
| `k` | `U+006B` | kilo prefix | SI prefixes (BIPM Table 7) | Std | SI prefix kilo, factor 10^3. |
| `M` | `U+004D` | mega prefix | SI prefixes (BIPM Table 7) | Std | SI prefix mega, factor 10^6. |
| `m` | `U+006D` | milli prefix | SI prefixes (BIPM Table 7) | Std | SI prefix milli, factor 10^-3. |
| `n` | `U+006E` | nano prefix | SI prefixes (BIPM Table 7) | Std | SI prefix nano, factor 10^-9. |
| `P` | `U+0050` | peta prefix | SI prefixes (BIPM Table 7) | Std | SI prefix peta, factor 10^15. |
| `p` | `U+0070` | pico prefix | SI prefixes (BIPM Table 7) | Std | SI prefix pico, factor 10^-12. |
| `T` | `U+0054` | tera prefix | SI prefixes (BIPM Table 7) | Std | SI prefix tera, factor 10^12. |
| `Y` | `U+0059` | yotta prefix | SI prefixes (BIPM Table 7) | Std | SI prefix yotta, factor 10^24. |
| `a` | `U+0061` | atto prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix atto, factor 10^-18. |
| `E` | `U+0045` | exa prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix exa, factor 10^18. |
| `q` | `U+0071` | quecto prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix quecto, factor 10^-30. |
| `Q` | `U+0051` | quetta prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix quetta, factor 10^30. |
| `R` | `U+0052` | ronna prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix ronna, factor 10^27. |
| `r` | `U+0072` | ronto prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix ronto, factor 10^-27. |
| `y` | `U+0079` | yocto prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix yocto, factor 10^-24. |
| `z` | `U+007A` | zepto prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix zepto, factor 10^-21. |
| `Z` | `U+005A` | zetta prefix | SI prefixes (BIPM Table 7) | Ext | SI prefix zetta, factor 10^21. |
| `A` | `U+0041` | ampere (electric current) | SI base units (BIPM Table 2) | Std | — |
| `cd` | `U+0063 U+0064` | candela (luminous intensity) | SI base units (BIPM Table 2) | Std | — |
| `K` | `U+004B` | kelvin (thermodynamic temperature) | SI base units (BIPM Table 2) | Std | — |
| `kg` | `U+006B U+0067` | kilogram (mass) | SI base units (BIPM Table 2) | Std | — |
| `m` | `U+006D` | metre (length) | SI base units (BIPM Table 2) | Std | — |
| `mol` | `U+006D U+006F U+006C` | mole (amount of substance) | SI base units (BIPM Table 2) | Std | — |
| `s` | `U+0073` | second (time) | SI base units (BIPM Table 2) | Std | — |
| `°C` | `U+00B0 U+0043` | degree Celsius | SI derived units with special names (BIPM Table 4) | **MVP** | Typographic sequence: degree sign + C; not the single ℃ compatibility glyph. |
| `Hz` | `U+0048 U+007A` | hertz | SI derived units with special names (BIPM Table 4) | **MVP** | — |
| `J` | `U+004A` | joule | SI derived units with special names (BIPM Table 4) | **MVP** | — |
| `N` | `U+004E` | newton | SI derived units with special names (BIPM Table 4) | **MVP** | — |
| `Ω` | `U+03A9` | ohm | SI derived units with special names (BIPM Table 4) | **MVP** | Canonical Greek capital omega Ω U+03A9 (NFC of OHM SIGN U+2126). |
| `Pa` | `U+0050 U+0061` | pascal | SI derived units with special names (BIPM Table 4) | **MVP** | — |
| `V` | `U+0056` | volt | SI derived units with special names (BIPM Table 4) | **MVP** | — |
| `W` | `U+0057` | watt | SI derived units with special names (BIPM Table 4) | **MVP** | — |
| `Bq` | `U+0042 U+0071` | becquerel | SI derived units with special names (BIPM Table 4) | Std | — |
| `C` | `U+0043` | coulomb | SI derived units with special names (BIPM Table 4) | Std | — |
| `F` | `U+0046` | farad | SI derived units with special names (BIPM Table 4) | Std | — |
| `Gy` | `U+0047 U+0079` | gray | SI derived units with special names (BIPM Table 4) | Std | — |
| `H` | `U+0048` | henry | SI derived units with special names (BIPM Table 4) | Std | — |
| `kat` | `U+006B U+0061 U+0074` | katal | SI derived units with special names (BIPM Table 4) | Std | — |
| `lm` | `U+006C U+006D` | lumen | SI derived units with special names (BIPM Table 4) | Std | — |
| `lx` | `U+006C U+0078` | lux | SI derived units with special names (BIPM Table 4) | Std | — |
| `rad` | `U+0072 U+0061 U+0064` | radian | SI derived units with special names (BIPM Table 4) | Std | — |
| `S` | `U+0053` | siemens | SI derived units with special names (BIPM Table 4) | Std | — |
| `Sv` | `U+0053 U+0076` | sievert | SI derived units with special names (BIPM Table 4) | Std | — |
| `sr` | `U+0073 U+0072` | steradian | SI derived units with special names (BIPM Table 4) | Std | — |
| `T` | `U+0054` | tesla | SI derived units with special names (BIPM Table 4) | Std | — |
| `Wb` | `U+0057 U+0062` | weber | SI derived units with special names (BIPM Table 4) | Std | — |
| `°` | `U+00B0` | degree | Accepted non-SI units (BIPM Table 8) | **MVP** | — |
| `Å` | `U+00C5` | angstrom | Accepted non-SI units (BIPM Table 8) | **MVP** | U+00C5 LATIN CAPITAL LETTER A WITH RING ABOVE; U+212B ANGSTROM SIGN is canonically equivalent and not a separate key. |
| `eV` | `U+0065 U+0056` | electronvolt | Accepted non-SI units (BIPM Table 8) | **MVP** | — |
| `min` | `U+006D U+0069 U+006E` | minute | Accepted non-SI units (BIPM Table 8) | Std | — |
| `h` | `U+0068` | hour | Accepted non-SI units (BIPM Table 8) | Std | — |
| `d` | `U+0064` | day | Accepted non-SI units (BIPM Table 8) | Std | — |
| `′` | `U+2032` | minute of arc | Accepted non-SI units (BIPM Table 8) | Std | — |
| `″` | `U+2033` | second of arc | Accepted non-SI units (BIPM Table 8) | Std | — |
| `L` | `U+004C` | litre (capital L) | Accepted non-SI units (BIPM Table 8) | Std | — |
| `t` | `U+0074` | tonne | Accepted non-SI units (BIPM Table 8) | Std | — |
| `bar` | `U+0062 U+0061 U+0072` | bar | Accepted non-SI units (BIPM Table 8) | Std | — |
| `Da` | `U+0044 U+0061` | dalton | Accepted non-SI units (BIPM Table 8) | Std | — |
| `au` | `U+0061 U+0075` | astronomical unit | Accepted non-SI units (BIPM Table 8) | Std | — |
| `u` | `U+0075` | unified atomic mass unit | Accepted non-SI units (BIPM Table 8) | Std | — |
| `ha` | `U+0068 U+0061` | hectare | Accepted non-SI units (BIPM Table 8) | Ext | Unicode plain-text symbol is a sequence. |
| `a` | `U+0061` | are | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `b` | `U+0062` | barn | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `l` | `U+006C` | litre (lowercase el) | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `Np` | `U+004E U+0070` | neper | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `B` | `U+0042` | bel | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `dB` | `U+0064 U+0042` | decibel | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `var` | `U+0076 U+0061 U+0072` | var | Accepted non-SI units (BIPM Table 8) | Ext | — |
| `Gal` | `U+0047 U+0061 U+006C` | gal | Accepted non-SI units (BIPM Table 8) | Ext | — |

## Structured templates — not single glyphs

A template is a **structure**, not a keycap character. The table shows what each output model can express. The IME's plain-text MVP uses only the linear forms; it does not claim to draw stacked fractions or matrices. Full records with placeholder fields are in [`data/templates.json`](data/templates.json). The MathML strings below are well-formed Presentation MathML fragments validated as XML; that is not a claim that any particular Android app renders them.

| Template | Fields | Unicode plain-text linear form | LaTeX | Tier |
|---|---|---|---|---|
| Fraction | numerator, denominator | `(a)/(b)` | `\frac{a}{b}` | Std |
| Power / superscript | base, exponent | `x² or xⁿ (single-character exponents); x^(n+1) otherwise` | `x^{n}` | **MVP** |
| Subscript | base, index | `xᵢ or x₁ (available index glyphs); x_(i+1) otherwise` | `x_{i}` | **MVP** |
| Square root | radicand | `√(x+1)` | `\sqrt{x+1}` | **MVP** |
| nth root | index, radicand | `ⁿ√x or root_n(x) when the index is not superscriptable` | `\sqrt[n]{x}` | Std |
| Definite integral | lower, upper, integrand, variable | `∫ₐᵇ f(x) dx` | `\int_{a}^{b} f(x)\,dx` | Std |
| Indefinite integral | integrand, variable | `∫ f(x) dx` | `\int f(x)\,dx` | **MVP** |
| Summation with limits | index, lower, upper, summand | `∑ᵢ₌₁ⁿ aᵢ` | `\sum_{i=1}^{n} a_i` | Std |
| Product with limits | index, lower, upper, factor | `∏ᵢ₌₁ⁿ aᵢ` | `\prod_{i=1}^{n} a_i` | Std |
| Ordinary and partial derivatives | numerator, denominator | `df/dx and ∂f/∂x` | `\frac{df}{dx},\quad \frac{\partial f}{\partial x}` | Std |
| Limit | variable, approach, expression | `lim(x→0) f(x) or lim_{x→0} f(x)` | `\lim_{x \to 0} f(x)` | Std |
| 2×2 matrix | a11, a12, a21, a22 | `[a b; c d]  (row separator ;)` | `\begin{pmatrix} a & b \\ c & d \end{pmatrix}` | Std |
| Column vector | x, y, z | `[x; y; z]` | `\begin{pmatrix} x \\ y \\ z \end{pmatrix}` | Std |
| 2×2 determinant | a, b, c, d | `det [a b; c d]` | `\begin{vmatrix} a & b \\ c & d \end{vmatrix}` | Std |
| Piecewise cases | value1, condition1, value2, condition2 | `{ a if x ≥ 0; b if x < 0 }` | `\begin{cases} a & x \ge 0 \\ b & x < 0 \end{cases}` | Std |
| Matrix transpose / inverse | matrix | `Aᵀ; A⁻¹; A†` | `A^{T};\quad A^{-1};\quad A^{\dagger}` | Std |
| Vector arrow accent | v | `x⃗ (x + combining U+20D7)` | `\vec{x}` | Ext |

## Font coverage of the curated characters

| Tier | Characters | Present in Noto Sans Math | Present in at least one of Noto Sans Math / Noto Sans | Still missing from both tested fonts |
|---|---:|---:|---:|---|
| Mvp | 185 | 147 | 185 | none |
| Standard | 164 | 136 | 164 | none |
| Extended | 519 | 420 | 514 | `⌔` `U+2314` `₏` `U+208F` `₝` `U+209D` `₞` `U+209E` `₟` `U+209F` |

Coverage was measured from the `cmap` tables of the two downloaded font files, not inferred from font marketing. The five misses are all Extended long-tail characters; one is a layout modifier (₏), one is a rare sector sign (⌔), and three are very new Unicode subscript letters (₝ ₞ ₟). They are not on MVP screens. Coverage in our keycap font says nothing about glyph coverage in a target app.

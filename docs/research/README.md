# Android-first mathematical & physics IME — research and design

**Research snapshot:** 18 December 2026 (Africa/Lagos)  
**Status:** design specification and audited inventory; no Android app has been built or device-tested yet.  
**Working name:** not selected; choose and clear a name before Play publishing.

![Recommended MVP phone layout study](layout-sketch.png)

*The image above is a design mockup generated from [`data/keymap.json`](data/keymap.json), not a screenshot of a built app. Its editable source is [`layout-sketch.html`](layout-sketch.html).*

---

## 0. What you are building

An **Android Input Method Editor (IME)**: a system keyboard that can write ordinary prose and mathematical/physics notation into other apps. It is **not** an expression evaluator, computer-algebra system, or 2-D equation editor. Android's own documentation describes an IME as a user control that lets users enter text, installed as an app containing a special service, selected in system settings, and usable across the system. Only one IME is enabled at a time. `[A1]`

That distinction drives every recommendation below: the keyboard can insert characters reliably; it cannot force an arbitrary target app to typeset a fraction, change its font, or understand LaTeX.

---

## 1. Executive recommendation

| Area | Recommended decision for v0.1 |
|---|---|
| **Output** | **Unicode plain text only**, inserted directly through `InputConnection.commitText`. Linear notation is the honest limit. LaTeX is a later, explicit output mode; MathML is not a primary IME paste format. |
| **Input model** | **Tap-to-insert keys and string-valued keys**, plus a Greek case toggle and compact More palettes. No handwriting, voice, neural prediction, or full placeholder navigation in v0.1. |
| **Layout** | Six visible top tabs: **Basics, Greek, Sets & Logic, Calculus, Physics, More**. Primary math pages use at most **6 columns × 4 rows**; Greek uses the same 24 positions for lower/upper case; More opens small palettes for powers, linear algebra, fractions and number sets. |
| **MVP size** | **185 character entries + 26 physics tokens** are reachable. That count is not 185 new keycaps: 16 entries are ordinary ASCII, 24 uppercase Greek letters come from one toggle, and 33 are super/subscript glyphs in the powers pad. The primary math pages have 120 key positions including some deliberate duplicates across topics. |
| **Android stack** | **Kotlin native** on `android.inputmethodservice.InputMethodService`, with conventional Android Views/XML for the first build. Do not use the deprecated `KeyboardView`; do not start with Flutter or React Native. |
| **Permissions / privacy** | No `INTERNET` permission, no accounts, no input logging/preview/history, no clipboard reads or writes, no ads/analytics/crash SDK. Complete Play's privacy policy and Data safety declarations accurately. |
| **Fonts** | Bundle OFL-licensed **Noto Sans Math** and **Noto Sans** for our own key labels. Their measured coverage includes all MVP glyphs. Target apps still control their own fonts and can show tofu; test a named app matrix and restrict what the MVP promises. |
| **Evidence boundary** | Unicode names/data, LaTeX mappings, font coverage, manifest facts and Play policy text were checked against primary sources. Android app compatibility, Play Console classification of input transfer, and Flutter/RN feasibility were **not** device-tested. |

**The biggest product risk is not drawing keys.** It is promising typeset mathematics from a generic IME. The recommended product promise is: *“Type readable mathematical Unicode into the apps you already use, with carefully chosen symbols and no network access.”* LaTeX-aware workflows are a second product stage.

---

## 2. What you must decide before building

These are the approval gates. The recommendation column is what the rest of this document designs; a different answer changes scope. `[A1]`–`[A4]`, `[P1]`–`[P2]`, `[U1]`–`[U2]` support the constraints; product choices are labelled as recommendations, not facts.

### D1. Output format and the apps it must work in

| Option | What it can do | What it cannot do | Verdict |
|---|---|---|---|
| **Unicode plain text** | Insert Greek, operators, arrows and precomposed super/subscripts into any editor that accepts committed text. | No arbitrary stacked fractions, aligned limits, stretchy matrices or cases. Unicode characters are not typesetting instructions. | **MVP primary.** |
| **LaTeX source** | Useful to people already typing in Overleaf, a Markdown/MathJax/Obsidian-style math block, or another LaTeX-aware editor. | In an ordinary chat or email box it appears as raw `\frac{a}{b}`. Acceptance and delimiters (`$…$`, `\(...\)`, etc.) belong to the host app. | **Stage 2, separate explicit mode.** |
| **Presentation MathML** | Encodes structure (`mfrac`, `msqrt`, `msubsup`, `mtable`, …) for a renderer that accepts MathML. | It is XML markup, not a Unicode character stream. A generic Android `EditText` is not thereby a MathML renderer. | **Companion editor / export only; not IME paste MVP.** |

Android's `InputConnection.commitText` commits a `CharSequence` at the cursor and replaces the selection or active composing text. `[A3]` The official IME guide shows `commitText`, `setComposingText`, `deleteSurroundingText`, cursor queries and key events as the IME editing vocabulary; none of it is a rich-equation API. `[A1]` MathML is a W3C markup vocabulary with Presentation MathML layout elements such as `mfrac`, `msqrt`, `mroot`, `mtable`, `munder`, `munderover`, and `msubsup`. `[M1]` `[M2]` KaTeX parses TeX math syntax into its own rendered output; that does not mean an arbitrary text field parses TeX. `[S5]`

**Decide and write down before coding:** the five to eight apps that are release blockers, with exact app versions and phone/Android versions. Recommended matrix (a test plan, **not** a compatibility claim):

1. **Plain-text must-pass candidates:** stock Android `EditText` sample; Google Messages or the phone's SMS app; WhatsApp; Telegram; Gmail; Google Keep or Docs; a browser address/search field. These cover normal messaging, multiline notes, rich documents and single-line fields.
2. **Math-friendly stretch targets:** a LaTeX-aware editor or Markdown app only if you choose the Stage-2 LaTeX mode; do not use generic chat as evidence that LaTeX “works”.
3. **Explicitly excluded from the first promise:** password/OTP fields beyond correct plain ASCII behavior, terminal emulators requiring Ctrl/Alt, IDE code editors, banking or enterprise fields that block third-party keyboards, and any app that does not accept soft-keyboard input.

The ordinary Unicode MVP should be judged on **direct insertion**, not clipboard paste. Clipboard is not needed.

### D2. Input model

| Model | Evaluation | Decision |
|---|---|---|
| **Tap-to-insert symbols** | Predictable, offline, fast; each tap maps to a versioned glyph/string. Fits Android's `InputConnection` model. | **Primary and only required input in v0.1.** |
| **Template placeholders** | Real fractions, limits, matrices and cases need 2-D layout and field navigation. Plain `commitText` can supply linear scaffolds, not structural editing. Moving between placeholders in an arbitrary editor would require composing-state/selection tracking and host testing. | **Only linear scaffolds in MVP** (`√(` as a prefix, precomposed superscripts/subscripts). Do not advertise interactive matrices/cases until a managed editor or LaTeX mode is prototyped. |
| **Handwriting** | Android exposes stylus-handwriting hooks on `InputMethodService` from API 33 (`onStartStylusHandwriting`, motion events, `finishStylusHandwriting`). That is the capture plumbing, not a free math recognizer. Finger/2-D math recognition needs a model/runtime and accuracy, size, offline and privacy evaluation. | **Out of scope for MVP.** |
| **Voice** | Would add a speech recognizer and error-correction UI; formal notation such as matrices, superscripts and Greek symbols is a different task from prose dictation. No recognizer was benchmarked in this study. | **Out of scope; revisit only with evidence from real users.** |

Source for stylus API existence: `InputMethodService` reference `[A2]`. This is a scoping recommendation, not a finding that handwriting is impossible.

### D3. Layout and grouping

Approve the six visible tabs and the 6-column math grid in §5. The important trade-off is **breadth versus thumb accuracy**:

- Group by **what a student is doing**, not by Unicode block. Superscripts belong together; arrows for limits and logic should be where the thought is; blackboard-bold sets can live beside inclusion rather than in “letterlike symbols”.
- Use **one-level tabs that fit** rather than a horizontal strip of 12 tiny tabs. Six tabs at 360 dp are about 60 dp wide each, above the recommended 48 dp touch target. `[A7]`
- Put less frequent symbols in **More palettes** or the searchable Standard/Extended library. Do not put basic operators behind a long-press only.
- Use **one-tap case toggle** on Greek. Variants (ϵ/ε, ϕ/φ, ϑ/θ) are a deliberate later layer, not silent substitutions.
- The ordinary ABC and `?123` pages stay available in every math mode through the bottom row. The user is never trapped in math symbols while typing an English sentence.

### D4. Android platform and engineering constraints

Accept these as requirements:

1. **Kotlin native service**, declared with `BIND_INPUT_METHOD`, `android.view.InputMethod` intent filter and XML metadata; user enables it in system settings. `[A1]` `[A6]`
2. **Non-fullscreen IME should occupy no more than half the screen**, and must handle multiple screen sizes/orientations. `[A1]`
3. Math targets **at least 48 × 48 dp**, with 8 dp horizontal gaps on normal-width phones. `[A7]`
4. Never rely on `android.inputmethodservice.KeyboardView`; it is deprecated since API 29 and Google suggests copying/reimplementing the widget. A custom Android View layout is the MVP choice. `[A2]` `[A5]`
5. No network permission in the MVP; no third-party SDK that merges one in. `[A6]`
6. Handle `EditorInfo.inputType`, `imeOptions`, Enter actions, password fields and `IME_FLAG_FORCE_ASCII`; do not attempt math Unicode in a password field. `[A1]` `[A4]`
7. Plan for Android's default landscape fullscreen behavior, split-screen and configuration recreations; `onEvaluateFullscreenMode()` default is fullscreen in landscape. Test or override deliberately. `[A2]`
8. Decide minimum SDK and test device floor. Proposed: **minSdk 26 (Android 8.0)** for bundled XML font resources and modern APIs `[A8]`; target/compile the current stable SDK required by Play at release. This exact floor is a product trade-off and should be confirmed against the phones your students actually use.

### D5. Fonts and rendering

Choose the **bundled-font strategy**:

- Bundle Noto Sans Math Regular and Noto Sans for the keyboard's own key labels, with their OFL license notices. Android supports placing font files in `res/font` and referencing them from XML on Android 8.0+/support library. `[A8]` `[S9]`
- Measured coverage: **all 185 MVP glyphs and all 164 Standard glyphs** exist in at least one of the two downloaded Noto fonts; 147 of the 185 MVP glyphs are in Noto Sans Math. Five Extended glyphs are in neither. See §4 and `symbol-inventory.md`.
- **Do not promise target-app glyphs.** The IME sends characters; the target renders them with its own font/fallback logic. Unicode explicitly documents that missing font coverage produces tofu boxes or other fallback glyphs and that an application's fallback logic may lag the OS. `[U2]`
- Avoid styled Mathematical Alphanumeric Symbols (bold/script/fraktur letters) in MVP keycaps; they are visually redundant with plain/italic letters, mostly supplementary-plane code points, and a common font-fallback gap. They are deliberately excluded from the inventory. 

### D6. MVP scope

Approve **plain Unicode, tap-only, English QWERTY plus math**, with the 185 character entries and 26 physics tokens specified below. Freeze LaTeX template output, handwriting, voice, predictive text, themes beyond color contrast, other natural languages, physical-constant values and account/cloud sync until after the first student usability test.

### D7. Privacy, branding and distribution

- Pick a name that clears trademark and Play listing checks.
- Adopt the no-network/no-history posture in §6. Complete Play's privacy policy and Data safety form even if you collect nothing; confirm how Play Console treats ordinary IME-to-editor delivery before making absolute “no data shared” marketing claims. `[P1]` `[P2]`
- Decide whether test builds go through an internal/closed Play track or direct APK sideload; do not add analytics just to distribute. Crash reporting can be user-initiated text export or omitted for MVP.

---

## 3. Sources, method and what was actually checked

### 3.1 Primary data gathered

| Domain | Source actually read | Use in this deliverable |
|---|---|---|
| Characters | Unicode Character Database **18.0.0**: `ReadMe.txt`, `UnicodeData.txt`, `Blocks.txt`, `DerivedGeneralCategory.txt` from unicode.org/latest, downloaded 2026-12-18 `[U1]` | Names, code points, general categories, surrogates/BMP status and decompositions. The build script parses these files directly; it does **not** use this machine's Python `unicodedata` tables, which are older. |
| MathML | W3C **MathML Core**, Candidate Recommendation Snapshot 24 June 2025 `[M1]`; W3C **MathML 4.0**, Working Draft 17 December 2026 `[M2]` | Element vocabulary for templates and the MathML Core operator dictionary (1,138 unique operator code points extracted; 589 inventory characters matched). MathML 4 is explicitly a draft, not a finished Recommendation. |
| LaTeX | KaTeX 0.19.1, maintained TeX math typesetter. Scraped `src/symbols.ts` at commit `9de4b3de47d33c685a99ce2eee9a643f28ed59bf` (2026-05-08) and `src/macros.ts`; also consulted the supported-functions documentation. `[S5]` CTAN's *Comprehensive LaTeX Symbol List* was downloaded as a broader reference `[L1]` but the per-symbol command annotations here come from KaTeX. | `latex` column only where a real KaTeX mapping exists. **341 inventory commands and all 17 template LaTeX strings parsed without error** using local KaTeX 0.19.1. |
| SI units | BIPM **SI Brochure**, 9th edition (2019), English version 4.01, June 2026, Tables 1, 2, 4, 5, 6, 7, 8; NIST metric-prefix page cross-check. `[B1]` `[B2]` | 7 base units, 22 derived units with special names, 24 prefixes, 23 selected accepted non-SI units. |
| Physical constants | NIST **CODATA Internationally Recommended 2022 Values**, NIST SP 961 wall chart (May 2024) and complete ASCII listing; NIST page checked 2026-12-18. `[N1]` | Symbols for the seven defining constants, common derived constants and student constants. The keyboard stores symbols, not values. NIST notes the next CODATA adjustment is scheduled for 2026 with a discussion/publication deadline of 31 December 2026; the current NIST page still says CODATA 2022. |
| Android IME | Android Developers: Create an input method `[A1]`, `InputMethodService` `[A2]`, `InputConnection` `[A3]`, `EditorInfo` `[A4]`, `KeyboardView` `[A5]`, `Manifest.permission` `[A6]` | Lifecycle, editing API, keyboard size, manifest/permission facts, deprecation. |
| Android UI/fonts | Make apps more accessible / Touch target size `[A7]`; Add a font as an XML resource `[A8]`; Kotlin and Android `[A9]`; Noto fonts `[S9]` | 48 dp targets, spacing, bundled font mechanism, Kotlin recommendation, measured glyph coverage. |
| Play policy | Google Play User Data policy `[P1]`; Data safety form guidance `[P2]` | Data handling, privacy policy, disclosures and SDK responsibility. |
| Cross-platform | Flutter FAQ and Platform Views docs `[F1]`; React Native Native Platform docs `[F2]` | Architecture comparison only; no Flutter/RN IME prototype was built. |

Raw downloads are saved in [`sources/`](sources/) and provenance/checksums for the inventory inputs are in [`data/provenance.json`](data/provenance.json). This report distinguishes a sourced fact from a design choice. Claims about how a specific third-party app renders are intentionally **not** made.

---

## 4. Symbol inventory — result

Files:

- [`symbol-inventory.md`](symbol-inventory.md) — grouped human-readable tables: symbol, code point, official Unicode name, tier, LaTeX and font coverage.
- [`data/symbols.csv`](data/symbols.csv) and [`data/inventory.json`](data/inventory.json) — machine-readable source of truth.
- [`data/templates.json`](data/templates.json) / [`data/templates.csv`](data/templates.csv) — 17 structured templates with placeholder fields and outputs.
- [`data/provenance.json`](data/provenance.json) — source versions, commit and SHA-256 checksums.

### 4.1 Coverage and counts

**“Complete” here means complete for the defined keyboard scope.** The inventory contains every assigned character in the two core Unicode mathematical-operator blocks plus a curated comprehensive set for math/physics notation. It is not every code point that could be called mathematical.

| Category | Characters | MVP | Standard | Extended |
|---|---:|---:|---:|---:|
| Greek letters | 94 | 48 | 7 | 39 |
| Operators (including delimiters) | 109 | 18 | 12 | 79 |
| Relations (including arrows) | 211 | 24 | 86 | 101 |
| Set theory | 106 | 20 | 9 | 77 |
| Logic | 101 | 8 | 4 | 89 |
| Calculus | 15 | 6 | 2 | 7 |
| Integrals | 28 | 6 | 0 | 22 |
| Summations & products | 19 | 3 | 0 | 16 |
| Linear algebra | 10 | 4 | 3 | 3 |
| Geometry | 36 | 5 | 10 | 21 |
| Superscripts & subscripts | 111 | 34 | 18 | 59 |
| Fractions | 22 | 7 | 10 | 5 |
| Roots | 3 | 1 | 2 | 0 |
| Physics letterlike glyphs | 3 | 1 | 1 | 1 |
| **Glyph totals** | **868** | **185** | **164** | **519** |

Separate **physics tokens:** 100 = 24 constants + 76 unit/prefix tokens. Token tiers: 26 MVP (14 constants, 12 unit/prefix shortcuts), 54 Standard, 20 Extended. A token can insert one character (`Ω`), a short string (`eV`) or plain-ASCII fallback (`k_B`). Some tokens duplicate letters already reachable on ABC/Greek, so they add convenience rather than a new glyph.

**Exhaustive coverage checked programmatically:** all 256 code points in `U+2200–U+22FF` and all 256 in `U+2A00–U+2AFF` are present as assigned in UCD 18.0.0. This includes rare distinctions that no student needs on a primary page, so they are marked Extended.

**Deliberately excluded from v1:** polytonic Greek Extended (233 assigned code points, accent/dialect orthography), bulk Mathematical Alphanumeric Symbols (997 styled letters/digits), Arabic Mathematical Alphabetic Symbols, APL, musical notation, ancient number systems, emoji-like symbols and compatibility duplicates. These are out of scope for a compact modern math/physics keyboard; this is a scope decision, not a claim they are invalid Unicode.

### 4.2 What the primary sources revealed

These details matter more than the raw count because they cause real keyboard bugs:

1. **TeX names do not map one-to-one by visual expectation.** In the scraped KaTeX table, `\epsilon` maps to U+03F5 ϵ (lunate epsilon) while `\varepsilon` maps to U+03B5 ε; `\phi` maps to U+03D5 ϕ while `\varphi` maps to U+03C6 φ. The inventory records KaTeX's mapping and labels variants. `[S5]` `[U1]`
2. **Minus, hyphen and dash are different characters.** The typographic minus is U+2212 `−` MINUS SIGN; U+002D `-` is HYPHEN-MINUS. The keyboard offers U+2212 on the math page and keeps ASCII for ordinary typing. Similarly `×` U+00D7 is multiplication, not the letter x; `·` U+00B7 MIDDLE DOT differs from `⋅` U+22C5 DOT OPERATOR. `[U1]`
3. **Greek delta vs increment.** U+0394 `Δ` GREEK CAPITAL LETTER DELTA and U+2206 `∆` INCREMENT are distinct code points with distinct meanings. Both are inventoried; the keyboard does not silently substitute one for the other. `[U1]`
4. **Compatibility duplicates should not become separate keys.** UCD decompositions show `Ω` U+2126 OHM SIGN → U+03A9, `Å` U+212B ANGSTROM SIGN → U+00C5 `Å`, `℃` U+2103 → `<compat> °C`, and `µ` U+00B5 MICRO SIGN → `<compat> μ`. The keyboard uses canonical `Ω` (U+03A9), `Å` (U+00C5), `μ` (U+03BC) and the two-character `°C`, not duplicate lookalike keys. `[U1]`
5. **Superscripts/subscripts are sparse, not arbitrary styling.** Unicode has superscript/subscript digits and a limited set of letters. There is no subscript capital B or A, hence `k_B`, `N_A`, `μ_B`, `μ_N` are honest linear fallbacks rather than invented glyphs. `[U1]`
6. **Newest Unicode is not automatically renderable.** The official Noto Sans Math and Noto Sans files tested cover every MVP and Standard character, but miss five Extended characters: `⌔` sector, `₏` (a modifier letter, not a subscript), and the new UCD 18.0.0 subscript letters `₝ ₞ ₟` (w, y, z). Those remain Extended and off MVP screens. `[S9]` `[U1]`
7. **Fractions have two different meanings.** `½`, `⅓`, `¼` are precomposed numeric glyphs; `⁄` U+2044 is a fraction slash. None turns `(x+1)/(x−1)` into a stacked expression. The general fraction is a template. `[U1]`
8. **Physics constants are mostly ordinary letters in a formula context.** Unicode contains special glyphs such as `ℏ` U+210F and `ℎ` U+210E, but `c`, `G`, `h`, `e`, `R` are just letters. The user is choosing notation, not asking the keyboard to compute CODATA values. `[N1]` `[U1]`

### 4.3 Complete template inventory

Seventeen structures are included, with exact outputs in `data/templates.json`:

`fraction`, `power`, `subscript`, `square root`, `nth root`, `definite integral`, `indefinite integral`, `summation with limits`, `product with limits`, `ordinary and partial derivatives`, `limit`, `2×2 matrix`, `column vector`, `2×2 determinant`, `piecewise cases`, `transpose/inverse`, `vector arrow accent`.

Examples showing why format choice matters:

| Structure | Unicode plain text (linear) | LaTeX | Presentation MathML (structure) |
|---|---|---|---|
| Fraction | `(a)/(b)` or `a/b` | `\frac{a}{b}` | `<mfrac><mi>a</mi><mi>b</mi></mfrac>` |
| nth root | `ⁿ√x` (if index superscriptable) | `\sqrt[n]{x}` | `<mroot><mi>x</mi><mi>n</mi></mroot>` |
| Definite integral | `∫ₐᵇ f(x) dx` | `\int_{a}^{b} f(x)\,dx` | `<msubsup><mo>∫</mo><mi>a</mi><mi>b</mi></msubsup>…` |
| Limit | `lim(x→0) f(x)` linear convention | `\lim_{x \to 0} f(x)` | `<munder><mo>lim</mo>…</munder>…` |
| 2×2 matrix | `[a b; c d]` | `\begin{pmatrix} a & b \\ c & d \end{pmatrix}` | `<mrow><mo>[</mo><mtable>…</mtable><mo>]</mo></mrow>` |
| Cases | `{ a if x ≥ 0; b if x < 0 }` | `\begin{cases}…\end{cases}` | `<mrow><mo>{</mo><mtable>…</mtable></mrow>` |

The 17 MathML snippets are well-formed XML and use Presentation MathML elements documented by W3C. `[M1]` `[M2]` That verifies encoding, **not** rendering in a particular app. The 17 LaTeX strings all render in local KaTeX 0.19.1. The vector-arrow accent uses a combining mark and is deliberately Extended because placement depends on target shaping. `[S5]` `[U2]`

### 4.4 Physics tokens included

**Constants (24):** c (speed of light), G, h, ℏ, e, α, ε₀, μ₀, k_B, N_A, R, mₑ, mₚ, mₙ, a₀, F, σ (Stefan–Boltzmann), R∞, μ_B, μ_N, Φ₀, α⁻¹, m_α, K_cd. Sources: NIST CODATA 2022 `[N1]`, with BIPM Table 1 for the defining constants `[B1]`. BIPM's caesium hyperfine frequency Δν_Cs is not a student shortcut token in v1 because its typography needs stacked subscripts beyond plain Unicode; the inventory's 24 are a selected symbol set, not all CODATA quantities. The electrical `ε₀`/`μ₀` glyph variants are deliberately encoded with ordinary Greek ε/μ plus subscript zero in our plain-text scheme.

**Units (76 tokens):**

- **7 SI base units:** s, m, kg, A, K, mol, cd.
- **22 SI derived units with special names:** rad, sr, Hz, N, Pa, J, W, C, V, F, Ω, S, Wb, T, H, °C, lm, lx, Bq, Gy, Sv, kat.
- **24 SI prefixes:** Q, R, Y, Z, E, P, T, G, M, k, h, da, d, c, m, μ, n, p, f, a, z, y, r, q.
- **23 accepted non-SI tokens:** min, h, d, °, ′, ″, Å, ha, a, b, l, L, t, bar, Da, au, eV, Np, B, dB, var, Gal, u.

Source: BIPM SI Brochure 9th ed., version 4.01 June 2026, Tables 2, 4 and 7–8 `[B1]`; prefix cross-check at NIST `[B2]`. A keyboard cannot and should not offer all CODATA listed constants as keycaps; these are the symbols relevant to student writing, while the Extended data is searchable/importable.

---

## 5. Recommended MVP and phone layout

### 5.1 Product scope in one screen

**v0.1 is:** an offline English QWERTY Android keyboard; a math layer with five primary symbol pages plus a More sheet; one-tap Greek case toggle; direct Unicode plain-text insertion; safe editing of existing text; correct Enter/Backspace behavior; bundled keycap fonts; no network permission; no input history or suggestions; accessible labels.

**v0.1 is not:** an equation editor, calculator, CAS, handwriting/voice keyboard, LaTeX-to-typeset converter, or a promise that every symbol renders in every app.

### 5.2 Layout rules that keep it usable on a phone

1. **The ordinary keyboard is still the default.** Letters mode shows QWERTY with comma/period and an orange `∑` key to open math. Entering math never means abandoning English words. 
2. **Six visible tabs, not a scroll strip.** The math tab rail is `± Basics`, `α Greek`, `∈ Sets + Logic`, `∫ Calculus`, `φ Physics`, `⋯ More`. On a 360 dp-wide phone each tab is about 60 dp wide, at least the 48 dp accessibility target. `[A7]`
3. **At most 24 symbol keys per primary page.** 6 columns × 4 rows. At 360 dp with 4 dp side margins and 8 dp gaps, each key is about `(360−8−5×8)/6 = 52 dp` wide. Key height target is 48 dp; hit areas never shrink below 48 dp. `[A7]`
4. **Height budget is enforced, not assumed.** Android's guide explicitly says that in non-fullscreen mode no more than half the screen should be occupied by the IME and that the UI must scale across screen sizes and orientations. `[A1]` A 48 dp tab rail + four 48 dp rows + 48 dp action row + small gaps is roughly 310–330 dp tall. On a short screen where that exceeds half, move to a three-row page or compact layout rather than covering the text field. The exact threshold must be chosen from measured dp, not a hard-coded pixel height.
5. **The third bottom-row key is context-aware.** It is a punctuation comma on ordinary math pages; on Greek it becomes the teal/orange `Αα` case toggle. ABC, `?123`, Space, Backspace and Return stay in stable positions. Dynamic keys are data-driven, not ad-hoc per screen.
6. **No hidden sole paths.** Long-press alternates and “recently used” are accelerators for Standard-tier symbols, never the only way to type an MVP symbol. The More sheet is visibly labelled and always one tap away.

### 5.3 Primary screens, key by key

The exact approved mapping is in [`data/keymap.json`](data/keymap.json). Summary:

| Tab | Row 1 | Row 2 | Row 3 | Row 4 |
|---|---|---|---|---|
| **Basics `±`** | `+ − × ÷ ± ·` | `= ≠ ≈ ≤ ≥ ∝` | `≪ ≫ ≡ ≅ ∼ ∞` | `√ △ ° ∠ ⊥ ∥` |
| **Greek `α`** (lower) | `α β γ δ ε ζ` | `η θ ι κ λ μ` | `ν ξ ο π ρ σ` | `τ υ φ χ ψ ω` |
| **Greek** (after `Αα`) | `Α Β Γ Δ Ε Ζ` | `Η Θ Ι Κ Λ Μ` | `Ν Ξ Ο Π Ρ Σ` | `Τ Υ Φ Χ Ψ Ω` |
| **Sets + Logic `∈`** | `∈ ∉ ∋ ∅ ∖ ∩` | `∪ ⊂ ⊃ ⊆ ⊇ ⊄` | `⊅ ¬ ∀ ∃ ∄ ∧` | `∨ ∴ ∵ ⇒ ⇔ ⊕` |
| **Calculus `∫`** | `∂ ∇ ∆ ′ ∞ ℓ` | `∑ ∏ ∐ ∫ ∮ ∬` | `∭ ∯ ∰ → ← ↑` | `↓ ↔ ↦ ↕ ↺ ↻` |
| **Physics `φ`** | `ℏ ε₀ μ₀ mₑ mₚ a₀` | `k_B N_A R G h e` | `Ω Å μ °C Hz eV` | `N Pa J W V °` |

Notes:

- **ABC letters:** `QWERTYUIOP` / `ASDFGHJKL` / `Shift ZXCVBNM Backspace`; bottom row `∑ Math`, `?123`, `,`, Space, `.`, Return. Shift is a one-shot/latched case control.
- **`?123` numbers/punctuation:** digits `1–0`; `- / : ; ( ) $ & @ "`; `. , ? ! ' # % + = *`; bottom includes `=\<` for the remaining ASCII punctuation (`~`, backslash, pipe, angle brackets, caret, underscore, square brackets, braces, backtick). These ordinary layers keep it a complete English keyboard, not a math-only toy. `=\<` is a UI control label, not inserted text.
- **More `⋯`:** opens nested palettes while keeping the tab rail. Shown in the mockup is `xⁿ Superscripts`: `⁰¹²³⁴⁵` / `⁶⁷⁸⁹⁺⁻` / `⁼⁽⁾ⁿⁱᵀ`. Toggling `xₙ Subscripts` shows `₀₁₂₃₄₅` / `₆₇₈₉₊₋` / `₌₍₎`. Other More palettes: Linear algebra `‖ ⟨ ⟩ † ⊗ ⊕`; Fractions `¼ ½ ¾ ⅓ ⅔ ⁄`; Number sets & subset variants `ℂ ℕ ℚ ℝ ℤ` / `⊊ ⊋`.
- **Every MVP entry is reachable.** An automated check against `keymap.json` confirmed all 185 MVP glyph entries and all 26 MVP tokens are present in an insertable key or a case-toggled row. ASCII entries are on ordinary layers; uppercase Greek is one tap from lowercase; 33 super/subscript glyphs are on the powers pad; fractions and number sets are in More. A later long-press for ϵ/ϑ/ϕ etc. is additive.
- **Tokens can be keys.** The Physics page emits `ε₀` as U+03B5 U+2080, `mₑ` as `m`+U+2091, `k_B` as three plain characters. Display the exact string the key inserts; do not show a fake subscript capital B.

### 5.4 Sketch description and visual

The poster at the top of this report (and [`layout-sketch.png`](layout-sketch.png)) shows eight phone-width wireframes: letters, numbers, basics, Greek, sets/logic, calculus, physics and More→powers. Design intent:

- **Warm paper / dark teal ink / vermilion accent.** White cream keys sit on a slate-sage keyboard base; orange is reserved for math entry and the active category; teal-tinted keys are mode/control actions. This is a distinct classroom-instrument feel, not a generic dark gamer RGB keyboard.
- **Math glyphs are the heroes.** Keys use Noto Sans Math at larger optical size; letter/control labels use squared Noto Sans. Subscript/superscript tokens render through the font stack so `ε₀` looks typographic on the key itself, while its inserted bytes remain plain Unicode.
- **Greek previews its capitals.** Lowercase Greek keys carry a small teal capital in the top-right corner, communicating the `Αα` mapping before the tap. On the uppercase state the same positions are used.
- **Tabs carry both a glyph and a short English name.** The glyph gives speed after learning; the label removes guesswork on first use. Every key also gets an accessibility label such as “element of”, “does not divide”, “Greek small letter theta” or “matrix transpose”.
- **Hierarchy beats squeezing.** Only six tabs; overflow is a deliberate More palette rather than 20 tiny categories. The primary math page max is 24 keys; the denser 10-column QWERTY/ASCII layers are intentionally conventional because users already know them.

The HTML/PNG poster is generated directly from `keymap.json`, so it cannot drift from the key tables without regenerating.

---

## 6. Android IME architecture and constraints

### 6.1 Minimum architecture

```mermaid
flowchart LR
    A[System / focused editor] -->|binds when enabled| B[MathImeService : InputMethodService]
    B --> C[KeyboardView hierarchy]
    C --> D[KeyboardController pure Kotlin state]
    E[keymap.json / generated Kotlin catalog] --> D
    F[symbol inventory + tiers] --> E
    D -->|insert glyph/token| G[InputConnection adapter]
    D -->|mode, case, palette| C
    G -->|commitText, deleteSurroundingTextInCodePoints, performEditorAction| A
```

Recommended modules/packages, all Kotlin:

- **IME service shell:** `MathImeService : InputMethodService`. Owns only Android lifecycle and returns the root view from `onCreateInputView()`. Android calls that callback when the input view is first shown; the view can be reused while input is finished with other editors. `[A1]` `[A2]`
- **Pure Kotlin controller/catalog:** key definitions, tiers, mode transitions, Greek case, ASCII fallback rules and outputs. This is JVM-testable with no Android emulator. Generate or load a typed catalog from the reviewed inventory; do not hand-copy strings into XML.
- **Custom Android Views:** a root layout with tab rail, GridLayout/Flexbox-like rows and custom key widget. Do **not** use deprecated `KeyboardView`. `[A5]` XML layouts or programmatic views are fine. Jetpack Compose can be evaluated later; it is not required for MVP and adds service-host integration questions. The public IME guide returns a `View` and uses standard Android layouts. `[A1]`
- **InputConnection adapter:** one place that calls `getCurrentInputConnection()` and translates key actions. Keep policy (what to insert)separate from I/O (how to insert).
- **Settings activity:** short first-run instructions and basic options (theme contrast, vibration on/off, privacy note). Android recommends giving users access to settings and a way to switch to another IME. `[A1]` System navigation may provide switching; don't reimplement.

### 6.2 Manifest and activation

The official guide's required shape is a `<service>` with `android:permission="android.permission.BIND_INPUT_METHOD"`, an intent filter for `android.view.InputMethod`, and `<meta-data android:name="android.view.im" ...>` pointing to an XML resource. `[A1]` `BIND_INPUT_METHOD` has protection level **signature** and exists to ensure only the system can bind to the IME service. It is declared on the service, not a scary runtime permission dialog the user grants the app. `[A6]` Users still install, enable and select the keyboard in system settings. `[A1]`

Do **not** add `android.permission.INTERNET`: Android's permission reference defines it as allowing apps to open network sockets, protection level normal. `[A6]` Absence is the offline guarantee to verify in the merged manifest. Normal permissions are granted at install when present, so “we don't ask at runtime” would not be a privacy guarantee if it were declared.

### 6.3 Lifecycle and editor contract

- `onCreateInputView()` creates/returns the soft-keyboard view; don't rebuild expensive fonts on every keystroke. The guide explicitly recommends bringing up the IME quickly, preloading/caching resources and releasing large allocations when hidden. `[A1]` `[A2]`
- `onStartInputView(EditorInfo info, boolean restarting)` is called when the view is shown for a new editor (or restarted in the same editor). Read `inputType`, `imeOptions`, `actionId`, `hintText`, initial selection and other hints there. Do not treat the target package name as trustworthy on old APIs or log it. `[A2]` `[A4]`
- **Plain text insertion:** `commitText(text, 1)` with `newCursorPosition=1` inserts at cursor/removes selection and places the cursor after the inserted text. It is the primary operation. `[A3]`
- **Backspace:** `deleteSurroundingText` counts Java chars/UTF-16 code units, not code points or glyphs, and Android's docs warn IME authors not to delete half a surrogate pair. `deleteSurroundingTextInCodePoints(beforeLength, afterLength)` is available from API 24; lengths are code points, and invalid surrogate pairs in the range cause no deletion. Handle an existing selection separately from simple before-cursor deletion. `[A3]` Our inventory is BMP-only today, but the editor may contain emoji or other supplementary characters typed earlier; code-point-safe deletion is still the right contract. Prototype backspace on each must-pass app.
- **Enter / IME actions:** `EditorInfo.imeOptions` can carry actions such as Go, Search, Send, Next, Done, and `IME_FLAG_NO_ENTER_ACTION` tells IMEs not to replace Enter with the action. `[A4]` `performEditorAction(action)` is documented as the typical IME call when the user presses the action key. `[A3]` Map the action key label/icon (or at least behavior) to the host's action; for ordinary multiline text insert a newline. A keyboard that always sends newline fails chat/search fields; one that always sends Send is dangerous in a multiline note.
- **Input types:** the guide says IMEs should detect input type (free-form text, number, phone, email, URL, search, etc.) and provide an appropriate interface; the app owns validity. `[A1]` Proposed behavior: normal text → ABC with math access; numeric/phone/date classes → number-appropriate layout for MVP (math tab disabled or deprioritized); password fields or `IME_FLAG_FORCE_ASCII` → ASCII only, no math symbols. `EditorInfo` defines `IME_FLAG_FORCE_ASCII` to request ASCII input and strongly recommends IME authors respect it. `[A4]`
- **Password hygiene:** Google's IME guide says to hide passwords in the IME UI, both input and candidates views, and not store passwords. `[A1]` Our MVP has no candidate bar, preview history, suggestions database or logging, so there is nothing to hide or leak. Keep it that way. Do not collect typed text for “improving the keyboard” in v1.
- **Selection/cursor:** `commitText` handles the target cursor; there is no need for the keyboard to keep a mirrored text buffer in plain insertion mode. If later adding templates/composing spans, track selection via `onUpdateSelection` and test heavily. `[A1]` `[A2]` `[A3]`
- **Configuration/fullscreen:** default `onEvaluateFullscreenMode()` returns fullscreen in landscape; override `onEvaluateFullscreenMode()` only with `updateFullscreenMode()` on state changes. `[A2]` Decide whether to accept extract/fullscreen UI in landscape or implement a shorter landscape layout. Also test split-screen/foldables where available height shrinks.

### 6.4 Size and accessibility budget

- **At 360 dp wide**, six columns with 4 dp side margins and 8 dp gaps gives ~52 dp key width, above the 48 dp target. `[A7]`
- At **narrower than 360 dp**, six 48 dp keys plus 8 dp gaps do not fit. Do not shrink; use a five-column variant or fewer rows/page. Confirm actual narrowest support device from D4.
- Android accessibility guidance recommends interactive targets at least **48 × 48 dp** and the Android Accessibility Help page suggests about **8 dp spacing** between them for balanced usability. Material components sometimes enforce this; custom key widgets must set it themselves. `[A7]`
- Tabs are tested as touch targets too (≥48 dp tall; ~60 dp wide at 360 dp), not treated as decorative text.
- Expose semantic labels/roles: every symbol key needs a human name and the inserted character, not just an unlabeled glyph. TalkBack should say “theta” rather than reading a code point or nothing. `[A7]` Visual active tab should not rely on color alone (weight/underline/label state too).
- Haptic/sound feedback is optional and must be subtle; no permission is needed for normal `performHapticFeedback`/key click. Do not hold `VIBRATE` permission just for keys.

### 6.5 No-internet design is a supply-chain property, not a slogan

1234567890 only the app manifest matters; every merged library contributes. Therefore:

- Keep runtime dependencies minimal (AndroidX Core/AppCompat if needed, Material components optional). Apply the same review to any font downloader, crash reporter, A/B testing, emoji provider or analytics library: it can add network code or permissions.
- Audit the **merged manifest** and dependency graph in release CI; fail if `android.permission.INTERNET` or `ACCESS_NETWORK_STATE` appears. The network state permission is not needed either; omitting both removes the easiest exfiltration route and avoids convincing users you are “offline” while an SDK has sockets.
- Do not embed a WebView, remote font fetch, Google Fonts provider request, ads, attribution SDK or telemetry in v0.1. Bundled fonts load locally. `[A8]`
- No clipboard reads/writes are needed to insert text with `InputConnection`. No contacts, storage, microphone, location, camera or usage-access permissions. No user accounts. No auto-update mechanism outside Play/sideload.

### 6.6 Play Store policy — what is actually relevant

Google Play's **User Data policy** requires transparency about user data access/collection/use/sharing, limiting access to app functionality and policy-conforming purposes, and generally requires a privacy policy link in Play Console and in the app. It also says every app—including those collecting no personal data—must still submit a privacy policy. `[P1]` Its Data safety guidance requires **every** app, including those collecting nothing, to complete the Data safety form, with accurate declarations including third-party SDKs. `[P2]`

The Data safety help defines **collection** as transmitting data from the app off the device and says data accessed and processed only locally on-device need not be disclosed as collected. `[P2]` That supports a genuinely offline, no-log keyboard being able to declare no collection. However, the same help says **sharing** includes on-device transfer to another app. An IME's core function is delivering text to the focused editor through `InputConnection`. Whether/how Play Console expects that inherent delivery to be declared is a policy-classification question for your app and current form wording, not something this research should guess. Do not advertise “we never share data with other apps” without reviewing that point; do say truthfully “no network permission, no analytics, no accounts, no history” once implemented. `[P2]` `[A6]`

**MVP compliance checklist:** valid privacy policy in Play Console and in app; Data safety completed accurately for the actual build and all SDKs; no hidden data collection (Play User Data policy requires disclosure/consent for covered data and prohibits misleading/inaccurate declarations); contact information for privacy inquiries; no unnecessary permissions; test store listing claims against the build. If later adding optional diagnostics or crash reporting, treat it as a product/privacy change requiring consent, policy review and manifest/dependency audit. `[P1]` `[P2]`

Not legal advice; Play policies change. Re-check the live pages before each submission.

---

## 7. Fonts and rendering: what we know, what we measured, what remains unknown

### 7.1 The rendering chain

1. **Our keycaps** are drawn inside our IME process. We control that font. Bundled Noto fonts make the keyboard itself legible offline on devices even when the system lacks a glyph. `[A8]` `[S9]`
2. **Committed text** travels as a `CharSequence` through `InputConnection`. The target editor owns display. It may use its system font, bundled web font, custom renderer or a fallback chain. `[A3]` `[U2]`
3. **Missing glyph coverage** can show tofu boxes, question marks, blank space or code-point fallback glyphs; Unicode notes that even when the OS has fonts an app may have older fallback logic or a vendor may omit rarely used characters. `[U2]` This is exactly the risk for supplementary or rare math symbols, and for newer Unicode characters even before a device OS updates.

### 7.2 Measured coverage of our inventory (not target apps)

| Tier | Characters | Present in Noto Sans Math Regular | Present in at least one of Noto Sans Math / Noto Sans | Missing from both tested fonts |
|---|---:|---:|---:|---|
| MVP | 185 | 147 | **185 / 185** | none |
| Standard | 164 | 136 | **164 / 164** | none |
| Extended | 519 | 420 | 514 | `⌔` sector; `₏` modifier letter; `₝ ₞ ₟` new subscript w/y/z |

Method: downloaded the official OFL Noto Sans Math Regular TTF and Noto Sans variable TTF from Google Fonts' GitHub repository on 2026-12-18; parsed their `cmap` tables with fontTools; checked each inventory code point. Files and SHA-256 checksums are recorded in `data/provenance.json`. `[S9]` This proves coverage in those font binaries, not colourometry, shaping quality on every device, or target-app rendering.

### 7.3 Practical rendering policy

- **MVP display promise** is limited to the measured MVP coverage (our keycaps) and plain Unicode insertion. It is not “renders in every app”.
- **QA matrix:** for each must-pass app, test the full MVP inventory and visually inspect screenshots for missing glyphs; include at least one older/low-end Android device and one current Pixel/Samsung/other OEM if available. Record app version, Android version, font fallback result and input field type.
- **Greek variants/combining marks:** `x⃗` using combining U+20D7, hats, bars, overlines and stacked fractions are Standard/Extended risk items. Noto Sans Math's cmap includes U+20D7, but target shaping is a separate question; do not put combining accents in MVP.
- **Do not try to inject a font by span in MVP.** `commitText` accepts styled text, but editor handling/persistence varies and normal plain-text fields strip or ignore styles. Relying on a `TypefaceSpan` to make target math glyphs appear is not a portable contract. `[A3]` `[U2]`
- **Unicode normalization policy:** emit explicit canonical inventory strings. Do not apply lossy NFKC to user-entered text in the target; compatibility characters like `µ`, `℃`, styled letters are intentionally not generated by keys. Canonical equivalents are normalized to the chosen canonical key (`Ω` not `Ω`; `Å` not `Å`). `[U1]`
- **Content warning for users:** rare Extended symbols may show tofu in a target app. Keep searchable inventory labels honest; the keyboard can show a small preview strip of the glyph using its bundled font if that feature is added later (so the user knows what they inserted), without pretending the target app will render it.

---

## 8. Kotlin native vs Flutter vs React Native

**Recommendation: Kotlin native, classic Android Views/XML for MVP.**

| Criterion | Kotlin + Android SDK | Flutter | React Native |
|---|---|---|---|
| Official IME path | Direct: subclass `InputMethodService`, return a View/UI. Official guide is Kotlin/Java-first. `[A1]` `[A2]` | Flutter normally renders its own UI with Impeller in a Flutter app; platform views let a Flutter app host native Android views. That is the reverse direction from hosting a Flutter UI inside an `InputMethodService`. `[F1]` | RN renders native components managed from JavaScript; official “Native Platform” docs describe native modules/components for bridging platform APIs. `[F2]` An IME still requires a native Android service. |
| Integration risk for an IME | Low: one runtime/UI tree, one lifecycle | High/unproven for MVP: Android host service plus embedded Flutter engine/view and lifecycle/input bridge. No official Flutter keyboard-service integration was found in the docs reviewed. | High/unproven: native IME service plus RN bridge/root view and event-channel plumbing. No official IME integration was found. |
| Startup, memory, APK size | Small native surface; best chance of meeting “bring up UI quickly”. `[A1]` `[A2]` | Cross-platform engine is designed for rich app UIs; whether startup/memory fits an IME must be prototyped and measured. No claim is made that it cannot work. | Similar unmeasured engine/bridge cost; more moving parts for simple key taps. |
| Touch latency and key feedback | Direct Android `View` touch events and accessibility semantics. | Rendering/hit-testing passes through Flutter/platform-view composition; platform views docs explicitly discuss performance trade-offs. `[F1]` | JS bridge/scheduling could matter under rapid taps; architecture-dependent, needs measurement. |
| Access to `InputConnection`, `EditorInfo`, `performEditorAction` | Direct first-class APIs. `[A3]` `[A4]` | Must expose these through platform channels/plugins; more surface for bugs. `[F1]` | Must expose through native modules. `[F2]` |
| Cross-platform payoff later | None for iOS out of the box: an iOS third-party keyboard still needs a Swift/UIKit keyboard extension. Share symbol data or tests if useful. | Attractive if building rich cross-platform calculator/notes apps; not automatically reusable for iOS system keyboard extensions. | Same: potential UI reuse in an app, not a free iOS keyboard extension. |

**Why Android-first changes the calculus:** the product is distributed as a system IME, not a standalone cross-platform content app. Kotlin gives direct access to the exact APIs that determine correctness, privacy and startup. Flutter or React Native would add a second runtime without eliminating any native work, and their value (shared UI across app platforms) does not pay off for an Android-only keyboard. This is a risk-minimizing decision, not a claim that embedding an engine in a service is impossible. If cross-platform app UI later becomes a hard requirement, prototype the hardest native host path first (keyboard appears, commits Greek, survives rotation) before porting any UI.

**Suggested build stack:** Android Studio (official IDE), Kotlin, Android Gradle Plugin + Gradle Kotlin DSL, AndroidX minimal dependencies, JUnit + Robolectric for controller/IME unit tests, AndroidX test/Espresso or UIAutomator + instrumentation tests on emulator/physical devices. InputConnection interactions need emulator/real-app tests, not only pure Kotlin tests. Kotlin is documented by Android as a modern statically typed language with first-class Android Studio and Jetpack support. `[A9]`

---

## 9. Risks and mitigations

| # | Risk | Evidence / why real | Mitigation | Residual / check |
|---|---|---|---|---|
| R1 | **Target app shows tofu or drops rare glyphs** | Unicode documents font/fallback failures `[U2]`; keyboard cannot control target fonts. Extended inventory has 5 glyphs missing from tested Noto fonts `[S9]`. | Restrict promise/MVP to covered sets; test full MVP in must-pass apps; keep rare marks in Extended; optionally show a bundled-font preview when inserting. | Cannot be zero for all Android apps. Accept and communicate. |
| R2 | **Users expect typeset fractions/matrices from plain text** | 2-D structure is not encoded by Unicode linear text; `commitText` writes text, not typeset layout. `[A3]` | Position as linear notation; use `√(` scaffolds; add explicit LaTeX mode/companion editor later; don't draw fake stacked key labels that imply target layout. | Scope discipline; user testing of expectations. |
| R3 | **Template placeholders/cursor fail in some apps** | `commitText` can move cursor relative to inserted text, but arbitrary editors may modify text, autocomplete or intercept selection. Multi-field navigation is stateful. `[A3]` | Defer placeholders from MVP. Prototype a single managed composing span in target apps before committing to Stage 2. | High if rushed; controlled by deferral. |
| R4 | **Keyboard covers text or keys too small** | Official guide: no more than half screen in non-fullscreen and UI must scale `[A1]`; 48dp accessibility target `[A7]`. | 6 columns, 48dp min, ~330dp budget, 3-row fallback on short screens, test landscape/split screen/font scale. | Medium; device screens vary. |
| R5 | **Accidental deletion / Unicode corruption** | `deleteSurroundingText` counts Java chars and warns about surrogate pairs `[A3]`; emoji may already be in target. | Use code-point-safe deletion API 24+, handle selections, test repeated delete and mid-text edits in each must-pass app. | Medium. |
| R6 | **Input type mismatch (numbers, passwords, search)** | EditorInfo varies; password fields require hiding and no storage; FORCE_ASCII recommended `[A1]` `[A4]`. | Contextual ASCII/number layouts; disable math in password/ASCII-only fields; correct editor action; never offer suggestions for passwords. | Medium; test diverse fields. |
| R7 | **Privacy perception or Play rejection** | IMEs see everything typed; Play User Data requires transparency/privacy policy and Data safety even for zero-data apps `[P1]` `[P2]`; on-device transfers should be classified carefully. | No INTERNET in merged manifest, no logs/history/clipboard/SDKs, minimal dependencies, clear privacy policy, accurate Play form. | Medium-high impact; reduce with verifiable minimalism. |
| R8 | **Unicode/TeX mismatches produce wrong symbol** | KaTeX maps `\epsilon`, `\phi` differently from common visual guess; Δ vs ∆; minus vs hyphen `[S5]` `[U1]`. | Generated catalog with code point + name + accessible label; KaTeX-validated mapping; row tests for variants; never NFKC-normalize semantics away. | Low after automated tests. |
| R9 | **Future Unicode/device lag** | UCD 18.0.0 includes subscript w/y/z absent from current Noto fonts `[U1]` `[S9]`. | Version-pin inventory; generator + font coverage test in CI; new characters start Extended until fonts/devices catch up. | Low for MVP; ongoing maintenance. |
| R10 | **CODATA/constants values stale if added later** | NIST page says latest is 2022 but next adjustment is scheduled; constants have uncertainties and revisions `[N1]`. | MVP inserts symbols, not numeric values. If adding a constants sheet, version values, include uncertainty/source date and ship via app update; never network-fetch silently. | Avoided in MVP. |
| R11 | **Scope creep into handwriting/voice/CAS** | Those require recognizers/evaluators and models; not part of tap inventory. | One metric: can a student type a labeled equation in a must-pass app faster than switching keyboards? Defer extras until that is proven. | Product discipline. |
| R12 | **Flutter/RN integration or startup cost** | No official IME host path identified; app frameworks add runtime layers `[F1]` `[F2]` `[A1]`. | Kotlin native MVP. If reconsidering, build a one-day spike measuring cold show latency, APK growth and InputConnection behavior first. | Avoided by stack choice. |
| R13 | **Accessibility exclusion** | 48dp, semantic labels and scaling matter `[A7]`; tiny glyph-only tabs hurt low-vision users. | Text + glyph tabs, content descriptions, high contrast, scalable fonts, TalkBack passes, optional haptics. | Medium, test with accessibility scanner/TalkBack. |
| R14 | **Landscape default fullscreen surprises design** | `onEvaluateFullscreenMode()` default fullscreen in landscape `[A2]`; extract view changes context. | Deliberately decide accept vs override; test rotation, split screen and hardware keyboard. | Medium. |

---

## 10. Suggested build sequence after you approve decisions

1. **Freeze D1–D7 and the must-pass app matrix.** Write acceptance examples: `3 × (x − 1) ≤ 6`, `∑ᵢ₌₁ⁿ aᵢ`, `ε₀`, a Greek sentence, an emoji-backspace case and a password field. 
2. **Walking skeleton in Kotlin:** manifest service + settings activity + minimal QWERTY view returned from `onCreateInputView`; appears in Android input settings; commit ASCII in a stock EditText; merged manifest has no INTERNET. No symbol page yet.
3. **Text-editing contract:** implement `InputConnectionAdapter`; test commit at start/middle/end, replacing selection, Enter actions vs newline, backspace including emoji/surrogate, physical keyboard/rotation. Fix before adding 120 keys.
4. **Data-driven pages:** generate Kotlin catalog from `inventory.json`/`keymap.json`; build tab rail, six pages, Greek toggle, More palettes. Bundle Noto fonts and license notices; use them on keycaps.
5. **Accessibility and adaptive height:** TalkBack names, contrast, 48dp verification on 360dp and smaller/larger screens, short-screen fallback, landscape decision.
6. **Privacy and content QA:** accessibility scanner, font-render screenshots across must-pass apps, no-network audit of merged manifest/dependencies, privacy policy and Play Data safety draft. User-test with 5–10 students typing actual homework messages; measure time-to-find-symbol, error rate, whether they expect typeset output.
7. **Internal/closed Play testing:** collect only user-initiated feedback (no hidden telemetry). Add Standard-tier variants/long-press and searchable library based on observed misses, not before. Only then consider LaTeX mode.

---

## 11. Source ledger

All web sources accessed **2026-12-18**. Locally saved copies are in `sources/`; wording above paraphrases or quotes the relevant primary material.

| ID | Source |
|---|---|
| `[U1]` | Unicode Consortium, *Unicode Character Database, ReadMe* (version 18.0.0), `UnicodeData.txt`, `Blocks.txt`, `DerivedGeneralCategory.txt`: <https://www.unicode.org/Public/UCD/latest/ucd/ReadMe.txt> and <https://www.unicode.org/Public/UCD/latest/ucd/UnicodeData.txt>; code charts index <https://www.unicode.org/charts/> |
| `[U2]` | Unicode Consortium, *Display Problems?* — lack of font support, tofu, app fallback lag: <https://www.unicode.org/help/display_problems.html> |
| `[M1]` | W3C, *MathML Core*, W3C Candidate Recommendation Snapshot 24 June 2025, especially Presentation Markup and Appendix B Operator Dictionary: <https://www.w3.org/TR/mathml-core/> |
| `[M2]` | W3C, *Mathematical Markup Language (MathML) Version 4.0*, W3C Working Draft 17 December 2026, especially fractions, roots, scripts, tables, under/over: <https://www.w3.org/TR/mathml4/> |
| `[S5]` | KaTeX project, *Supported Functions* <https://katex.org/docs/supported.html>; source `src/symbols.ts` pinned at commit `9de4b3de47d33c685a99ce2eee9a643f28ed59bf` <https://github.com/KaTeX/KaTeX/blob/9de4b3de47d33c685a99ce2eee9a643f28ed59bf/src/symbols.ts> and `src/macros.ts`; validation used KaTeX **0.19.1**. |
| `[L1]` | CTAN, *The Comprehensive LaTeX Symbol List* (reference download; per-symbol annotations generated from KaTeX, not OCR from this PDF): <https://www.ctan.org/pkg/comprehensive> |
| `[B1]` | BIPM, *The International System of Units (SI)*, 9th edition (2019), English version 4.01, June 2026, Tables 1, 2, 4, 7, 8: <https://www.bipm.org/en/publications/si-brochure> (downloaded complete PDF saved as `sources/BIPM_SI_Brochure_9_EN_2026.pdf`; its embedded title metadata reads `SI Brochure - 9th ed./version 4.01 EN`). |
| `[B2]` | NIST, *Metric (SI) Prefixes*, updated August 2025 (cross-check of 24 prefixes and micro symbol): <https://physics.nist.gov/cuu/Units/prefixes.html> |
| `[N1]` | NIST, *Fundamental Physical Constants from NIST* (CODATA 2022), last data update May 2024, checked 2026-12-18: <https://physics.nist.gov/cuu/Constants/>; *CODATA Recommended Values of the Fundamental Physical Constants: 2022*, NIST SP 961 wall chart May 2024: <https://physics.nist.gov/cuu/pdf/wall_2022.pdf>; complete ASCII listing: <https://physics.nist.gov/cuu/Constants/Table/allascii.txt> |
| `[S9]` | Google Fonts official repository / OFL: Noto Sans Math Regular <https://github.com/google/fonts/tree/main/ofl/notosansmath> (raw TTF downloaded), Noto Sans variable <https://github.com/google/fonts/tree/main/ofl/notosans>; license texts saved in `sources/*_OFL.txt`. |
| `[A1]` | Android Developers, *Create an input method*: <https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method> |
| `[A2]` | Android Developers, `InputMethodService` API reference: <https://developer.android.com/reference/android/inputmethodservice/InputMethodService> |
| `[A3]` | Android Developers, `InputConnection` API reference: <https://developer.android.com/reference/android/view/inputmethod/InputConnection> |
| `[A4]` | Android Developers, `EditorInfo` API reference: <https://developer.android.com/reference/android/view/inputmethod/EditorInfo> |
| `[A5]` | Android Developers, `KeyboardView` API reference — deprecated in API level 29: <https://developer.android.com/reference/android/inputmethodservice/KeyboardView> |
| `[A6]` | Android Developers, `Manifest.permission` API reference — `BIND_INPUT_METHOD` signature/system binding; `INTERNET` normal permission to open network sockets: <https://developer.android.com/reference/android/Manifest.permission> |
| `[A7]` | Android Developers, *Make apps more accessible* (48×48dp recommendation) <https://developer.android.com/guide/topics/ui/accessibility/apps>; Android Accessibility Help, *Touch target size* (48dp, ~8dp spacing, ~9mm): <https://support.google.com/accessibility/android/answer/7101858> |
| `[A8]` | Android Developers, *Add a font as an XML resource* — Android 8.0/API 26+, `res/font`: <https://developer.android.com/guide/topics/ui/look-and-feel/fonts-in-xml> |
| `[A9]` | Android Developers, *Kotlin and Android*: <https://developer.android.com/kotlin>; *Build your first app* notes Android Studio official IDE: <https://developer.android.com/get-started/overview> |
| `[P1]` | Google Play Console Help, *User Data* policy, Play Console Help article 10144311: <https://support.google.com/googleplay/android-developer/answer/10144311> |
| `[P2]` | Google Play Console Help, *Provide information for Google Play's Data safety section*, article 10787469: <https://support.google.com/googleplay/android-developer/answer/10787469> |
| `[F1]` | Flutter documentation, *FAQ* (Impeller own rendering/engine; interop APIs): <https://docs.flutter.dev/resources/faq>; *Hosting native Android views in your Flutter app with Platform Views*: <https://docs.flutter.dev/platform-integration/android/platform-views> |
| `[F2]` | React Native documentation, *Native Platform* (native modules/components connect native code and JS): <https://reactnative.dev/docs/native-platform> |

---

## 12. Deliverables map and reproduction

| File | Purpose |
|---|---|
| [`README.md`](README.md) | This report and decision brief. |
| [`layout-sketch.png`](layout-sketch.png) | Visual phone-layout poster (1640×1540). |
| [`layout-sketch.html`](layout-sketch.html) | Editable HTML/CSS source of poster, driven from key map. |
| [`data/keymap.json`](data/keymap.json) | Proposed MVP key layout, actions, per-screen inserts and More palettes. |
| [`symbol-inventory.md`](symbol-inventory.md) | Grouped inventory appendix, all glyphs/tokens/templates. |
| [`data/inventory.json`](data/inventory.json) | Full structured inventory: glyphs, tokens, templates, counts, font/latex/MathML annotations. |
| [`data/symbols.csv`](data/symbols.csv) | Excel-friendly UTF-8-BOM table for glyphs + tokens. |
| [`data/templates.json`](data/templates.json), [`data/templates.csv`](data/templates.csv) | 17 structured templates and outputs. |
| [`data/provenance.json`](data/provenance.json), [`data/latex-validation.json`](data/latex-validation.json), [`data/build-summary.json`](data/build-summary.json) | Versioned source checksums, counts and validation results. |
| [`tools/build_inventory.py`](tools/build_inventory.py), [`tools/render_inventory_md.py`](tools/render_inventory_md.py), [`tools/render_layout.py`](tools/render_layout.py), [`tools/extract_html.py`](tools/extract_html.py) | Reproducible build/render/extraction helpers. |
| [`data/validation-report.json`](data/validation-report.json) | Automated audits: UCD names/code points, exhaustive operator coverage, keymap reachability, LaTeX parse, template MathML XML, font coverage. |

**Rebuild locally from this folder:** run `python tools/build_inventory.py`, then `python tools/render_inventory_md.py`, then `python tools/render_layout.py`; the HTML was rasterized to PNG with installed Chrome headless (`--headless=new --window-size=1640,1540`). KaTeX validation used a local npm install of `katex@0.19.1`; see `data/latex-validation.json`.

**What would change this design:** user testing shows a missing common symbol → add to next page/promote from Standard; target-app rendering failures → downgrade to Extended/avoid; testers strongly need stacked fractions/matrices → prioritize a LaTeX-mode prototype or dedicated math editor, not more Unicode keys; must-run on iOS → new Swift keyboard-extension design (not covered here).

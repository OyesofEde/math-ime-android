# Math IME — Android keyboard

An Android-first mathematical/physics keyboard. It is a system IME: ordinary
text plus a math layer that commits Unicode characters directly to the focused
editor. Offline, Kotlin-native, no permissions requested.

**Current milestone: V4 `v0.4.0`.** English word suggestions (words only),
Luna+Savant review tweaks implemented, Samsung-style dark theme, one normal
keyboard height in every mode, sign-finding by category, favorites, recents,
search-by-name and long-press variants.

## V4 (v0.4.0) changes

- **Word suggestion (English words only, no math-sign prediction):** embedded
  ~7,000-word frequency dictionary (first20hours/google-10000-english
  no-swears list, MIT compilation, filtered; plus contractions, school/math
  vocabulary, Nigerian English words/names). Prefix index + bounded
  edit-distance correction (`teh` → `the`, `dont` → `don't`, QWERTY-neighbour
  weighting) + personal usage boost learned on-device. Top 3 in the strip
  while typing letters; tap replaces the current word + space. Never learns
  or suggests in password/incognito/no-learning fields. Clear learned words
  in the setup screen. No next-word prediction, no auto-correct.
- **Responsiveness (Luna+Savant reviews):** diff-only render (unchanged keys
  never rebound, no setText in press path), feedback on touch-down + commit
  on release with slide-to-adjacent correction across gaps (continuous hit
  regions), ACTION_CANCEL never commits, per-pointer multi-touch, prebuilt
  variant tray (48dp cells, base not pre-committed), backspace 350ms then
  55→40→32ms accelerating repeat, frame-rate hint on API 35+, fonts/prefs
  warmed off the main thread.
- **Spacing anti-slop:** strip 40dp portrait / 32dp landscape, adaptive key
  gaps by width (2dp narrow, 3dp 360–411, 4dp ≥412), pill chips (16dp
  radius, 32dp), stronger pressed state `#484848`, content capped at 620dp
  centered on tablets/foldables, variant corner dot on long-press keys,
  category chips labelled with glyph + name.
- **Favorites:** pin up to 8 signs (long-press a recent/favorite chip),
  ★ Favorites category + strip chips.
- **Correctness/privacy:** code-point-safe deletion, selection-aware replace,
  editor Enter label (Search/Send/Next…), fullscreen extract mode off, LTR
  pinned, search aliases (`->`, `!=`, `<=`, `sqrt`, `\alpha`), spoken names
  for signs, R8 + resource shrinking in release build type.
- v0.4.0: version code `6`, 42 JVM unit tests pass, APK debug-signed, no
  permissions. Phone-test checklist: word suggestions while typing (teh,
  dont, integral, jollof), slide correction, long-press variants/favorites,
  backspace hold, password field shows no suggestions, height/speed feel.

## V3 (v0.3.0) changes

- **Height matches a normal keyboard:** total height is computed from the
  device screen (portrait: 30.6% of screen height, clamped 252–292dp;
  Galaxy S21 → 279dp) and is identical in letters, numbers, math and search.
  Before, letters were ~205dp and math ~305–340dp, so the keyboard jumped.
- **Fast like Samsung/Gboard:** keys commit on touch-down (not finger-lift),
  key views are pooled and only relabelled (no full rebuild per tap),
  backspace auto-repeats while held, drawables/colors/typefaces are cached.
- **Dark Samsung-style theme:** near-black base `#171717`, grey keys `#2B2B2B`,
  darker function keys, calm blue accent `#6AA6FF`, no key borders.
  Setup screen is dark too.
- **Finding signs, redesigned:** the six tabs + nested More palettes are gone.
  One scrollable category strip: Recent · Basics · Greek · Sets/Logic ·
  Calculus · Physics · Geometry · Arrows · Brackets · Chem/Units · xⁿ · xₙ ·
  Fractions · Number sets · Linear (8×3 grid each).
  Plus **search by name** (tap ⌕, type "integral", "alpha", "subset",
  "epsilon zero", "naira"), a **recent-signs strip** while typing letters,
  and **long-press variants** (a → α, e → ε/∈, = → ≠ ≈ ≤ ≥ ≡,
  ∫ → ∬ ∮ ∯, digits → superscripts).
- **More signs:** ~90 added (⌊⌋⌈⌉⟦⟧, ∟∦⌀∛, ⇌⇄, ₦€£¥₹, ℃℉, ⋃⋂⊙≔,
  ⟶⟺, ℵ℘, script super/subscripts, more fractions…). No v0.2.0 sign was
  removed; a unit test enforces that. Glyph coverage was checked against
  the bundled Noto fonts.
- **Privacy:** recent signs (glyphs only, never typed text) are stored
  locally so the Recent strip survives restarts. Still no INTERNET
  permission, accounts, analytics or typed-text retention.

v0.3.0: package `com.mathime.keyboard`, version code `5`, minSdk 26,
targetSdk 36, debug-signed. Verified locally: 29 JVM unit tests pass,
Android sources compile against API 36, resources link, APK signed and
badged with no permissions. Physical-device feel (height, speed, glyph
rendering) is the phone-test gate. If install-over fails with a signature
mismatch (debug certificates differ between build machines), uninstall the
old build first: `adb uninstall com.mathime.keyboard`.

### Please test on your phone

1. Height: switch letters → ∑ math → ?123 → search. Height must not jump,
   and should feel like Samsung Keyboard's height.
2. Speed: type a sentence fast; hold backspace; long-press `a`, `=`, `∫`.
3. Find signs three ways: category strip, ⌕ search "integral", recents
   strip back in letters mode.
4. Dark theme check in a bright and a dark app; report clipped labels or
   tofu glyphs with a screenshot.

---

## Test artifacts

| Version | File | Bytes | SHA-256 |
|---|---|---:|---|
| v0.2.0 — MVP | [`artifacts/math-ime-v0.2.0-debug.apk`](artifacts/math-ime-v0.2.0-debug.apk) | 2,610,331 | `f08f87fe153cf6044e0e0fcaac71a4b4618bc72cf834f7b544fb6083b71c2b8f` |
| v0.1.0 — math shell | [`artifacts/math-ime-v0.1.0-debug.apk`](artifacts/math-ime-v0.1.0-debug.apk) | 928,681 | `dd656e33b653f0a59a4ec852304df5aabcfd8c25c99f1d9e5b732a6cf74eb3cf` |
| v0.0.2 — ordinary text | [`artifacts/math-ime-v0.0.2-debug.apk`](artifacts/math-ime-v0.0.2-debug.apk) | 929,608 | `645211af985d42de5df4fc890dba7886395fc39639ee666fbd75cdd9a64ef6d9` |
| v0.0.1 — skeleton | [`artifacts/math-ime-v0.0.1-debug.apk`](artifacts/math-ime-v0.0.1-debug.apk) | 900,890 | `84f8d89ec837d6102e1f21c7f74381b03bfceb220bfab68cf48ff43f0831890d` |

v0.2.0: package `com.mathime.keyboard`, version code `4`, version name `0.2.0`,
label `Math IME`, minSdk 26 (Android 8.0), targetSdk 36. **No permissions are
requested.** Debug-signed only, not a production/Play build. Evidence:
[`artifacts/verification-v0.2.0.json`](artifacts/verification-v0.2.0.json) and
[`artifacts/mvp-coverage-v0.2.0.json`](artifacts/mvp-coverage-v0.2.0.json).

Repository: [OyesofEde/math-ime-android](https://github.com/OyesofEde/math-ime-android).

`artifacts/` is ignored by git; APKs are local/CI outputs, not source. The
GitHub Actions workflow uploads the debug APK as the `math-ime-debug-apk`
artifact on every push, and attaches it to a pre-release when a `v*` tag is
pushed.

## Install or upgrade

Same application id and debug certificate, so v0.2.0 installs over earlier builds:

```powershell
adb install -r artifacts\math-ime-v0.2.0-debug.apk
```

Copying the APK to the phone also works. If upgrading, the new keyboard becomes
active immediately. Otherwise open **Math IME** and tap **Open keyboard settings**
or **Choose keyboard**.

The APK grew from ~0.93 MB to ~2.61 MB because it now bundles the two OFL fonts
inside `res/font/`: Noto Sans Math Regular (~1.0 MB) and Noto Sans variable
(~2.0 MB, compressed in the APK). License texts are in `licenses/`.

## What v0.2.0 should do

### Ordinary writing

QWERTY with one-shot Shift, double-tap caps lock, numbers/punctuation, extra
ASCII punctuation page, Space, selection-aware Backspace and editor-aware Return
continue to work. `∑` on the letters bottom row opens the math workspace.

### Math workspace — six live tabs

Tabs: **`± Basics`, `α Greek`, `∈ Sets/Logic`, `∫ Calculus`, `φ Physics`, `⋯ More`**.

| Tab | Keys |
|---|---|
| **Basics** | `+ − × ÷ ± ·` / `= ≠ ≈ ≤ ≥ ∝` / `≪ ≫ ≡ ≅ ∼ ∞` / `√ △ ° ∠ ⊥ ∥` |
| **Greek** | lowercase α–ω in four rows; bottom **`Αα`** swaps same positions to uppercase Α–Ω and turns orange as `αΑ`; tap again for lowercase |
| **Sets & Logic** | `∈ ∉ ∋ ∅ ∖ ∩` / `∪ ⊂ ⊃ ⊆ ⊇ ⊄` / `⊅ ¬ ∀ ∃ ∄ ∧` / `∨ ∴ ∵ ⇒ ⇔ ⊕` |
| **Calculus** | `∂ ∇ ∆ ′ ∞ ℓ` / `∑ ∏ ∐ ∫ ∮ ∬` / `∭ ∯ ∰ → ← ↑` / `↓ ↔ ↦ ↕ ↺ ↻` |
| **Physics** | `ℏ ε₀ μ₀ mₑ mₚ a₀` / `k_B N_A R G h e` / `Ω Å μ °C Hz eV` / `N Pa J W V °` |
| **More** | Palette chips below the tabs: **xⁿ, xₙ, Linear, Fractions, Number sets** |

**More palettes:**

- **xⁿ Superscripts:** `⁰¹²³⁴⁵` / `⁶⁷⁸⁹⁺⁻` / `⁼⁽⁾ⁿⁱᵀ` — type x², a⁻¹, Aᵀ.
- **xₙ Subscripts:** `₀₁₂₃₄₅` / `₆₇₈₉₊₋` / `₌₍₎` — type H₂O, aᵢ, x₀.
- **Linear:** `‖ ⟨ ⟩ † ⊗ ⊕` — norm/inner-product bars, adjoint, tensor/direct sum.
- **Fractions:** `¼ ½ ¾ ⅓ ⅔ ⁄` — precomposed values and fraction slash (not stacked layout).
- **Number sets:** `ℂ ℕ ℚ ℝ ℤ` / `⊊ ⊋`.

Each glyph/token is a **string-valued key**: physics keys such as `ε₀`, `mₑ`,
`mₚ`, `k_B`, `N_A`, `°C` insert their exact plain-text string. `ε₀` uses real
Unicode subscript zero; `k_B` and `N_A` are explicit readable fallbacks because
Unicode has no subscript capital B/A. The keyboard does not fake stacked layout.

### Remaining behavior

- `ABC` returns to English; `?123` opens numbers/punctuation; Space, Backspace
  and Return work in every math tab/palette. Non-Greek pages show a comma in the
  third bottom slot; Greek swaps it for the case key (comma remains on `?123`).
- `∑` remembers the last math tab. Re-entering math resets Greek to lowercase.
  More remembers the selected palette. Selecting a palette/tab emits no text;
  stale keys from another tab/palette are ignored by the controller.
- More pages keep a stable three-row workspace height even when a palette has
  only one row.
- Bundled Noto fonts draw key labels offline: Noto Sans Math for symbols,
  Noto Sans for letters/tokens/superscripts/subscripts/fractions. Target apps
  still render committed Unicode with their own fonts; tofu is possible for
  unsupported glyphs in a target.
- Still **no INTERNET permission, analytics, accounts, storage, logging,
  clipboard access or typed-text retention**.

### Please test on your phone

1. Type normal prose and punctuation from v0.0.2 paths; Shift/Backspace/Return
   must remain intact.
2. Tap `∑`; visit every tab and check the highlights and labels. Type a short
   example from each: `3 × 4 ≥ 12`; `αβΓΩ` with `Αα`; `∀x ∈ ℝ`; `∮ f(x)`; `ε₀`
   and `k_B`; then More → `x² + y²`, `H₂O`, `⟨u, v⟩`, `½`, `ℝ`.
3. Verify each visible key inserts the glyph/token shown, including `k_B` and
   `N_A` literally. Check that `ε₀`, `mₑ`, `mₚ`, `x²`, `H₂O`, `½` render as
   intended on your Android fonts. Report any tofu/missing glyph with a
   screenshot.
4. Switch More palettes: active chip should be light, grid should change, and
   stale keys must not insert from the previous palette. Check the one-row
   Linear/Fractions pages keep stable keyboard height.
5. Switch tabs/palettes, ABC/numbers, rotate, move between fields. Check tab
   rail captions (`Sets/Logic`, `Calculus`, `Physics`) and More chips fit.
6. Confirm no math page offers stacked fractions/matrices — that is post-MVP
   LaTeX/companion-editor work, not a plain-text IME claim.

Send phone model/Android version and screenshots, especially any clipped labels
or missing glyphs. Uninstall: `adb uninstall com.mathime.keyboard`.

## Verified locally for v0.2.0

| Check | Result |
|---|---|
| Gradle build | **BUILD SUCCESSFUL**, Gradle 9.8.1 + Android Gradle Plugin 9.5.3 |
| JVM unit tests | **34 passed, 0 failed**: KeyboardControllerTest 11, MathWorkspaceTest 11, MathMvpTest 9, TextKeymapsTest 3 |
| Android lint | **0 errors**, 3 non-blocking update notices (newer SDK/Gradle exist; API 36 installed baseline) |
| MVP reachability | inventory: **185/185 MVP glyph entries, 26/26 MVP physics tokens** present in the approved keymap; missing none (includes ASCII already on ordinary layers) |
| Bundled font coverage | every non-ASCII inserted glyph label used by the keymap is covered by at least one of the two bundled fonts; no misses |
| Generated catalog | `tools/generate_math_catalog.py` generates six tabs, five primary grids, Greek uppercase grid and all five More palettes from `data/keymap.json`; SHA-256 test passes |
| Math behavior tests | exact Basics, Greek, Sets & Logic, Calculus, Physics and five palette grids; insertion checked for every key on those pages/palettes; Greek case; tab/palette memory and stale-key rejection; bottom commands; every rail tab, More chip, grid key and bottom key reachable through the catalog |
| Packaged APK | `provides-component:'ime'`, version `0.2.0` code 4, minSdk 26, targetSdk 36, **no requested permissions**, no INTERNET |
| APK contents | both Noto TTFs present under `res/font/`; compiled DEX includes generated palette/catalog/controller/service/view/adapter classes |
| Signature | verified; APK Signature Scheme v2, Android Debug certificate SHA-256 `7717c4…61f1be` |

**Not verified locally:** physical-device install, touch comfort, visual
rendering of bundled glyphs, actual `InputConnection` editing in specific
third-party apps, OEM keyboard-picker behavior and real font fallback in target
apps. No device/emulator was attached. Those are the phone-test gates above.

## Project map

```text
data/keymap.json                         approved research keymap (source of generated math catalog)
app/src/main/java/com/mathime/keyboard/
  catalog/GeneratedMathCatalog.kt        GENERATED tabs, primary grids, Greek upper, five More palettes
  core/KeyboardModel.kt                  pure Kotlin state/actions/commands (MathTab, MorePalette, Greek case)
  core/TextKeymaps.kt                    ordinary letters, numbers, ASCII-extra layouts
  core/MathCatalog.kt                    typed tabs/palettes/grids/bottom keys + generated key ids
  core/KeyboardController.kt             pure state machine for ordinary + math + palette actions
  ime/MathImeService.kt                  InputMethodService; transient state and command dispatch
  ime/EditorInfoMapper.kt                Enter-action mapping from EditorInfo
  ime/AndroidTextEditor.kt               ONLY class touching InputConnection
  ui/KeyboardRootView.kt                 interactive View keyboard: rows, tab rail, palette chips, bundled fonts
  setup/SetupActivity.kt                 offline enablement screen
app/src/main/res/font/                   Noto Sans Math + Noto Sans variable (OFL)
licenses/                               OFL license texts
app/src/test/…                           34 JVM tests
tools/generate_math_catalog.py           data/keymap.json → typed generated Kotlin
tools/verify_apk.py                      packaged APK badging/manifest/DEX/signature/tests verification
artifacts/                               versioned debug APKs + verification + MVP coverage
```

Boundaries remain intact: View never touches `InputConnection`; controller has
no Android imports and keeps no typed text; adapter contains no layout or symbol
tables; generated catalog is the single source for math keys.

## Rebuild and verify

Prerequisites: JDK 17+ (built with JDK 26), Android SDK API 36, build-tools 36+.
`local.properties` holds the local SDK path and is gitignored.

```powershell
python tools\generate_math_catalog.py
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
python tools\verify_apk.py --label v0.2.0 --version-name 0.2.0 --version-code 4
```

Gradle output: `app/build/outputs/apk/debug/app-debug.apk`. The verification
script copies it to `artifacts/math-ime-v0.2.0-debug.apk` and writes JSON
evidence.

## Roadmap after MVP build

| Version | Scope | Status |
|---|---|---|
| `v0.0.1` | Installable IME skeleton, setup, static preview | Built; superseded |
| `v0.0.2` | Interactive ordinary text keyboard through real InputConnection | Built; included in v0.2.0 |
| `v0.1.0` | Math workspace, six-tab rail, Basics + Greek, generated catalog | Built; superseded by v0.2.0 |
| `v0.2.0` | Complete MVP: all six tabs live, all five More palettes, physics tokens, bundled fonts | **Built and locally verified — awaiting phone test** |
| `v0.3.0` | Hardening: input-type/password/ASCII policy, accessibility, narrow/landscape, privacy/app matrix | Next |
| later | LaTeX output mode, variants long-press, search, interactive templates | Post-MVP |

Research sources live in [`docs/research`](docs/research/README.md):
sourced report, layout poster, complete inventory (868 glyphs + 100 tokens + 17
templates) and MVP key map. The full inventory backs future search/long-press;
v0.2.0 deliberately exposes only the reviewed MVP set.

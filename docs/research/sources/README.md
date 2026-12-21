# Research source downloads

The curated reports and machine-readable results in `docs/research` cite raw
primary-source downloads that were captured during research on 2026-12-18.
Those raw downloads include large HTML/PDF files and are intentionally not
committed to the app repository.

The main upstream sources are:

- Unicode Character Database 18.0.0: <https://www.unicode.org/Public/UCD/latest/ucd/>
- W3C MathML Core: <https://www.w3.org/TR/mathml-core/>
- W3C MathML 4.0 Working Draft: <https://www.w3.org/TR/mathml4/>
- KaTeX source/symbol table: <https://github.com/KaTeX/KaTeX>
- BIPM SI Brochure: <https://www.bipm.org/en/publications/si-brochure>
- NIST CODATA 2022: <https://physics.nist.gov/cuu/Constants/>
- Android input-method documentation: <https://developer.android.com/develop/ui/views/touch-and-input/creating-input-method>
- Noto Sans Math / Noto Sans under OFL: <https://github.com/google/fonts>

Checksums of the exact inventory inputs and font files used are recorded in
`../data/provenance.json`. Font license texts are committed in the project's
top-level `licenses/` directory because those font binaries ship inside the APK.

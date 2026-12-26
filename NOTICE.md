# Notices and attribution

Zemen Dictionary (`com.zemen.lexicon`) bundles lexical data from several open projects.
This file records the provenance and licence terms of that material.

## Bundled data

### English Wiktionary — Amharic entries
- Extract: `tools/sources/amharic.jsonl` (kaikki.org machine-readable Wiktionary).
- Used for: senses, parts of speech, inflected forms, etymology, IPA, examples and
  alternative spellings.
- Licence: Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0)
  and GNU Free Documentation License (GFDL).
- Wiktionary: https://en.wiktionary.org/
- Extract service: https://kaikki.org/
- Modifications: filtered to Amharic, cleaned templates/HTML, merged by headword,
  reordered senses, rewritten transliteration, categorised, and formatted for display.
  Adapted material remains available under CC BY-SA 4.0.

### Academy of Ethiopian Languages glossary
- Extract: `tools/sources/academy.txt`, distributed by
  https://github.com/admas-net/dictionaries
- Used for: science and technology terminology.
- Licence: CC0 1.0 Universal (public-domain dedication).

### Admas Amharic–English dictionary and professional terminology
- Extract: `tools/sources/admas_amharic_english.txt` and
  `tools/sources/professional_terms.txt`, distributed by
  https://github.com/admas-net/dictionaries
- Used for: general Amharic vocabulary and professional terminology.
- Licence: CC0 1.0 Universal (public-domain dedication).

### Zemen editorial content
- Files: `tools/curated_core.json`, `tools/curated_modern.json`.
- Original entries written and edited for Zemen: senses, examples, usage notes,
  modern vocabulary and cultural context.
- © the Zemen project. These entries may be reused with attribution.

## Fonts

- **Manrope** — © the Manrope Project Authors, SIL Open Font License 1.1.
- **Noto Sans Ethiopic** — © Google LLC, SIL Open Font License 1.1.

The font files are bundled as Android font resources.

## Software

- Kotlin, Jetpack Compose, AndroidX, Material 3 — Apache License 2.0.
- Android is a trademark of Google LLC.

## Accuracy and endorsement

Zemen is an independent educational project. It is not affiliated with, or endorsed by,
Wiktionary, the Wikimedia Foundation, the Academy of Ethiopian Languages, or the Admas
project. Merged and editorially shaped data may contain errors or omissions.
Corrections are welcome.

## Privacy

The app requests no network permission. Dictionary data ships in the APK. Favourites,
history and settings are stored only in Android SharedPreferences on the device and are
removed when the app's data is cleared. Text-to-speech uses the voice engine installed
on the device and is subject to that engine's privacy policy.

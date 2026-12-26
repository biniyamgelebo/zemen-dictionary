# Zemen Dictionary · ዘመን መዝገበ ቃላት

An offline, liquid-glass Amharic–English dictionary for Android, built with Kotlin and
Jetpack Compose. The whole lexicon is bundled: no account, no network permission, no
analytics.

![Zemen](app/src/main/res/drawable/ic_launcher.xml)

## What is inside

- **21,983 headwords / 28,111 senses** generated from open lexicographic sources plus
  197 original Zemen entries.
- **Forgiving bilingual search** — Fidel homophone folding, variant spellings, alternate
  fidel forms, prefixes/suffixes, fuzzy matching, Latin transliteration, and English
  reverse lookup.
- **Full entry structure** — variants, transliteration, IPA where available, parts of
  speech, labels, examples, idioms, derived forms, etymology, cultural notes, related
  words and source attribution.
- **Liquid-glass UI** — animated gradient-mesh background, translucent cards with
  gradient borders and specular highlights, custom Manrope + Noto Sans Ethiopic
  typography, floating glass navigation.
- **Voice** — Android text-to-speech for Amharic headwords and English examples, with
  graceful guidance when an Amharic voice is not installed.
- **Learning tools** — word of the day, quiz, flashcards, saved words and history.
- **Topics** — technology, health, business, culture, nature, food, education, travel,
  law and more.
- **Theme selection** — System, Light and Dark appearances, persisted locally and
  applied instantly across the whole app (status/navigation bar icons adapt too).
- **Settings** — theme selection, transliteration toggle, automatic pronunciation, text
  scaling, speech rate, TTS settings, local data controls.
- **Accessible by design** — 48 dp touch targets, tab semantics, AA-contrast text in both
  themes, full-row toggleable settings, and reduced-motion support that respects the
  system animation scale.
- **About & licences** — full source attribution, CC BY-SA/CC0 notes, font licences and
  privacy statement.

## Open in Android Studio

Open this folder (`my-app`) as an Android Studio project. The project uses:

- AGP 9.5.3, Gradle 9.6.0, Kotlin 2.2.10
- compileSdk / targetSdk 37, minSdk 24
- Jetpack Compose (BOM 2026.02.01), Material 3
- Package `com.zemen.lexicon`

`local.properties` points at `/home/bina/Android/Sdk`. Adjust it if your SDK is in a
different place.

## Command-line build

```bash
export JAVA_HOME=/home/bina/Downloads/android-studio/jbr
export PATH=$JAVA_HOME/bin:$PATH
./gradlew assembleDebug
```

The debug APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Regenerating the dictionary

Source extracts live in `tools/sources/`:

| Source | File | Licence |
|---|---|---|
| English Wiktionary Amharic entries (kaikki.org extract) | `amharic.jsonl` | CC BY-SA 4.0 / GFDL |
| Academy of Ethiopian Languages glossary (via admas-net/dictionaries) | `academy.txt` | CC0 1.0 |
| Admas Amharic–English dictionary | `admas_amharic_english.txt` | CC0 1.0 |
| Admas professional terminology | `professional_terms.txt` | CC0 1.0 |
| Original Zemen content | `curated_core.json`, `curated_modern.json` | original |

Then run:

```bash
python3 tools/build_dictionary.py
```

The builder merges sources by normalised headword, keeps curated senses first, caps
repetition, generates Zemen Latin transliteration, IDs, categories and stats, and writes
`app/src/main/assets/dictionary.json`. The generated file is deterministic apart from
its build date.

## Structure

```
app/src/main/java/com/zemen/lexicon/
  MainActivity.kt
  AppViewModel.kt                 app state, search, favourites, quiz
  data/AmharicText.kt             normalisation, transliteration, morphology, fuzzy match
  data/DictionaryRepository.kt    asset loading, indexes, all search paths
  data/Models.kt                  entries, senses, quiz
  data/Prefs.kt                   local persistence
  data/Speaker.kt                 Android TTS
  ui/ZemenApp.kt                  navigation + floating glass tab bar
  ui/theme/                       palette, type, fonts
  ui/components/Glass.kt          liquid-glass design system
  ui/screens/                     home, search, entry, learn, library, settings, about, welcome
tools/                            dictionary builder and source data
app/src/main/assets/dictionary.json
```

## Verification

- `./gradlew assembleDebug` completes successfully.
- Bundled data validated: no duplicate IDs, no empty headwords or senses, every English
  gloss contains Latin script and none leaks Ethiopic script, and the most common
  everyday words carry the expected meanings.
- Installed and exercised on a physical Android phone (TECNO KG5k): home, search,
  entry detail, learn, saved and settings screens render in both light and dark themes.
- An emulator could not be used on this machine because `/dev/kvm` is unavailable and
  the only system image is x86_64.

## Data licensing

See `NOTICE.md` and the in-app **Settings → About** page. Wiktionary-derived content is
CC BY-SA 4.0 / GFDL; Academy and Admas data are CC0 1.0. Zemen's original editorial
content is © the Zemen project. Attribution does not imply endorsement by the source
projects.

## Credits

Built by **Binyiam Gelebo**.
- Email: biniamgelebo@gmail.com
- Phone: 0963132597

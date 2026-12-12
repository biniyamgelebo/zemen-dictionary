#!/usr/bin/env python3
"""Build the bundled Zemen dictionary.

Sources
-------
* tools/sources/amharic.jsonl - Wiktionary Amharic entries via kaikki.org
  (CC BY-SA 4.0 / GFDL; see NOTICE in the app).
* tools/sources/academy.txt - Academy of Ethiopian Languages science and
  technology terminology, published via admas-net/dictionaries (CC0 1.0).
* tools/sources/amharic_tigrinya_english.txt - Amharic-Tigrinya-English
  dictionary, published via admas-net/dictionaries (CC0 1.0).
* tools/curated_*.json - original Zemen editorial content.

The script is deterministic apart from the generated timestamp. It emits
app/src/main/assets/dictionary.json. Run from the project root:

    python3 tools/build_dictionary.py
"""
from __future__ import annotations

import hashlib
import json
import re
import unicodedata
from datetime import datetime, timezone
from pathlib import Path
from typing import Iterable

ROOT = Path(__file__).resolve().parent.parent
SOURCES = ROOT / "tools" / "sources"
ASSETS = ROOT / "app" / "src" / "main" / "assets"
ASSETS.mkdir(parents=True, exist_ok=True)

GEEZ_RE = re.compile(r"[\u1200-\u137F]")
LATIN_RE = re.compile(r"[A-Za-z]")
WS_RE = re.compile(r"\s+")
PAREN_RE = re.compile(r"\s*\([^)]*\)\s*")
TEMPLATE_RE = re.compile(r"\{\{[^{}]*\}\}")
BRACKET_RE = re.compile(r"\[[^\]]*\]")
URL_RE = re.compile(r"https?://\S+")

POS_MAP = {
    "n": "noun",
    "noun": "noun",
    "v": "verb",
    "vt": "verb",
    "vi": "verb",
    "verb": "verb",
    "adj": "adjective",
    "adjective": "adjective",
    "adv": "adverb",
    "adverb": "adverb",
    "pron": "pronoun",
    "pronoun": "pronoun",
    "prep": "preposition",
    "preposition": "preposition",
    "conj": "conjunction",
    "conjunction": "conjunction",
    "intj": "interjection",
    "interjection": "interjection",
    "num": "numeral",
    "numeral": "numeral",
    "det": "determiner",
    "determiner": "determiner",
    "phrase": "phrase",
    "name": "proper noun",
    "proper noun": "proper noun",
    "postp": "postposition",
    "postposition": "postposition",
    "prefix": "prefix",
    "suffix": "suffix",
    "proverb": "proverb",
    "symbol": "symbol",
}

LABEL_MAP = {
    "masculine": "masc.",
    "feminine": "fem.",
    "colloquial": "colloquial",
    "informal": "informal",
    "slang": "slang",
    "vulgar": "vulgar",
    "archaic": "archaic",
    "rare": "rare",
    "formal": "formal",
    "poetic": "poetic",
    "figuratively": "figurative",
    "figurative": "figurative",
    "transitive": "trans.",
    "intransitive": "intrans.",
    "medicine": "medicine",
    "law": "law",
    "religion": "religion",
    "cooking": "cooking",
    "computing": "computing",
    "technology": "technology",
    "economics": "economics",
    "politics": "politics",
    "agriculture": "agriculture",
    "botany": "botany",
    "zoology": "zoology",
    "chemistry": "chemistry",
    "physics": "physics",
    "mathematics": "mathematics",
    "linguistics": "linguistics",
    "historical": "historical",
    "obsolete": "obsolete",
    "derogatory": "derogatory",
    "offensive": "offensive",
    "euphemistic": "euphemism",
    "idiomatic": "idiomatic",
    "by-personal-gender": None,
    "error-unrecognized-form": None,
    "table-tags": None,
    "inflection-template": None,
    "romanization": None,
    "alternative": None,
}

ACADEMY_DOMAINS = {
    "Ag": ("agriculture", "agriculture"),
    "An": ("science", "animal science"),
    "Bc": ("science", "biochemistry"),
    "Bt": ("science", "biology"),
    "Ch": ("science", "chemistry"),
    "Em": ("technology", "engineering"),
    "Gg": ("nature", "geography"),
    "Gl": ("nature", "geology"),
    "Ma": ("science", "mathematics"),
    "Me": ("health", "medicine"),
    "Nu": ("food", "nutrition"),
    "Py": ("science", "physics"),
    "St": ("science", "statistics"),
    "Zo": ("science", "zoology"),
}

CATEGORY_KEYWORDS = {
    "health": [
        "disease", "medicine", "medical", "doctor", "hospital", "health",
        "patient", "nurse", "vaccine", "virus", "surgery", "blood", "body",
        "anatomy", "pregnancy", "birth", "death", "therapy", "drug",
    ],
    "technology": [
        "computer", "software", "hardware", "internet", "website", "web",
        "data", "digital", "network", "phone", "telephone", "algorithm",
        "robot", "online", "offline", "download", "upload", "email",
        "password", "account", "screen", "keyboard", "camera", "video",
        "social media", "app", "application", "technology", "machine",
    ],
    "business": [
        "money", "bank", "price", "market", "business", "trade", "economy",
        "econom", "finance", "financial", "tax", "budget", "loan", "credit",
        "salary", "income", "expense", "profit", "loss", "debt", "invest",
        "capital", "account", "payment", "contract", "rent", "savings",
        "interest", "inflation", "share", "stock", "company",
    ],
    "law": [
        "law", "legal", "court", "judge", "justice", "lawyer", "rights",
        "crime", "police", "prison", "witness", "evidence", "verdict",
        "appeal", "compensation", "punishment", "citizen", "citizenship",
        "constitution", "parliament", "election", "government", "minister",
    ],
    "education": [
        "school", "student", "teacher", "education", "learn", "study",
        "book", "university", "college", "exam", "degree", "read", "write",
        "lesson", "knowledge", "library", "research", "science",
    ],
    "food": [
        "food", "eat", "drink", "coffee", "water", "meal", "cook", "cooking",
        "bread", "meat", "milk", "fruit", "vegetable", "spice", "hunger",
        "thirst", "restaurant", "kitchen", "sweet", "delicious", "injera",
    ],
    "nature": [
        "nature", "water", "river", "lake", "mountain", "forest", "rain",
        "sun", "moon", "sky", "earth", "land", "animal", "plant", "tree",
        "flower", "sea", "desert", "weather", "climate", "air", "fire",
    ],
    "agriculture": [
        "farm", "farmer", "agriculture", "crop", "seed", "soil", "harvest",
        "irrigation", "fertilizer", "livestock", "plough", "grain", "teff",
    ],
    "travel": [
        "travel", "road", "car", "bus", "train", "airplane", "plane",
        "journey", "trip", "hotel", "market", "map", "address", "ticket",
        "passport", "visa", "bridge", "port", "airport", "taxi", "place",
    ],
    "family": [
        "mother", "father", "child", "family", "friend", "brother", "sister",
        "husband", "wife", "parent", "son", "daughter", "baby", "relative",
    ],
    "emotions": [
        "love", "hope", "happiness", "sadness", "fear", "anger", "feeling",
        "emotion", "joy", "sorrow", "worry", "courage", "peaceful",
    ],
    "time": [
        "time", "day", "night", "morning", "afternoon", "evening", "today",
        "tomorrow", "yesterday", "week", "month", "year", "hour", "minute",
        "second", "clock", "calendar", "season",
    ],
    "body": [
        "head", "eye", "ear", "mouth", "hand", "arm", "leg", "foot", "heart",
        "brain", "blood", "bone", "skin", "tooth", "hair", "stomach",
        "intestine", "body", "face",
    ],
    "language": [
        "language", "word", "grammar", "verb", "noun", "speak", "voice",
        "translate", "dictionary", "mean", "letter", "alphabet", "sentence",
    ],
    "culture": [
        "holiday", "festival", "religion", "church", "mosque", "prayer",
        "fast", "ceremony", "culture", "tradition", "music", "song", "poem",
        "art", "film", "history", "story", "dance", "wedding", "funeral",
    ],
    "media": [
        "news", "newspaper", "journalist", "report", "radio", "television",
        "media", "broadcast", "interview", "magazine", "photo", "video",
    ],
    "sports": [
        "sport", "football", "soccer", "ball", "game", "team", "coach",
        "goal", "match", "competition", "champion", "stadium", "run", "race",
    ],
    "greetings": [
        "hello", "goodbye", "welcome", "please", "thank", "sorry", "yes",
        "no", "morning greeting", "farewell", "how are you",
    ],
}

SIMPLE_VOWEL = {"AA": "a", "EE": "e", "OA": "oa", "E": "", "U": "u", "I": "i", "A": "e", "O": "o"}
CONSONANT = {
    "L": "l",
    "M": "m",
    "DD": "d",
    "GG": "g",
    "QH": "q",
    "RY": "r",
    "MY": "m",
    "FY": "f",
    "H": "h", "HH": "h", "SZ": "s", "R": "r", "S": "s", "SH": "sh",
    "Q": "q", "B": "b", "T": "t", "C": "ch", "X": "h", "N": "n",
    "NY": "ny", "K": "k", "KX": "h", "W": "w", "Z": "z", "ZH": "zh",
    "Y": "y", "D": "d", "J": "j", "G": "g", "TH": "t", "CH": "ch",
    "PH": "p", "TS": "ts", "TZ": "ts", "F": "f", "P": "p", "V": "v",
}
VOWEL_ORDER = {"A": "e", "U": "u", "I": "i", "AA": "a", "EE": "e", "E": "", "O": "o"}


def transliterate(headword: str) -> str:
    """A readable Zemen Latin romanisation (not IPA).

    Consonants use familiar digraphs; first order is written e, sixth order is
    unwritten. It is intentionally simple for search and display.
    """
    out: list[str] = []
    for ch in headword:
        if not GEEZ_RE.match(ch):
            if ch in (" ", "-", "፣", "፤"):
                out.append(ch)
            continue
        name = unicodedata.name(ch, "")
        if not name.startswith("ETHIOPIC SYLLABLE "):
            continue
        rest = name[len("ETHIOPIC SYLLABLE "):].strip()
        if rest.startswith("GLOTTAL"):
            order = rest.replace("GLOTTAL ", "")
            out.append("a" if order in ("A", "AA") else VOWEL_ORDER.get(order, "e"))
            continue
        if rest.startswith("PHARYNGEAL"):
            order = rest.replace("PHARYNGEAL ", "")
            out.append("a" if order in ("A", "AA") else VOWEL_ORDER.get(order, "e"))
            continue
        vowel = None
        for suffix in ("AA", "EE", "OA", "E", "U", "I", "A", "O"):
            if rest.endswith(suffix):
                vowel = SIMPLE_VOWEL[suffix]
                base = rest[: -len(suffix)]
                break
        if vowel is None:
            continue
        labial = base.endswith("W") and len(base) > 1
        if labial:
            base = base[:-1]
        cons = CONSONANT.get(base, "")
        out.append(cons + ("w" if labial else "") + vowel)
    text = "".join(out)
    text = re.sub(r"([bcdfghjklmnpqrstvwxyz]{3,})", lambda m: m.group(1), text)
    # Make sure a purely consonantal result is still pronounceable in Latin.
    if text and not re.search(r"[aeiouə]", text):
        text = re.sub(r"([bcdfghjklmnpqrstvwxyz])", r"\1e", text)
        text = text[:-1] if len(text) > 2 else text
    return text


# Misspellings found in imported glosses, each checked in context before being
# corrected. Only unambiguous cases belong here: real technical terms and
# variant spellings must be left alone.
GLOSS_TYPOS = {
    "aboyt": "about",
    "absstain": "abstain",
    "annualar": "annular",
    "astoid": "mastoid",
    "butress": "buttress",
    "calory": "calorie",
    "communte": "commute",
    "conseve": "conserve",
    "consipiracy": "conspiracy",
    "convertor": "converter",
    "cyclie": "cycle",
    "dampint": "damping",
    "deferense": "deferens",
    "deviaion": "deviation",
    "diphteria": "diphtheria",
    "docment": "document",
    "dominat": "dominate",
    "dosfigure": "disfigure",
    "faceed": "faced",
    "frustrum": "frustum",
    "furture": "future",
    "gurantor": "guarantor",
    "heares": "hears",
    "heoght": "height",
    "hieraechy": "hierarchy",
    "impasively": "impassively",
    "informaition": "information",
    "insufficeient": "insufficient",
    "intramascular": "intramuscular",
    "involuntrary": "involuntary",
    "jeard": "heard",
    "magnetoshphere": "magnetosphere",
    "magnitic": "magnetic",
    "medicatine": "medication",
    "membrance": "membrane",
    "mishief": "mischief",
    "nebulos": "nebulous",
    "palpabe": "palpable",
    "peristalisis": "peristalsis",
    "perprtual": "perpetual",
    "persistant": "persistent",
    "petiton": "petition",
    "philanthrophy": "philanthropy",
    "placaed": "placard",
    "portait": "portrait",
    "postion": "position",
    "pregnat": "pregnant",
    "prepration": "preparation",
    "profivciency": "proficiency",
    "progestrone": "progesterone",
    "properiety": "propriety",
    "proscrible": "proscribe",
    "ptognosis": "prognosis",
    "quiecent": "quiescent",
    "randdom": "random",
    "reascal": "rascal",
    "reazy": "crazy",
    "refactory": "refractory",
    "refinament": "refinement",
    "replice": "replace",
    "reprodducation": "reproduction",
    "repughant": "repugnant",
    "reservtion": "reservation",
    "resrvoir": "reservoir",
    "ridiculons": "ridiculous",
    "rovolt": "revolt",
    "scrupless": "scruples",
    "silhoutte": "silhouette",
    "simpy": "simply",
    "sngly": "singly",
    "ssear": "sear",
    "staus": "status",
    "suseptibility": "susceptibility",
    "swich": "switch",
    "sytem": "system",
    "temtation": "temptation",
    "thermoionic": "thermionic",
    "thraash": "thrash",
    "thuder": "thunder",
    "trachery": "treachery",
    "tracverse": "traverse",
    "transecend": "transcend",
    "treatement": "treatment",
    "tribte": "tribute",
    "trith": "truth",
    "trival": "trivial",
    "umblical": "umbilical",
    "umblicus": "umbilicus",
    "unbelivable": "unbelievable",
    "underburush": "underbrush",
    "univrsal": "universal",
    "unlleavened": "unleavened",
    "unreasonale": "unreasonable",
    "vaccum": "vacuum",
    "verical": "vertical",
    "vibraton": "vibration",
    "weterlies": "westerlies",
    "worong": "wrong",
    "wrethch": "wretch",
    "wrink": "wrinkled",
}

GLOSS_PHRASES = {
    "thresh hold": "threshold",
    "flash ligh": "flashlight",
    "future less": "futureless",
    "super position": "superposition",
}

TYPO_RE = re.compile(r"\b(" + "|".join(sorted(GLOSS_TYPOS, key=len, reverse=True)) + r")\b", re.IGNORECASE)

# Afaan Oromoo editorial translations for core curated words. No Oromo corpus
# is bundled with the project, so this is deliberately limited to common,
# high-confidence vocabulary. Keys are (headword -> exact English sense).
OROMO_TRANSLATIONS: dict[str, dict[str, str]] = {
    "ሰላም": {"hello; hi": "akkam", "peace": "nagaa"},
    "መጣ": {"to come": "dhufa"},
    "ሄደ": {"to go": "deema"},
    "ጠጣ": {"to drink": "dhuga"},
    "በላ": {"to eat": "nyaata"},
    "ቤት": {"house; home": "mana"},
    "አዎ": {"yes": "eeyyee"},
    "እንዴት": {"how": "akkamitti"},
    "ስራ": {"work; job": "hojii"},
    "እሺ": {"okay; all right; yes": "tola"},
    "ምን": {"what": "maal"},
    "ነገ": {"tomorrow": "boru"},
    "ዛሬ": {"today": "har'a"},
    "ትናንት": {"yesterday": "kaleessa"},
    "ጊዜ": {"time": "yeroo"},
    "ውሃ": {"water": "bishaan"},
    "ስልክ": {"telephone; phone": "bilbila"},
    "አማርኛ": {"Amharic (language)": "Amaariffa"},
    "መንገድ": {"road; way; route": "karaa"},
    "መጽሐፍ": {"book": "kitaaba"},
    "ጻፈ": {"to write": "barreessa"},
    "አነበበ": {"to read": "dubbisa"},
    "ተናገረ": {"to speak; to talk": "dubbata"},
    "ተማረ": {"to learn; to study": "barata"},
    "አስተማረ": {"to teach; to instruct": "barsiisa"},
    "ፈለገ": {"to want; to look for": "barbaada"},
    "ሰራ": {"to make; to do; to work": "hojjeta"},
    "አመሰገነ": {"to thank": "galateeffata"},
    "ትልቅ": {"big; large; great": "guddaa"},
    "ችግር": {"problem; difficulty; trouble": "rakkoo"},
    "አባት": {"father": "abbaa"},
    "የት": {"where": "eessa"},
    "ደስታ": {"happiness; joy; delight": "gammachuu"},
    "ሀሳብ": {"idea; thought; opinion": "yaada"},
    "ብዙ": {"many; much; a lot": "baay'ee"},
    "ተማሪ": {"student": "barataa"},
    "አስተማሪ": {"teacher": "barsiisaa"},
    "እኛ": {"we; us": "nuti"},
    "ጥያቄ": {"question; request; inquiry": "gaaffii"},
    "ቃል": {"word": "jecha"},
    "እውነት": {"truth; reality": "dhugaa"},
    "ደህና ሁን": {"goodbye; stay well (to a man)": "nagaatti"},
    "መረጃ": {"information; data": "odeeffannoo"},
    "ቋንቋ": {"language": "afaan"},
    "ተስፋ": {"hope; expectation": "abdii"},
    "ትንሽ": {"small; little": "xiqqaa"},
    "እባክህ": {"please (to a man)": "maaloo"},
    "እንኳን ደህና መጣህ": {"welcome (to a man)": "baga nagaan dhufte"},
    "ይቅርታ": {"sorry; forgiveness; excuse me": "dhiifama"},
    "መቼ": {"when": "yoom"},
    "እነሱ": {"they; them": "isaan"},
    "ቀላል": {"easy; simple": "salphaa"},
    "ከባድ": {"difficult; hard": "rakkisaa"},
    "ጥቂት": {"few; little; a bit": "muraasa"},
    "ውድ": {"expensive; dear": "qaali'aa"},
    "ፈጣን": {"fast; quick": "saffisaa"},
    "ሙቅ": {"hot (to the touch); warm": "ho'aa"},
    "ቀዝቃዛ": {"cold; cool": "qorraa"},
    "ቆንጆ": {"beautiful; pretty; handsome": "bareedaa"},
    "ስህተት": {"error; mistake": "dogoggora"},
    "ስኬት": {"success; achievement": "milkaa'ina"},
    "ውድቀት": {"failure; collapse": "kufaatii"},
    "ለውጥ": {"change; transformation": "jijjiirama"},
    "እድገት": {"growth; progress; development": "guddina"},
    "ፍትህ": {"justice": "haqa"},
    "መልስ": {"answer; response": "deebii"},
    "መልእክት": {"message": "ergaa"},
    "ስሜት": {"feeling; emotion; sense": "miira"},
    "ጓደኛ": {"friend": "hiriyaa"},
    "ጥሩ": {"good; fine; nice": "gaarii"},
    "መጥፎ": {"bad; evil": "badaa"},
    "ችሎታ": {"ability; skill; capacity": "dandeettii"},
    "አሮጌ": {"old (of things); worn": "moofaa"},
    "ታሪክ": {"history": "seenaa", "story": "seenaa"},
    "አዲስ": {"new; fresh": "haaraa"},
    "ገንዘብ": {"money": "maallaqa", "currency": "maallaqa"},
    "ፍቅር": {"love": "jaalala"},
    "ገበያ": {"market; marketplace": "gabaa"},
    "ቡና": {"coffee": "buna"},
    "ትምህርት": {"education; learning": "barnoota"},
    "እናት": {"mother": "haadha"},
    "ልጅ": {"child": "daa'ima"},
    "ትምህርት ቤት": {"school": "mana barumsaa"},
    "አመሰግናለሁ": {"thank you; I thank you": "galatoomi"},
    "ቤተሰብ": {"family": "maatii"},
    "ማን": {"who": "eenyu"},
    "ምግብ": {"food": "nyaata", "meal": "nyaata"},
    "አንተ": {"you (singular, to a man)": "ati"},
    "አንቺ": {"you (singular, to a woman)": "atii"},
    "እናንተ": {"you (plural)": "isin"},
    "እኔ": {"I; me": "ani"},
    "ማህበራዊ ሚዲያ": {"social media": "miidiyaa hawaasaa"},
    "ኢንተርኔት": {"internet": "inteernetii"},
    "ኮምፒውተር": {"computer": "kompiitara"},
    "ፎቶ": {"photo; photograph": "suuraa"},
    "ቪዲዮ": {"video": "viidiyoo"},
    "ፕሮግራም": {"program; programme": "sagantaa"},
    "መለያ": {"account; identifier; username": "herrega"},
    "ስክሪን": {"screen": "agarsiisa"},
    "ኢሜይል": {"email": "imeelii"},
    "ማስታወሻ": {"note; reminder; memo": "yaadannoo"},
    "ማሳያ": {"display; screen; monitor": "agarsiisa"},
    "ዲጂታል": {"digital": "dijitaala"},
    "ሊንክ": {"link (computing)": "liinkii"},
    "ባትሪ": {"battery": "baatirii"},
    "ዳታ": {"data": "daataa"},
    "ድረ-ገጽ": {"website; web page": "weebsaayitii"},
    "መተግበሪያ": {"application; app (software)": "appilikeeshinii"},
    "የይለፍ ቃል": {"password": "jecha icciitii"},
    "ተንቀሳቃሽ ስልክ": {"mobile phone; cell phone": "bilbila socho'aa"},
    "ስማርት ስልክ": {"smartphone": "bilbila ismaartii"},
}


def fix_typos(text: str) -> str:
    for wrong, right in GLOSS_PHRASES.items():
        text = re.sub(re.escape(wrong), right, text, flags=re.IGNORECASE)

    def repl(match: re.Match) -> str:
        word = match.group(0)
        fixed = GLOSS_TYPOS[word.lower()]
        return fixed[0].upper() + fixed[1:] if word[0].isupper() else fixed

    return TYPO_RE.sub(repl, text)


def clean_text(value: str | None, limit: int = 400) -> str:
    if not value:
        return ""
    text = value.replace("_", " ")
    text = TEMPLATE_RE.sub("", text)
    text = BRACKET_RE.sub("", text)
    text = URL_RE.sub("", text)
    text = text.replace("(by surface analysis,", "(")
    text = text.replace("[Term?]", "")
    text = text.replace("  ", " ")
    text = WS_RE.sub(" ", text).strip(" ;,.")
    text = fix_typos(text)
    return text[:limit].strip()


def clean_headword(value: str) -> str:
    text = value.replace("_", " ").replace("\u00a0", " ").replace("\u200b", "")
    text = WS_RE.sub(" ", text).strip()
    if not text or not GEEZ_RE.search(text):
        return ""
    if LATIN_RE.search(text):
        return ""
    if any(x in text for x in ("<", ">", "{", "}", "http", "=", "|")):
        return ""
    # Remove parentheses and their contents from the headword itself.
    text = PAREN_RE.sub(" ", text)
    text = text.strip(" \t፣፤፥፦:;,.?!-")
    if not text or len(text) > 80:
        return ""
    if len(text.split()) > 9:
        return ""
    if not re.search(r"[\u1200-\u137F]", text):
        return ""
    return WS_RE.sub(" ", text)


def clean_gloss(value: str) -> str:
    text = clean_text(value, limit=300)
    text = text.replace("To ", "to ") if text.startswith("To ") else text
    return text.strip(" .,;:")


def infer_category(english: str, pos: str = "") -> str:
    low = english.lower()
    if pos == "proper noun":
        return "culture"
    for cat, words in CATEGORY_KEYWORDS.items():
        for w in words:
            if re.search(r"(?<![a-z])" + re.escape(w) + r"(?![a-z])", low):
                return cat
    return "everyday"


def labels_from_tags(tags: Iterable[str] | None) -> list[str]:
    result: list[str] = []
    for tag in tags or []:
        mapped = LABEL_MAP.get(tag, None)
        if mapped and mapped not in result:
            result.append(mapped)
    return result


def clean_examples(senses: list[dict]) -> list[dict]:
    examples: list[dict] = []
    for sense in senses:
        for ex in sense.get("examples", [])[:3]:
            am = clean_text(ex.get("text"), 240)
            en = clean_text(ex.get("english"), 300)
            if am and en and GEEZ_RE.search(am) and "\n" not in am and len(am) <= 220:
                examples.append({"am": am, "en": en})
    return examples[:3]


def new_entry(am: str) -> dict:
    return {
        "am": am,
        "senses": [],
        "labels": [],
        "variants": [],
        "forms": [],
        "idioms": [],
        "derived": [],
        "seeAlso": [],
        "sources": [],
        "category": "everyday",
        "frequency": 0,
        "curated": False,
        "note": "",
        "etymology": "",
        "ipa": "",
        "tr": transliterate(am),
    }


def add_sense(entry: dict, en: str, pos: str, priority: int, source: str,
              labels: list[str] | None = None, gloss: str = "",
              examples: list[dict] | None = None, order: int | None = None,
              translations: dict[str, str] | None = None) -> None:
    en = clean_gloss(en)
    if not en or len(en) > 300:
        return
    norm = re.sub(r"[^a-z0-9 ]", "", en.lower())
    for sense in entry["senses"]:
        if sense["pos"] == pos and re.sub(r"[^a-z0-9 ]", "", sense["en"].lower()) == norm:
            for x in examples or []:
                if x not in sense.get("examples", []):
                    sense.setdefault("examples", []).append(x)
            for lab in labels or []:
                if lab not in sense.setdefault("labels", []):
                    sense["labels"].append(lab)
            for code, value in (translations or {}).items():
                if value:
                    sense.setdefault("translations", {}).setdefault(code, value)
            return
    sense = {
        "en": en,
        "pos": pos,
        "labels": labels or [],
        "gloss": clean_text(gloss, 300),
        "examples": examples or [],
        "src": source,
        "_priority": priority,
        "_order": len(entry["senses"]) if order is None else order,
    }
    clean_translations = {k: v for k, v in (translations or {}).items() if v}
    if clean_translations:
        sense["translations"] = clean_translations
    entry["senses"].append(sense)


def add_source(entry: dict, name: str) -> None:
    if name not in entry["sources"]:
        entry["sources"].append(name)


def load_curated(entries: dict[str, dict]) -> None:
    files = sorted((ROOT / "tools").glob("curated_*.json"))
    for path in files:
        data = json.loads(path.read_text(encoding="utf-8"))
        for item in data.get("entries", []):
            am = clean_headword(item.get("am", ""))
            if not am:
                print(f"!! invalid curated headword in {path.name}: {item.get('am')!r}")
                continue
            entry = entries.setdefault(am, new_entry(am))
            entry["curated"] = True
            entry["frequency"] = max(entry["frequency"], int(item.get("frequency", 700)))
            if item.get("tr"):
                entry["tr"] = item["tr"].strip()
            if item.get("category"):
                entry["category"] = item["category"]
            for lab in item.get("labels", []):
                if lab not in entry["labels"]:
                    entry["labels"].append(lab)
            for field in ("note", "etymology", "ipa"):
                if item.get(field):
                    entry[field] = clean_text(item[field], 600)
            for field in ("variants", "forms", "derived", "seeAlso"):
                for value in item.get(field, []):
                    value = clean_headword(value) or value.strip()
                    if value and value not in entry[field]:
                        entry[field].append(value)
            for idiom in item.get("idioms", []):
                if idiom not in entry["idioms"]:
                    entry["idioms"].append(idiom)
            for sense in item.get("senses", []) or []:
                add_sense(
                    entry,
                    sense.get("en", ""),
                    POS_MAP.get(sense.get("pos", ""), "phrase"),
                    100,
                    "Zemen Editorial",
                    labels=sense.get("labels", []),
                    gloss=sense.get("gloss", ""),
                    examples=sense.get("examples", []),
                    translations=sense.get("translations"),
                )
            add_source(entry, "Zemen Editorial")
            entry["_category_locked"] = True


def load_wiktionary(entries: dict[str, dict]) -> None:
    path = SOURCES / "amharic.jsonl"
    if not path.exists():
        return
    with path.open(encoding="utf-8") as fh:
        for line in fh:
            try:
                row = json.loads(line)
            except json.JSONDecodeError:
                continue
            am = clean_headword(row.get("word", ""))
            if not am:
                continue
            pos = POS_MAP.get(row.get("pos", ""), "phrase")
            entry = entries.setdefault(am, new_entry(am))
            add_source(entry, "Wiktionary")
            if not entry["ipa"]:
                for sound in row.get("sounds", []):
                    ipa = sound.get("ipa")
                    if ipa and len(ipa) < 80:
                        entry["ipa"] = ipa
                        break
            if not entry["etymology"]:
                etymology = clean_text(row.get("etymology_text"), 500)
                if etymology:
                    entry["etymology"] = etymology
            for sense in row.get("senses", []):
                glosses = sense.get("glosses") or []
                en = "; ".join(g for g in glosses if g)
                if not en:
                    en = sense.get("raw_glosses", [""])[0] if sense.get("raw_glosses") else ""
                labels = labels_from_tags(sense.get("tags"))
                add_sense(
                    entry, en, pos, 70, "Wiktionary",
                    labels=labels,
                    examples=clean_examples([sense]),
                )
                entry["frequency"] = max(entry["frequency"], 400 if pos not in ("proper noun", "symbol") else 120)
            forms = entry["forms"]
            for form in row.get("forms", [])[:80]:
                word = clean_headword(form.get("form", ""))
                tags = form.get("tags", [])
                if not word or "table-tags" in tags or "inflection-template" in tags:
                    continue
                if word not in forms:
                    forms.append(word)
                if "alternative" in tags and word not in entry["variants"]:
                    entry["variants"].append(word)
                if len(forms) >= 40:
                    break
            if pos == "proper noun" and entry["category"] == "everyday":
                entry["category"] = "culture"
            if pos in ("prefix", "suffix", "symbol", "character"):
                entry["frequency"] = max(entry["frequency"], 40)


def load_academy(entries: dict[str, dict]) -> None:
    path = SOURCES / "academy.txt"
    if not path.exists():
        return
    rows = 0
    for line in path.read_text(encoding="utf-8-sig").splitlines():
        parts = line.split("\t")
        if len(parts) < 3:
            continue
        english, symbol, amharic = parts[0].strip(), parts[1].strip(), parts[2].strip()
        if english.lower() == "english":
            continue
        am = clean_headword(amharic)
        if not am or not english:
            continue
        entry = entries.setdefault(am, new_entry(am))
        add_source(entry, "Academy of Ethiopian Languages (CC0)")
        category, domain = ACADEMY_DOMAINS.get(symbol.strip(), ("science", "science & technology"))
        if entry["category"] == "everyday" and not entry.get("_category_locked"):
            entry["category"] = category
        add_sense(
            entry, english, "technical term", 30,
            "Academy of Ethiopian Languages (CC0)",
            labels=[domain, "technical"],
        )
        entry["frequency"] = max(entry["frequency"], 50)
        rows += 1
        if rows > 60000:
            break


def load_ate(entries: dict[str, dict]) -> None:
    path = SOURCES / "amharic_tigrinya_english.txt"
    if not path.exists():
        return
    for line in path.read_text(encoding="utf-8-sig").splitlines():
        parts = line.split("\t")
        if len(parts) < 4:
            continue
        english, pos_raw, tigrinya_raw, amharic = parts[0].strip(), parts[1].strip(), parts[2].strip(), parts[3].strip()
        if not english or not amharic or english in ("እንግሊዘኛ", "English"):
            continue
        tigrinya = WS_RE.sub(" ", tigrinya_raw).strip(" ;,.")
        translations = {"ti": tigrinya} if tigrinya and GEEZ_RE.search(tigrinya) else None
        pos = POS_MAP.get(pos_raw.split(".")[0].strip(), "phrase")
        candidates = re.split(r"[፣,/]", amharic)
        for candidate in candidates:
            am = clean_headword(candidate)
            if not am:
                continue
            if len(am) > 60 or len(am.split()) > 6:
                continue
            entry = entries.setdefault(am, new_entry(am))
            add_source(entry, "Admas Amharic–Tigrinya–English (CC0)")
            add_sense(
                entry, english, pos, 20,
                "Admas Amharic–Tigrinya–English (CC0)",
                labels=["colloquial"] if pos_raw in ("in.ar", "iv") else [],
                translations=translations,
            )
            entry["frequency"] = max(entry["frequency"], 30)
            if entry["category"] == "everyday" and not entry.get("_category_locked"):
                entry["category"] = infer_category(english, pos)


# ---------------------------------------------------------------------------
# Gloss quality pass
#
# Wiktionary occasionally gives a relationship gloss instead of a translation
# ("alternative spelling of ሐምሌ", "plural of ማን"). Those are useful metadata,
# not English meanings, so resolve them to the target headword's real gloss and
# move the relationship into the entry's variants/forms. Admas has a handful of
# rows where the English column actually contains Tigrinya; those senses are
# dropped rather than shown as English. Every remaining gloss must contain
# Latin script and no Ethiopic script.
# ---------------------------------------------------------------------------

GLOSS_REPAIRS = {
    "range (oፈ temperature)": "range (of temperature)",
    "Sp[inneretes": "sphincter",
    "imp[ermeable": "impermeable",
    "chemoautotrop[hism": "chemoautotrophism",
    "germ cell cell)": "germ cell",
    "santim (one one-hundredth of a birr)": "santim (one hundredth of a birr)",
    "tack ful": "tactful",
    "right ful": "rightful",
    "law ful": "lawful",
    "look thight ful": "look thoughtful",
    "satand trial": "stand trial",
    "satand still": "stand still",
    "satand out": "stand out",
}

# Whole-word OCR/typing repairs applied to every gloss. Only unambiguous
# misspellings belong here: the goal is to fix clear errors without touching
# valid rare words, proper names or technical terms.
WORD_REPAIRS = {
    "funcation": "function",
    "characterstic": "characteristic",
    "characterstics": "characteristics",
    "charactersitic": "characteristic",
    "cylinderical": "cylindrical",
    "cholestrol": "cholesterol",
    "solistice": "solstice",
    "soultion": "solution",
    "withdreaw": "withdrew",
    "terrfy": "terrify",
    "treck": "trek",
    "cobustion": "combustion",
    "combusion": "combustion",
    "cytooplsmic": "cytoplasmic",
    "nastry": "nasty",
    "counrt": "court",
    "rtrade": "trade",
    "jigh": "high",
    "rith": "right",
    "tuble": "tumble",
    "satand": "stand",
    "aggglutination": "agglutination",
    "accomodation": "accommodation",
    "adminstrative": "administrative",
    "artifical": "artificial",
    "astigmatisum": "astigmatism",
    "atomosphere": "atmosphere",
    "avarage": "average",
    "bipass": "bypass",
    "beleagure": "beleaguer",
    "begulie": "beguile",
    "catastrophy": "catastrophe",
    "celerbrate": "celebrate",
    "circulaion": "circulation",
    "circumpolary": "circumpolar",
    "classificaiton": "classification",
    "clenliness": "cleanliness",
    "clocwise": "clockwise",
    "coccon": "cocoon",
    "coeffcient": "coefficient",
    "coefficent": "coefficient",
    "coeficients": "coefficients",
    "commerical": "commercial",
    "communtative": "commutative",
    "comparision": "comparison",
    "competetion": "competition",
    "condensor": "condenser",
    "consistant": "consistent",
    "construciton": "construction",
    "continous": "continuous",
    "coorelation": "correlation",
    "coorrelation": "correlation",
    "corrwect": "correct",
    "countinuity": "continuity",
    "creftsman": "craftsman",
    "crrops": "crops",
    "crustalline": "crystalline",
    "cultivtion": "cultivation",
    "cummulative": "cumulative",
    "curerent": "current",
    "danddruff": "dandruff",
    "ddash": "dash",
    "ddivider": "divider",
    "dealyed": "delayed",
    "defination": "definition",
    "dependancy": "dependency",
    "descenant": "descendant",
    "descriminant": "discriminant",
    "determintaion": "determination",
    "differnce": "difference",
    "differnence": "difference",
    "differntiation": "differentiation",
    "dimenstion": "dimension",
    "dinominator": "denominator",
    "discountinuity": "discontinuity",
    "discountinuous": "discontinuous",
    "disintergration": "disintegration",
    "distoration": "distortion",
    "diveded": "divided",
    "divedend": "dividend",
    "drainagge": "drainage",
    "draingage": "drainage",
    "dunamics": "dynamics",
    "dysentry": "dysentery",
    "ealgle": "eagle",
    "efficency": "efficiency",
    "embrodidery": "embroidery",
    "embyo": "embryo",
    "empircal": "empirical",
    "empirieal": "empirical",
    "employement": "employment",
    "enfotce": "enforce",
    "engima": "enigma",
    "enginnering": "engineering",
    "entomolgy": "entomology",
    "enviroment": "environment",
    "equilibrim": "equilibrium",
    "ereditary": "hereditary",
}

WORD_REPAIR_RE = re.compile(
    r"\b(" + "|".join(re.escape(word) for word in sorted(WORD_REPAIRS, key=len, reverse=True)) + r")\b",
    re.IGNORECASE,
)


def fix_word(match: re.Match) -> str:
    correct = WORD_REPAIRS[match.group(0).lower()]
    return correct.capitalize() if match.group(0)[0].isupper() else correct

REF_KIND_RE = re.compile(
    r"^(?P<kind>"
    r"alternative spelling|alternative form|archaic spelling|archaic form|"
    r"rare form|pronunciation spelling|prothetic form|aphetic form|"
    r"enclitic form|plural|abbreviation|verbal noun|instrumental noun|"
    r"infinitive|synonym|feminine|first-person singular|definite oblique|"
    r"third-person singular feminine negative perfect|contraction|causative|"
    r"accusative|ellipsis|French form|2nd person singular polite form|"
    r"formal singular|feminine singular|endearing form|nominative|genitive|"
    r"vocative|imperative|gerund|participle"
    r")\s+of\s+(?P<target>.+?)(?:\s*[;:]\s*(?P<tail>.+))?$",
    re.IGNORECASE,
)
LATIN_WORD_RE = re.compile(r"[A-Za-z]")
GEez_PUNCT_RE = re.compile(r"[\u1361-\u1368\u1369-\u137C]")


def norm_lookup(text: str) -> str:
    text = GEez_PUNCT_RE.sub(" ", text)
    return re.sub(r"\s+", " ", text).strip()


def clean_relation_text(value: str) -> str:
    value = value.replace("“", '"').replace("”", '"').replace("’", "'")
    value = re.sub(r"\s*\([a-zA-Zəäčḥśṣṭñʾʿ'’ -]*\)", "", value)
    value = GEez_PUNCT_RE.sub(" ", value)
    value = re.sub(r"[\u1200-\u137F]+", " ", value)
    value = re.sub(r"\s+", " ", value).strip(" ;,:.")
    return value


def concrete_meanings(
    entries: dict[str, dict],
    norm_index: dict[str, str],
    target: str,
    seen: set[str] | None = None,
    depth: int = 0,
) -> list[str]:
    if depth > 4:
        return []
    seen = seen or set()
    key = entries.get(target) and target or norm_index.get(norm_lookup(target))
    if not key or key in seen:
        return []
    seen.add(key)
    entry = entries.get(key)
    if not entry:
        return []
    # Only trust editorial and Wiktionary senses when propagating a meaning to a
    # variant/inflection. Bulk aligned glosses are useful on their own entry but
    # are too noisy to copy across headwords.
    trusted = {"Zemen Editorial", "Wiktionary"}
    ordered = sorted(
        entry["senses"],
        key=lambda sense: 0 if sense.get("src") in trusted else 1,
    )
    meanings: list[str] = []
    for sense in ordered:
        en = sense.get("en", "")
        if LATIN_WORD_RE.search(en) and not re.search(r"[\u1200-\u137F]", en):
            if sense.get("src") in trusted and en not in meanings:
                meanings.append(en)
        elif sense.get("src") in trusted:
            match = REF_KIND_RE.match(en)
            if match:
                nested_target = re.split(r"\s+\(", match.group("target"))[0].strip()
                for value in concrete_meanings(entries, norm_index, nested_target, seen.copy(), depth + 1):
                    if value not in meanings:
                        meanings.append(value)
        if len(meanings) >= 2:
            break
    return meanings[:2]


def resolve_gloss(entries: dict[str, dict], norm_index: dict[str, str], entry: dict, sense: dict) -> str:
    raw = sense.get("en", "").strip()
    en = GLOSS_REPAIRS.get(raw, raw)
    en = WORD_REPAIR_RE.sub(fix_word, en)
    # Fix Acamedy OCR leftovers such as "imp[ermeable" and "cell cell)".
    en = en.replace("[", "").replace("]", "")
    en = re.sub(r"\b(\w+)\s+\1\b", r"\1", en, flags=re.IGNORECASE)
    en = re.sub(r"\s+", " ", en).strip()

    if not re.search(r"[\u1200-\u137F]", en):
        return en
    if not LATIN_WORD_RE.search(en):
        return ""

    # Names of letters are legitimate glosses but should not print Ethiopic.
    letter_name = re.search(
        r"(?:The )?[Nn]ame of the (?:Ge['’]ez )?letter\s+[^\s,]+,\s*transliterated as\s+(.+)$",
        en,
    )
    if letter_name:
        return f"name of the Ethiopic letter {letter_name.group(1).strip()}"
    if re.search(r"[Nn]ame of the letter\s+\S+\s+in the Amharic alphabet", en):
        return "name of an Ethiopic letter"

    # Punctuation entries: describe the mark, not the glyph.
    en = re.sub(r"\((?:either )?(?:the )?Ge['’]ez\s+[^)]*\)", "(Ethiopic punctuation)", en)
    en = re.sub(r"\s*;\s*variant of\s+.*$", "", en)
    en = re.sub(r"\s*;\s*alternative (?:form|spelling) of\s+.*$", "", en)

    # Keep any real English before an abbreviation reference.
    prefix = re.match(r"^(.+?);\s*abbreviation of\s+.*$", en)
    if prefix and LATIN_WORD_RE.search(prefix.group(1)):
        return prefix.group(1).strip()

    match = REF_KIND_RE.match(en)
    if match:
        kind = match.group("kind").lower()
        target = re.split(r"\s+\(", match.group("target"))[0].strip(" \t፣፤፥፦:;,.?!-")
        tail = (match.group("tail") or "").strip()
        # A tail after the reference is usually the precise contextual meaning
        # ("departure", "who?", "September").
        if tail:
            quoted = re.findall(r'[“"]([^”"]+)[”"]', tail)
            for value in quoted:
                if LATIN_WORD_RE.search(value) and not re.search(r"[\u1200-\u137F]", value):
                    return clean_relation_text(value)
            tail_clean = clean_relation_text(tail)
            if LATIN_WORD_RE.search(tail_clean):
                return tail_clean
        meanings = concrete_meanings(entries, norm_index, target)
        if meanings:
            return "; ".join(meanings)
        if "female" in en.lower() or "feminine" in kind:
            return "feminine form"
        if kind in ("alternative spelling", "alternative form", "archaic spelling", "archaic form", "rare form", "prothetic form", "aphetic form"):
            return ""
        return ""

    # Last resort: keep quoted or parenthesised English, otherwise drop.
    quoted = re.findall(r'[“"]([^”"]+)[”"]', en)
    for value in quoted:
        if LATIN_WORD_RE.search(value) and not re.search(r"[\u1200-\u137F]", value):
            return clean_relation_text(value)
    leftovers = re.sub(
        r"^(?:alternative|archaic|rare|pronunciation|prothetic|aphetic|enclitic)\s+(?:spelling|form)\s+of\s+",
        "",
        en,
        flags=re.IGNORECASE,
    )
    leftovers = clean_relation_text(leftovers)
    if LATIN_WORD_RE.search(leftovers) and len(leftovers.split()) >= 2:
        return leftovers
    return ""


def resolve_all_glosses(entries: dict[str, dict]) -> tuple[int, int]:
    norm_index: dict[str, str] = {}
    for key in entries:
        norm_index.setdefault(norm_lookup(key), key)
    changed = 0
    dropped = 0
    for entry in entries.values():
        kept = []
        for sense in entry["senses"]:
            original = sense.get("en", "")
            resolved = resolve_gloss(entries, norm_index, entry, sense)
            if not resolved or not LATIN_WORD_RE.search(resolved) or re.search(r"[\u1200-\u137F]", resolved):
                dropped += 1
                continue
            if resolved != original:
                changed += 1
                match = REF_KIND_RE.match(original)
                if match and not sense.get("gloss"):
                    sense["gloss"] = match.group("kind").lower()
                sense["en"] = resolved
            kept.append(sense)
        entry["senses"] = kept
    return changed, dropped


def finalize(entries: dict[str, dict]) -> dict:
    resolved, dropped = resolve_all_glosses(entries)
    if resolved or dropped:
        print(f"Gloss quality pass: resolved {resolved}, removed {dropped} non-translation senses")
    out: list[dict] = []
    category_counts: dict[str, int] = {}
    source_counts: dict[str, int] = {}
    sense_total = 0
    for am, entry in entries.items():
        senses = entry["senses"]
        if not senses:
            continue
        senses.sort(key=lambda s: (-s.get("_priority", 0), s.get("_order", 0)))
        # Keep the best eight senses; curated content always wins.
        deduped: list[dict] = []
        seen = set()
        for sense in senses:
            key = (sense["pos"], re.sub(r"[^a-z0-9 ]", "", sense["en"].lower()))
            if key in seen:
                continue
            seen.add(key)
            sense.pop("_priority", None)
            sense.pop("_order", None)
            sense_total += 1
            deduped.append(sense)
            if len(deduped) >= (7 if entry["curated"] else 8):
                break
        if not deduped:
            continue
        if entry["curated"]:
            curated = [s for s in deduped if s.get("src") == "Zemen Editorial"]
            extras = []
            curated_blob = " ; ".join(re.sub(r"[()]", "", s["en"].lower()) for s in curated)
            for sense in deduped:
                if sense.get("src") == "Zemen Editorial":
                    continue
                simple = re.sub(r"[()]", "", sense["en"].lower()).strip()
                if len(simple) >= 3 and simple in curated_blob:
                    continue
                extras.append(sense)
            deduped = curated + extras[:3]
        for sense in deduped:
            om = OROMO_TRANSLATIONS.get(am, {}).get(sense["en"])
            if om:
                sense.setdefault("translations", {})["om"] = om
            if sense.get("translations"):
                sense["translations"] = {k: v for k, v in sense["translations"].items() if v}
            else:
                sense.pop("translations", None)
        entry["senses"] = deduped
        if not entry["tr"]:
            entry["tr"] = transliterate(am)
        entry["variants"] = sorted(set(v for v in entry["variants"] if v and v != am))[:8]
        entry["forms"] = sorted(set(f for f in entry["forms"] if f and f != am))[:40]
        entry["derived"] = sorted(set(entry["derived"]))[:12]
        entry["seeAlso"] = sorted(set(entry["seeAlso"]))[:12]
        labels: list[str] = list(entry["labels"])
        for sense in entry["senses"]:
            for lab in sense.get("labels", []):
                if lab not in labels and len(labels) < 8:
                    labels.append(lab)
        entry["labels"] = labels
        if not entry["category"]:
            entry["category"] = infer_category(entry["senses"][0]["en"], entry["senses"][0]["pos"])
        if not entry["frequency"]:
            entry["frequency"] = 20
        if not entry["sources"]:
            continue
        entry.pop("_category_locked", None)
        entry["id"] = "am_" + hashlib.sha1(am.encode("utf-8")).hexdigest()[:10]
        entry["tr"] = entry["tr"].strip() or transliterate(am)
        entry["am"] = am
        out.append(entry)
        category_counts[entry["category"]] = category_counts.get(entry["category"], 0) + 1
        for source in entry["sources"]:
            source_counts[source] = source_counts.get(source, 0) + 1
    out.sort(key=lambda e: (e["am"], e["senses"][0]["pos"]))
    out.sort(key=lambda e: (-e["frequency"], e["am"]))

    bad_glosses: list[str] = []
    for entry in out:
        for sense in entry["senses"]:
            en = sense.get("en", "")
            if not LATIN_WORD_RE.search(en) or re.search(r"[\u1200-\u137F]", en):
                bad_glosses.append(f'{entry["am"]}: {en}')
            if any(mark in en for mark in ("{{", "}}", "[[", "]]", "http")):
                bad_glosses.append(f'{entry["am"]}: {en}')
    if bad_glosses:
        raise SystemExit("Invalid English glosses remain:\n" + "\n".join(bad_glosses[:20]))

    meta = {
        "schemaVersion": 1,
        "version": "1.0.0",
        "generated": datetime.now(timezone.utc).strftime("%Y-%m-%d"),
        "license": "Dictionary data: CC BY-SA 4.0 and CC0 1.0. See About > Sources.",
        "count": len(out),
        "senseCount": sense_total,
        "categoryCounts": dict(sorted(category_counts.items(), key=lambda x: -x[1])),
        "sourceCounts": dict(sorted(source_counts.items(), key=lambda x: -x[1])),
        "entries": out,
    }
    return meta


def main() -> None:
    entries: dict[str, dict] = {}
    load_curated(entries)
    load_wiktionary(entries)
    load_academy(entries)
    load_ate(entries)
    meta = finalize(entries)
    output = ASSETS / "dictionary.json"
    output.write_text(json.dumps(meta, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    print(f"Wrote {output} ({output.stat().st_size / 1024 / 1024:.2f} MB)")
    print(f"{meta['count']:,} entries, {meta['senseCount']:,} senses")
    print("Categories:", meta["categoryCounts"])
    print("Sources:", meta["sourceCounts"])


if __name__ == "__main__":
    main()

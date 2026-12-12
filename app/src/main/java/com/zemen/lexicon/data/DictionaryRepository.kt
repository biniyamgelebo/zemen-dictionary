package com.zemen.lexicon.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

/**
 * Loads the bundled dictionary once and keeps a compact in-memory index for
 * instant offline lookup. All search paths are deliberately forgiving:
 * homophone folding, prefixes, inflected forms, Latin transliteration,
 * morphological trimming, fuzzy matching, and English reverse lookup.
 */
class DictionaryRepository(private val context: Context) {

    private data class Indexed(
        val entry: Entry,
        val head: String,
        val tr: String,
        val english: String,
        val primaryEnglish: String,
        val exactSenses: String,
        val forms: String,
    )

    @Volatile private var indexed: List<Indexed> = emptyList()
    @Volatile private var entries: List<Entry> = emptyList()
    @Volatile private var byId: Map<String, Entry> = emptyMap()
    @Volatile private var loaded = false

    var totalEntries: Int = 0
        private set
    var totalSenses: Int = 0
        private set
    var generated: String = ""
        private set
    var version: String = ""
        private set
    var categoryCounts: Map<String, Int> = emptyMap()
        private set
    var sourceCounts: Map<String, Int> = emptyMap()
        private set
    private var wordOfDayCache: Pair<Int, Entry>? = null

    fun load() {
        if (loaded) return
        val text = context.assets.open("dictionary.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(text)
        version = root.optString("version", "1.0")
        generated = root.optString("generated", "")
        totalEntries = root.optInt("count", 0)
        totalSenses = root.optInt("senseCount", 0)

        root.optJSONObject("categoryCounts")?.let { obj ->
            categoryCounts = buildMap {
                obj.keys().forEach { key -> put(key, obj.optInt(key)) }
            }
        }
        root.optJSONObject("sourceCounts")?.let { obj ->
            sourceCounts = buildMap {
                obj.keys().forEach { key -> put(key, obj.optInt(key)) }
            }
        }

        val array = root.optJSONArray("entries") ?: JSONArray()
        val parsed = ArrayList<Entry>(array.length())
        val idMap = HashMap<String, Entry>(array.length() * 2)
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val entry = parseEntry(obj)
            if (entry.senses.isEmpty()) continue
            parsed.add(entry)
            idMap[entry.id] = entry
        }
        parsed.sortWith(compareByDescending<Entry> { it.frequency }.thenBy { it.am })
        entries = parsed
        byId = idMap
        indexed = parsed.map { entry ->
            // Notes are editorial explanations, not meanings, so they are not
            // indexed: "use it any time of day" must not make a greeting match "day".
            val english = buildString {
                for (sense in entry.senses) {
                    append(' ').append(sense.en.lowercase(Locale.ROOT))
                    for (label in sense.labels) append(' ').append(label.lowercase(Locale.ROOT))
                }
            }
                // Parenthetical asides like "(to a woman)" are metadata, not meaning.
                .replace(Regex("\\([^)]*\\)"), " ")
                .replace(Regex("[^a-z0-9'\\- ]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            val head = AmharicText.normalizeAmharic(entry.am)
            val forms = buildString {
                for (v in entry.variants) append('|').append(AmharicText.normalizeAmharic(v))
                for (f in entry.forms) append('|').append(AmharicText.normalizeAmharic(f))
                append('|')
            }
            val primaryEnglish = (entry.primary?.en ?: "")
                .lowercase(Locale.ROOT)
                .replace(Regex("\\([^)]*\\)"), " ")
                .replace(Regex("[^a-z0-9'\\- ]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            // Every sense gloss wrapped in delimiters, so an exact-meaning query
            // ("love") can be told apart from a phrase that merely contains it
            // ("love wave").
            val exactSenses = entry.senses.joinToString("|", prefix = "|", postfix = "|") { sense ->
                sense.en.lowercase(Locale.ROOT)
                    .replace(Regex("\\([^)]*\\)"), " ")
                    .replace(Regex("[^a-z0-9'\\- ]"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
            }
            Indexed(
                entry = entry,
                head = head,
                tr = AmharicText.normalizeLatin(entry.tr),
                english = english,
                primaryEnglish = primaryEnglish,
                exactSenses = exactSenses,
                forms = forms,
            )
        }
        loaded = true
    }

    private fun parseEntry(obj: JSONObject): Entry {
        val senses = ArrayList<Sense>()
        obj.optJSONArray("senses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                val examples = ArrayList<Example>()
                s.optJSONArray("examples")?.let { exArr ->
                    for (j in 0 until exArr.length()) {
                        val ex = exArr.optJSONObject(j) ?: continue
                        val am = ex.optString("am")
                        val en = ex.optString("en")
                        if (am.isNotBlank() && en.isNotBlank()) examples.add(Example(am, en))
                    }
                }
                val translations = LinkedHashMap<String, String>()
                s.optJSONObject("translations")?.let { obj ->
                    obj.keys().forEach { code ->
                        val value = obj.optString(code)
                        if (value.isNotBlank()) translations[code] = value
                    }
                }
                senses.add(
                    Sense(
                        en = s.optString("en"),
                        pos = s.optString("pos", "noun"),
                        labels = s.optJSONArray("labels").toStringList(),
                        gloss = s.optString("gloss"),
                        examples = examples,
                        source = s.optString("src"),
                        translations = translations,
                    )
                )
            }
        }
        return Entry(
            id = obj.optString("id"),
            am = obj.optString("am"),
            tr = obj.optString("tr"),
            ipa = obj.optString("ipa"),
            category = obj.optString("category", "everyday"),
            frequency = obj.optInt("frequency", 0),
            featured = obj.optBoolean("featured", false),
            curated = obj.optBoolean("curated", false),
            labels = obj.optJSONArray("labels").toStringList(),
            senses = senses,
            note = obj.optString("note"),
            variants = obj.optJSONArray("variants").toStringList(),
            forms = obj.optJSONArray("forms").toStringList(),
            idioms = obj.optJSONArray("idioms").toStringList(),
            derived = obj.optJSONArray("derived").toStringList(),
            seeAlso = obj.optJSONArray("seeAlso").toStringList(),
            sources = obj.optJSONArray("sources").toStringList(),
            etymology = obj.optString("etymology"),
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val out = ArrayList<String>(length())
        for (i in 0 until length()) {
            val value = optString(i)
            if (value.isNotBlank()) out.add(value)
        }
        return out
    }

    /** A deliberately light English stemmer so "thanks" reaches "thank you" and "running" reaches "run". */
    private fun englishStem(word: String): String = when {
        word.length > 5 && word.endsWith("ing") -> {
            val base = word.dropLast(3)
            if (base.length > 2 && base.last() == base[base.length - 2]) base.dropLast(1) else base
        }
        word.length > 4 && word.endsWith("ed") -> word.dropLast(2)
        word.length > 3 && word.endsWith("s") && !word.endsWith("ss") -> word.dropLast(1)
        else -> word
    }

    /** True when [word] starts a whitespace-delimited token of [text], but not a hyphenated compound like "dog-legged". */
    private fun hasWordPrefix(text: String, word: String): Boolean {
        val hay = " $text "
        val needle = " $word"
        var index = hay.indexOf(needle)
        while (index >= 0) {
            val end = index + needle.length
            if (end >= hay.length || hay[end] != '-') return true
            index = hay.indexOf(needle, index + 1)
        }
        return false
    }

    fun isLoaded(): Boolean = loaded
    fun allEntries(): List<Entry> = entries
    fun entry(id: String?): Entry? = id?.let { byId[it] }
    fun entries(ids: List<String>): List<Entry> = ids.mapNotNull { byId[it] }

    fun search(rawQuery: String, category: String? = null, limit: Int = 60): List<Entry> {
        val query = rawQuery.trim()
        if (query.isEmpty() || !loaded) return emptyList()
        val amharic = AmharicText.isAmharic(query)
        val normalized = if (amharic) {
            AmharicText.normalizeAmharic(query)
        } else {
            AmharicText.normalizeLatin(query)
        }
        if (normalized.isEmpty()) return emptyList()
        val compact = normalized.replace(" ", "")
        val candidates = if (amharic) AmharicText.morphologyCandidates(normalized) else emptyList()
        val fidel = if (!amharic) AmharicText.normalizeAmharic(AmharicText.toFidel(query)) else ""
        val latin = normalized
        val latinCompact = latin.replace(" ", "")
        val words = latin.split(" ").filter { it.isNotBlank() }
        val fuzzyAllowed = normalized.length >= 3
        var fuzzyBudget = 1500

        data class Hit(val entry: Entry, val score: Int)

        val singleWord = words.size == 1
        val hits = ArrayList<Hit>(160)
        for (item in indexed) {
            val entry = item.entry
            if (category != null && entry.category != category) continue
            var score = 0
            if (amharic) {
                when {
                    item.head == normalized -> score = 1000
                    item.head.replace(" ", "") == compact -> score = 990
                    item.forms.contains("|$normalized|") -> score = 900
                    item.head.startsWith(normalized) -> score = 800
                    item.head.replace(" ", "").startsWith(compact) -> score = 790
                    item.head.split(" ").any { it.startsWith(normalized) } -> score = 780
                    candidates.isNotEmpty() && item.head in candidates -> score = 700
                    candidates.any { it.length > 1 && item.head.startsWith(it) } -> score = 680
                    item.head.contains(normalized) -> score = 500
                    item.forms.contains("|$normalized") -> score = 480
                    item.forms.contains(normalized) -> score = 400
                }
                if (score == 0 && fuzzyAllowed && fuzzyBudget > 0 && kotlin.math.abs(item.head.length - normalized.length) <= 2) {
                    fuzzyBudget--
                    val distance = AmharicText.boundedLevenshtein(item.head, normalized, if (normalized.length >= 5) 2 else 1)
                    if (distance == 1) score = 200 else if (distance == 2 && normalized.length >= 5) score = 150
                }
            } else {
                val primary = item.primaryEnglish
                val stem = englishStem(latin)
                when {
                    // A real English meaning outranks a transliteration collision.
                    primary == latin -> score = 1000
                    singleWord && item.exactSenses.contains("|$latin|") -> score = 970
                    item.tr == latin -> score = 960
                    item.tr.replace(" ", "") == latinCompact -> score = 955
                    singleWord && " $primary ".contains(" $latin ") -> score = 930
                    singleWord && (" ${item.english} ".contains(" $latin ") ||
                        (stem != latin && " ${item.english} ".contains(" $stem "))) -> score = 780
                    singleWord && primary.isNotEmpty() && hasWordPrefix(primary, latin) -> score = 740
                    words.size > 1 && item.english.contains(latin) -> score = 700
                    item.tr.startsWith(latin) -> score = 640
                    item.tr.split(' ').any { it.startsWith(latin) } -> score = 620
                    singleWord && hasWordPrefix(item.english, latin) -> score = 600
                    item.english.contains(latin) -> score = 480
                    words.size > 1 && words.all { item.english.contains(it) } -> score = 460
                    fidel.isNotEmpty() && item.head.startsWith(fidel) -> score = 440
                    item.tr.contains(latin) -> score = 400
                }
                if (score == 0 && fuzzyAllowed && fuzzyBudget > 0 && kotlin.math.abs(item.tr.length - latin.length) <= 2) {
                    fuzzyBudget--
                    val distance = AmharicText.boundedLevenshtein(item.tr, latin, if (latin.length >= 6) 2 else 1)
                    if (distance == 1) score = 200 else if (distance == 2 && latin.length >= 6) score = 150
                }
            }
            if (score > 0) {
                if (entry.curated) score += 5
                score += minOf(entry.frequency / 200, 10)
                hits.add(Hit(entry, score))
            }
        }
        val ordered = hits.asSequence()
            .sortedWith(compareByDescending<Hit> { it.score }.thenByDescending { it.entry.frequency }.thenBy { it.entry.am })
            .distinctBy { it.entry.id }
            .toList()
        // Keep only the tier that actually matched. An exact match hides
        // inflections and compounds; a prefix match hides substrings; fuzzy
        // guesses only appear when nothing better exists.
        val best = ordered.firstOrNull()?.score ?: 0
        val cutoff = when {
            // An exact meaning exists: show only exact meanings.
            best >= 1000 -> 965
            best >= 900 -> 760
            best >= 700 -> 680
            best >= 400 -> 350
            else -> 0
        }
        val relevant = if (cutoff == 0) ordered.take(15) else ordered.filter { it.score >= cutoff }
        // Collapse inflected/alternate spellings that are already represented
        // by a higher-ranked entry (e.g. ውሻዎች under ውሻ).
        val kept = ArrayList<Entry>()
        for (hit in relevant) {
            val entry = hit.entry
            val duplicate = kept.any { base ->
                entry.am != base.am && (entry.am in base.forms || entry.am in base.variants)
            }
            if (!duplicate) kept.add(entry)
            if (kept.size >= limit) break
        }
        return kept
    }

    fun categoryEntries(category: String, limit: Int = 80): List<Entry> =
        entries.asSequence().filter { it.category == category }.take(limit).toList()

    fun wordOfDay(): Entry? {
        if (!loaded) return null
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        wordOfDayCache?.let { (cachedDay, entry) -> if (cachedDay == day) return entry }
        val pool = entries.filter { it.curated && it.frequency >= 900 }
            .ifEmpty { entries.filter { it.curated } }
            .ifEmpty { entries.take(100) }
        if (pool.isEmpty()) return null
        val entry = pool[day % pool.size]
        wordOfDayCache = day to entry
        return entry
    }

    fun randomEntries(count: Int): List<Entry> {
        if (!loaded) return emptyList()
        val pool = entries.filter { it.curated && it.hasExamples }
            .ifEmpty { entries.filter { it.curated } }
            .ifEmpty { entries.take(500) }
        return pool.shuffled().take(count)
    }

    fun randomQuiz(): QuizQuestion? {
        if (!loaded) return null
        val pool = entries.filter {
            it.curated && it.primary != null && it.english.isNotBlank() && it.english.length in 2..42
        }
        if (pool.isEmpty()) return null
        val target = pool.random()
        val correctText = target.english
        val distractors = LinkedHashSet<String>()
        val nearby = entries.filter {
            it.id != target.id && it.category == target.category &&
                it.english.isNotBlank() && it.english.length in 2..42 && it.english != correctText
        }.shuffled()
        for (candidate in nearby) {
            distractors.add(candidate.english)
            if (distractors.size >= 3) break
        }
        if (distractors.size < 3) {
            for (candidate in pool.shuffled()) {
                if (candidate.id == target.id) continue
                if (candidate.english == correctText) continue
                distractors.add(candidate.english)
                if (distractors.size >= 3) break
            }
        }
        val options = (distractors + correctText).shuffled()
        return QuizQuestion(target, options, options.indexOf(correctText))
    }

    fun categories(): List<CategoryInfo> {
        val definitions = listOf(
            Triple("technology", "Technology", "ቴክኖሎጂ"),
            Triple("health", "Health", "ጤና"),
            Triple("business", "Business", "ንግድ"),
            Triple("culture", "Culture", "ባህል"),
            Triple("nature", "Nature", "ተፈጥሮ"),
            Triple("food", "Food", "ምግብ"),
            Triple("education", "Education", "ትምህርት"),
            Triple("travel", "Travel", "ጉዞ"),
            Triple("law", "Law", "ሕግ"),
            Triple("family", "Family", "ቤተሰብ"),
            Triple("sports", "Sports", "ስፖርት"),
            Triple("language", "Language", "ቋንቋ"),
            Triple("science", "Science", "ሳይንስ"),
            Triple("greetings", "Greetings", "ሰላምታ"),
            Triple("time", "Time", "ጊዜ"),
            Triple("body", "Body", "ሰውነት"),
            Triple("emotions", "Emotions", "ስሜቶች"),
            Triple("agriculture", "Agriculture", "ግብርና"),
            Triple("media", "Media", "ሚዲያ"),
            Triple("grammar", "Grammar", "ሰዋሰው"),
            Triple("slang", "Slang", "ስሉግ"),
            Triple("everyday", "Everyday", "ዕለታዊ"),
            Triple("core", "Core words", "ዋና ቃላት"),
        )
        return definitions.mapNotNull { (key, title, subtitle) ->
            val count = categoryCounts[key] ?: 0
            if (count <= 0) null else CategoryInfo(key, title, subtitle, subtitle, count)
        }
    }

    /** Closest headwords when a query finds nothing ("did you mean"). */
    fun suggestions(rawQuery: String, limit: Int = 5): List<String> {
        if (!loaded) return emptyList()
        val query = rawQuery.trim()
        if (query.length < 2 || search(query, limit = 1).isNotEmpty()) return emptyList()
        val amharic = AmharicText.isAmharic(query)
        val normalized = if (amharic) AmharicText.normalizeAmharic(query) else AmharicText.normalizeLatin(query)
        if (normalized.isEmpty()) return emptyList()
        val max = if (normalized.length >= 5) 2 else 1
        val scored = ArrayList<Pair<Int, String>>()
        for (item in indexed) {
            val targets = if (amharic) listOf(item.head) else listOf(item.tr, item.primaryEnglish)
            for (target in targets) {
                if (target.isEmpty() || kotlin.math.abs(target.length - normalized.length) > max) continue
                val distance = AmharicText.boundedLevenshtein(target, normalized, max)
                if (distance <= max) {
                    scored.add(distance to item.entry.am)
                    break
                }
            }
        }
        return scored.sortedWith(compareBy({ it.first }, { it.second })).map { it.second }.distinct().take(limit)
    }
}

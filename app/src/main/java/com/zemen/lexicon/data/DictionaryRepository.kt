package com.zemen.lexicon.data

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import android.util.Log
import java.util.Calendar
import java.util.LinkedHashMap
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking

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
        val rawHead: String,
        val compactHead: String,
        val tr: String,
        val trCompact: String,
        val english: String,
        val primaryEnglish: String,
        val primaryPadded: String,
        val exactSenses: String,
        val forms: String,
    )

    @Volatile private var indexCache: List<Indexed>? = null
    private val indexLock = Any()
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
    // Typing, deleting and re-opening a result repeat the same queries: keep
    // the last answers so a repeated query is instant instead of a 22k scan.
    private val searchCache = object : LinkedHashMap<String, List<Entry>>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<Entry>>?): Boolean = size > 32
    }

    fun load() {
        if (loaded) return
        // A dictionary downloaded from GitHub wins over the bundled asset,
        // but only if it parses completely; otherwise the asset is used.
        val updated = java.io.File(context.filesDir, DictionaryUpdater.UPDATED_FILE)
        val fromDownload = updated.exists() && updated.length() > 0 &&
            runCatching { readDictionary(updated.inputStream()) }.isSuccess
        if (!fromDownload) readDictionary(context.assets.open("dictionary.json"))
        // Words harvested online in earlier sessions live beside the app's
        // private files and are merged back in, unless the bundled dictionary
        // now covers the same headword.
        val base = entries
        val baseById = byId
        val online = loadOnlineEntries().filter { it.id !in baseById && base.none { e -> e.am == it.am } }
        if (online.isNotEmpty()) {
            entries = base + online
            byId = baseById + online.associateBy { it.id }
        }
        loaded = true
    }

    /** Re-reads the dictionary after a download. */
    fun reload() {
        synchronized(indexLock) { indexCache = null }
        synchronized(searchCache) { searchCache.clear() }
        loaded = false
        entries = emptyList()
        byId = emptyMap()
        load()
    }

    private fun readDictionary(stream: java.io.InputStream) {
        stream.use { input ->
            JsonReader(input.bufferedReader(Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "version" -> version = reader.stringOrEmpty()
                        "generated" -> generated = reader.stringOrEmpty()
                        "count" -> totalEntries = reader.intOrZero()
                        "senseCount" -> totalSenses = reader.intOrZero()
                        "categoryCounts" -> categoryCounts = reader.readIntMap()
                        "sourceCounts" -> sourceCounts = reader.readIntMap()
                        "entries" -> {
                            val (list, map) = readEntries(reader)
                            entries = list
                            byId = map
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }
    }

    private fun readEntries(reader: JsonReader): Pair<List<Entry>, Map<String, Entry>> {
        val parsed = ArrayList<Entry>(24000)
        val idMap = HashMap<String, Entry>(48000)
        reader.beginArray()
        while (reader.hasNext()) {
            val entry = readEntry(reader)
            if (entry.senses.isEmpty()) continue
            parsed.add(entry)
            idMap[entry.id] = entry
        }
        reader.endArray()
        parsed.sortWith(compareByDescending<Entry> { it.frequency }.thenBy { it.am })
        return parsed to idMap
    }

    private fun readEntry(reader: JsonReader): Entry {
        reader.beginObject()
        var id = ""
        var am = ""
        var tr = ""
        var ipa = ""
        var category = "everyday"
        var frequency = 0
        var featured = false
        var curated = false
        var labels: List<String> = emptyList()
        var senses: List<Sense> = emptyList()
        var note = ""
        var variants: List<String> = emptyList()
        var forms: List<String> = emptyList()
        var idioms: List<String> = emptyList()
        var derived: List<String> = emptyList()
        var seeAlso: List<String> = emptyList()
        var sources: List<String> = emptyList()
        var etymology = ""
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.stringOrEmpty()
                "am" -> am = reader.stringOrEmpty()
                "tr" -> tr = reader.stringOrEmpty()
                "ipa" -> ipa = reader.stringOrEmpty()
                "category" -> category = reader.stringOrEmpty().ifEmpty { "everyday" }
                "frequency" -> frequency = reader.intOrZero()
                "featured" -> featured = reader.booleanOrFalse()
                "curated" -> curated = reader.booleanOrFalse()
                "labels" -> labels = reader.readStringList()
                "senses" -> senses = readSenses(reader)
                "note" -> note = reader.stringOrEmpty()
                "variants" -> variants = reader.readStringList()
                "forms" -> forms = reader.readStringList()
                "idioms" -> idioms = reader.readStringList()
                "derived" -> derived = reader.readStringList()
                "seeAlso" -> seeAlso = reader.readStringList()
                "sources" -> sources = reader.readStringList()
                "etymology" -> etymology = reader.stringOrEmpty()
                else -> reader.skipValue()
            }
        }
        reader.endObject()
        return Entry(
            id = id,
            am = am,
            tr = tr,
            ipa = ipa,
            category = category,
            frequency = frequency,
            featured = featured,
            curated = curated,
            labels = labels,
            senses = senses,
            note = note,
            variants = variants,
            forms = forms,
            idioms = idioms,
            derived = derived,
            seeAlso = seeAlso,
            sources = sources,
            etymology = etymology,
        )
    }

    private fun readSenses(reader: JsonReader): List<Sense> {
        val senses = ArrayList<Sense>()
        reader.beginArray()
        while (reader.hasNext()) {
            reader.beginObject()
            var en = ""
            var pos = "noun"
            var labels: List<String> = emptyList()
            var gloss = ""
            var examples: List<Example> = emptyList()
            var source = ""
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "en" -> en = reader.stringOrEmpty()
                    "pos" -> pos = reader.stringOrEmpty().ifEmpty { "noun" }
                    "labels" -> labels = reader.readStringList()
                    "gloss" -> gloss = reader.stringOrEmpty()
                    "examples" -> examples = readExamples(reader)
                    "src" -> source = reader.stringOrEmpty()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            senses.add(Sense(en, pos, labels, gloss, examples, source))
        }
        reader.endArray()
        return senses
    }

    private fun readExamples(reader: JsonReader): List<Example> {
        val examples = ArrayList<Example>()
        reader.beginArray()
        while (reader.hasNext()) {
            reader.beginObject()
            var am = ""
            var en = ""
            while (reader.hasNext()) {
                when (reader.nextName()) {
                    "am" -> am = reader.stringOrEmpty()
                    "en" -> en = reader.stringOrEmpty()
                    else -> reader.skipValue()
                }
            }
            reader.endObject()
            if (am.isNotBlank() && en.isNotBlank()) examples.add(Example(am, en))
        }
        reader.endArray()
        return examples
    }

    private fun JsonReader.readStringList(): List<String> {
        if (peek() == JsonToken.NULL) {
            nextNull()
            return emptyList()
        }
        val out = ArrayList<String>()
        beginArray()
        while (hasNext()) {
            val value = stringOrEmpty()
            if (value.isNotBlank()) out.add(value)
        }
        endArray()
        return out
    }

    private fun JsonReader.readIntMap(): Map<String, Int> {
        if (peek() == JsonToken.NULL) {
            nextNull()
            return emptyMap()
        }
        val out = HashMap<String, Int>()
        beginObject()
        while (hasNext()) out[nextName()] = intOrZero()
        endObject()
        return out
    }

    private fun JsonReader.stringOrEmpty(): String = when (peek()) {
        JsonToken.NULL -> { nextNull(); "" }
        else -> nextString()
    }

    private fun JsonReader.intOrZero(): Int = when (peek()) {
        JsonToken.NULL -> { nextNull(); 0 }
        JsonToken.STRING -> nextString().toIntOrNull() ?: 0
        else -> nextInt()
    }

    private fun JsonReader.booleanOrFalse(): Boolean = when (peek()) {
        JsonToken.NULL -> { nextNull(); false }
        else -> nextBoolean()
    }

    /**
     * Search index, built on first use rather than at startup: opening the app
     * should not pay for search preparation. Double-checked locking keeps two
     * concurrent first searches from building it twice.
     */
    private fun index(): List<Indexed> {
        indexCache?.let { return it }
        synchronized(indexLock) {
            indexCache?.let { return it }
            val workers = Runtime.getRuntime().availableProcessors().coerceIn(1, 8)
            val built = if (workers == 1 || entries.size < 512) {
                entries.map(::indexEntry)
            } else {
                // Building the index is the slow part of the first search;
                // split it across cores. Flattening in chunk order preserves
                // the frequency ordering the scoring relies on.
                runBlocking {
                    entries.chunked((entries.size + workers - 1) / workers)
                        .map { chunk -> async(Dispatchers.Default) { chunk.map(::indexEntry) } }
                        .awaitAll()
                        .flatten()
                }
            }
            indexCache = built
            return built
        }
    }

    private fun indexEntry(entry: Entry): Indexed {
        // Notes are editorial explanations, not meanings, so they are not
        // indexed: "use it any time of day" must not make a greeting match "day".
        // The cleaned meanings are computed once and reused by both the
        // free-text index and the exact-meaning index.
        val englishBuilder = StringBuilder()
        val exactBuilder = StringBuilder().append('|')
        var firstMeaning: String? = null
        for (sense in entry.senses) {
            val parts = meaningParts(sense.en)
            if (firstMeaning == null) firstMeaning = parts.firstOrNull()
            for (part in parts) {
                englishBuilder.append(part).append(' ')
                exactBuilder.append(part).append('|')
            }
            for (label in sense.labels) englishBuilder.append(AmharicText.normalizeLatin(label)).append(' ')
        }
        // Padded once here so matching never builds " $text " per entry.
        val english = " " + englishBuilder.toString().trim() + " "
        val primaryEnglish = firstMeaning ?: ""
        val exactSenses = exactBuilder.toString()
        val head = AmharicText.normalizeAmharic(entry.am)
        val rawHead = AmharicText.normalizeAmharicRaw(entry.am)
        val forms = buildString {
            for (v in entry.variants) append('|').append(AmharicText.normalizeAmharic(v))
            for (f in entry.forms) append('|').append(AmharicText.normalizeAmharic(f))
            append('|')
        }
        val tr = AmharicText.normalizeLatin(entry.tr)
        return Indexed(
            entry = entry,
            head = head,
            rawHead = rawHead,
            compactHead = head.replace(" ", ""),
            tr = tr,
            trCompact = tr.replace(" ", ""),
            english = english,
            primaryEnglish = primaryEnglish,
            primaryPadded = " $primaryEnglish ",
            exactSenses = exactSenses,
            forms = forms,
        )
    }

    /**
     * Split a gloss into its individual meanings: "house; home" -> ["house", "home"].
     * Parenthetical asides like "(to a woman)" are metadata, not meaning, and a
     * leading "to" on verb glosses is dropped so "to go" still matches "go".
     */
    private fun meaningParts(gloss: String): List<String> {
        // One manual pass instead of a regex chain: this runs for every sense of
        // every entry while indexing, where allocations dominate.
        val cleaned = StringBuilder(gloss.length)
        var depth = 0
        var lastSpace = true
        for (ch in gloss) {
            when {
                ch == '(' -> depth++
                ch == ')' -> if (depth > 0) depth--
                depth > 0 -> Unit
                ch == ';' || ch == ',' || ch == '\'' || ch == '-' -> {
                    cleaned.append(ch)
                    lastSpace = false
                }
                ch in 'a'..'z' || ch in '0'..'9' -> {
                    cleaned.append(ch)
                    lastSpace = false
                }
                ch in 'A'..'Z' -> {
                    cleaned.append(ch + 32)
                    lastSpace = false
                }
                else -> if (!lastSpace) {
                    cleaned.append(' ')
                    lastSpace = true
                }
            }
        }
        val out = ArrayList<String>(2)
        for (raw in cleaned.split(';', ',')) {
            var part = raw.trim()
            if (part.startsWith("to ")) part = part.substring(3).trim()
            // Run the part through the same normalizer as the query so that
            // "don't" (stored as "dont") and "well-being" (stored as
            // "well being") can still be found by typing them as written.
            part = AmharicText.normalizeLatin(part)
            if (part.isNotEmpty()) out.add(part)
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
        var index = text.indexOf(word)
        while (index >= 0) {
            val atStart = index == 0 || text[index - 1] == ' '
            val end = index + word.length
            if (atStart && (end >= text.length || text[end] != '-')) return true
            index = text.indexOf(word, index + 1)
        }
        return false
    }

    fun isLoaded(): Boolean = loaded

    /** Builds the search index ahead of the first query; safe to call anytime. */
    fun warmIndex() {
        if (!loaded) return
        val startedAt = System.nanoTime()
        index()
        Log.i("ZemenSearch", "Index ready in ${(System.nanoTime() - startedAt) / 1_000_000} ms")
    }

    fun allEntries(): List<Entry> = entries
    fun entry(id: String?): Entry? = id?.let { byId[it] }
    fun entries(ids: List<String>): List<Entry> = ids.mapNotNull { byId[it] }

    /**
     * Adds words fetched from Wiktionary and keeps them for next time.
     * Returns how many were actually new.
     */
    fun addOnlineEntries(found: List<OnlineLookup.Found>): Int {
        if (!loaded || found.isEmpty()) return 0
        val added = ArrayList<Entry>()
        val map = HashMap(byId)
        for (item in found) {
            val am = item.am.trim()
            if (am.isEmpty()) continue
            val id = "online:$am"
            if (map.containsKey(id) || entries.any { it.am == am } || added.any { it.am == am }) continue
            val meanings = item.meanings.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(6)
            if (meanings.isEmpty()) continue
            val entry = Entry(
                id = id,
                am = am,
                tr = item.tr,
                ipa = "",
                category = "everyday",
                frequency = 50,
                featured = false,
                curated = false,
                labels = emptyList(),
                senses = meanings.map { Sense(it, "word", emptyList(), "", emptyList(), OnlineLookup.SOURCE) },
                note = "",
                variants = emptyList(),
                forms = emptyList(),
                idioms = emptyList(),
                derived = emptyList(),
                seeAlso = emptyList(),
                sources = listOf(OnlineLookup.SOURCE),
                etymology = "",
            )
            added.add(entry)
            map[id] = entry
        }
        if (added.isEmpty()) return 0
        entries = entries + added
        byId = map
        indexCache = null
        synchronized(searchCache) { searchCache.clear() }
        saveOnlineEntries()
        return added.size
    }

    private val onlineFile: java.io.File get() = java.io.File(context.filesDir, "online_entries.json")

    private fun loadOnlineEntries(): List<Entry> {
        val file = onlineFile
        if (!file.exists()) return emptyList()
        return try {
            val array = org.json.JSONArray(file.readText())
            val out = ArrayList<Entry>(array.length())
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                val am = o.optString("am").trim()
                val en = o.optJSONArray("en") ?: continue
                val meanings = (0 until en.length()).map { en.getString(it) }.filter { it.isNotBlank() }
                if (am.isEmpty() || meanings.isEmpty()) continue
                out.add(
                    Entry(
                        id = "online:$am",
                        am = am,
                        tr = o.optString("tr"),
                        ipa = "",
                        category = "everyday",
                        frequency = 50,
                        featured = false,
                        curated = false,
                        labels = emptyList(),
                        senses = meanings.map { Sense(it, "word", emptyList(), "", emptyList(), OnlineLookup.SOURCE) },
                        note = "",
                        variants = emptyList(),
                        forms = emptyList(),
                        idioms = emptyList(),
                        derived = emptyList(),
                        seeAlso = emptyList(),
                        sources = listOf(OnlineLookup.SOURCE),
                        etymology = "",
                    )
                )
            }
            out
        } catch (t: Throwable) {
            Log.w("ZemenOnline", "Could not read saved online words", t)
            emptyList()
        }
    }

    private fun saveOnlineEntries() {
        try {
            val array = org.json.JSONArray()
            for (entry in entries.filter { it.sources.contains(OnlineLookup.SOURCE) }) {
                array.put(
                    org.json.JSONObject().apply {
                        put("am", entry.am)
                        put("tr", entry.tr)
                        put("en", org.json.JSONArray(entry.senses.map { it.en }))
                    }
                )
            }
            onlineFile.writeText(array.toString())
        } catch (t: Throwable) {
            Log.w("ZemenOnline", "Could not save online words", t)
        }
    }

    fun search(rawQuery: String, category: String? = null, limit: Int = 60): List<Entry> {
        val startedAt = System.nanoTime()
        val query = rawQuery.trim()
        if (query.isEmpty() || !loaded) return emptyList()
        val cacheKey = "${category.orEmpty()}\u0001$limit\u0001$query"
        synchronized(searchCache) { searchCache[cacheKey]?.let { return it } }
        val amharic = AmharicText.isAmharic(query)
        val normalized = if (amharic) {
            AmharicText.normalizeAmharic(query)
        } else {
            AmharicText.normalizeLatin(query)
        }
        if (normalized.isEmpty()) return emptyList()
        val compact = normalized.replace(" ", "")
        val rawHeadQuery = if (amharic) AmharicText.normalizeAmharicRaw(query) else ""
        val candidates = if (amharic) AmharicText.morphologyCandidates(normalized) else emptyList()
        val fidel = if (!amharic) AmharicText.normalizeAmharic(AmharicText.toFidel(query)) else ""
        val latin = normalized
        val latinCompact = latin.replace(" ", "")
        val words = latin.split(" ").filter { it.isNotBlank() }
        val fuzzyAllowed = normalized.length >= 3
        var fuzzyBudget = 1500

        data class Hit(val entry: Entry, val score: Int, val exactSpelling: Boolean)

        val singleWord = words.size == 1
        val stem = englishStem(latin)
        val exactNeedle = "|$latin|"
        val headNeedle = "|$normalized|"
        val candidateSet = candidates.toHashSet()
        val candidatePrefixes = candidates.filter { it.length > 1 }
        val hits = ArrayList<Hit>(160)
        for (item in index()) {
            val entry = item.entry
            if (category != null && entry.category != category) continue
            var score = 0
            if (amharic) {
                when {
                    item.head == normalized -> score = 1000
                    item.compactHead == compact -> score = 990
                    item.forms.contains(headNeedle) -> score = 900
                    item.head.startsWith(normalized) -> score = 800
                    item.compactHead.startsWith(compact) -> score = 790
                    // A word inside a multi-word headword starts with the query.
                    item.head.contains(" $normalized") -> score = 780
                    candidateSet.isNotEmpty() && item.head in candidateSet -> score = 700
                    candidatePrefixes.any { item.head.startsWith(it) } -> score = 680
                    item.head.contains(normalized) -> score = 500
                    item.forms.contains("|$normalized") -> score = 480
                    item.forms.contains(normalized) -> score = 400
                }
                if (score == 0 && fuzzyAllowed && fuzzyBudget > 0 && kotlin.math.abs(item.head.length - normalized.length) <= 1) {
                    fuzzyBudget--
                    val distance = AmharicText.boundedLevenshtein(item.head, normalized, 1)
                    if (distance == 1) score = 200
                }
            } else {
                when {
                    // A real English meaning outranks a transliteration collision.
                    // Exact match works for phrases too ("thank you").
                    item.primaryEnglish == latin -> score = 1000
                    item.exactSenses.contains(exactNeedle) -> score = 970
                    item.tr == latin -> score = 960
                    item.trCompact == latinCompact -> score = 955
                    singleWord && item.primaryPadded.contains(" $latin ") -> score = 930
                    singleWord && (item.english.contains(" $latin ") ||
                        (stem != latin && item.english.contains(" $stem "))) -> score = 780
                    singleWord && item.primaryEnglish.isNotEmpty() && hasWordPrefix(item.primaryEnglish, latin) -> score = 740
                    words.size > 1 && item.english.contains(latin) -> score = 700
                    item.tr.startsWith(latin) -> score = 640
                    item.tr.contains(" $latin") -> score = 620
                    singleWord && hasWordPrefix(item.english, latin) -> score = 600
                    item.english.contains(latin) -> score = 480
                    words.size > 1 && words.all { item.english.contains(it) } -> score = 460
                    fidel.isNotEmpty() && item.head.startsWith(fidel) -> score = 440
                    item.tr.contains(latin) -> score = 400
                }
                if (score == 0 && fuzzyAllowed && fuzzyBudget > 0 && kotlin.math.abs(item.tr.length - latin.length) <= 1) {
                    fuzzyBudget--
                    val distance = AmharicText.boundedLevenshtein(item.tr, latin, 1)
                    if (distance == 1) score = 200
                }
            }
            if (score > 0) {
                if (entry.curated) score += 5
                // Common words should lead a meaning search: ቤት before an obscure
                // synonym, even when both gloss as "house".
                score += minOf(entry.frequency / 60, 25)
                hits.add(Hit(entry, score, amharic && item.rawHead == rawHeadQuery))
            }
        }
        val ordered = hits.asSequence()
            // The spelling the user typed wins over homophone variants (ሰላም before ሠላም).
            .sortedWith(compareByDescending<Hit> { it.exactSpelling }.thenByDescending { it.score }.thenByDescending { it.entry.frequency }.thenBy { it.entry.am })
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
        // The UI asks for a short list: the correct word first, then the two
        // closest matches. Always keep the next-best hits available as filler
        // because collapsing variants can shrink the best tier below the limit.
        // Filler never includes fuzzy guesses: those only stand alone when
        // nothing better exists.
        val filler = if (best >= 400) ordered.filter { it.score >= 350 } else ordered
        val pool = if (cutoff == 0) relevant else (relevant + filler).distinctBy { it.entry.id }
        // Collapse inflected/alternate spellings that are already represented
        // by a higher-ranked entry (e.g. ውሻዎች under ውሻ).
        val kept = ArrayList<Entry>()
        for (hit in pool) {
            val entry = hit.entry
            val duplicate = kept.any { base ->
                entry.am != base.am && (entry.am in base.forms || entry.am in base.variants)
            }
            if (!duplicate) kept.add(entry)
            if (kept.size >= limit) break
        }
        val elapsed = (System.nanoTime() - startedAt) / 1_000_000
        if (elapsed > 50) Log.i("ZemenSearch", "slow query '$rawQuery' -> ${kept.size} results in $elapsed ms")
        synchronized(searchCache) { searchCache[cacheKey] = kept }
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
        for (item in index()) {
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

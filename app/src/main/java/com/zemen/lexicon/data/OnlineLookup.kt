package com.zemen.lexicon.data

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Fetches words that are missing from the bundled dictionary from Wiktionary
 * while the phone is online. Everything here except [fetch] is pure string
 * handling, so the parsing is covered by plain JVM unit tests.
 */
object OnlineLookup {

    /** One word harvested online: the Amharic headword and its English meanings. */
    data class Found(val am: String, val tr: String, val meanings: List<String>)

    const val SOURCE = "Wiktionary (online)"

    private const val BASE = "https://en.wiktionary.org/w/index.php"
    /** Wiktionary pages are far smaller; refuse anything absurd. */
    private const val MAX_PAGE_BYTES = 4 * 1024 * 1024

    fun lookup(query: String, amharic: Boolean): List<Found> {
        val wikitext = fetch(query) ?: return emptyList()
        if (amharic) return fromAmharic(wikitext, query)
        val direct = fromEnglish(wikitext, query)
        if (direct.isNotEmpty()) return direct
        // Most English lemmas keep their translation table on a subpage.
        val subpage = fetch("$query/translations") ?: return emptyList()
        return collectTranslations(subpage, query)
    }

    private fun fetch(term: String): String? = try {
        val url = URL(BASE + "?title=" + URLEncoder.encode(term, "UTF-8") + "&action=raw")
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 8000
        connection.readTimeout = 8000
        connection.setRequestProperty("User-Agent", "ZemenLexicon/1.0 (Android Amharic-English dictionary)")
        try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.use { stream ->
                    val out = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(32 * 1024)
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        out.write(buffer, 0, read)
                        if (out.size() > MAX_PAGE_BYTES) return null
                    }
                    out.toString("UTF-8")
                }
            } else null
        } finally {
            connection.disconnect()
        }
    } catch (t: Throwable) {
        null
    }

    /** The wikitext of one level-2 language section, e.g. "== Amharic ==". */
    fun languageSection(wikitext: String, language: String): String {
        val heading = Regex("(?m)^==\\s*" + Regex.escape(language) + "\\s*==\\s*$")
        val match = heading.find(wikitext) ?: return ""
        val rest = wikitext.substring(match.range.last + 1)
        val next = Regex("(?m)^==[^=].*==\\s*$").find(rest) ?: return rest
        return rest.substring(0, next.range.first)
    }

    /** English meanings for an Amharic headword from its Amharic section. */
    fun fromAmharic(wikitext: String, term: String): List<Found> {
        val safeTerm = term.filter { it in '\u1200'..'\u137F' || it == ' ' || it == '-' }.trim().take(80)
        if (safeTerm.isEmpty()) return emptyList()
        val section = languageSection(wikitext, "Amharic")
        val meanings = section.lineSequence()
            .filter { it.startsWith("# ") }
            .map { cleanWiki(it.removePrefix("# ")) }
            .filter { it.isNotBlank() }
            .distinct()
            .take(6)
            .toList()
        return if (meanings.isEmpty()) emptyList() else listOf(Found(safeTerm, "", meanings))
    }

    private val AM_TRANSLATION = Regex("\\{\\{(?:t\\+?|tt\\+?)\\|am\\|([^}|]+)([^}]*)\\}\\}")
    /** Online headwords must be plain Amharic script, never markup or control text. */
    private val HEADWORD_RE = Regex("^[\\u1200-\\u137F \\-]{1,60}$")

    /** Amharic translations for an English meaning from the English section. */
    fun fromEnglish(wikitext: String, meaning: String): List<Found> {
        val section = languageSection(wikitext, "English")
        if (section.isEmpty()) return emptyList()
        return collectTranslations(section, meaning)
    }

    private fun collectTranslations(wikitext: String, meaning: String): List<Found> {
        val found = LinkedHashMap<String, Pair<String, MutableList<String>>>()
        for (match in AM_TRANSLATION.findAll(wikitext)) {
            val word = match.groupValues[1].trim()
            if (!HEADWORD_RE.matches(word)) continue
            if (word.any { it.isDigit() }) continue
            val tr = Regex("tr=([^|}]+)").find(match.groupValues[2])?.groupValues?.get(1)?.trim().orEmpty()
            val existing = found[word]
            if (existing == null) {
                found[word] = tr to mutableListOf(meaning)
            } else {
                existing.second.add(meaning)
            }
        }
        return found.map { (am, pair) -> Found(am, pair.first, pair.second.distinct()) }
    }

    /** Strip the wiki markup that leaks into definitions. */
    fun cleanWiki(text: String): String {
        var t = text
        repeat(4) { t = t.replace(Regex("\\{\\{[^{}]*\\}\\}"), "") }
        t = t.replace(Regex("\\[\\[[^\\]|]*\\|([^\\]]*)\\]\\]")) { it.groupValues[1] }
        t = t.replace(Regex("\\[\\[([^\\]]*)\\]\\]")) { it.groupValues[1] }
        t = t.replace(Regex("''+"), "")
        t = t.replace(Regex("<[^>]+>"), "")
        // Untrusted text: drop control characters and cap the length.
        t = t.filter { it == '\t' || !it.isISOControl() }
        return t.replace(Regex("\\s+"), " ").trim().take(160)
    }
}

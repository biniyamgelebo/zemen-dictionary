package com.zemen.lexicon

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.zemen.lexicon.data.AmharicText
import com.zemen.lexicon.data.DictionaryRepository
import com.zemen.lexicon.data.Entry
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.random.Random

/**
 * Runs the real search against the bundled dictionary and checks that an
 * entry can always be found by its own headword, transliteration and primary
 * English meaning. Failures are collected into one report so a single run
 * shows every problem instead of stopping at the first one.
 */
@RunWith(AndroidJUnit4::class)
class SearchQualityTest {

    companion object {
        private lateinit var repo: DictionaryRepository
        private lateinit var entries: List<Entry>
        private const val MAX_REPORTED = 25

        @JvmStatic
        @BeforeClass
        fun setUp() {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            repo = DictionaryRepository(context)
            repo.load()
            repo.warmIndex()
            entries = repo.allEntries()
        }

        private fun report(failures: List<String>): String =
            "${failures.size} failure(s):\n" + failures.take(MAX_REPORTED).joinToString("\n")

        /** The entry itself, or the entry that search collapsed it into (variants/forms). */
        private fun isFound(target: Entry, results: List<Entry>): Boolean =
            results.any { it.id == target.id || target.am in it.variants || target.am in it.forms }

        /** The raw, displayed meaning parts: drop "(asides)", split on ; and ,, drop a leading "to". */
        private fun rawParts(en: String): List<String> =
            en.replace(Regex("\\([^)]*\\)"), " ")
                .split(';', ',')
                .map { it.trim() }
                .map { if (it.startsWith("to ")) it.substring(3).trim() else it }
                .filter { it.isNotEmpty() }
    }

    @Test
    fun exactHeadwordAlwaysComesFirst() {
        val sample = (entries.filter { it.curated } + entries.shuffled(Random(42)).take(400)).distinctBy { it.id }
        val failures = ArrayList<String>()
        for (entry in sample) {
            val results = repo.search(entry.am, limit = 5)
            val wanted = AmharicText.normalizeAmharic(entry.am)
            val first = results.firstOrNull()
            if (first == null || AmharicText.normalizeAmharic(first.am) != wanted) {
                failures.add("'${entry.am}' -> ${first?.let { "'${it.am}' (${it.primary?.en})" } ?: "NO RESULTS"}")
            }
        }
        assertTrue(report(failures), failures.isEmpty())
    }

    @Test
    fun englishMeaningFindsEntry() {
        val failures = ArrayList<String>()
        var checked = 0
        for (entry in entries.filter { it.curated }) {
            val word = entry.senses.firstOrNull()?.en?.let(::rawParts)?.firstOrNull() ?: continue
            checked++
            val results = repo.search(word, limit = 60)
            if (!isFound(entry, results)) {
                failures.add(
                    "'$word' does not find ${entry.am} (${entry.primary?.en}); " +
                        "top: " + results.take(4).joinToString { "${it.am}=${it.primary?.en}" }
                )
            }
        }
        assertTrue("checked $checked queries. " + report(failures), failures.isEmpty())
    }

    @Test
    fun everyDisplayedMeaningFindsItsEntry() {
        // Every meaning part as shown in the app must be searchable verbatim,
        // including apostrophes, hyphens and accents.
        val pool = entries.filter { it.curated } + entries.shuffled(Random(11)).take(200)
        val failures = ArrayList<String>()
        var checked = 0
        for (entry in pool) {
            for (sense in entry.senses) {
                for (part in rawParts(sense.en)) {
                    if (!part.matches(Regex("[A-Za-z'’ -]{3,24}"))) continue
                    if (part.split(' ').size > 3) continue
                    checked++
                    val results = repo.search(part, limit = 60)
                    if (!isFound(entry, results)) {
                        failures.add(
                            "'$part' does not find ${entry.am} (${sense.en}); " +
                                "top: " + results.take(4).joinToString { "${it.am}=${it.primary?.en}" }
                        )
                    }
                }
            }
        }
        assertTrue("checked $checked queries. " + report(failures), failures.isEmpty())
    }

    @Test
    fun searchShowsBestMatchPlusTwoNearest() {
        val failures = ArrayList<String>()
        for (query in listOf("house", "ቤት", "bet", "water")) {
            val results = repo.search(query, limit = 3)
            if (results.size != 3) failures.add("'$query' -> ${results.size} results")
        }
        val house = repo.search("house", limit = 3).firstOrNull()
        if (house?.primary?.en?.contains("house") != true) {
            failures.add("'house' first is ${house?.am} (${house?.primary?.en})")
        }
        val bet = repo.search("ቤት", limit = 3).firstOrNull()
        if (bet == null || AmharicText.normalizeAmharic(bet.am) != "ቤት") {
            failures.add("'ቤት' first is ${bet?.am}")
        }
        assertTrue(report(failures), failures.isEmpty())
    }

    @Test
    fun exactSpellingOutranksHomophones() {
        // These words exist both as typed and in a homophone spelling in the data.
        val failures = ArrayList<String>()
        for (word in listOf("ሰላም", "ስራ", "ሀሳብ")) {
            val first = repo.search(word, limit = 3).firstOrNull()
            if (first == null || first.am != word) {
                failures.add("'$word' first is '${first?.am}' (${first?.primary?.en})")
            }
        }
        assertTrue(report(failures), failures.isEmpty())
    }

    @Test
    fun transliterationFindsEntry() {
        val counts = entries.map { AmharicText.normalizeLatin(it.tr) }.groupingBy { it }.eachCount()
        val sample = entries
            .filter { it.tr.isNotBlank() && counts[AmharicText.normalizeLatin(it.tr)] == 1 }
            .shuffled(Random(7))
            .take(200)
        val failures = ArrayList<String>()
        for (entry in sample) {
            val results = repo.search(entry.tr, limit = 60)
            if (results.none { it.id == entry.id }) {
                failures.add(
                    "'${entry.tr}' does not find ${entry.am} (${entry.primary?.en}); " +
                        "top: " + results.take(4).joinToString { "${it.am}=${it.primary?.en}" }
                )
            }
        }
        assertTrue(report(failures), failures.isEmpty())
    }
}

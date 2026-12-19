package com.zemen.lexicon

import com.zemen.lexicon.data.OnlineLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineLookupTest {

    private val page = """
        == Amharic ==
        === Noun ===
        # house
        # home {{lb|am|colloquial}}
        #: ''this example line is not a definition''

        == English ==
        === Noun ===
        ====Translations====
        * Tigrinya: {{t|ti|ገዛ}}
        * Amharic: {{t+|am|ቤት|tr=bet}}
        * Amharic: {{tt+|am|ጎጆ}}

        == French ==
        === Noun ===
        {{t|am|መስኮት}}
    """.trimIndent()

    @Test
    fun languageSectionIsIsolated() {
        val section = OnlineLookup.languageSection(page, "Amharic")
        assertTrue(section.contains("house"))
        assertFalse(section.contains("Translations"))
    }

    @Test
    fun amharicDefinitionsAreParsed() {
        val found = OnlineLookup.fromAmharic(page, "ቤት")
        assertEquals(1, found.size)
        assertEquals("ቤት", found[0].am)
        assertEquals(listOf("house", "home"), found[0].meanings)
    }

    @Test
    fun englishTranslationsAreParsed() {
        val found = OnlineLookup.fromEnglish(page, "house")
        assertEquals(2, found.size)
        val bet = found.first { it.am == "ቤት" }
        assertEquals("bet", bet.tr)
        assertEquals(listOf("house"), bet.meanings)
        val gojo = found.first { it.am == "ጎጆ" }
        assertEquals("", gojo.tr)
        assertTrue(found.none { it.am == "መስኮት" })
    }

    @Test
    fun wikiMarkupIsStripped() {
        assertEquals("home", OnlineLookup.cleanWiki("home {{lb|am|colloquial}}"))
        assertEquals("house", OnlineLookup.cleanWiki("[[house]]"))
        assertEquals("house", OnlineLookup.cleanWiki("[[home|house]]"))
        assertEquals("big house", OnlineLookup.cleanWiki("''big'' <b>house</b>"))
    }
}

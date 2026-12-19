package com.zemen.lexicon

import com.zemen.lexicon.data.DictionaryUpdater
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DictionaryUpdaterTest {

    @Test
    fun bundledDictionaryIsValid() {
        val text = File("src/main/assets/dictionary.json").readText()
        assertTrue(DictionaryUpdater.isValidDictionary(text))
        assertTrue(DictionaryUpdater.count(text) > 1000)
        assertTrue(DictionaryUpdater.version(text).isNotBlank())
    }

    @Test
    fun errorPagesAreRejected() {
        assertFalse(DictionaryUpdater.isValidDictionary("<html><body>404 Not Found</body></html>"))
        assertFalse(DictionaryUpdater.isValidDictionary("{\"entries\":[]}"))
    }
}

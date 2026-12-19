package com.zemen.lexicon

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.zemen.lexicon.data.DictionaryRepository
import com.zemen.lexicon.data.OnlineLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class OnlineFeatureTest {

    private fun hasInternet(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    @Test
    fun wiktionaryLookupWorks() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assumeTrue("no internet connection", hasInternet(context))
        val english = OnlineLookup.lookup("house", amharic = false)
        assertTrue("no Amharic translations for 'house'", english.isNotEmpty())
        val amharic = OnlineLookup.lookup("ቤት", amharic = true)
        assertTrue("no definitions for ቤት", amharic.isNotEmpty())
    }

    @Test
    fun addedWordsPersist() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.filesDir, "online_entries.json")
        val backup = if (file.exists()) file.readText() else null
        try {
            val word = "የሙከራ ቃል ምሳሌ"
            val repo = DictionaryRepository(context)
            repo.load()
            val added = repo.addOnlineEntries(listOf(OnlineLookup.Found(word, "yemukera qal misale", listOf("test word"))))
            assertEquals(1, added)
            assertTrue(repo.search(word).any { it.am == word })
            val reloaded = DictionaryRepository(context)
            reloaded.load()
            assertTrue("online word not restored after reload", reloaded.search(word).any { it.am == word })
        } finally {
            if (backup != null) file.writeText(backup) else file.delete()
        }
    }
}

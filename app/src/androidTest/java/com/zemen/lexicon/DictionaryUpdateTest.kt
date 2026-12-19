package com.zemen.lexicon

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.zemen.lexicon.data.DictionaryRepository
import com.zemen.lexicon.data.DictionaryUpdater
import com.zemen.lexicon.data.Prefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class DictionaryUpdateTest {

    @Test
    fun githubDictionaryIsReachable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        assumeTrue("no internet connection", caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true)
        val result = DictionaryUpdater.check(context, Prefs(context))
        assertTrue(
            "unexpected result: $result",
            result is DictionaryUpdater.Result.Updated || result is DictionaryUpdater.Result.UpToDate,
        )
    }

    @Test
    fun downloadedDictionaryIsPreferred() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = File(context.filesDir, DictionaryUpdater.UPDATED_FILE)
        val backup = if (file.exists()) file.readText() else null
        try {
            file.writeText(
                "{\"schemaVersion\":1,\"version\":\"9.9.9\",\"generated\":\"test\",\"count\":1,\"senseCount\":1," +
                    "\"entries\":[{\"id\":\"test:1\",\"am\":\"ልዩ የሙከራ ቃል\",\"tr\":\"liyu yemukera qal\",\"category\":\"everyday\"," +
                    "\"frequency\":50,\"senses\":[{\"en\":\"unique sample word\",\"pos\":\"noun\"}]}]}"
            )
            val repo = DictionaryRepository(context)
            repo.load()
            assertEquals("9.9.9", repo.version)
            assertTrue(repo.search("ልዩ የሙከራ ቃል").any { it.am == "ልዩ የሙከራ ቃል" })
        } finally {
            if (backup != null) file.writeText(backup) else file.delete()
        }
    }
}

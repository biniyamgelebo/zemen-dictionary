package com.zemen.lexicon.data

import android.content.Context
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Keeps the bundled dictionary fresh by downloading a newer copy from the
 * project's GitHub repository. The download is stored in app storage and
 * preferred over the asset on the next load; a broken file always falls back
 * to the bundled dictionary.
 */
object DictionaryUpdater {

    const val REPO_URL = "https://github.com/biniyamgelebo/zemen-dictionary"
    const val RAW_DICTIONARY_URL =
        "https://raw.githubusercontent.com/biniyamgelebo/zemen-dictionary/main/app/src/main/assets/dictionary.json"

    /** File name of the downloaded dictionary inside [Context.getFilesDir]. */
    const val UPDATED_FILE = "dictionary_update.json"

    /** The real dictionary is ~7 MB; anything far bigger is refused. */
    const val MAX_DICTIONARY_BYTES = 30 * 1024 * 1024

    sealed interface Result {
        data object UpToDate : Result
        data class Updated(val version: String, val count: Int) : Result
        data class Failed(val message: String) : Result
    }

    fun version(text: String): String =
        Regex("\"version\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1) ?: "unknown"

    fun count(text: String): Int =
        Regex("\"count\"\\s*:\\s*(\\d+)").find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0

    /** Cheap sanity check so a GitHub error page never replaces the dictionary. */
    fun isValidDictionary(text: String): Boolean =
        text.length in 100_001..MAX_DICTIONARY_BYTES &&
            text.trimStart().startsWith("{") &&
            text.contains("\"entries\"") &&
            count(text) > 1000

    /**
     * Downloads the dictionary when it changed on GitHub. Uses an ETag so an
     * unchanged file costs one conditional request instead of 7 MB.
     */
    fun check(context: Context, prefs: Prefs): Result {
        val connection = try {
            URL(RAW_DICTIONARY_URL).openConnection() as HttpURLConnection
        } catch (t: Throwable) {
            return Result.Failed("Could not open the download: ${t.message ?: "network error"}")
        }
        connection.connectTimeout = 10_000
        connection.readTimeout = 30_000
        connection.setRequestProperty("User-Agent", "ZemenLexicon/1.0 (Android)")
        val etag = prefs.dictionaryEtag
        if (etag.isNotEmpty()) connection.setRequestProperty("If-None-Match", etag)
        return try {
            when (connection.responseCode) {
                304 -> Result.UpToDate
                200 -> {
                    val text = connection.inputStream.use { stream ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = stream.read(buffer)
                            if (read < 0) break
                            out.write(buffer, 0, read)
                            if (out.size() > MAX_DICTIONARY_BYTES) return Result.Failed("The download is too large.")
                        }
                        out.toString("UTF-8")
                    }
                    if (!isValidDictionary(text)) {
                        return Result.Failed("The file on GitHub is not a valid dictionary.")
                    }
                    val target = File(context.filesDir, UPDATED_FILE)
                    val temp = File(context.filesDir, "$UPDATED_FILE.tmp")
                    temp.writeText(text)
                    if (!temp.renameTo(target)) {
                        target.writeText(text)
                        temp.delete()
                    }
                    prefs.dictionaryEtag = connection.getHeaderField("ETag").orEmpty()
                    prefs.dictionaryVersion = version(text)
                    Result.Updated(version(text), count(text))
                }
                404 -> Result.Failed("GitHub returned 404 - the repository must be public.")
                else -> Result.Failed("GitHub returned HTTP ${connection.responseCode}.")
            }
        } catch (t: Throwable) {
            Result.Failed("Could not reach GitHub: ${t.message ?: "network error"}")
        } finally {
            connection.disconnect()
        }
    }
}

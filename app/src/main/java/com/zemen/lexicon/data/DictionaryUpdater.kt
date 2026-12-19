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
    const val RAW_SIGNATURE_URL =
        "https://raw.githubusercontent.com/biniyamgelebo/zemen-dictionary/main/app/src/main/assets/dictionary.json.sig"

    /**
     * Public half of the dictionary signing key. The private key is kept
     * offline, so compromising the GitHub account is not enough to publish a
     * malicious dictionary. Sign after every dictionary rebuild with
     * tools/sign_dictionary.sh.
     */
    const val PUBLIC_KEY_BASE64 =
        "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEyWC80qRTn4s+wn48PrtLirzJsocFgAIj3Y4kgJj+iNPQTzkWk0EgqzOxWF3jujpuicPB5ES3LSpiEeL1oXC1GA=="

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
     * True when [signatureBase64] is a valid ECDSA-P256/SHA-256 signature of
     * [data] by the holder of the dictionary signing key.
     */
    @OptIn(kotlin.io.encoding.ExperimentalEncodingApi::class)
    fun verifySignature(
        data: ByteArray,
        signatureBase64: String,
        publicKeyBase64: String = PUBLIC_KEY_BASE64,
    ): Boolean = try {
        val keyBytes = kotlin.io.encoding.Base64.decode(publicKeyBase64)
        val publicKey = java.security.KeyFactory.getInstance("EC")
            .generatePublic(java.security.spec.X509EncodedKeySpec(keyBytes))
        val verifier = java.security.Signature.getInstance("SHA256withECDSA")
        verifier.initVerify(publicKey)
        verifier.update(data)
        verifier.verify(kotlin.io.encoding.Base64.decode(signatureBase64))
    } catch (t: Throwable) {
        false
    }

    private fun fetchSignature(): String? {
        val connection = try {
            URL(RAW_SIGNATURE_URL).openConnection() as HttpURLConnection
        } catch (t: Throwable) {
            return null
        }
        connection.connectTimeout = 10_000
        connection.readTimeout = 10_000
        connection.setRequestProperty("User-Agent", "ZemenLexicon/1.0 (Android)")
        return try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText().take(4096) }.trim()
            } else null
        } catch (t: Throwable) {
            null
        } finally {
            connection.disconnect()
        }
    }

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
                    val bytes = connection.inputStream.use { stream ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            val read = stream.read(buffer)
                            if (read < 0) break
                            out.write(buffer, 0, read)
                            if (out.size() > MAX_DICTIONARY_BYTES) return Result.Failed("The download is too large.")
                        }
                        out.toByteArray()
                    }
                    // Only updates signed by the owner of the offline signing
                    // key are accepted, so a compromised GitHub account cannot
                    // inject a malicious dictionary.
                    val signature = fetchSignature()
                        ?: return Result.Failed("No signature published - refusing the update.")
                    if (!verifySignature(bytes, signature)) {
                        return Result.Failed("Signature check failed - refusing the update.")
                    }
                    val text = String(bytes, Charsets.UTF_8)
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

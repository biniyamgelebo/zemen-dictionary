package com.zemen.lexicon

import com.zemen.lexicon.data.DictionaryUpdater
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64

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

    @Test
    fun publishedSignatureMatchesBundledDictionary() {
        val data = File("src/main/assets/dictionary.json").readBytes()
        val signature = File("src/main/assets/dictionary.json.sig").readText().trim()
        assertTrue(DictionaryUpdater.verifySignature(data, signature))
    }

    @Test
    fun tamperedDictionaryIsRejected() {
        val data = File("src/main/assets/dictionary.json").readBytes()
        val signature = File("src/main/assets/dictionary.json.sig").readText().trim()
        val tampered = data.copyOf()
        tampered[tampered.size / 2] = (tampered[tampered.size / 2] + 1).toByte()
        assertFalse(DictionaryUpdater.verifySignature(tampered, signature))
    }

    @Test
    fun foreignKeysAreNotTrusted() {
        val data = "hello dictionary".toByteArray()
        val pair = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
        val signer = Signature.getInstance("SHA256withECDSA").apply {
            initSign(pair.private)
            update(data)
        }
        val signature = Base64.getEncoder().encodeToString(signer.sign())
        val foreignKey = Base64.getEncoder().encodeToString(pair.public.encoded)
        assertTrue(DictionaryUpdater.verifySignature(data, signature, foreignKey))
        // The same valid signature must fail against the app's trusted key.
        assertFalse(DictionaryUpdater.verifySignature(data, signature))
    }
}

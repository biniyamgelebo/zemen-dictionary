package com.zemen.lexicon.data

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * Thin wrapper around Android TTS for English audio only: English examples and
 * English meanings are read with the English voice, and nothing else is ever
 * voiced with it.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)
    private var initialized = false

    var ready by mutableStateOf(false)
        private set
    var englishAvailable by mutableStateOf(false)
        private set
    var speaking by mutableStateOf(false)
        private set
    private var _speechRate by mutableFloatStateOf(0.92f)
    var speechRate: Float
        get() = _speechRate
        set(value) {
            _speechRate = value
            if (initialized) tts.setSpeechRate(value)
        }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        initialized = true
        val availability = tts.isLanguageAvailable(Locale.ENGLISH)
        englishAvailable = availability == TextToSpeech.LANG_AVAILABLE ||
            availability == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
            availability == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
        tts.language = Locale.ENGLISH
        tts.setSpeechRate(speechRate)
        tts.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                speaking = true
            }

            override fun onDone(utteranceId: String?) {
                speaking = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                speaking = false
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                speaking = false
            }
        })
        ready = true
    }

    /** Speaks English [text] with the English voice; returns false if unavailable. */
    fun speak(text: String): Boolean {
        if (!initialized || text.isBlank() || !englishAvailable) return false
        tts.language = Locale.ENGLISH
        tts.setSpeechRate(speechRate)
        speaking = true
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zemen-${System.currentTimeMillis()}")
        return true
    }

    fun stop() {
        if (initialized) tts.stop()
        speaking = false
    }

    fun shutdown() {
        if (initialized) {
            tts.stop()
            tts.shutdown()
            initialized = false
        }
    }
}

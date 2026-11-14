package com.pancoast.monstermath.ui.sound

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class SoundSpeechManager(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var pendingSpeech: String? = null

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                // Slightly higher pitch and cheerful rate for cute monster voice
                tts?.setPitch(1.35f)
                tts?.setSpeechRate(0.95f)
                isReady = true
                pendingSpeech?.let {
                    speak(it)
                    pendingSpeech = null
                }
            }
        }
    }

    fun speak(text: String) {
        if (isReady) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "monster_speech_${System.currentTimeMillis()}")
        } else {
            pendingSpeech = text
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}

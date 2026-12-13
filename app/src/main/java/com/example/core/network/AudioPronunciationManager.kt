package com.example.core.network

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.ui.theme.AppLanguage
import java.util.Locale

class AudioPronunciationManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var mediaPlayer: MediaPlayer? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (!ttsReady) {
                Log.w("AudioManager", "TextToSpeech initialization failed with status=$status")
            }
        }
    }

    fun speak(
        text: String,
        language: AppLanguage,
        slowMode: Boolean = false,
        britishEnglish: Boolean = false,
        licensedAudioUrl: String? = null
    ) {
        if (text.isBlank()) return
        if (!licensedAudioUrl.isNullOrBlank() && !slowMode && language == AppLanguage.ENGLISH) {
            playUrlWithFallback(licensedAudioUrl, text, language, slowMode, britishEnglish)
            return
        }
        speakWithTts(text, language, slowMode, britishEnglish)
    }

    private fun playUrlWithFallback(
        url: String,
        fallbackText: String,
        language: AppLanguage,
        slowMode: Boolean,
        britishEnglish: Boolean
    ) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { it.start() }
                setOnErrorListener { _, _, _ ->
                    speakWithTts(fallbackText, language, slowMode, britishEnglish)
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            Log.w("AudioManager", "Audio URL playback fallback to TTS", e)
            speakWithTts(fallbackText, language, slowMode, britishEnglish)
        }
    }

    private fun speakWithTts(
        text: String,
        language: AppLanguage,
        slowMode: Boolean,
        britishEnglish: Boolean
    ) {
        val engine = tts ?: return
        if (!ttsReady) return
        val locale = when (language) {
            AppLanguage.ENGLISH -> if (britishEnglish) Locale.UK else Locale.US
            AppLanguage.BANGLA -> Locale.Builder().setLanguage("bn").setRegion("BD").build()
            AppLanguage.ARABIC -> Locale.Builder().setLanguage("ar").setRegion("SA").build()
            AppLanguage.URDU -> Locale.Builder().setLanguage("ur").setRegion("PK").build()
        }
        val langResult = engine.setLanguage(locale)
        if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fall back to default locale if device lacks specific TTS voice pack
            engine.language = Locale.US
        }
        engine.setSpeechRate(if (slowMode) 0.62f else 1.0f)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "edulingo_${System.currentTimeMillis()}")
    }

    fun shutdown() {
        mediaPlayer?.release()
        mediaPlayer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}

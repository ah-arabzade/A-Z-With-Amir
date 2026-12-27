package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class EnglishTtsController(context: Context) {
    private var tts: TextToSpeech? = null
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.US)
                    _isReady.value = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                } else {
                    _isReady.value = false
                }
            }
        } catch (_: Throwable) {
            _isReady.value = false
        }
    }

    fun speak(text: String, slow: Boolean = false, enabled: Boolean = true): Boolean {
        if (!enabled || text.isBlank()) return false
        val engine = tts ?: return false
        if (!_isReady.value) return false
        return try {
            engine.setSpeechRate(if (slow) 0.65f else 0.92f)
            engine.setPitch(1.0f)
            val res = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "amir_${System.nanoTime()}")
            _isSpeaking.value = res == TextToSpeech.SUCCESS
            res == TextToSpeech.SUCCESS
        } catch (_: Throwable) {
            _isSpeaking.value = false
            false
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Safe ignore
        }
        _isSpeaking.value = false
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
            // Safe ignore
        }
        tts = null
        _isReady.value = false
    }
}

object PronunciationEvaluator {
    fun normalize(text: String): String =
        text.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    fun similarityScore(expected: String, spoken: String): Float {
        val expWords = normalize(expected).split(" ").filter { it.isNotBlank() }
        val spkWords = normalize(spoken).split(" ").filter { it.isNotBlank() }
        if (expWords.isEmpty() || spkWords.isEmpty()) return 0f
        val matched = expWords.count { word -> spkWords.contains(word) }
        return matched.toFloat() / expWords.size.toFloat()
    }

    fun isSpeechRecognitionAvailable(context: Context): Boolean {
        return try {
            SpeechRecognizer.isRecognitionAvailable(context)
        } catch (_: Throwable) {
            false
        }
    }

    fun startListening(
        context: Context,
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
    ): SpeechRecognizer? {
        if (!isSpeechRecognitionAvailable(context)) {
            onError("سرویس تشخیص گفتار روی این دستگاه در دسترس نیست.")
            return null
        }
        return try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                override fun onError(error: Int) {
                    onError("صدا واضح دریافت نشد. دوباره امتحان کن یا از تمرین هدایت‌شده استفاده کن.")
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    if (best.isBlank()) {
                        onError("کلمه‌ای تشخیص داده نشد.")
                    } else {
                        onResult(best)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if (!text.isNullOrBlank()) onPartial(text)
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 2)
            }
            recognizer.startListening(intent)
            recognizer
        } catch (_: Throwable) {
            onError("امکان راه‌اندازی میکروفون وجود ندارد.")
            null
        }
    }
}

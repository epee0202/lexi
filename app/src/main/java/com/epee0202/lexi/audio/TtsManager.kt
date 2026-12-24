package com.epee0202.lexi.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import com.epee0202.lexi.data.model.TtsAccent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class TtsManager(
    context: Context,
    initialAccent: TtsAccent = TtsAccent.US
) {
    private var tts: TextToSpeech? = null

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private val _accent = MutableStateFlow(initialAccent)
    val accent: StateFlow<TtsAccent> = _accent.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                _isReady.value = true
                applyLocale(_accent.value)
            } else {
                _isReady.value = false
                _statusMessage.value = "この端末では音声読み上げ(TTS)を初期化できませんでした。"
            }
        }
    }

    fun setAccent(newAccent: TtsAccent) {
        _accent.value = newAccent
        if (_isReady.value) {
            applyLocale(newAccent)
        }
    }

    private fun applyLocale(targetAccent: TtsAccent) {
        val engine = tts ?: return
        val result = engine.setLanguage(targetAccent.locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            _statusMessage.value =
                "${targetAccent.labelJa} の音声データが見つかりません。端末の音声設定をご確認ください。"
        } else {
            _statusMessage.value = null
            engine.setSpeechRate(0.95f)
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        val engine = tts
        if (engine == null || !_isReady.value) {
            _statusMessage.value = "音声エンジンを準備中です。少し待ってからもう一度お試しください。"
            return
        }
        applyLocale(_accent.value)
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        tts?.stop()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        _isReady.value = false
    }
}

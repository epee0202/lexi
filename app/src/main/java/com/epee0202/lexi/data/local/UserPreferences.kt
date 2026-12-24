package com.epee0202.lexi.data.local

import android.content.Context
import com.epee0202.lexi.data.model.AppSettings
import com.epee0202.lexi.data.model.TtsAccent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val accent = TtsAccent.fromCode(prefs.getString(KEY_TTS_ACCENT, TtsAccent.US.code))
        val timerSeconds = prefs.getInt(KEY_PART5_SECONDS, AppSettings.DEFAULT_PART5_SECONDS)
            .let { if (it == AppSettings.FAST_PART5_SECONDS) it else AppSettings.DEFAULT_PART5_SECONDS }
        return AppSettings(
            ttsAccent = accent,
            part5TimerSeconds = timerSeconds
        )
    }

    fun setTtsAccent(accent: TtsAccent) {
        prefs.edit().putString(KEY_TTS_ACCENT, accent.code).apply()
        _settings.value = _settings.value.copy(ttsAccent = accent)
    }

    fun setPart5TimerSeconds(seconds: Int) {
        val sanitized = if (seconds == AppSettings.FAST_PART5_SECONDS) {
            AppSettings.FAST_PART5_SECONDS
        } else {
            AppSettings.DEFAULT_PART5_SECONDS
        }
        prefs.edit().putInt(KEY_PART5_SECONDS, sanitized).apply()
        _settings.value = _settings.value.copy(part5TimerSeconds = sanitized)
    }

    companion object {
        private const val PREFS_NAME = "lexi_user_prefs"
        private const val KEY_TTS_ACCENT = "tts_accent"
        private const val KEY_PART5_SECONDS = "part5_timer_seconds"
    }
}

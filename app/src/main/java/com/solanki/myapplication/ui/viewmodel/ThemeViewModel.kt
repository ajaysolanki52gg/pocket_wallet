package com.solanki.myapplication.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.solanki.myapplication.ui.theme.AppThemeStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.random.Random

object ThemeScheduleHelper {
    const val MIN_DAYS = 3
    const val MAX_DAYS = 15

    fun nextSwitchDelayMillis(random: Random = Random): Long {
        val days = random.nextInt(MIN_DAYS, MAX_DAYS + 1)
        return TimeUnit.DAYS.toMillis(days.toLong())
    }

    fun pickDifferentStyle(current: AppThemeStyle, random: Random = Random): AppThemeStyle {
        val candidates = AppThemeStyle.entries.filter { it != current }
        return candidates.random(random)
    }
}

@HiltViewModel
class ThemeViewModel @Inject constructor(
    app: Application
) : ViewModel() {

    private val prefs = app.getSharedPreferences("ledger_prefs", Context.MODE_PRIVATE)

    private val _isDarkMode = MutableStateFlow(prefs.getBoolean("is_dark_mode", false))
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _themeStyle = MutableStateFlow(
        AppThemeStyle.fromId(prefs.getString("app_theme_style", AppThemeStyle.EMERALD.id))
    )
    val themeStyle: StateFlow<AppThemeStyle> = _themeStyle.asStateFlow()

    private val _isAutoShuffle = MutableStateFlow(prefs.getBoolean("auto_theme_shuffle", true))
    val isAutoShuffle: StateFlow<Boolean> = _isAutoShuffle.asStateFlow()

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPrefs, key ->
        when (key) {
            "is_dark_mode" -> _isDarkMode.value = sharedPrefs.getBoolean(key, false)
            "app_theme_style" -> _themeStyle.value = AppThemeStyle.fromId(sharedPrefs.getString(key, AppThemeStyle.EMERALD.id))
            "auto_theme_shuffle" -> _isAutoShuffle.value = sharedPrefs.getBoolean(key, true)
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(prefListener)
        evaluateScheduledThemeSwitch()
    }

    /**
     * Checks only on app launch whether the scheduled 3–15 day window has elapsed,
     * so themes never change unexpectedly while the user is actively using the app.
     */
    private fun evaluateScheduledThemeSwitch() {
        if (!_isAutoShuffle.value) return

        val now = System.currentTimeMillis()
        val nextSwitchAt = prefs.getLong("next_theme_switch_at", 0L)

        if (nextSwitchAt <= 0L) {
            prefs.edit()
                .putLong("next_theme_switch_at", now + ThemeScheduleHelper.nextSwitchDelayMillis())
                .apply()
        } else if (now >= nextSwitchAt) {
            val nextStyle = ThemeScheduleHelper.pickDifferentStyle(_themeStyle.value)
            _themeStyle.value = nextStyle
            prefs.edit()
                .putString("app_theme_style", nextStyle.id)
                .putLong("next_theme_switch_at", now + ThemeScheduleHelper.nextSwitchDelayMillis())
                .apply()
        }
    }

    override fun onCleared() {
        super.onCleared()
        prefs.unregisterOnSharedPreferenceChangeListener(prefListener)
    }
}

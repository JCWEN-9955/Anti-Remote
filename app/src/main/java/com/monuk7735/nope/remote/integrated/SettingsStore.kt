package com.monuk7735.nope.remote.integrated

import android.content.Context
import android.content.SharedPreferences
import com.monuk7735.nope.remote.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Options that apply to the remotes in the IR library and to every key press. */
data class KeyPreferences(
    val vibrate: Boolean = true,
    /** Camera and light remotes get a layout of their own. */
    val preferCustomUi: Boolean = true,
    val textButtonsOnly: Boolean = false,
    val androidTvVolumeKeys: Boolean = true,
    /** 0 shows arrow keys, 1 a touchpad. */
    val androidTvDpadMode: Int = 0,
)

/** Single source of truth for all settings. Every screen observes the same flows. */
class SettingsStore private constructor(private val context: Context) {

    private val _settings = MutableStateFlow(IntegratedRemotePrefs.load(context))
    val settings: StateFlow<IntegratedRemoteSettings> = _settings.asStateFlow()

    private val keyPrefs: SharedPreferences = context.getSharedPreferences(
        context.getString(R.string.shared_pref_app_settings),
        Context.MODE_PRIVATE,
    )
    private val vibrationKey = context.getString(R.string.pref_settings_vibration)

    private val _keyPreferences = MutableStateFlow(
        KeyPreferences(
            vibrate = keyPrefs.getBoolean(vibrationKey, true),
            preferCustomUi = keyPrefs.getBoolean(KEY_CUSTOM_UI, true),
            textButtonsOnly = keyPrefs.getBoolean(KEY_TEXT_ONLY, false),
            androidTvVolumeKeys = keyPrefs.getBoolean(KEY_VOLUME_KEYS, true),
            androidTvDpadMode = keyPrefs.getInt(KEY_DPAD_MODE, 0),
        ),
    )
    val keyPreferences: StateFlow<KeyPreferences> = _keyPreferences.asStateFlow()

    @Synchronized
    fun update(transform: (IntegratedRemoteSettings) -> IntegratedRemoteSettings) {
        val next = transform(_settings.value)
        if (next == _settings.value) return
        _settings.value = next
        IntegratedRemotePrefs.save(context, next)
    }

    @Synchronized
    fun updateKeys(transform: (KeyPreferences) -> KeyPreferences) {
        val next = transform(_keyPreferences.value)
        _keyPreferences.value = next
        keyPrefs.edit()
            .putBoolean(vibrationKey, next.vibrate)
            .putBoolean(KEY_CUSTOM_UI, next.preferCustomUi)
            .putBoolean(KEY_TEXT_ONLY, next.textButtonsOnly)
            .putBoolean(KEY_VOLUME_KEYS, next.androidTvVolumeKeys)
            .putInt(KEY_DPAD_MODE, next.androidTvDpadMode)
            .apply()
    }

    companion object {
        private const val KEY_CUSTOM_UI = "pref_prefer_custom_ui_global"
        private const val KEY_TEXT_ONLY = "pref_text_buttons_only"
        private const val KEY_VOLUME_KEYS = "pref_android_tv_volume_keys"
        private const val KEY_DPAD_MODE = "pref_android_tv_dpad_mode"

        @Volatile
        private var instance: SettingsStore? = null

        fun get(context: Context): SettingsStore = instance ?: synchronized(this) {
            instance ?: SettingsStore(context.applicationContext).also { instance = it }
        }
    }
}

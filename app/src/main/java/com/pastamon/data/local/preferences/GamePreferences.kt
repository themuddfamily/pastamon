package com.pastamon.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GamePreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("pastamon_prefs", Context.MODE_PRIVATE)

    var musicVolume: Float
        get() = prefs.getFloat("music_volume", 1.0f)
        set(value) = prefs.edit { putFloat("music_volume", value) }

    var sfxVolume: Float
        get() = prefs.getFloat("sfx_volume", 1.0f)
        set(value) = prefs.edit { putFloat("sfx_volume", value) }

    var textSpeed: Int
        get() = prefs.getInt("text_speed", 1) // 0=slow, 1=normal, 2=fast
        set(value) = prefs.edit { putInt("text_speed", value) }

    var battleAnimations: Boolean
        get() = prefs.getBoolean("battle_animations", true)
        set(value) = prefs.edit { putBoolean("battle_animations", value) }

    // Save-integrity critical: use commit() so a crash immediately after a save
    // can't lose the flag that gates loading the user's save.
    var hasSaveFile: Boolean
        get() = prefs.getBoolean("has_save", false)
        @Suppress("ApplySharedPref")
        set(value) = prefs.edit(commit = true) { putBoolean("has_save", value) }

    // Save-integrity critical: paired with hasSaveFile to identify the active save.
    var lastPlayedTime: Long
        get() = prefs.getLong("last_played", 0L)
        @Suppress("ApplySharedPref")
        set(value) = prefs.edit(commit = true) { putLong("last_played", value) }
}

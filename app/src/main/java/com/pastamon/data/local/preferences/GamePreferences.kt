package com.pastamon.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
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
        set(value) = prefs.edit().putFloat("music_volume", value).apply()

    var sfxVolume: Float
        get() = prefs.getFloat("sfx_volume", 1.0f)
        set(value) = prefs.edit().putFloat("sfx_volume", value).apply()

    var textSpeed: Int
        get() = prefs.getInt("text_speed", 1) // 0=slow, 1=normal, 2=fast
        set(value) = prefs.edit().putInt("text_speed", value).apply()

    var battleAnimations: Boolean
        get() = prefs.getBoolean("battle_animations", true)
        set(value) = prefs.edit().putBoolean("battle_animations", value).apply()

    var hasSaveFile: Boolean
        get() = prefs.getBoolean("has_save", false)
        set(value) = prefs.edit().putBoolean("has_save", value).apply()

    var lastPlayedTime: Long
        get() = prefs.getLong("last_played", 0L)
        set(value) = prefs.edit().putLong("last_played", value).apply()
}

package com.pastamon.engine.audio

import com.pastamon.R

/**
 * Single registry mapping audio identifiers to raw resource ids.
 *
 * All tracks and sound effects are backed by chiptune-style assets in
 * res/raw/. New audio enums must be mapped here to be audible.
 */
object AudioAssets {

    /**
     * Returns the raw resource id for a music track, or null if no asset
     * has been registered for it yet.
     */
    fun musicResId(track: MusicTrack): Int? {
        return when (track) {
            MusicTrack.TITLE_THEME -> R.raw.music_title_theme
            MusicTrack.OVERWORLD_THEME -> R.raw.music_overworld_theme
            MusicTrack.BATTLE_THEME -> R.raw.music_battle_theme
            MusicTrack.RESTAURANT_THEME -> R.raw.music_restaurant_theme
            MusicTrack.VICTORY_THEME -> R.raw.music_victory_theme
        }
    }

    /**
     * Returns the raw resource id for a sound effect, or null if no asset
     * has been registered for it yet.
     */
    fun sfxResId(sound: SfxSound): Int? {
        return when (sound) {
            SfxSound.BUTTON_CLICK -> R.raw.sfx_button_click
            SfxSound.MENU_OPEN -> R.raw.sfx_menu_open
            SfxSound.MENU_CLOSE -> R.raw.sfx_menu_close
            SfxSound.ATTACK_HIT -> R.raw.sfx_attack_hit
            SfxSound.CATCH_SUCCESS -> R.raw.sfx_catch_success
            SfxSound.CATCH_FAIL -> R.raw.sfx_catch_fail
            SfxSound.COOKING_COMPLETE -> R.raw.sfx_cooking_complete
            SfxSound.LEVEL_UP -> R.raw.sfx_level_up
        }
    }
}

package com.pastamon.engine.audio

/**
 * Background music tracks available in the game.
 * Add new entries here and register their resources in [AudioAssets].
 */
enum class MusicTrack {
    TITLE_THEME,
    OVERWORLD_THEME,
    BATTLE_THEME,
    RESTAURANT_THEME,
    VICTORY_THEME
}

/**
 * Sound effects available in the game.
 * Add new entries here and register their resources in [AudioAssets].
 */
enum class SfxSound {
    BUTTON_CLICK,
    MENU_OPEN,
    MENU_CLOSE,
    ATTACK_HIT,
    CATCH_SUCCESS,
    CATCH_FAIL,
    COOKING_COMPLETE,
    LEVEL_UP
}

/**
 * Abstraction over the game's audio playback.
 *
 * Implementations must no-op gracefully when a track or sound has no
 * registered asset, so call sites can be wired up before audio files exist.
 */
interface AudioEngine {

    /**
     * Starts looping playback of the given music track.
     * Restarting the currently playing track is a no-op.
     */
    fun playMusic(track: MusicTrack)

    /**
     * Stops the current music track and releases its player.
     */
    fun stopMusic()

    /**
     * Pauses the current music track, if playing.
     */
    fun pauseMusic()

    /**
     * Resumes the current music track, if paused.
     */
    fun resumeMusic()

    /**
     * Plays a one-shot sound effect.
     */
    fun playSfx(sound: SfxSound)

    /**
     * Sets the music volume (0.0 to 1.0). Applies immediately to playing music.
     */
    fun setMusicVolume(volume: Float)

    /**
     * Sets the sound effect volume (0.0 to 1.0).
     */
    fun setSfxVolume(volume: Float)

    /**
     * Releases all audio resources. The engine cannot be used afterwards.
     */
    fun release()
}

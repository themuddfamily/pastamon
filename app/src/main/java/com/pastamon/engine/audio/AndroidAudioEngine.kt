package com.pastamon.engine.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.pastamon.data.local.preferences.GamePreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * [AudioEngine] implementation backed by [MediaPlayer] for looping music
 * and [SoundPool] for short sound effects.
 *
 * Volumes are initialized from [GamePreferences] so playback always starts
 * at the user's saved settings. Tracks and sounds without a registered
 * asset in [AudioAssets] no-op gracefully.
 */
@Singleton
class AndroidAudioEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    gamePreferences: GamePreferences
) : AudioEngine {

    private var musicVolume: Float = gamePreferences.musicVolume.coerceIn(0f, 1f)
    private var sfxVolume: Float = gamePreferences.sfxVolume.coerceIn(0f, 1f)

    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: MusicTrack? = null

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_SFX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    // Loaded SoundPool sample ids, keyed by sound effect
    private val loadedSounds = mutableMapOf<SfxSound, Int>()

    // Sample ids still loading that should play once ready
    private val pendingPlays = mutableSetOf<Int>()

    private var released = false

    init {
        soundPool.setOnLoadCompleteListener { pool, sampleId, status ->
            if (status == 0 && pendingPlays.remove(sampleId)) {
                pool.play(sampleId, sfxVolume, sfxVolume, 1, 0, 1f)
            }
        }
    }

    override fun playMusic(track: MusicTrack) {
        if (released) return

        // Already prepared? Resume instead of restarting from the beginning
        if (track == currentTrack && mediaPlayer != null) {
            resumeMusic()
            return
        }

        stopMusic()

        val resId = AudioAssets.musicResId(track) ?: return
        val player = MediaPlayer.create(context, resId) ?: return
        player.isLooping = true
        player.setVolume(musicVolume, musicVolume)
        player.start()

        mediaPlayer = player
        currentTrack = track
    }

    override fun stopMusic() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.stop()
            }
            player.release()
        }
        mediaPlayer = null
        currentTrack = null
    }

    override fun pauseMusic() {
        mediaPlayer?.let { player ->
            if (player.isPlaying) {
                player.pause()
            }
        }
    }

    override fun resumeMusic() {
        if (released) return
        mediaPlayer?.let { player ->
            if (!player.isPlaying) {
                player.start()
            }
        }
    }

    override fun playSfx(sound: SfxSound) {
        if (released) return

        val loadedId = loadedSounds[sound]
        if (loadedId != null) {
            soundPool.play(loadedId, sfxVolume, sfxVolume, 1, 0, 1f)
            return
        }

        // Load on first use; the load-complete listener plays it once ready
        val resId = AudioAssets.sfxResId(sound) ?: return
        val sampleId = soundPool.load(context, resId, 1)
        loadedSounds[sound] = sampleId
        pendingPlays.add(sampleId)
    }

    override fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(musicVolume, musicVolume)
    }

    override fun setSfxVolume(volume: Float) {
        sfxVolume = volume.coerceIn(0f, 1f)
    }

    override fun release() {
        if (released) return
        released = true
        stopMusic()
        pendingPlays.clear()
        loadedSounds.clear()
        soundPool.release()
    }

    companion object {
        private const val MAX_SFX_STREAMS = 4
    }
}

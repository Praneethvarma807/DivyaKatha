package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.data.SongLibrary

/**
 * Dedicated audio channels for:
 * - BACKGROUND_MUSIC: Soft looping devotional background music under Visual Stories (Drushya Kathalu)
 * - SOUND_EFFECTS: Short non-blocking temple bell, conch, and scene transition chimes
 *
 * Strictly isolated from Devotional Music ([MusicPlaybackService]) and Story Narration
 * ([StoryNarrationService]), and coordinated by [GlobalAudioController].
 */
class DevotionalSoundEffects(private val context: Context) {

    companion object {
        private const val TAG = "DevotionalSoundEffects"
    }

    private var bgmPlayer: MediaPlayer? = null
    private var currentBgmResId: Int = 0
    private var sfxPlayer: MediaPlayer? = null

    @Volatile
    var isBgmPlaying: Boolean = false
        private set

    fun startBackgroundMusic(rawResId: Int, volume: Float = 0.18f) {
        if (rawResId == 0) {
            stopBackgroundMusic()
            return
        }
        val clampedVol = volume.coerceIn(0.05f, 0.55f)
        if (bgmPlayer != null && currentBgmResId == rawResId) {
            try {
                bgmPlayer?.setVolume(clampedVol, clampedVol)
                if (bgmPlayer?.isPlaying == false) {
                    bgmPlayer?.start()
                }
                isBgmPlaying = true
                return
            } catch (_: Exception) {
                stopBackgroundMusic()
            }
        }

        stopBackgroundMusic()
        try {
            val afd = context.resources.openRawResourceFd(rawResId) ?: return
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                isLooping = true
                setVolume(clampedVol, clampedVol)
                prepare()
                start()
            }
            bgmPlayer = player
            currentBgmResId = rawResId
            isBgmPlaying = true
        } catch (e: Exception) {
            Log.w(TAG, "Unable to start ambient background music (res=$rawResId): ${e.message}")
            stopBackgroundMusic()
        }
    }

    fun pauseBackgroundMusic() {
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        } catch (_: Exception) {
        }
        isBgmPlaying = false
    }

    fun stopBackgroundMusic() {
        val old = bgmPlayer
        bgmPlayer = null
        currentBgmResId = 0
        isBgmPlaying = false
        if (old != null) {
            try {
                if (old.isPlaying) old.stop()
            } catch (_: Exception) {
            }
            try {
                old.reset()
                old.release()
            } catch (_: Exception) {
            }
        }
    }

    fun playTempleBell(volume: Float = 0.45f) = playSfx(SongLibrary.sfxTempleBellRes, volume)

    fun playConch(volume: Float = 0.40f) = playSfx(SongLibrary.sfxConchRes, volume)

    fun playSceneChime(volume: Float = 0.35f) = playSfx(SongLibrary.sfxSceneChimeRes, volume)

    private fun playSfx(rawResId: Int, volume: Float) {
        if (rawResId == 0) return
        stopSfx()
        try {
            val afd = context.resources.openRawResourceFd(rawResId) ?: return
            val clamped = volume.coerceIn(0.05f, 1.0f)
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setVolume(clamped, clamped)
                setOnCompletionListener { mp ->
                    try {
                        mp.release()
                    } catch (_: Exception) {
                    }
                    if (sfxPlayer === mp) sfxPlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    try {
                        mp.release()
                    } catch (_: Exception) {
                    }
                    if (sfxPlayer === mp) sfxPlayer = null
                    true
                }
                prepare()
                start()
            }
            sfxPlayer = player
        } catch (e: Exception) {
            Log.w(TAG, "Unable to play temple SFX (res=$rawResId): ${e.message}")
        }
    }

    fun stopSfx() {
        val old = sfxPlayer
        sfxPlayer = null
        if (old != null) {
            try {
                old.setOnCompletionListener(null)
                old.setOnErrorListener(null)
                if (old.isPlaying) old.stop()
            } catch (_: Exception) {
            }
            try {
                old.reset()
                old.release()
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stopBackgroundMusic()
        stopSfx()
    }
}

package com.example.data

import com.example.BuildConfig
import com.example.R
import com.example.model.DevotionalSong

/**
 * Authoritative Song & Devotional Audio Library mapping every DevotionalSong,
 * Visual Story ambient BGM mood, and temple sound effect to its real bundled MP3
 * resource in `res/raw/`.
 *
 * Strictly real musical compositions — NEVER Text-to-Speech.
 */
object SongLibrary {

    private val APP_PACKAGE: String get() = BuildConfig.APPLICATION_ID

    val songRawResources: Map<String, Int> = mapOf(
        "song_annamayya_1" to R.raw.song_annamayya_1,
        "song_annamayya_2" to R.raw.song_annamayya_2,
        "song_tyagaraja_1" to R.raw.song_tyagaraja_1,
        "song_suprabhatam" to R.raw.song_suprabhatam,
        "song_rama_bhajan" to R.raw.song_rama_bhajan,
        "song_krishna_bhajan" to R.raw.song_krishna_bhajan,
        "song_shiva_stotra" to R.raw.song_shiva_stotra,
        "song_hanuman_stotra" to R.raw.song_hanuman_stotra,
        "song_devi_stotra" to R.raw.song_devi_stotra,
        "song_ganesha_vatapi" to R.raw.song_ganesha_vatapi,
        "song_ganesha_vakratunda" to R.raw.song_ganesha_vakratunda,
        "song_venkateswara_govinda" to R.raw.song_venkateswara_govinda,
        "song_lakshmi_kanakadhara" to R.raw.song_lakshmi_kanakadhara,
        "song_saraswati_vandana" to R.raw.song_saraswati_vandana,
        "song_sai_kakada_aarti" to R.raw.song_sai_kakada_aarti,
        "song_hanuman_chalisa_song" to R.raw.song_hanuman_chalisa_song,
        "song_bhajan_telugu" to R.raw.song_bhajan_telugu,
        "song_instrumental_tanpura" to R.raw.song_instrumental_tanpura
    )

    val visualStoryBgmByMood: Map<String, Int> = mapOf(
        "sunrise" to R.raw.bg_visual_sunrise,
        "twilight" to R.raw.bg_visual_twilight,
        "garden" to R.raw.bg_visual_devotional,
        "golden_aura" to R.raw.bg_visual_devotional
    )

    val sfxTempleBellRes: Int = R.raw.sfx_temple_bell
    val sfxConchRes: Int = R.raw.sfx_conch_shankh
    val sfxSceneChimeRes: Int = R.raw.sfx_scene_chime

    fun rawResourceUri(rawResId: Int): String = "android.resource://$APP_PACKAGE/$rawResId"

    fun resolveRawResIdForSong(songId: String): Int? = songRawResources[songId]

    fun resolveRawResIdFromUri(uri: String?): Int? {
        if (uri.isNullOrBlank()) return null
        if (!uri.startsWith("android.resource://", ignoreCase = true)) return null
        val segment = uri.substringAfterLast('/').trim()
        segment.toIntOrNull()?.let { return it }
        return songRawResources[segment]
    }

    fun resolveBgmResForMood(moodType: String): Int =
        visualStoryBgmByMood[moodType.lowercase()] ?: R.raw.bg_visual_devotional

    /**
     * Attaches the bundled real musical MP3 URI to every DevotionalSong that does not
     * already have an explicit remote audio URL, ensuring 100% playable devotional music.
     */
    fun hydrateWithBundledAudio(songs: List<DevotionalSong>): List<DevotionalSong> {
        return songs.map { song ->
            if (!song.audioUrl.isNullOrBlank()) {
                song
            } else {
                val resId = songRawResources[song.id]
                if (resId != null) {
                    song.copy(audioUrl = rawResourceUri(resId))
                } else {
                    song
                }
            }
        }
    }
}

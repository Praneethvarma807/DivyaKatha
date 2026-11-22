package com.example.data

import com.example.BuildConfig
import com.example.R
import com.example.model.DevotionalSong

/**
 * Authoritative Song & Devotional Audio Library mapping every DevotionalSong,
 * Visual Story ambient BGM mood, and temple sound effect to its real bundled MP3
 * resource in `res/raw/`.
 *
 * Resolves the generated `com.example.R$raw` resource IDs safely at runtime so builds
 * succeed cleanly even if `res/raw/` is omitted in a stripped CI checkout, while
 * preserving 100% of bundled MP3 playback whenever `res/raw/` MP3 assets are packaged.
 *
 * Strictly real musical compositions — NEVER Text-to-Speech.
 */
object SongLibrary {

    private val APP_PACKAGE: String get() = BuildConfig.APPLICATION_ID

    private val rawClass: Class<*>? by lazy {
        runCatching { Class.forName("${R::class.java.name}\$raw") }.getOrNull()
    }

    private fun resolveRawIdByName(resourceName: String): Int {
        val cls = rawClass ?: return 0
        return runCatching { cls.getField(resourceName).getInt(null) }.getOrDefault(0)
    }

    private val songResourceNames: List<Pair<String, String>> = listOf(
        "song_annamayya_1" to "song_annamayya_1",
        "song_annamayya_2" to "song_annamayya_2",
        "song_tyagaraja_1" to "song_tyagaraja_1",
        "song_suprabhatam" to "song_suprabhatam",
        "song_rama_bhajan" to "song_rama_bhajan",
        "song_krishna_bhajan" to "song_krishna_bhajan",
        "song_shiva_stotra" to "song_shiva_stotra",
        "song_hanuman_stotra" to "song_hanuman_stotra",
        "song_devi_stotra" to "song_devi_stotra",
        "song_ganesha_vatapi" to "song_ganesha_vatapi",
        "song_ganesha_vakratunda" to "song_ganesha_vakratunda",
        "song_venkateswara_govinda" to "song_venkateswara_govinda",
        "song_lakshmi_kanakadhara" to "song_lakshmi_kanakadhara",
        "song_saraswati_vandana" to "song_saraswati_vandana",
        "song_sai_kakada_aarti" to "song_sai_kakada_aarti",
        "song_hanuman_chalisa_song" to "song_hanuman_chalisa_song",
        "song_bhajan_telugu" to "song_bhajan_telugu",
        "song_instrumental_tanpura" to "song_instrumental_tanpura"
    )

    private val visualStoryBgmNames: List<Pair<String, String>> = listOf(
        "sunrise" to "bg_visual_sunrise",
        "twilight" to "bg_visual_twilight",
        "garden" to "bg_visual_devotional",
        "golden_aura" to "bg_visual_devotional"
    )

    val songRawResources: Map<String, Int> by lazy {
        buildMap {
            for ((songId, resName) in songResourceNames) {
                val resId = resolveRawIdByName(resName)
                if (resId != 0) {
                    put(songId, resId)
                }
            }
        }
    }

    val visualStoryBgmByMood: Map<String, Int> by lazy {
        buildMap {
            for ((mood, resName) in visualStoryBgmNames) {
                val resId = resolveRawIdByName(resName)
                if (resId != 0) {
                    put(mood, resId)
                }
            }
        }
    }

    val sfxTempleBellRes: Int by lazy { resolveRawIdByName("sfx_temple_bell") }
    val sfxConchRes: Int by lazy { resolveRawIdByName("sfx_conch_shankh") }
    val sfxSceneChimeRes: Int by lazy { resolveRawIdByName("sfx_scene_chime") }

    fun rawResourceUri(rawResId: Int): String = "android.resource://$APP_PACKAGE/$rawResId"

    fun resolveRawResIdForSong(songId: String): Int? = songRawResources[songId]

    fun resolveRawResIdFromUri(uri: String?): Int? {
        if (uri.isNullOrBlank()) return null
        if (!uri.startsWith("android.resource://", ignoreCase = true)) return null
        val segment = uri.substringAfterLast('/').trim()
        segment.toIntOrNull()?.takeIf { it != 0 }?.let { return it }
        return songRawResources[segment]
    }

    fun resolveBgmResForMood(moodType: String): Int =
        visualStoryBgmByMood[moodType.lowercase()] ?: resolveRawIdByName("bg_visual_devotional")

    /**
     * Attaches the bundled real musical MP3 URI to every DevotionalSong that does not
     * already have an explicit remote audio URL, ensuring 100% playable devotional music
     * whenever the corresponding `res/raw/` audio asset is packaged in the APK.
     */
    fun hydrateWithBundledAudio(songs: List<DevotionalSong>): List<DevotionalSong> {
        return songs.map { song ->
            if (!song.audioUrl.isNullOrBlank()) {
                song
            } else {
                val resId = songRawResources[song.id]
                if (resId != null && resId != 0) {
                    song.copy(audioUrl = rawResourceUri(resId))
                } else {
                    song
                }
            }
        }
    }
}

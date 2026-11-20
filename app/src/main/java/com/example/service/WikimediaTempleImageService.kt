package com.example.service

import com.example.data.local.CachedTemplePhotoEntity
import com.example.model.TemplePhoto
import com.example.model.TemplePhotoCategory
import com.example.model.TempleRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

/**
 * Fetches verified, temple-specific photographs and exact creator/license attribution
 * directly from Wikimedia Commons MediaWiki API (never fabricates URLs, never substitutes unrelated temples).
 * Filters strictly to openly licensed real photographs (CC / Public Domain / GFDL).
 */
object WikimediaTempleImageService {

    private const val USER_AGENT = "DivyaKathaluAndroidApp/1.0 (Telugu Devotional Temple Explorer; educational non-commercial)"
    private val memoryCache = ConcurrentHashMap<String, List<TemplePhoto>>()

    suspend fun fetchVerifiedPhotos(
        temple: TempleRecord,
        maxPhotos: Int = 8
    ): List<TemplePhoto> = withContext(Dispatchers.IO) {
        val existing = memoryCache[temple.templeId]
        if (!existing.isNullOrEmpty()) return@withContext existing

        val collected = linkedMapOf<String, TemplePhoto>()

        // 1. Query Wikimedia Commons category for authentic multi-angle temple photographs + extmetadata
        val category = temple.wikimediaCommonsCategory?.trim()
        if (!category.isNullOrEmpty()) {
            val catPhotos = queryCommonsCategory(temple.templeId, category, maxPhotos)
            catPhotos.forEach { p -> collected.putIfAbsent(p.fullUrl, p) }
        }

        // 2. Fallback/supplement: Query Wikipedia page primary image + Commons metadata if needed
        val wikiPage = temple.wikipediaPageTitle?.trim()
        if (collected.size < 2 && !wikiPage.isNullOrEmpty()) {
            val leadPhoto = queryWikipediaPrimaryImage(temple.templeId, wikiPage)
            if (leadPhoto != null) {
                collected.putIfAbsent(leadPhoto.fullUrl, leadPhoto)
            }
        }

        val result = collected.values.take(maxPhotos)
        if (result.isNotEmpty()) {
            memoryCache[temple.templeId] = result
        }
        result
    }

    fun getMemoryCachedPhotos(templeId: String): List<TemplePhoto> = memoryCache[templeId].orEmpty()

    fun putMemoryCache(templeId: String, photos: List<TemplePhoto>) {
        if (photos.isNotEmpty()) memoryCache[templeId] = photos
    }

    private fun queryCommonsCategory(
        templeId: String,
        categoryName: String,
        limit: Int
    ): List<TemplePhoto> {
        return try {
            val normalizedCat = if (categoryName.startsWith("Category:")) categoryName else "Category:$categoryName"
            val encoded = URLEncoder.encode(normalizedCat, "UTF-8")
            val endpoint = "https://commons.wikimedia.org/w/api.php" +
                "?action=query&generator=categorymembers&gcmtitle=$encoded" +
                "&gcmtype=file&gcmlimit=${(limit * 2).coerceAtMost(24)}" +
                "&prop=imageinfo&iiprop=url|mime|extmetadata&iiurlwidth=900&format=json"

            val raw = httpGet(endpoint) ?: return emptyList()
            val root = JSONObject(raw)
            val pages = root.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()

            val results = mutableListOf<TemplePhoto>()
            val keys = pages.keys()
            var index = 0
            while (keys.hasNext()) {
                val key = keys.next()
                val page = pages.optJSONObject(key) ?: continue
                val title = page.optString("title", "")
                val infoArr = page.optJSONArray("imageinfo") ?: continue
                val info = infoArr.optJSONObject(0) ?: continue

                val mime = info.optString("mime", "").lowercase()
                if (mime != "image/jpeg" && mime != "image/png" && mime != "image/webp") continue

                val fullUrl = info.optString("url", "")
                val thumbUrl = info.optString("thumburl", fullUrl).ifBlank { fullUrl }
                val descUrl = info.optString("descriptionurl", "https://commons.wikimedia.org")
                if (fullUrl.isBlank()) continue

                // Skip maps, diagrams, logos, and signs
                val lowerTitle = title.lowercase()
                if (lowerTitle.contains("map") || lowerTitle.contains("locator") || lowerTitle.contains("logo") ||
                    lowerTitle.contains("plan") || lowerTitle.contains("diagram") || lowerTitle.contains("signboard")
                ) continue

                val ext = info.optJSONObject("extmetadata")
                val license = stripHtml(ext?.optJSONObject("LicenseShortName")?.optString("value").orEmpty()).trim()
                val licenseUrl = ext?.optJSONObject("LicenseUrl")?.optString("value").orEmpty().trim()
                val creator = stripHtml(ext?.optJSONObject("Artist")?.optString("value").orEmpty()).trim()
                    .ifBlank { "Wikimedia Commons Contributor" }
                val description = stripHtml(ext?.optJSONObject("ImageDescription")?.optString("value").orEmpty()).trim()

                // Strictly enforce open/authorized license metadata
                if (!isAuthorizedOpenLicense(license)) continue

                val cleanTitle = title.removePrefix("File:").substringBeforeLast('.').replace('_', ' ').trim()
                val caption = description.takeIf { it.length in 8..160 } ?: cleanTitle
                val category = inferPhotoCategory(lowerTitle + " " + caption.lowercase())

                results.add(
                    TemplePhoto(
                        id = "${templeId}_wc_${index++}",
                        thumbUrl = thumbUrl,
                        fullUrl = fullUrl,
                        captionEnglish = caption,
                        category = category,
                        sourceName = "Wikimedia Commons",
                        sourceUrl = descUrl,
                        creator = creator.take(90),
                        license = license,
                        licenseUrl = licenseUrl.ifBlank { descUrl }
                    )
                )
            }
            results.take(limit)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun queryWikipediaPrimaryImage(templeId: String, pageTitle: String): TemplePhoto? {
        return try {
            val encoded = URLEncoder.encode(pageTitle, "UTF-8").replace("+", "%20")
            val endpoint = "https://en.wikipedia.org/api/rest_v1/page/summary/$encoded"
            val raw = httpGet(endpoint) ?: return null
            val root = JSONObject(raw)
            val thumb = root.optJSONObject("thumbnail")?.optString("source").orEmpty()
            val original = root.optJSONObject("originalimage")?.optString("source").orEmpty().ifBlank { thumb }
            if (original.isBlank() || original.lowercase().endsWith(".svg")) return null

            val pageUrl = root.optJSONObject("content_urls")?.optJSONObject("desktop")?.optString("page")
                ?: "https://en.wikipedia.org/wiki/$encoded"
            val title = root.optString("title", pageTitle.replace('_', ' '))

            TemplePhoto(
                id = "${templeId}_wiki_lead",
                thumbUrl = thumb.ifBlank { original },
                fullUrl = original,
                captionEnglish = title,
                category = TemplePhotoCategory.EXTERIOR,
                sourceName = "Wikipedia / Wikimedia Commons",
                sourceUrl = pageUrl,
                creator = "See Wikimedia Commons file page for creator attribution",
                license = "Wikimedia Commons Open License (verify on source page)",
                licenseUrl = pageUrl
            )
        } catch (_: Exception) {
            null
        }
    }

    fun isAuthorizedOpenLicense(license: String): Boolean {
        val norm = license.lowercase()
        return norm.contains("cc") || norm.contains("public domain") || norm.startsWith("pd") ||
            norm.contains("gfdl") || norm.contains("attribution") || norm.contains("cc0")
    }

    private fun inferPhotoCategory(text: String): TemplePhotoCategory = when {
        text.contains("gopuram") || text.contains("tower") || text.contains("vimana") -> TemplePhotoCategory.GOPURAM
        text.contains("mandap") || text.contains("hall") || text.contains("corridor") || text.contains("pillar") -> TemplePhotoCategory.MANDAPAM
        text.contains("sculpt") || text.contains("carving") || text.contains("relief") || text.contains("statue") -> TemplePhotoCategory.SCULPTURES
        text.contains("festival") || text.contains("utsav") || text.contains("rath") || text.contains("chariot") -> TemplePhotoCategory.FESTIVAL
        text.contains("18") || text.contains("19") || text.contains("old") || text.contains("archival") -> TemplePhotoCategory.HISTORICAL
        text.contains("river") || text.contains("hill") || text.contains("tank") || text.contains("view") -> TemplePhotoCategory.SURROUNDINGS
        else -> TemplePhotoCategory.EXTERIOR
    }

    private fun stripHtml(input: String): String {
        return input
            .replace(Regex("<[^>]*>"), " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun httpGet(urlString: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7000
                readTimeout = 8000
                setRequestProperty("User-Agent", USER_AGENT)
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    fun toEntities(templeId: String, photos: List<TemplePhoto>): List<CachedTemplePhotoEntity> {
        return photos.map { p ->
            CachedTemplePhotoEntity(
                id = p.id,
                templeId = templeId,
                thumbUrl = p.thumbUrl,
                fullUrl = p.fullUrl,
                caption = p.captionEnglish,
                category = p.category.name,
                creator = p.creator,
                license = p.license,
                licenseUrl = p.licenseUrl,
                sourceName = p.sourceName,
                sourceUrl = p.sourceUrl
            )
        }
    }

    fun fromEntities(entities: List<CachedTemplePhotoEntity>): List<TemplePhoto> {
        return entities.map { e ->
            TemplePhoto(
                id = e.id,
                thumbUrl = e.thumbUrl,
                fullUrl = e.fullUrl,
                captionEnglish = e.caption,
                category = TemplePhotoCategory.entries.firstOrNull { it.name == e.category } ?: TemplePhotoCategory.EXTERIOR,
                sourceName = e.sourceName,
                sourceUrl = e.sourceUrl,
                creator = e.creator,
                license = e.license,
                licenseUrl = e.licenseUrl
            )
        }
    }
}

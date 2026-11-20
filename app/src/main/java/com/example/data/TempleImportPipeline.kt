package com.example.data

import com.example.model.AppLanguage
import com.example.model.TempleArchitectureInfo
import com.example.model.TempleCategory
import com.example.model.TempleCollectionType
import com.example.model.TempleFestivalAndRituals
import com.example.model.TempleHistorySection
import com.example.model.TempleRecord
import com.example.model.TempleReference
import com.example.model.TempleVisitorInfo
import org.json.JSONArray
import org.json.JSONObject

data class TempleImportResult(
    val imported: List<TempleRecord>,
    val errors: List<String>
)

/**
 * Reusable Content-Import Pipeline for adding verified temple records via JSON
 * (from backend exports, maintainer updates, or Firestore sync payloads) without modifying app code.
 * Enforces strict validation: rejects fabricated coordinates (0,0), missing source references, or missing history.
 */
object TempleImportPipeline {

    fun parseAndValidateJsonArray(jsonPayload: String): TempleImportResult {
        val imported = mutableListOf<TempleRecord>()
        val errors = mutableListOf<String>()

        try {
            val trimmed = jsonPayload.trim()
            val array = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                JSONArray().put(JSONObject(trimmed))
            }

            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i)
                if (obj == null) {
                    errors.add("Entry #$i is not a valid JSON object.")
                    continue
                }
                val parsed = parseSingle(obj)
                if (parsed.second != null) {
                    errors.add("Entry #$i: ${parsed.second}")
                } else if (parsed.first != null) {
                    imported.add(parsed.first!!)
                }
            }
        } catch (e: Exception) {
            errors.add("Invalid JSON payload: ${e.message}")
        }

        return TempleImportResult(imported = imported, errors = errors)
    }

    private fun parseSingle(obj: JSONObject): Pair<TempleRecord?, String?> {
        val templeId = obj.optString("templeId").trim()
        val name = obj.optString("name").trim()
        val state = obj.optString("state").trim()
        val country = obj.optString("country", "India").trim()
        val mainDeity = obj.optString("mainDeity").trim()
        val lat = obj.optDouble("latitude", Double.NaN)
        val lng = obj.optDouble("longitude", Double.NaN)

        if (templeId.isEmpty() || name.isEmpty() || state.isEmpty() || mainDeity.isEmpty()) {
            return null to "Missing required core fields (templeId, name, state, or mainDeity)."
        }
        if (lat.isNaN() || lng.isNaN() || lat !in -90.0..90.0 || lng !in -180.0..180.0 || (lat == 0.0 && lng == 0.0)) {
            return null to "Invalid or unverified coordinates for '$name'."
        }

        val refsArray = obj.optJSONArray("references")
        val refs = mutableListOf<TempleReference>()
        if (refsArray != null) {
            for (j in 0 until refsArray.length()) {
                val r = refsArray.optJSONObject(j) ?: continue
                val title = r.optString("title").trim()
                val pub = r.optString("publisher").trim()
                val url = r.optString("url").trim()
                if (title.isNotEmpty() && url.isNotEmpty()) {
                    refs.add(TempleReference(title, pub.ifEmpty { "Reference" }, url))
                }
            }
        }
        if (refs.isEmpty()) {
            return null to "At least one authoritative source reference is required for '$name'."
        }

        val localizedNames = mutableMapOf<AppLanguage, String>()
        val locObj = obj.optJSONObject("localizedNames")
        if (locObj != null) {
            AppLanguage.entries.forEach { lang ->
                val v = locObj.optString(lang.code).trim()
                if (v.isNotEmpty()) localizedNames[lang] = v
            }
        }
        if (!localizedNames.containsKey(AppLanguage.ENGLISH)) localizedNames[AppLanguage.ENGLISH] = name

        val introMap = mutableMapOf<AppLanguage, String>()
        val introObj = obj.optJSONObject("introduction")
        if (introObj != null) {
            AppLanguage.entries.forEach { lang ->
                val v = introObj.optString(lang.code).trim()
                if (v.isNotEmpty()) introMap[lang] = v
            }
        }
        if (introMap.isEmpty()) {
            val fallbackIntro = obj.optString("introductionText").trim()
            if (fallbackIntro.isNotEmpty()) introMap[AppLanguage.ENGLISH] = fallbackIntro
        }

        val histObj = obj.optJSONObject("history")
        val histEvidenceEn = histObj?.optString("historicalEvidenceEnglish")?.trim().orEmpty()
        if (histEvidenceEn.isEmpty()) {
            return null to "Missing documented historicalEvidenceEnglish for '$name'."
        }

        val history = TempleHistorySection(
            originSummaryEnglish = histObj?.optString("originSummaryEnglish")?.trim().orEmpty().ifEmpty { histEvidenceEn },
            originSummaryTelugu = histObj?.optString("originSummaryTelugu")?.trim().orEmpty(),
            historicalEvidenceEnglish = histEvidenceEn,
            historicalEvidenceTelugu = histObj?.optString("historicalEvidenceTelugu")?.trim().orEmpty(),
            traditionalBeliefsEnglish = histObj?.optString("traditionalBeliefsEnglish")?.trim().orEmpty(),
            traditionalBeliefsTelugu = histObj?.optString("traditionalBeliefsTelugu")?.trim().orEmpty(),
            sthalaPuranamEnglish = histObj?.optString("sthalaPuranamEnglish")?.trim().orEmpty(),
            sthalaPuranamTelugu = histObj?.optString("sthalaPuranamTelugu")?.trim().orEmpty(),
            documentedDynasties = jsonStringList(histObj?.optJSONArray("documentedDynasties")),
            historicalMilestones = jsonStringList(histObj?.optJSONArray("historicalMilestones")),
            culturalSignificanceEnglish = histObj?.optString("culturalSignificanceEnglish")?.trim().orEmpty(),
            culturalSignificanceTelugu = histObj?.optString("culturalSignificanceTelugu")?.trim().orEmpty()
        )

        val archObj = obj.optJSONObject("architecture")
        val architecture = TempleArchitectureInfo(
            style = archObj?.optString("style")?.trim().orEmpty().ifEmpty { "Information pending verification" },
            gopuramDetails = archObj?.optString("gopuramDetails")?.trim().orEmpty().ifEmpty { "Information pending verification" },
            mandapams = archObj?.optString("mandapams")?.trim().orEmpty().ifEmpty { "Information pending verification" },
            garbhagriha = archObj?.optString("garbhagriha")?.trim().orEmpty().ifEmpty { "Information pending verification" },
            sculptures = archObj?.optString("sculptures")?.trim().orEmpty().ifEmpty { "Information pending verification" },
            inscriptions = archObj?.optString("inscriptions")?.trim().orEmpty().ifEmpty { "Information pending verification" },
            uniqueFeatures = archObj?.optString("uniqueFeatures")?.trim().orEmpty().ifEmpty { "Information pending verification" }
        )

        val festObj = obj.optJSONObject("festivalsAndRituals")
        val festivals = TempleFestivalAndRituals(
            annualFestivals = jsonStringList(festObj?.optJSONArray("annualFestivals")),
            brahmotsavamInfo = festObj?.optString("brahmotsavamInfo")?.trim().orEmpty().ifEmpty { "Verify annual festival calendar with temple trust." },
            dailyPujaOverview = festObj?.optString("dailyPujaOverview")?.trim().orEmpty().ifEmpty { "Traditional daily worship; confirm exact times on official website." },
            aartiInfo = festObj?.optString("aartiInfo")?.trim().orEmpty().ifEmpty { "Daily morning and evening aarti; confirm exact times locally." },
            traditionalRituals = festObj?.optString("traditionalRituals")?.trim().orEmpty().ifEmpty { "Agamic / traditional rituals observed." },
            festivalHistoryNote = festObj?.optString("festivalHistoryNote")?.trim().orEmpty().ifEmpty { "Festivals follow traditional Hindu lunar calendars." }
        )

        val visObj = obj.optJSONObject("visitorInfo")
        val visitorInfo = TempleVisitorInfo(
            openingClosingHours = visObj?.optString("openingClosingHours")?.trim().orEmpty().ifEmpty { "Verify current hours on official website." },
            darshanTimings = visObj?.optString("darshanTimings")?.trim().orEmpty().ifEmpty { "Verify current darshan schedule with temple administration." },
            sevaDetails = visObj?.optString("sevaDetails")?.trim().orEmpty().ifEmpty { "Check official temple trust portal for current seva details." },
            ticketBookingInfo = visObj?.optString("ticketBookingInfo")?.trim().orEmpty().ifEmpty { "Use only official temple portals for bookings." },
            dressCode = visObj?.optString("dressCode")?.trim().orEmpty().ifEmpty { "Modest traditional attire recommended." },
            contactInfo = visObj?.optString("contactInfo")?.trim().orEmpty().ifEmpty { "See official website for current helpline." },
            officialWebsite = visObj?.optString("officialWebsite")?.trim()?.ifEmpty { null },
            bookingUrl = visObj?.optString("bookingUrl")?.trim()?.ifEmpty { null },
            accessibilityInfo = visObj?.optString("accessibilityInfo")?.trim().orEmpty().ifEmpty { "Verify wheelchair/elevator access directly with temple staff." },
            nearbyFacilities = visObj?.optString("nearbyFacilities")?.trim().orEmpty().ifEmpty { "Local lodging and transport available in nearby town." }
        )

        val categories = jsonStringList(obj.optJSONArray("categories")).mapNotNull { id ->
            TempleCategory.entries.firstOrNull { it.id.equals(id, true) || it.name.equals(id, true) }
        }.ifEmpty { listOf(TempleCategory.PILGRIMAGE) }

        val collections = jsonStringList(obj.optJSONArray("collections")).mapNotNull { id ->
            TempleCollectionType.entries.firstOrNull { it.id.equals(id, true) || it.name.equals(id, true) }
        }

        val record = TempleRecord(
            templeId = templeId,
            name = name,
            localizedNames = localizedNames,
            mainDeity = mainDeity,
            mainDeityTelugu = obj.optString("mainDeityTelugu", mainDeity),
            mainDeityKey = obj.optString("mainDeityKey", "vishnu").lowercase(),
            otherDeities = jsonStringList(obj.optJSONArray("otherDeities")),
            tradition = obj.optString("tradition", "Hindu Temple Tradition"),
            state = state,
            district = obj.optString("district", ""),
            city = obj.optString("city", state),
            country = country,
            completeAddress = obj.optString("completeAddress", "$state, $country"),
            latitude = lat,
            longitude = lng,
            introduction = introMap,
            history = history,
            religiousSignificance = mapOf(
                AppLanguage.ENGLISH to obj.optString("religiousSignificanceEnglish", histEvidenceEn),
                AppLanguage.TELUGU to obj.optString("religiousSignificanceTelugu", "")
            ).filterValues { it.isNotBlank() },
            architecture = architecture,
            festivalsAndRituals = festivals,
            visitorInfo = visitorInfo,
            wikimediaCommonsCategory = obj.optString("wikimediaCommonsCategory").trim().ifEmpty { null },
            wikipediaPageTitle = obj.optString("wikipediaPageTitle").trim().ifEmpty { null },
            references = refs,
            categories = categories,
            collections = collections,
            relatedTemples = jsonStringList(obj.optJSONArray("relatedTemples")),
            relatedStoryIds = jsonStringList(obj.optJSONArray("relatedStoryIds")),
            relatedSongIds = jsonStringList(obj.optJSONArray("relatedSongIds")),
            relatedMantraIds = jsonStringList(obj.optJSONArray("relatedMantraIds")),
            nearbyDestinations = jsonStringList(obj.optJSONArray("nearbyDestinations")),
            searchKeywords = jsonStringList(obj.optJSONArray("searchKeywords")),
            isNewlyAdded = true,
            lastVerifiedAt = obj.optString("lastVerifiedAt", "2026-11-20")
        )
        return record to null
    }

    private fun jsonStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return buildList {
            for (i in 0 until array.length()) {
                val v = array.optString(i).trim()
                if (v.isNotEmpty()) add(v)
            }
        }
    }
}

package com.example.service

import com.example.model.PanchangamCity
import com.example.model.PanchangamData
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/**
 * Astronomical Telugu Panchangam engine using NOAA solar equations (for accurate city Sunrise/Sunset,
 * Rahukalam, Yamagandam, Gulika Kalam, Abhijit Muhurtam) and Lahiri sidereal lunar-solar longitudes
 * (for Tithi, Nakshatram, Yogam, Karanam, Paksham, and Telugu Masam).
 */
object TeluguPanchangamEngine {

    val supportedCities = listOf(
        PanchangamCity("hyderabad", "హైదరాబాద్", "తెలంగాణ", 17.3850, 78.4867),
        PanchangamCity("vijayawada", "విజయవాడ", "ఆంధ్రప్రదేశ్", 16.5062, 80.6480),
        PanchangamCity("tirupati", "తిరుపతి", "ఆంధ్రప్రదేశ్", 13.6288, 79.4192),
        PanchangamCity("visakhapatnam", "విశాఖపట్నం", "ఆంధ్రప్రదేశ్", 17.6868, 83.2185),
        PanchangamCity("warangal", "వరంగల్", "తెలంగాణ", 17.9689, 79.5941),
        PanchangamCity("rajahmundry", "రాజమండ్రి", "ఆంధ్రప్రదేశ్", 17.0005, 81.8040),
        PanchangamCity("bengaluru", "బెంగళూరు", "కర్ణాటక", 12.9716, 77.5946),
        PanchangamCity("chennai", "చెన్నై", "తమిళనాడు", 13.0827, 80.2707)
    )

    private val vaaramNames = listOf(
        "ఆదివారం", "సోమవారం", "మంగళవారం", "బుధవారం", "గురువారం", "శుక్రవారం", "శనివారం"
    )

    private val tithiNames = listOf(
        "పాడ్యమి", "విదియ", "తదియ", "చవితి", "పంచమి", "షష్ఠి", "సప్తమి", "అష్టమి",
        "నవమి", "దశమి", "ఏకాదశి", "ద్వాదశి", "త్రయోదశి", "చతుర్దశి", "పౌర్ణమి",
        "పాడ్యమి", "విదియ", "తదియ", "చవితి", "పంచమి", "షష్ఠి", "సప్తమి", "అష్టమి",
        "నవమి", "దశమి", "ఏకాదశి", "ద్వాదశి", "త్రయోదశి", "చతుర్దశి", "అమావాస్య"
    )

    private val nakshatraNames = listOf(
        "అశ్విని", "భరణి", "కృత్తిక", "రోహిణి", "మృగశిర", "ఆర్ద్ర", "పునర్వసు", "పుష్యమి", "ఆశ్లేష",
        "మఘ", "పూర్వ ఫల్గుణి", "ఉత్తర ఫల్గుణి", "హస్త", "చిత్త", "స్వాతి", "విశాఖ", "అనూరాధ", "జ్యేష్ఠ",
        "మూల", "పూర్వాషాఢ", "ఉత్తరాషాఢ", "శ్రవణం", "ధనిష్ఠ", "శతభిషం", "పూర్వాభాద్ర", "ఉత్తరాభాద్ర", "రేవతి"
    )

    private val yogaNames = listOf(
        "విష్కంభం", "ప్రీతి", "ఆయుష్మాన్", "సౌభాగ్యం", "శోభనం", "అతిగండం", "సుకర్మ", "ధృతి", "శూల",
        "గండం", "వృద్ధి", "ధ్రువం", "వ్యాఘాతం", "హర్షణం", "వజ్రం", "సిద్ధి", "వ్యతీపాతం", "వరీయాన్",
        "పరిఘం", "శివం", "సిద్ధం", "సాధ్యం", "శుభం", "శుక్లం", "బ్రహ్మం", "ఇంద్రం", "వైధృతి"
    )

    private val karanaRepeating = listOf("బవ", "బాలవ", "కౌలవ", "తైతుల", "గరజి", "వణిజ", "విష్టి (భద్ర)")

    private val teluguMonths = listOf(
        "చైత్రం", "వైశాఖం", "జ్యేష్ఠం", "ఆషాఢం", "శ్రావణం", "భాద్రపదం",
        "ఆశ్వయుజం", "కార్తీకం", "మార్గశిరం", "పుష్యం", "మాఘం", "ఫాల్గుణం"
    )

    // Traditional 8-part daytime slot indices (0-based from sunrise) for Sun..Sat
    private val rahuSlotByDay = intArrayOf(7, 1, 6, 4, 5, 3, 2)
    private val yamaSlotByDay = intArrayOf(4, 3, 2, 1, 0, 6, 5)
    private val gulikaSlotByDay = intArrayOf(6, 5, 4, 3, 2, 1, 0)

    fun calculate(dateMillis: Long, city: PanchangamCity): PanchangamData {
        val istZone = TimeZone.getTimeZone("Asia/Kolkata")
        val cal = Calendar.getInstance(istZone).apply { timeInMillis = dateMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1 // 1..12
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val dayOfWeekIdx = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Sunday .. 6 = Saturday
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)

        // Sunrise & Sunset in fractional IST hours using NOAA solar algorithm
        val (sunriseHrs, sunsetHrs) = computeSunriseSunsetHours(
            dayOfYear = dayOfYear,
            latitude = city.latitude,
            longitude = city.longitude,
            tzOffset = city.timezoneOffsetHours
        )

        val dayLengthHrs = sunsetHrs - sunriseHrs
        val slotDuration = dayLengthHrs / 8.0

        val rahuStart = sunriseHrs + rahuSlotByDay[dayOfWeekIdx] * slotDuration
        val yamaStart = sunriseHrs + yamaSlotByDay[dayOfWeekIdx] * slotDuration
        val gulikaStart = sunriseHrs + gulikaSlotByDay[dayOfWeekIdx] * slotDuration
        val solarNoon = (sunriseHrs + sunsetHrs) / 2.0
        val abhijitHalf = 24.0 / 60.0

        // Julian Day at local sunrise (UT) for Panchangam limbs
        val utHour = sunriseHrs - city.timezoneOffsetHours
        val jd = julianDay(year, month, day, utHour)
        val t = (jd - 2451545.0) / 36525.0

        // Mean and apparent solar longitude (tropical, degrees)
        val sunMean = normalizeDeg(280.46646 + 36000.76983 * t)
        val sunAnom = Math.toRadians(normalizeDeg(357.52911 + 35999.05029 * t))
        val sunEqCenter = (1.914602 - 0.004817 * t) * sin(sunAnom) + 0.019993 * sin(2 * sunAnom)
        val sunTropical = normalizeDeg(sunMean + sunEqCenter)

        // Mean and main perturbation lunar longitude (tropical, degrees)
        val moonMean = normalizeDeg(218.3164477 + 481267.88123421 * t)
        val moonElong = Math.toRadians(normalizeDeg(297.8501921 + 445267.1114034 * t))
        val moonAnom = Math.toRadians(normalizeDeg(134.9633964 + 477198.8675055 * t))
        val moonArgLat = Math.toRadians(normalizeDeg(93.2720950 + 483202.0175233 * t))
        val moonCorrection =
            6.288774 * sin(moonAnom) +
            1.274027 * sin(2 * moonElong - moonAnom) +
            0.658314 * sin(2 * moonElong) +
            0.213618 * sin(2 * moonAnom) -
            0.185116 * sin(sunAnom) -
            0.114332 * sin(2 * moonArgLat)
        val moonTropical = normalizeDeg(moonMean + moonCorrection)

        // Lahiri Ayanamsa (approx 23.853 deg at J2000 + 50.29"/year)
        val ayanamsa = 23.853055 + (50.29 / 3600.0) * ((jd - 2451545.0) / 365.25)
        val sunSidereal = normalizeDeg(sunTropical - ayanamsa)
        val moonSidereal = normalizeDeg(moonTropical - ayanamsa)

        val elongation = normalizeDeg(moonTropical - sunTropical)
        val tithiIndex = (floor(elongation / 12.0).toInt()).coerceIn(0, 29)
        val paksham = if (tithiIndex < 15) "శుక్ల పక్షం" else "కృష్ణ పక్షం"
        val tithiName = tithiNames[tithiIndex]

        val nakshatraIndex = (floor(moonSidereal / (360.0 / 27.0)).toInt()).coerceIn(0, 26)
        val yogaIndex = (floor(normalizeDeg(sunSidereal + moonSidereal) / (360.0 / 27.0)).toInt()).coerceIn(0, 26)

        val halfTithiIndex = (floor(elongation / 6.0).toInt()).coerceIn(0, 59)
        val karanaName = when (halfTithiIndex) {
            0 -> "కింస్తుఘ్నం"
            57 -> "శకుని"
            58 -> "చతుష్పాదం"
            59 -> "నాగం"
            else -> karanaRepeating[(halfTithiIndex - 1) % 7]
        }

        // Approximate Amanta Telugu lunar month from sun's sidereal rashi
        val rashiIdx = (floor(sunSidereal / 30.0).toInt()).coerceIn(0, 11)
        val teluguMasam = teluguMonths[(rashiIdx + 1) % 12]

        val englishFmt = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH).apply {
            timeZone = istZone
        }
        val updatedFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a 'IST'", Locale.ENGLISH).apply {
            timeZone = istZone
        }

        val specialNote = when {
            tithiIndex == 10 || tithiIndex == 25 -> "శుభ ఏకాదశి వ్రతం — శ్రీ మహావిష్ణు ధ్యానానికి విశేష దినం"
            tithiIndex == 14 -> "శుభ పౌర్ణమి — సత్యనారాయణ పూజ మరియు చంద్ర దర్శనానికి ప్రశస్తం"
            tithiIndex == 29 -> "అమావాస్య — పితృ స్మరణ మరియు శివారాధనకు విశేష దినం"
            tithiIndex == 3 || tithiIndex == 18 -> "చవితి — శ్రీ మహాగణపతి ఆరాధనకు శుభదినం"
            tithiIndex == 12 || tithiIndex == 27 -> "ప్రదోష కాలం — సాయంత్రం శివాభిషేకం శుభప్రదం"
            else -> null
        }

        return PanchangamData(
            city = city,
            englishDateFormatted = englishFmt.format(Date(dateMillis)),
            teluguDateFormatted = "$teluguMasam మాసం, $paksham $tithiName",
            vaaramTelugu = vaaramNames[dayOfWeekIdx],
            teluguMasam = "$teluguMasam మాసం",
            pakshamTelugu = paksham,
            tithiTelugu = "$paksham $tithiName",
            nakshatramTelugu = nakshatraNames[nakshatraIndex],
            yogamTelugu = yogaNames[yogaIndex],
            karanamTelugu = karanaName,
            sunriseTime = formatHourTo12Hr(sunriseHrs),
            sunsetTime = formatHourTo12Hr(sunsetHrs),
            rahukalam = "${formatHourTo12Hr(rahuStart)} – ${formatHourTo12Hr(rahuStart + slotDuration)}",
            yamagandam = "${formatHourTo12Hr(yamaStart)} – ${formatHourTo12Hr(yamaStart + slotDuration)}",
            gulikaKalam = "${formatHourTo12Hr(gulikaStart)} – ${formatHourTo12Hr(gulikaStart + slotDuration)}",
            abhijitMuhurtam = "${formatHourTo12Hr(solarNoon - abhijitHalf)} – ${formatHourTo12Hr(solarNoon + abhijitHalf)}",
            specialFestivalNote = specialNote,
            sourceAttribution = "ఆఫ్‌లైన్ సూర్య-చంద్ర ఖగోళ గణన (NOAA + లాహిరి అయనాంశ)",
            lastUpdatedFormatted = updatedFmt.format(Date())
        )
    }

    private fun computeSunriseSunsetHours(
        dayOfYear: Int,
        latitude: Double,
        longitude: Double,
        tzOffset: Double
    ): Pair<Double, Double> {
        val gamma = 2.0 * Math.PI / 365.0 * (dayOfYear - 1)
        val eqTime = 229.18 * (
            0.000075 +
            0.001868 * cos(gamma) -
            0.032077 * sin(gamma) -
            0.014615 * cos(2 * gamma) -
            0.040849 * sin(2 * gamma)
        )
        val decl = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) +
            0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) +
            0.00148 * sin(3 * gamma)

        val latRad = Math.toRadians(latitude)
        val zenithRad = Math.toRadians(90.833)
        val cosHa = ((cos(zenithRad) / (cos(latRad) * cos(decl))) - tan(latRad) * tan(decl))
            .coerceIn(-1.0, 1.0)
        val haDeg = Math.toDegrees(acos(cosHa))

        val sunriseMinutes = 720.0 - 4.0 * (longitude + haDeg) - eqTime + tzOffset * 60.0
        val sunsetMinutes = 720.0 - 4.0 * (longitude - haDeg) - eqTime + tzOffset * 60.0
        return (sunriseMinutes / 60.0) to (sunsetMinutes / 60.0)
    }

    private fun julianDay(year: Int, month: Int, day: Int, utHour: Double): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + utHour / 24.0 + b - 1524.5
    }

    private fun normalizeDeg(angle: Double): Double {
        var a = angle % 360.0
        if (a < 0) a += 360.0
        return a
    }

    private fun formatHourTo12Hr(fractionalHours: Double): String {
        val totalMinutes = ((fractionalHours * 60.0).toInt() + 1440) % 1440
        val h24 = totalMinutes / 60
        val mins = totalMinutes % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.ENGLISH, "%02d:%02d %s", h12, mins, amPm)
    }
}

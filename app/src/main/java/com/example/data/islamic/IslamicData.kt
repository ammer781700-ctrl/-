package com.example.data.islamic

import android.os.Build
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class DailyInspiration(
    val text: String,
    val source: String,
    val reflection: String
)

enum class AdhkarCategory(val arTitle: String, val enTitle: String) {
    MORNING("الصباح", "Morning"),
    EVENING("المساء", "Evening"),
    AFTER_PRAYER("بعد الصلاة", "After Prayer"),
    SLEEP("النوم", "Sleep"),
    DUAS("أدعية مأثورة", "Duas")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val text: String,
    val targetCount: Int,
    val reference: String
)

data class IslamicCity(
    val key: String,
    val arName: String,
    val enName: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneHours: Double
)

data class PrayerTimesResult(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val nextPrayerName: String,
    val nextPrayerTime: String
)

object IslamicData {

    val tasbeehPhrases = listOf(
        "سُبْحَانَ اللَّهِ",
        "الْحَمْدُ لِلَّهِ",
        "لَا إِلَهَ إِلَّا اللَّهُ",
        "اللَّهُ أَكْبَرُ",
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ"
    )

    val dailyInspirations = listOf(
        DailyInspiration(
            text = "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
            source = "سورة الرعد • آية 28",
            reflection = "طمأنينة القلب لا تُشترى ولا تُستعجل، بل تسكن حين يتّصل العبد بخالقه بذكرٍ حاضر وقلبٍ مطمئن."
        ),
        DailyInspiration(
            text = "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾",
            source = "سورة الشرح • آية 5–6",
            reflection = "مع كل ضيقٍ فسحةٌ يهيّئها الله برحمته؛ استمر في السعي وأحسن الظن بربك."
        ),
        DailyInspiration(
            text = "«أَحَبُّ الأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ»",
            source = "متفقٌ عليه",
            reflection = "الاستمرار على وِرد يومي صغير من الذكر أو القراءة أو العلم يصنع أثراً عظيماً مع مرور الأيام."
        ),
        DailyInspiration(
            text = "﴿وَقُل رَّبِّ زِدْنِي عِلْمًا﴾",
            source = "سورة طه • آية 114",
            reflection = "العلم النافع نورٌ يضيء الطريق؛ اجعل كل يوم فرصةً لفكرة جديدة وفهمٍ أعمق."
        ),
        DailyInspiration(
            text = "«مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ»",
            source = "رواه مسلم",
            reflection = "طلب العلم وتنظيمه ومشاركته من أعظم أبواب الخير التي تبقى آثارها."
        )
    )

    val adhkarList = listOf(
        // الصباح
        DhikrItem("m1", AdhkarCategory.MORNING, "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.", 1, "رواه مسلم"),
        DhikrItem("m2", AdhkarCategory.MORNING, "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ.", 1, "الترمذي"),
        DhikrItem("m3", AdhkarCategory.MORNING, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ: عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.", 3, "رواه مسلم"),
        DhikrItem("m4", AdhkarCategory.MORNING, "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا.", 3, "أبو داود"),
        DhikrItem("m5", AdhkarCategory.MORNING, "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.", 3, "أبو داود والترمذي"),
        // المساء
        DhikrItem("e1", AdhkarCategory.EVENING, "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ.", 1, "رواه مسلم"),
        DhikrItem("e2", AdhkarCategory.EVENING, "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.", 1, "الترمذي"),
        DhikrItem("e3", AdhkarCategory.EVENING, "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.", 3, "رواه مسلم"),
        DhikrItem("e4", AdhkarCategory.EVENING, "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ.", 1, "أبو داود وابن ماجه"),
        // بعد الصلاة
        DhikrItem("p1", AdhkarCategory.AFTER_PRAYER, "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.", 1, "رواه مسلم"),
        DhikrItem("p2", AdhkarCategory.AFTER_PRAYER, "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَاللَّهُ أَكْبَرُ (ثلاثاً وثلاثين لكلٍّ منها).", 33, "رواه مسلم"),
        DhikrItem("p3", AdhkarCategory.AFTER_PRAYER, "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.", 1, "أبو داود والنسائي"),
        // النوم
        DhikrItem("s1", AdhkarCategory.SLEEP, "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.", 1, "البخاري"),
        DhikrItem("s2", AdhkarCategory.SLEEP, "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.", 3, "أبو داود"),
        DhikrItem("s3", AdhkarCategory.SLEEP, "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ.", 1, "متفقٌ عليه"),
        // أدعية مأثورة
        DhikrItem("d1", AdhkarCategory.DUAS, "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.", 1, "البقرة • 201"),
        DhikrItem("d2", AdhkarCategory.DUAS, "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا.", 1, "ابن ماجه"),
        DhikrItem("d3", AdhkarCategory.DUAS, "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ.", 1, "الترمذي"),
        DhikrItem("d4", AdhkarCategory.DUAS, "اللَّهُمَّ أَلْهِمْنِي رُشْدِي وَأَعِذْنِي مِنْ شَرِّ نَفْسِي.", 1, "الترمذي")
    )

    val wisdomGems = listOf(
        DailyInspiration("«إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى»", "متفقٌ عليه • الأربعون النووية (1)", "النية الصادقة تحوّل العادات اليومية إلى عبادات مأجورة."),
        DailyInspiration("«مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ»", "الترمذي • الأربعون النووية (12)", "التركيز على الأولويات النافعة سرّ الإنجاز وصفاء البال."),
        DailyInspiration("«لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ»", "متفقٌ عليه • الأربعون النووية (13)", "سلامة الصدر ومحبة الخير للناس عنوان الإيمان الصادق."),
        DailyInspiration("«اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ»", "الترمذي • الأربعون النووية (18)", "منهج متكامل للتوازن الروحي والأخلاقي في كل مكان.")
    )

    val cities = listOf(
        IslamicCity("makkah", "مكة المكرمة", "Makkah", 21.4225, 39.8262, 3.0),
        IslamicCity("madinah", "المدينة المنورة", "Madinah", 24.4672, 39.6112, 3.0),
        IslamicCity("riyadh", "الرياض", "Riyadh", 24.7136, 46.6753, 3.0),
        IslamicCity("jeddah", "جدة", "Jeddah", 21.4858, 39.1925, 3.0),
        IslamicCity("cairo", "القاهرة", "Cairo", 30.0444, 31.2357, 2.0),
        IslamicCity("amman", "عمّان", "Amman", 31.9454, 35.9284, 3.0),
        IslamicCity("dubai", "دبي", "Dubai", 25.2048, 55.2708, 4.0),
        IslamicCity("doha", "الدوحة", "Doha", 25.2854, 51.5310, 3.0),
        IslamicCity("kuwait", "الكويت", "Kuwait City", 29.3759, 47.9774, 3.0),
        IslamicCity("istanbul", "إسطنبول", "Istanbul", 41.0082, 28.9784, 3.0),
        IslamicCity("rabat", "الرباط", "Rabat", 34.0209, -6.8416, 1.0),
        IslamicCity("kuala_lumpur", "كوالالمبور", "Kuala Lumpur", 3.1390, 101.6869, 8.0)
    )

    fun cityByKey(key: String): IslamicCity = cities.firstOrNull { it.key == key } ?: cities.first()

    /**
     * Great-circle initial bearing from the city coordinates to the Kaaba (21.4225° N, 39.8262° E).
     */
    fun calculateQiblaBearing(latDeg: Double, lngDeg: Double): Double {
        val kaabaLat = Math.toRadians(21.4225)
        val kaabaLng = Math.toRadians(39.8262)
        val userLat = Math.toRadians(latDeg)
        val userLng = Math.toRadians(lngDeg)
        val dLng = kaabaLng - userLng
        val y = sin(dLng)
        val x = cos(userLat) * tan(kaabaLat) - sin(userLat) * cos(dLng)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    /**
     * Standard astronomical prayer times calculation (Shafi'i Asr, MWL-like 18° Fajr / 17° Isha).
     */
    fun calculatePrayerTimes(city: IslamicCity): PrayerTimesResult {
        val cal = Calendar.getInstance(TimeZone.getDefault())
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val gamma = 2.0 * PI / 365.0 * (dayOfYear - 1)

        // Equation of time (minutes)
        val eqTime = 229.18 * (
            0.000075 +
                0.001868 * cos(gamma) -
                0.032077 * sin(gamma) -
                0.014615 * cos(2 * gamma) -
                0.040849 * sin(2 * gamma)
            )

        // Solar declination (radians)
        val decl = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2 * gamma) +
            0.000907 * sin(2 * gamma) -
            0.002697 * cos(3 * gamma) +
            0.00148 * sin(3 * gamma)

        val latRad = Math.toRadians(city.latitude)
        val dhuhrHours = 12.0 + city.timezoneHours - (city.longitude / 15.0) - (eqTime / 60.0)

        fun hourAngleForAltitude(altDeg: Double): Double {
            val altRad = Math.toRadians(altDeg)
            val cosHa = (sin(altRad) - sin(latRad) * sin(decl)) / (cos(latRad) * cos(decl))
            val clamped = cosHa.coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(clamped)) / 15.0
        }

        val sunriseHa = hourAngleForAltitude(-0.833)
        val fajrHa = hourAngleForAltitude(-18.5)
        val ishaHa = hourAngleForAltitude(-17.0)

        // Asr altitude (Shafi'i: shadow factor 1)
        val asrAltDeg = Math.toDegrees(atan(1.0 / (1.0 + tan(abs(latRad - decl)))))
        val asrHa = hourAngleForAltitude(asrAltDeg)

        val fajrH = normalizeHours(dhuhrHours - fajrHa)
        val sunriseH = normalizeHours(dhuhrHours - sunriseHa)
        val dhuhrH = normalizeHours(dhuhrHours + 0.02)
        val asrH = normalizeHours(dhuhrHours + asrHa)
        val maghribH = normalizeHours(dhuhrHours + sunriseHa)
        val ishaH = normalizeHours(dhuhrHours + ishaHa)

        val nowH = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0
        val schedule = listOf(
            "الفجر" to fajrH,
            "الشروق" to sunriseH,
            "الظهر" to dhuhrH,
            "العصر" to asrH,
            "المغرب" to maghribH,
            "العشاء" to ishaH
        )
        val next = schedule.firstOrNull { it.second > nowH } ?: schedule.first()

        return PrayerTimesResult(
            fajr = formatHours(fajrH),
            sunrise = formatHours(sunriseH),
            dhuhr = formatHours(dhuhrH),
            asr = formatHours(asrH),
            maghrib = formatHours(maghribH),
            isha = formatHours(ishaH),
            nextPrayerName = next.first,
            nextPrayerTime = formatHours(next.second)
        )
    }

    private fun normalizeHours(h: Double): Double = ((h % 24.0) + 24.0) % 24.0

    private fun formatHours(hours: Double): String {
        val totalMinutes = floor(normalizeHours(hours) * 60.0 + 0.5).toInt() % (24 * 60)
        val hh = totalMinutes / 60
        val mm = totalMinutes % 60
        val suffix = if (hh < 12) "ص" else "م"
        val displayH = when {
            hh == 0 -> 12
            hh > 12 -> hh - 12
            else -> hh
        }
        return String.format(Locale.US, "%02d:%02d %s", displayH, mm, suffix)
    }

    fun getDailyInspiration(): DailyInspiration {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return dailyInspirations[day % dailyInspirations.size]
    }

    fun getFormattedDates(): Pair<String, String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val today = LocalDate.now()
            val gregorian = today.format(DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", Locale.forLanguageTag("ar")))
            val hijri = runCatching {
                val hDate = HijrahDate.from(today)
                hDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy هـ", Locale.forLanguageTag("ar")))
            }.getOrDefault("التقويم الهجري")
            hijri to gregorian
        } else {
            val cal = Calendar.getInstance()
            val g = "${cal.get(Calendar.DAY_OF_MONTH)}/${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
            "التقويم الهجري" to g
        }
    }
}

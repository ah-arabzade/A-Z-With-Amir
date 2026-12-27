package com.example.domain

import java.util.Calendar
import java.util.TimeZone

object PersianDigits {
    private val map = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun format(number: Int): String = format(number.toString())

    fun format(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(map[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun currentEpochDay(): Long {
        val cal = Calendar.getInstance()
        val tzOffset = TimeZone.getDefault().getOffset(cal.timeInMillis)
        return (cal.timeInMillis + tzOffset) / 86_400_000L
    }

    fun levelFromXp(totalXp: Int): LevelInfo {
        val thresholds = listOf(0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200, 4000, 5000)
        val titles = listOf(
            "رهرو تازه‌کار",
            "کاوشگر واژگان",
            "همراهِ گام‌به‌گام",
            "گویندهٔ مشتاق",
            "مسافرِ دوزبانه",
            "دانش‌پژوه فعال",
            "گفت‌وگوگر مطمئن",
            "نویسندهٔ خلاق",
            "استادِ جمله‌سازی",
            "قهرمانِ یادگیری",
            "سخنورِ حرفه‌ای",
            "هم‌قدمِ استاد جغد",
        )
        var lvl = 1
        for (i in 1 until thresholds.size) {
            if (totalXp >= thresholds[i]) lvl = i + 1 else break
        }
        val currFloor = thresholds.getOrElse(lvl - 1) { 0 }
        val nextCeil = thresholds.getOrElse(lvl) { currFloor + 1000 }
        val inLevel = (totalXp - currFloor).coerceAtLeast(0)
        val span = (nextCeil - currFloor).coerceAtLeast(1)
        val prog = (inLevel.toFloat() / span.toFloat()).coerceIn(0f, 1f)
        val title = titles.getOrElse(lvl - 1) { titles.last() }
        return LevelInfo(
            level = lvl,
            titleFa = title,
            currentLevelXp = inLevel,
            nextLevelXp = span,
            progress = prog,
        )
    }

    fun persianWeekdayLabel(epochDay: Long): String {
        val millis = epochDay * 86_400_000L + 43_200_000L
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> "ش"
            Calendar.SUNDAY -> "ی"
            Calendar.MONDAY -> "د"
            Calendar.TUESDAY -> "س"
            Calendar.WEDNESDAY -> "چ"
            Calendar.THURSDAY -> "پ"
            Calendar.FRIDAY -> "ج"
            else -> "·"
        }
    }
}

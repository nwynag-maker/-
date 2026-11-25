package com.example.mozakerati.ui.notes

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val DayNames = arrayOf("الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")

/** اليوم 8:30 م / أمس 8:30 م / الخميس 6:50 م / 2026/11/01 */
fun formatWhen(millis: Long, now: Long = System.currentTimeMillis()): String {
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    val today = Calendar.getInstance().apply { timeInMillis = now }
    val time = timeOf(then)
    val dayDiff = localDay(today) - localDay(then)
    return when {
        dayDiff <= 0 -> "اليوم $time"
        dayDiff == 1L -> "أمس $time"
        dayDiff < 7 -> "${DayNames[then.get(Calendar.DAY_OF_WEEK) - 1]} $time"
        else -> SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date(millis))
    }
}

private fun localDay(c: Calendar): Long =
    (c.timeInMillis + c.get(Calendar.ZONE_OFFSET) + c.get(Calendar.DST_OFFSET)) / 86_400_000L

private fun timeOf(c: Calendar): String {
    val h = c.get(Calendar.HOUR_OF_DAY)
    val h12 = if (h % 12 == 0) 12 else h % 12
    val m = c.get(Calendar.MINUTE).toString().padStart(2, '0')
    return "$h12:$m ${if (h < 12) "ص" else "م"}"
}

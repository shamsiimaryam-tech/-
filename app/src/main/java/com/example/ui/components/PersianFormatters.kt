package com.example.ui.components

import com.example.data.WeekDays
import java.util.Calendar
import java.util.Locale

object PersianFormatters {
  private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

  fun toPersianDigits(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      if (ch in '0'..'9') {
        sb.append(persianDigits[ch - '0'])
      } else {
        sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun formatTime(hour: Int, minute: Int): String {
    val raw = String.format(Locale.US, "%02d:%02d", hour, minute)
    return toPersianDigits(raw)
  }

  fun formatCountdown(nextTriggerMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diffMinutes = ((nextTriggerMillis - nowMillis) / 60_000L).coerceAtLeast(1L)
    val hours = diffMinutes / 60L
    val mins = diffMinutes % 60L
    return when {
      hours >= 24 -> {
        val days = hours / 24L
        "تا ${toPersianDigits(days.toString())} روز دیگر"
      }
      hours > 0 && mins > 0 ->
        "تا ${toPersianDigits(hours.toString())} ساعت و ${toPersianDigits(mins.toString())} دقیقه دیگر"
      hours > 0 -> "تا ${toPersianDigits(hours.toString())} ساعت دیگر"
      else -> "تا ${toPersianDigits(mins.toString())} دقیقه دیگر"
    }
  }

  fun formatRepeatSummary(mask: Int): String {
    if (mask == WeekDays.ALL_DAYS_MASK || mask == 0) return "هر روز"
    val dayNames = listOf("شنبه", "یک‌شنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")
    val enabled = (0..6).filter { WeekDays.isDayEnabled(mask, it) }.map { dayNames[it] }
    return if (enabled.size == 7) "هر روز" else enabled.joinToString("، ")
  }

  fun todayBitIndex(): Int {
    val cal = Calendar.getInstance()
    return WeekDays.bitIndexForCalendarDay(cal.get(Calendar.DAY_OF_WEEK))
  }
}

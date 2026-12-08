package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R

enum class PillShape(val labelRes: Int) {
  CAPSULE(R.string.shape_capsule),
  ROUND(R.string.shape_round),
  OVAL(R.string.shape_oval),
  SOFTGEL(R.string.shape_softgel),
  DIAMOND(R.string.shape_diamond),
  HEXAGON(R.string.shape_hexagon),
  HEART(R.string.shape_heart),
  DROP(R.string.shape_drop);

  companion object {
    fun fromName(value: String): PillShape = entries.firstOrNull { it.name == value } ?: CAPSULE
  }
}

enum class PillPattern(val labelRes: Int) {
  GLOSSY(R.string.pattern_glossy),
  SPLIT_SCORE(R.string.pattern_split),
  TWO_TONE(R.string.pattern_two_tone),
  SPECKLED(R.string.pattern_speckled);

  companion object {
    fun fromName(value: String): PillPattern = entries.firstOrNull { it.name == value } ?: TWO_TONE
  }
}

data class PillColorPreset(
  val id: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val labelFa: String,
) {
  val primaryColor: Color
    get() = Color(primaryHex)

  val secondaryColor: Color
    get() = Color(secondaryHex)
}

object PillPalettes {
  val presets =
    listOf(
      PillColorPreset("sky", 0xFF38BDF8, 0xFFBAE6FD, "آبی یخی"),
      PillColorPreset("mint", 0xFF2DD4BF, 0xFFA7F3D0, "نعنایی"),
      PillColorPreset("lavender", 0xFFA78BFA, 0xFFDDD6FE, "اسطوخودوس"),
      PillColorPreset("rose", 0xFFFB7185, 0xFFFECDD3, "رز مرجانی"),
      PillColorPreset("amber", 0xFFFBBF24, 0xFFFDE68A, "کهربایی"),
      PillColorPreset("emerald", 0xFF34D399, 0xFFD1FAE5, "زمردی"),
      PillColorPreset("peach", 0xFFFB923C, 0xFFFED7AA, "هلویی"),
      PillColorPreset("pearl", 0xFFE2E8F0, 0xFFFFFFFF, "مرواریدی"),
    )
}

enum class DoseStatus {
  PENDING,
  TAKEN,
  SKIPPED;

  companion object {
    fun fromName(value: String): DoseStatus = entries.firstOrNull { it.name == value } ?: PENDING
  }
}

object WeekDays {
  const val ALL_DAYS_MASK = 0b1111111 // 127

  val shortLabelRes =
    listOf(
      R.string.day_sat_short,
      R.string.day_sun_short,
      R.string.day_mon_short,
      R.string.day_tue_short,
      R.string.day_wed_short,
      R.string.day_thu_short,
      R.string.day_fri_short,
    )

  /**
   * Maps java.util.Calendar.DAY_OF_WEEK to bit index 0..6 (Saturday=0 .. Friday=6).
   */
  fun bitIndexForCalendarDay(calendarDayOfWeek: Int): Int =
    when (calendarDayOfWeek) {
      java.util.Calendar.SATURDAY -> 0
      java.util.Calendar.SUNDAY -> 1
      java.util.Calendar.MONDAY -> 2
      java.util.Calendar.TUESDAY -> 3
      java.util.Calendar.WEDNESDAY -> 4
      java.util.Calendar.THURSDAY -> 5
      java.util.Calendar.FRIDAY -> 6
      else -> 0
    }

  fun isDayEnabled(mask: Int, bitIndex: Int): Boolean = (mask and (1 shl bitIndex)) != 0

  fun toggleDay(mask: Int, bitIndex: Int): Int {
    val toggled = mask xor (1 shl bitIndex)
    // Keep at least one day selected
    return if (toggled == 0) mask else toggled
  }
}

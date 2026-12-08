package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class MedicationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val dosage: String,
  val instructions: String,
  val shape: String,
  val pattern: String,
  val colorHex: Long,
  val secondaryColorHex: Long,
  val hour: Int,
  val minute: Int,
  val repeatDaysMask: Int = WeekDays.ALL_DAYS_MASK,
  val isEnabled: Boolean = true,
  val vibrateEnabled: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "intake_logs")
data class IntakeLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val medicationId: Long,
  val medicationName: String,
  val dosage: String,
  val shape: String,
  val pattern: String,
  val colorHex: Long,
  val secondaryColorHex: Long,
  val dateKey: String,
  val scheduledHour: Int,
  val scheduledMinute: Int,
  val status: String,
  val actionTimestamp: Long = System.currentTimeMillis(),
)

package com.example

import android.app.Application
import com.example.alarm.PillAlarmScheduler
import com.example.data.AlarmSettingsStore
import com.example.data.AppDatabase
import com.example.data.MedicationRepository

class GhorsYarApplication : Application() {
  val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
  val repository: MedicationRepository by lazy { MedicationRepository(database.medicationDao()) }
  val settingsStore: AlarmSettingsStore by lazy { AlarmSettingsStore(this) }
  val alarmScheduler: PillAlarmScheduler by lazy { PillAlarmScheduler(this) }
}

package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.example.GhorsYarApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PillAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val app = context.applicationContext as? GhorsYarApplication ?: return

    when (intent.action) {
      Intent.ACTION_BOOT_COMPLETED -> {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
          try {
            val enabledMeds = app.repository.getEnabledMedications()
            enabledMeds.forEach { app.alarmScheduler.scheduleMedicationAlarm(it) }
          } finally {
            pendingResult.finish()
          }
        }
      }
      ACTION_FIRE_PILL_ALARM -> {
        val medId = intent.getLongExtra(PillAlarmService.EXTRA_MED_ID, -1L)
        if (medId <= 0L) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
          try {
            val med = app.repository.getMedicationById(medId)
            if (med != null && med.isEnabled) {
              // Reschedule the next recurring occurrence automatically
              app.alarmScheduler.scheduleMedicationAlarm(med)

              val serviceIntent =
                Intent(context, PillAlarmService::class.java).apply {
                  putExtra(PillAlarmService.EXTRA_MED_ID, med.id)
                }
              ContextCompat.startForegroundService(context, serviceIntent)
            }
          } finally {
            pendingResult.finish()
          }
        }
      }
    }
  }

  companion object {
    const val ACTION_FIRE_PILL_ALARM = "com.example.alarm.ACTION_FIRE_PILL_ALARM"
  }
}

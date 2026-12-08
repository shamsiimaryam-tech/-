package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.GhorsYarApplication
import com.example.data.DoseStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val app = context.applicationContext as? GhorsYarApplication ?: return
    val medId = intent.getLongExtra(PillAlarmService.EXTRA_MED_ID, -1L)
    val action = intent.action ?: return

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val med = if (medId > 0L) app.repository.getMedicationById(medId) else null
        when (action) {
          ACTION_TAKE -> {
            if (med != null) {
              app.repository.markDoseStatus(med, DoseStatus.TAKEN)
            }
          }
          ACTION_SNOOZE -> {
            val settings = app.settingsStore.getCurrentSettings()
            if (medId > 0L) {
              app.alarmScheduler.scheduleSnooze(medId, settings.snoozeMinutes)
            }
          }
          ACTION_SKIP -> {
            if (med != null) {
              app.repository.markDoseStatus(med, DoseStatus.SKIPPED)
            }
          }
        }
      } finally {
        PillAlarmService.stop(context)
        pendingResult.finish()
      }
    }
  }

  companion object {
    const val ACTION_TAKE = "com.example.alarm.ACTION_TAKE"
    const val ACTION_SNOOZE = "com.example.alarm.ACTION_SNOOZE"
    const val ACTION_SKIP = "com.example.alarm.ACTION_SKIP"
  }
}

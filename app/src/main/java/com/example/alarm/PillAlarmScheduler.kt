package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.MedicationEntity
import com.example.data.WeekDays
import java.util.Calendar

class PillAlarmScheduler(private val context: Context) {

  private val alarmManager: AlarmManager =
    context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

  fun canScheduleExactAlarms(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun scheduleMedicationAlarm(medication: MedicationEntity) {
    if (!medication.isEnabled) {
      cancelAlarm(medication.id)
      return
    }
    val triggerAtMillis =
      computeNextTriggerMillis(
        hour = medication.hour,
        minute = medication.minute,
        repeatDaysMask = medication.repeatDaysMask,
      )
    val intent =
      Intent(context, PillAlarmReceiver::class.java).apply {
        action = PillAlarmReceiver.ACTION_FIRE_PILL_ALARM
        putExtra(PillAlarmService.EXTRA_MED_ID, medication.id)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        requestCodeFor(medication.id),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    scheduleTrigger(triggerAtMillis, pendingIntent)
  }

  fun scheduleSnooze(medicationId: Long, snoozeMinutes: Int) {
    val triggerAtMillis = System.currentTimeMillis() + snoozeMinutes * 60_000L
    val intent =
      Intent(context, PillAlarmReceiver::class.java).apply {
        action = PillAlarmReceiver.ACTION_FIRE_PILL_ALARM
        putExtra(PillAlarmService.EXTRA_MED_ID, medicationId)
        putExtra(PillAlarmService.EXTRA_IS_SNOOZE, true)
      }
    val pendingIntent =
      PendingIntent.getBroadcast(
        context,
        snoozeRequestCodeFor(medicationId),
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    scheduleTrigger(triggerAtMillis, pendingIntent)
  }

  fun cancelAlarm(medicationId: Long) {
    listOf(requestCodeFor(medicationId), snoozeRequestCodeFor(medicationId)).forEach { code ->
      val intent =
        Intent(context, PillAlarmReceiver::class.java).apply {
          action = PillAlarmReceiver.ACTION_FIRE_PILL_ALARM
        }
      val pi =
        PendingIntent.getBroadcast(
          context,
          code,
          intent,
          PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
      if (pi != null) {
        alarmManager.cancel(pi)
        pi.cancel()
      }
    }
  }

  fun triggerImmediateTestAlarm(medication: MedicationEntity) {
    val serviceIntent =
      Intent(context, PillAlarmService::class.java).apply {
        putExtra(PillAlarmService.EXTRA_MED_ID, medication.id)
        putExtra(PillAlarmService.EXTRA_IS_TEST, true)
      }
    ContextCompat.startForegroundService(context, serviceIntent)
  }

  private fun scheduleTrigger(triggerAtMillis: Long, pendingIntent: PendingIntent) {
    val showIntent =
      PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    if (canScheduleExactAlarms()) {
      val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
      alarmManager.setAlarmClock(info, pendingIntent)
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
    }
  }

  companion object {
    private fun requestCodeFor(medId: Long): Int = (medId % 50_000L).toInt() + 1_000

    private fun snoozeRequestCodeFor(medId: Long): Int = (medId % 50_000L).toInt() + 60_000

    fun computeNextTriggerMillis(
      hour: Int,
      minute: Int,
      repeatDaysMask: Int,
      nowMillis: Long = System.currentTimeMillis(),
    ): Long {
      val effectiveMask = if (repeatDaysMask == 0) WeekDays.ALL_DAYS_MASK else repeatDaysMask
      val candidate =
        Calendar.getInstance().apply {
          timeInMillis = nowMillis
          set(Calendar.HOUR_OF_DAY, hour)
          set(Calendar.MINUTE, minute)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }

      for (offsetDays in 0..7) {
        val check = (candidate.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offsetDays) }
        val bitIdx = WeekDays.bitIndexForCalendarDay(check.get(Calendar.DAY_OF_WEEK))
        if (WeekDays.isDayEnabled(effectiveMask, bitIdx) && check.timeInMillis > nowMillis + 1500L) {
          return check.timeInMillis
        }
      }

      // Fallback: 24h from now
      return nowMillis + 86_400_000L
    }
  }
}

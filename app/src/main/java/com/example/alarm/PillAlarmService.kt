package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.GhorsYarApplication
import com.example.R
import com.example.data.MedicationEntity
import com.example.data.PillPalettes
import com.example.data.PillPattern
import com.example.data.PillShape
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ActiveAlarmPayload(
  val medicationId: Long,
  val name: String,
  val dosage: String,
  val instructions: String,
  val shape: PillShape,
  val pattern: PillPattern,
  val colorHex: Long,
  val secondaryColorHex: Long,
  val hour: Int,
  val minute: Int,
  val snoozeMinutes: Int,
  val isTest: Boolean,
)

object ActiveAlarmBus {
  private val _activeAlarm = MutableStateFlow<ActiveAlarmPayload?>(null)
  val activeAlarm: StateFlow<ActiveAlarmPayload?> = _activeAlarm.asStateFlow()

  fun set(payload: ActiveAlarmPayload?) {
    _activeAlarm.value = payload
  }
}

class PillAlarmService : Service() {

  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var loadJob: Job? = null
  private var mediaPlayer: MediaPlayer? = null
  private var vibrator: Vibrator? = null

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onCreate() {
    super.onCreate()
    ensureNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP_ALARM) {
      stopAlarmAndSelf()
      return START_NOT_STICKY
    }

    val medId = intent?.getLongExtra(EXTRA_MED_ID, -1L) ?: -1L
    val isTest = intent?.getBooleanExtra(EXTRA_IS_TEST, false) ?: false

    // Immediately post placeholder foreground notification to satisfy Android 8+ FGS timing
    val initialNotif = buildNotification(title = getString(R.string.app_name), body = getString(R.string.alarm_ringing_badge), medId = medId)
    startForegroundCompat(initialNotif)

    loadJob?.cancel()
    loadJob =
      serviceScope.launch(Dispatchers.IO) {
        val app = applicationContext as GhorsYarApplication
        val med =
          if (medId > 0L) app.repository.getMedicationById(medId)
          else null
        val settings = app.settingsStore.getCurrentSettings()

        val payload =
          if (med != null) {
            med.toPayload(settings.snoozeMinutes, isTest)
          } else {
            val preset = PillPalettes.presets.first()
            ActiveAlarmPayload(
              medicationId = -1L,
              name = "ویتامین D3",
              dosage = "۱ عدد کپسول",
              instructions = "بعد از غذا با یک لیوان آب",
              shape = PillShape.CAPSULE,
              pattern = PillPattern.TWO_TONE,
              colorHex = preset.primaryHex,
              secondaryColorHex = preset.secondaryHex,
              hour = 9,
              minute = 0,
              snoozeMinutes = settings.snoozeMinutes,
              isTest = true,
            )
          }

        ActiveAlarmBus.set(payload)

        val updatedNotif =
          buildNotification(
            title = getString(R.string.alarm_notif_title, payload.name),
            body = getString(R.string.alarm_notif_body, payload.dosage),
            medId = payload.medicationId,
          )
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, updatedNotif)

        launch(Dispatchers.Main) {
          if (settings.soundEnabled) startAlarmSound()
          if (settings.vibrateEnabled && (med?.vibrateEnabled != false)) startVibration()

          val activityIntent =
            Intent(this@PillAlarmService, AlarmRingingActivity::class.java).apply {
              addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                  Intent.FLAG_ACTIVITY_CLEAR_TOP or
                  Intent.FLAG_ACTIVITY_SINGLE_TOP
              )
            }
          runCatching { startActivity(activityIntent) }
        }
      }

    return START_NOT_STICKY
  }

  private fun startForegroundCompat(notification: Notification) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      startForeground(
        NOTIFICATION_ID,
        notification,
        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
      )
    } else {
      startForeground(NOTIFICATION_ID, notification)
    }
  }

  private fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            getString(R.string.alarm_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply {
            description = getString(R.string.alarm_channel_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(null, null)
            enableVibration(false)
          }
      manager.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(title: String, body: String, medId: Long): Notification {
    val fullScreenIntent =
      Intent(this, AlarmRingingActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val fullScreenPendingIntent =
      PendingIntent.getActivity(
        this,
        2001,
        fullScreenIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val takeIntent =
      Intent(this, AlarmActionReceiver::class.java).apply {
        action = AlarmActionReceiver.ACTION_TAKE
        putExtra(EXTRA_MED_ID, medId)
      }
    val takePending =
      PendingIntent.getBroadcast(
        this,
        2002,
        takeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val snoozeIntent =
      Intent(this, AlarmActionReceiver::class.java).apply {
        action = AlarmActionReceiver.ACTION_SNOOZE
        putExtra(EXTRA_MED_ID, medId)
      }
    val snoozePending =
      PendingIntent.getBroadcast(
        this,
        2003,
        snoozeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher_round)
      .setContentTitle(title)
      .setContentText(body)
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setOngoing(true)
      .setAutoCancel(false)
      .setFullScreenIntent(fullScreenPendingIntent, true)
      .setContentIntent(fullScreenPendingIntent)
      .addAction(0, getString(R.string.status_taken), takePending)
      .addAction(0, getString(R.string.alarm_snooze, 10), snoozePending)
      .build()
  }

  private fun startAlarmSound() {
    stopAlarmSound()
    val alarmUri =
      RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ?: return

    runCatching {
      mediaPlayer =
        MediaPlayer().apply {
          setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_ALARM)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          setDataSource(this@PillAlarmService, alarmUri)
          isLooping = true
          prepare()
          start()
        }
    }
  }

  private fun stopAlarmSound() {
    mediaPlayer?.let { player ->
      runCatching {
        if (player.isPlaying) player.stop()
        player.release()
      }
    }
    mediaPlayer = null
  }

  private fun startVibration() {
    stopVibration()
    val vib =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vm.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
      }
    vibrator = vib
    if (!vib.hasVibrator()) return

    val pattern = longArrayOf(0, 450, 350, 450, 800)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vib.vibrate(VibrationEffect.createWaveform(pattern, 0))
    } else {
      @Suppress("DEPRECATION")
      vib.vibrate(pattern, 0)
    }
  }

  private fun stopVibration() {
    runCatching { vibrator?.cancel() }
    vibrator = null
  }

  private fun stopAlarmAndSelf() {
    stopAlarmSound()
    stopVibration()
    ActiveAlarmBus.set(null)
    stopForeground(STOP_FOREGROUND_REMOVE)
    stopSelf()
  }

  override fun onDestroy() {
    loadJob?.cancel()
    stopAlarmSound()
    stopVibration()
    ActiveAlarmBus.set(null)
    serviceScope.cancel()
    super.onDestroy()
  }

  private fun MedicationEntity.toPayload(snoozeMinutes: Int, isTest: Boolean): ActiveAlarmPayload =
    ActiveAlarmPayload(
      medicationId = id,
      name = name,
      dosage = dosage,
      instructions = instructions,
      shape = PillShape.fromName(shape),
      pattern = PillPattern.fromName(pattern),
      colorHex = colorHex,
      secondaryColorHex = secondaryColorHex,
      hour = hour,
      minute = minute,
      snoozeMinutes = snoozeMinutes,
      isTest = isTest,
    )

  companion object {
    const val CHANNEL_ID = "pill_alarm_channel"
    const val NOTIFICATION_ID = 4101
    const val EXTRA_MED_ID = "extra_med_id"
    const val EXTRA_IS_TEST = "extra_is_test"
    const val EXTRA_IS_SNOOZE = "extra_is_snooze"
    const val ACTION_STOP_ALARM = "com.example.alarm.ACTION_STOP_ALARM"

    fun stop(context: Context) {
      val intent = Intent(context, PillAlarmService::class.java).apply { action = ACTION_STOP_ALARM }
      context.startService(intent)
    }
  }
}

package com.example.alarm

import android.app.KeyguardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.GhorsYarApplication
import com.example.R
import com.example.data.DoseStatus
import com.example.data.PillPalettes
import com.example.data.PillPattern
import com.example.data.PillShape
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPillGraphic
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.PersianFormatters
import com.example.ui.theme.GhorsYarTheme
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.launch

class AlarmRingingActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    configureLockScreenFlags()

    setContent {
      GhorsYarTheme {
        val activePayload by ActiveAlarmBus.activeAlarm.collectAsStateWithLifecycle()

        LaunchedEffect(activePayload) {
          // If service stopped externally (e.g. from notification action), close gracefully
          if (activePayload == null) {
            // Keep brief check in case service hasn't posted yet? Service posts before starting activity.
          }
        }

        val payload =
          activePayload
            ?: ActiveAlarmPayload(
              medicationId = -1L,
              name = "ویتامین D3",
              dosage = "۱ عدد",
              instructions = "با یک لیوان آب میل شود",
              shape = PillShape.CAPSULE,
              pattern = PillPattern.TWO_TONE,
              colorHex = PillPalettes.presets.first().primaryHex,
              secondaryColorHex = PillPalettes.presets.first().secondaryHex,
              hour = 9,
              minute = 0,
              snoozeMinutes = 10,
              isTest = true,
            )

        AlarmRingingScreen(
          payload = payload,
          onTakeNow = { handleTakeNow(payload) },
          onSnooze = { handleSnooze(payload) },
          onSkip = { handleSkip(payload) },
        )
      }
    }
  }

  private fun configureLockScreenFlags() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(true)
      setTurnScreenOn(true)
      val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
      km.requestDismissKeyguard(this, null)
    } else {
      @Suppress("DEPRECATION")
      window.addFlags(
        WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
          WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
          WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
      )
    }
  }

  private fun handleTakeNow(payload: ActiveAlarmPayload) {
    val app = applicationContext as GhorsYarApplication
    lifecycleScope.launch {
      if (payload.medicationId > 0L) {
        app.repository.getMedicationById(payload.medicationId)?.let { med ->
          app.repository.markDoseStatus(med, DoseStatus.TAKEN)
        }
      }
      PillAlarmService.stop(this@AlarmRingingActivity)
      finish()
    }
  }

  private fun handleSnooze(payload: ActiveAlarmPayload) {
    val app = applicationContext as GhorsYarApplication
    if (payload.medicationId > 0L) {
      app.alarmScheduler.scheduleSnooze(payload.medicationId, payload.snoozeMinutes)
    }
    PillAlarmService.stop(this)
    finish()
  }

  private fun handleSkip(payload: ActiveAlarmPayload) {
    val app = applicationContext as GhorsYarApplication
    lifecycleScope.launch {
      if (payload.medicationId > 0L) {
        app.repository.getMedicationById(payload.medicationId)?.let { med ->
          app.repository.markDoseStatus(med, DoseStatus.SKIPPED)
        }
      }
      PillAlarmService.stop(this@AlarmRingingActivity)
      finish()
    }
  }
}

@Composable
fun AlarmRingingScreen(
  payload: ActiveAlarmPayload,
  onTakeNow: () -> Unit,
  onSnooze: () -> Unit,
  onSkip: () -> Unit,
) {
  val glass = LocalLiquidGlassColors.current
  val pillColor = Color(payload.colorHex)

  val infinite = rememberInfiniteTransition(label = "ring_pulse")
  val pulseScale by
    infinite.animateFloat(
      initialValue = 0.92f,
      targetValue = 1.18f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1400, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulse_scale",
    )

  LiquidGlassBackground(pulseAccent = pillColor) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.safeDrawing)
          .padding(horizontal = 22.dp, vertical = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 520.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Top Status Pill
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = glass.glassFillElevated,
          border = BorderStroke(1.dp, glass.glassBorderHighlight),
        ) {
          Text(
            text = stringResource(R.string.alarm_ringing_badge),
            style = MaterialTheme.typography.titleMedium,
            color = pillColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
          )
        }

        // Pulsing Liquid Glass Pill Stage
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
          Box(modifier = Modifier.size(210.dp), contentAlignment = Alignment.Center) {
            Box(
              modifier =
                Modifier.size(196.dp)
                  .scale(pulseScale)
                  .clip(CircleShape)
                  .background(pillColor.copy(alpha = 0.14f))
                  .border(1.5.dp, pillColor.copy(alpha = 0.38f), CircleShape)
            )
            Box(
              modifier =
                Modifier.size(148.dp)
                  .clip(CircleShape)
                  .background(glass.glassFillElevated)
                  .border(1.4.dp, glass.glassBorderHighlight, CircleShape)
            )
            LiquidGlassPillGraphic(
              shape = payload.shape,
              pattern = payload.pattern,
              primaryColor = pillColor,
              secondaryColor = Color(payload.secondaryColorHex),
              size = 112.dp,
              contentDescription = payload.name,
            )
          }

          Text(
            text = PersianFormatters.formatTime(payload.hour, payload.minute),
            style = MaterialTheme.typography.displayLarge.copy(fontFamily = OutfitFontFamily),
            color = MaterialTheme.colorScheme.onBackground,
          )

          LiquidGlassCard(
            accentColor = pillColor,
            elevated = true,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = payload.name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = PersianFormatters.toPersianDigits(payload.dosage),
                style = MaterialTheme.typography.titleMedium,
                color = pillColor,
              )
              if (payload.instructions.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = payload.instructions,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        // Action Controls
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          LiquidGlassPrimaryButton(
            text = stringResource(R.string.alarm_take_now),
            icon = Icons.Rounded.Check,
            containerColor = glass.success,
            onClick = onTakeNow,
            height = 58.dp,
            modifier = Modifier.fillMaxWidth().testTag("alarm_take_now_button"),
          )

          Surface(
            onClick = onSnooze,
            shape = RoundedCornerShape(22.dp),
            color = glass.glassFillElevated,
            border = BorderStroke(1.2.dp, glass.glassBorderHighlight),
            modifier =
              Modifier.fillMaxWidth().height(54.dp).minimumInteractiveComponentSize().testTag("alarm_snooze_button"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Snooze,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                  text =
                    PersianFormatters.toPersianDigits(
                      stringResource(R.string.alarm_snooze, payload.snoozeMinutes)
                    ),
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }

          TextButton(
            onClick = onSkip,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("alarm_skip_button"),
          ) {
            Text(
              text = stringResource(R.string.alarm_skip),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

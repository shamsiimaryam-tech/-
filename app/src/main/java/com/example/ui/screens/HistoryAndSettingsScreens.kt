package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AlarmSettings
import com.example.data.DoseStatus
import com.example.data.IntakeLogEntity
import com.example.data.PillPattern
import com.example.data.PillShape
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPillGraphic
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.PersianFormatters
import com.example.ui.theme.LocalLiquidGlassColors

@Composable
fun HistoryScreen(
  logs: List<IntakeLogEntity>,
  modifier: Modifier = Modifier,
) {
  val glass = LocalLiquidGlassColors.current
  val takenCount = logs.count { it.status == DoseStatus.TAKEN.name }
  val adherence = if (logs.isNotEmpty()) (takenCount * 100 / logs.size) else 100

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = stringResource(R.string.history_screen_title),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(vertical = 4.dp),
        )
      }

      item {
        LiquidGlassCard(
          accentColor = glass.success,
          elevated = true,
          contentPadding = PaddingValues(20.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = stringResource(R.string.history_adherence_label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "${PersianFormatters.toPersianDigits(adherence.toString())}٪",
                style = MaterialTheme.typography.displayLarge,
                color = glass.success,
              )
            }
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = glass.success.copy(alpha = 0.14f),
              modifier = Modifier.size(56.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.History,
                  contentDescription = null,
                  tint = glass.success,
                  modifier = Modifier.size(28.dp),
                )
              }
            }
          }
        }
      }

      if (logs.isEmpty()) {
        item {
          LiquidGlassCard(contentPadding = PaddingValues(24.dp)) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.history_empty),
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.history_empty_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(logs, key = { it.id }) { log ->
          val isTaken = log.status == DoseStatus.TAKEN.name
          val statusColor = if (isTaken) glass.success else glass.warning
          LiquidGlassCard(
            accentColor = Color(log.colorHex),
            contentPadding = PaddingValues(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              LiquidGlassPillGraphic(
                shape = PillShape.fromName(log.shape),
                pattern = PillPattern.fromName(log.pattern),
                primaryColor = Color(log.colorHex),
                secondaryColor = Color(log.secondaryColorHex),
                size = 44.dp,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = log.medicationName,
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text =
                    "${PersianFormatters.toPersianDigits(log.dosage)} • ${PersianFormatters.formatTime(log.scheduledHour, log.scheduledMinute)}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = statusColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    imageVector = if (isTaken) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text =
                      stringResource(if (isTaken) R.string.status_taken else R.string.status_skipped),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SettingsScreen(
  settings: AlarmSettings,
  onSoundChanged: (Boolean) -> Unit,
  onVibrateChanged: (Boolean) -> Unit,
  onSnoozeMinutesChanged: (Int) -> Unit,
  onPreviewAlarm: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Text(
          text = stringResource(R.string.settings_screen_title),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(vertical = 4.dp),
        )
      }

      item {
        LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.settings_sound_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = stringResource(R.string.settings_sound_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = settings.soundEnabled,
                onCheckedChange = onSoundChanged,
                modifier = Modifier.testTag("settings_sound_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Rounded.Vibration,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.settings_vibrate_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = stringResource(R.string.settings_vibrate_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = settings.vibrateEnabled,
                onCheckedChange = onVibrateChanged,
                modifier = Modifier.testTag("settings_vibrate_switch"),
              )
            }
          }
        }
      }

      item {
        LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.settings_snooze_title),
              style = MaterialTheme.typography.titleMedium,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(5, 10, 15, 20).forEach { mins ->
                LiquidGlassChip(
                  label =
                    PersianFormatters.toPersianDigits(
                      stringResource(R.string.settings_snooze_minutes, mins)
                    ),
                  selected = settings.snoozeMinutes == mins,
                  onClick = { onSnoozeMinutesChanged(mins) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      item {
        LiquidGlassCard(
          accentColor = MaterialTheme.colorScheme.primary,
          elevated = true,
          contentPadding = PaddingValues(18.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.settings_preview_ring),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = stringResource(R.string.settings_preview_ring_desc),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LiquidGlassPrimaryButton(
              text = stringResource(R.string.action_test_alarm),
              icon = Icons.Rounded.NotificationsActive,
              onClick = onPreviewAlarm,
              modifier = Modifier.fillMaxWidth().testTag("settings_preview_alarm_btn"),
            )
          }
        }
      }
    }
  }
}

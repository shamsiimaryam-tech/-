package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DoseStatus
import com.example.data.MedicationEntity
import com.example.data.PillPattern
import com.example.data.PillShape
import com.example.ui.PillUiState
import com.example.ui.TodayDoseItem
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPillGraphic
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.PersianFormatters
import com.example.ui.theme.LocalLiquidGlassColors

@Composable
fun TodayScreen(
  uiState: PillUiState,
  needsNotificationPermission: Boolean,
  onRequestNotificationPermission: () -> Unit,
  onRequestExactAlarmPermission: () -> Unit,
  onAddMedication: () -> Unit,
  onEditMedication: (MedicationEntity) -> Unit,
  onMarkTaken: (MedicationEntity) -> Unit,
  onUndoDose: (Long) -> Unit,
  onTestAlarm: (MedicationEntity) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalLiquidGlassColors.current

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 620.dp),
      contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 112.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Minimal Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = stringResource(R.string.home_subtitle),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          GlassIconBadge(
            icon = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.cd_add_pill),
            onClick = onAddMedication,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("top_add_pill_button"),
          )
        }
      }

      // Notification Permission Banner (Android 13+)
      if (needsNotificationPermission) {
        item {
          LiquidGlassCard(
            accentColor = MaterialTheme.colorScheme.primary,
            elevated = true,
            contentPadding = PaddingValues(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.notif_permission_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = stringResource(R.string.notif_permission_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                  onClick = onRequestNotificationPermission,
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("grant_notif_btn"),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Text(text = stringResource(R.string.notif_permission_button))
                }
              }
            }
          }
        }
      }

      // Exact Alarm Permission Banner (Android 12+)
      if (!uiState.canScheduleExactAlarms) {
        item {
          LiquidGlassCard(
            accentColor = glass.warning,
            contentPadding = PaddingValues(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Alarm,
                contentDescription = null,
                tint = glass.warning,
                modifier = Modifier.size(26.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.exact_alarm_title),
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = stringResource(R.string.exact_alarm_desc),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              TextButton(
                onClick = onRequestExactAlarmPermission,
                modifier = Modifier.minimumInteractiveComponentSize().testTag("grant_exact_alarm_btn"),
              ) {
                Text(text = stringResource(R.string.exact_alarm_button))
              }
            }
          }
        }
      }

      // Hero Glass Progress + Next Dose Card
      item {
        TodayHeroGlassCard(
          takenCount = uiState.takenTodayCount,
          totalCount = uiState.totalTodayCount,
          nextDose = uiState.nextDose,
          onTestAlarm = { uiState.nextDose?.medication?.let(onTestAlarm) },
        )
      }

      if (uiState.todayDoses.isEmpty()) {
        item { EmptyGlassScheduleCard(onAddMedication = onAddMedication) }
      } else {
        item {
          Text(
            text = stringResource(R.string.today_schedule_header),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp),
          )
        }

        items(uiState.todayDoses, key = { it.medication.id }) { doseItem ->
          TodayDoseGlassCard(
            item = doseItem,
            onClick = { onEditMedication(doseItem.medication) },
            onMarkTaken = { onMarkTaken(doseItem.medication) },
            onUndo = { onUndoDose(doseItem.medication.id) },
            onTestAlarm = { onTestAlarm(doseItem.medication) },
          )
        }
      }
    }
  }
}

@Composable
private fun TodayHeroGlassCard(
  takenCount: Int,
  totalCount: Int,
  nextDose: TodayDoseItem?,
  onTestAlarm: () -> Unit,
) {
  val glass = LocalLiquidGlassColors.current
  val targetProgress = if (totalCount > 0) takenCount.toFloat() / totalCount.toFloat() else 0f
  val animatedProgress by
    animateFloatAsState(targetValue = targetProgress, animationSpec = spring(), label = "progress")

  val primaryColor = MaterialTheme.colorScheme.primary
  val accentColor = nextDose?.let { Color(it.medication.colorHex) } ?: primaryColor

  LiquidGlassCard(
    accentColor = accentColor,
    elevated = true,
    contentPadding = PaddingValues(20.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.today_progress_title),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(4.dp))
          val summaryText =
            if (totalCount > 0 && takenCount >= totalCount) {
              stringResource(R.string.today_all_done)
            } else {
              stringResource(R.string.today_progress_summary, takenCount, totalCount)
            }
          Text(
            text = PersianFormatters.toPersianDigits(summaryText),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Luminous Glass Progress Ring
        Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
          val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
          val ringColor = if (totalCount > 0 && takenCount >= totalCount) glass.success else primaryColor
          androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
              color = trackColor,
              startAngle = 0f,
              sweepAngle = 360f,
              useCenter = false,
              style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
              color = ringColor,
              startAngle = -90f,
              sweepAngle = 360f * animatedProgress,
              useCenter = false,
              style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round),
            )
          }
          val percent = if (totalCount > 0) (takenCount * 100 / totalCount) else 0
          Text(
            text = "${PersianFormatters.toPersianDigits(percent.toString())}٪",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      AnimatedVisibility(visible = nextDose != null) {
        nextDose?.let { dose ->
          val med = dose.medication
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = glass.glassFill.copy(alpha = if (glass.isDark) 0.55f else 0.72f),
            border =
              androidx.compose.foundation.BorderStroke(
                1.dp,
                glass.glassBorderHighlight.copy(alpha = 0.75f),
              ),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              LiquidGlassPillGraphic(
                shape = PillShape.fromName(med.shape),
                pattern = PillPattern.fromName(med.pattern),
                primaryColor = Color(med.colorHex),
                secondaryColor = Color(med.secondaryColorHex),
                size = 50.dp,
                contentDescription = med.name,
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.next_dose_label),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = med.name,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = PersianFormatters.formatCountdown(dose.nextTriggerMillis),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text(
                  text = PersianFormatters.formatTime(med.hour, med.minute),
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(
                  onClick = onTestAlarm,
                  contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("test_next_alarm_btn"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.action_test_alarm),
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }
            }
          }
        }
      }

      if (nextDose == null && totalCount > 0) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = glass.success,
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = stringResource(R.string.no_upcoming_dose),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun TodayDoseGlassCard(
  item: TodayDoseItem,
  onClick: () -> Unit,
  onMarkTaken: () -> Unit,
  onUndo: () -> Unit,
  onTestAlarm: () -> Unit,
) {
  val med = item.medication
  val glass = LocalLiquidGlassColors.current
  val pillColor = Color(med.colorHex)
  val isTaken = item.status == DoseStatus.TAKEN
  val isSkipped = item.status == DoseStatus.SKIPPED

  LiquidGlassCard(
    accentColor = pillColor,
    onClick = onClick,
    contentPadding = PaddingValues(16.dp),
    modifier = Modifier.testTag("today_dose_card_${med.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Frosted Pill Orb Container
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = pillColor.copy(alpha = if (glass.isDark) 0.16f else 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, glass.glassBorderHighlight),
        modifier = Modifier.size(62.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          LiquidGlassPillGraphic(
            shape = PillShape.fromName(med.shape),
            pattern = PillPattern.fromName(med.pattern),
            primaryColor = pillColor,
            secondaryColor = Color(med.secondaryColorHex),
            size = 48.dp,
            contentDescription = med.name,
          )
        }
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(modifier = Modifier.weight(1f)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(15.dp),
          )
          Text(
            text = PersianFormatters.formatTime(med.hour, med.minute),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = med.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val details =
          if (med.instructions.isNotBlank()) "${med.dosage} • ${med.instructions}" else med.dosage
        Text(
          text = PersianFormatters.toPersianDigits(details),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      when {
        isTaken -> {
          Column(horizontalAlignment = Alignment.End) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = glass.success.copy(alpha = 0.18f),
              border = androidx.compose.foundation.BorderStroke(1.dp, glass.success.copy(alpha = 0.5f)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = null,
                  tint = glass.success,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.status_taken),
                  style = MaterialTheme.typography.labelMedium,
                  color = glass.success,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
            TextButton(
              onClick = onUndo,
              modifier = Modifier.minimumInteractiveComponentSize().testTag("undo_dose_${med.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(text = stringResource(R.string.action_undo), style = MaterialTheme.typography.labelSmall)
            }
          }
        }
        isSkipped -> {
          Column(horizontalAlignment = Alignment.End) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = glass.warning.copy(alpha = 0.16f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = null,
                  tint = glass.warning,
                  modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = stringResource(R.string.status_skipped),
                  style = MaterialTheme.typography.labelMedium,
                  color = glass.warning,
                )
              }
            }
            TextButton(
              onClick = onUndo,
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Text(text = stringResource(R.string.action_undo), style = MaterialTheme.typography.labelSmall)
            }
          }
        }
        else -> {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            GlassIconBadge(
              icon = Icons.Rounded.NotificationsActive,
              contentDescription = stringResource(R.string.action_test_alarm),
              onClick = onTestAlarm,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.testTag("ring_test_${med.id}"),
            )
            Button(
              onClick = onMarkTaken,
              shape = RoundedCornerShape(16.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = glass.success,
                  contentColor = Color.White,
                ),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              modifier = Modifier.minimumInteractiveComponentSize().testTag("mark_taken_${med.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.status_taken),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyGlassScheduleCard(onAddMedication: () -> Unit) {
  LiquidGlassCard(
    elevated = true,
    contentPadding = PaddingValues(20.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_glass_empty_1796727482103),
        contentDescription = stringResource(R.string.empty_schedule_title),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth()
            .height(175.dp)
            .clip(RoundedCornerShape(20.dp)),
      )
      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = stringResource(R.string.empty_schedule_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = stringResource(R.string.empty_schedule_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(18.dp))
      LiquidGlassPrimaryButton(
        text = stringResource(R.string.add_pill_cta),
        icon = Icons.Rounded.Add,
        onClick = onAddMedication,
        modifier = Modifier.fillMaxWidth().testTag("empty_add_pill_button"),
      )
    }
  }
}

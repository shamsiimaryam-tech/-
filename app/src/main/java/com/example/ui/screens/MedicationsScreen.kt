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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MedicationEntity
import com.example.data.PillPattern
import com.example.data.PillShape
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPillGraphic
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.PersianFormatters
import com.example.ui.theme.LocalLiquidGlassColors

@Composable
fun MedicationsScreen(
  medications: List<MedicationEntity>,
  onAddMedication: () -> Unit,
  onEditMedication: (MedicationEntity) -> Unit,
  onToggleEnabled: (MedicationEntity, Boolean) -> Unit,
  onDeleteMedication: (MedicationEntity) -> Unit,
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
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.meds_screen_title),
              style = MaterialTheme.typography.displaySmall,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text =
                PersianFormatters.toPersianDigits(
                  stringResource(R.string.meds_count_label, medications.size)
                ),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }

          GlassIconBadge(
            icon = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.cd_add_pill),
            onClick = onAddMedication,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.testTag("meds_add_button"),
          )
        }
      }

      if (medications.isEmpty()) {
        item {
          LiquidGlassCard(elevated = true, contentPadding = PaddingValues(24.dp)) {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = stringResource(R.string.empty_schedule_title),
                style = MaterialTheme.typography.titleLarge,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = stringResource(R.string.empty_schedule_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(16.dp))
              LiquidGlassPrimaryButton(
                text = stringResource(R.string.add_pill_cta),
                icon = Icons.Rounded.Add,
                onClick = onAddMedication,
                modifier = Modifier.fillMaxWidth(),
              )
            }
          }
        }
      } else {
        items(medications, key = { it.id }) { med ->
          val shape = PillShape.fromName(med.shape)
          val pattern = PillPattern.fromName(med.pattern)
          val pillColor = Color(med.colorHex)

          LiquidGlassCard(
            accentColor = pillColor,
            onClick = { onEditMedication(med) },
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.testTag("med_list_card_${med.id}"),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(20.dp),
                  color = pillColor.copy(alpha = if (glass.isDark) 0.16f else 0.12f),
                  border = BorderStroke(1.dp, glass.glassBorderHighlight),
                  modifier = Modifier.size(64.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    LiquidGlassPillGraphic(
                      shape = shape,
                      pattern = pattern,
                      primaryColor = pillColor,
                      secondaryColor = Color(med.secondaryColorHex),
                      size = 50.dp,
                      contentDescription = med.name,
                    )
                  }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = med.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text =
                      "${PersianFormatters.toPersianDigits(med.dosage)} • ${stringResource(shape.labelRes)} (${stringResource(pattern.labelRes)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text =
                      "${PersianFormatters.formatTime(med.hour, med.minute)}  |  ${PersianFormatters.formatRepeatSummary(med.repeatDaysMask)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                  )
                }

                Switch(
                  checked = med.isEnabled,
                  onCheckedChange = { onToggleEnabled(med, it) },
                  modifier = Modifier.testTag("med_switch_${med.id}"),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                TextButton(
                  onClick = { onTestAlarm(med) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(text = stringResource(R.string.action_test_alarm))
                }

                TextButton(
                  onClick = { onEditMedication(med) },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(text = stringResource(R.string.action_edit))
                }

                TextButton(
                  onClick = { onDeleteMedication(med) },
                  modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_med_${med.id}"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = glass.danger,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = stringResource(R.string.action_delete),
                    color = glass.danger,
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

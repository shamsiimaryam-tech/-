package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.MedicationEntity
import com.example.data.PillPalettes
import com.example.data.PillPattern
import com.example.data.PillShape
import com.example.data.WeekDays
import com.example.ui.components.GlassIconBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPillGraphic
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.PersianFormatters
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.OutfitFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PillEditorScreen(
  existingMedication: MedicationEntity?,
  onSave: (
    existingId: Long,
    name: String,
    dosage: String,
    instructions: String,
    shape: PillShape,
    pattern: PillPattern,
    primaryColorHex: Long,
    secondaryColorHex: Long,
    hour: Int,
    minute: Int,
    repeatDaysMask: Int,
    vibrateEnabled: Boolean,
  ) -> Unit,
  onCancel: () -> Unit,
) {
  BackHandler { onCancel() }

  val glass = LocalLiquidGlassColors.current
  val defaultPreset = PillPalettes.presets.first()

  var name by remember { mutableStateOf(existingMedication?.name ?: "") }
  var dosage by remember { mutableStateOf(existingMedication?.dosage ?: "۱ عدد") }
  var instructions by remember { mutableStateOf(existingMedication?.instructions ?: "") }
  var selectedShape by remember {
    mutableStateOf(existingMedication?.let { PillShape.fromName(it.shape) } ?: PillShape.CAPSULE)
  }
  var selectedPattern by remember {
    mutableStateOf(
      existingMedication?.let { PillPattern.fromName(it.pattern) } ?: PillPattern.TWO_TONE
    )
  }
  var primaryColorHex by remember {
    mutableLongStateOf(existingMedication?.colorHex ?: defaultPreset.primaryHex)
  }
  var secondaryColorHex by remember {
    mutableLongStateOf(existingMedication?.secondaryColorHex ?: defaultPreset.secondaryHex)
  }
  var hour by remember { mutableIntStateOf(existingMedication?.hour ?: 9) }
  var minute by remember { mutableIntStateOf(existingMedication?.minute ?: 0) }
  var repeatMask by remember {
    mutableIntStateOf(existingMedication?.repeatDaysMask ?: WeekDays.ALL_DAYS_MASK)
  }
  var vibrateEnabled by remember { mutableStateOf(existingMedication?.vibrateEnabled ?: true) }
  var showNameError by remember { mutableStateOf(false) }
  var showTimeDialog by remember { mutableStateOf(false) }

  val floatingTransition = rememberInfiniteTransition(label = "pill_float")
  val floatOffset by
    floatingTransition.animateFloat(
      initialValue = -4f,
      targetValue = 4f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(2200, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "float_y",
    )

  val activePrimaryColor = Color(primaryColorHex)
  val activeSecondaryColor = Color(secondaryColorHex)

  Box(
    modifier =
      Modifier.fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .imePadding(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .widthIn(max = 620.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        GlassIconBadge(
          icon = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.cd_back),
          onClick = onCancel,
          modifier = Modifier.testTag("editor_back_button"),
        )
        Text(
          text =
            stringResource(
              if (existingMedication == null) R.string.editor_title_add
              else R.string.editor_title_edit
            ),
          style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.size(48.dp))
      }

      // Live Liquid Glass Pill Preview Stage
      LiquidGlassCard(
        accentColor = activePrimaryColor,
        elevated = true,
        contentPadding = PaddingValues(20.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = name.ifBlank { stringResource(R.string.field_pill_name) },
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                "${stringResource(selectedShape.labelRes)} • ${stringResource(selectedPattern.labelRes)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = activePrimaryColor.copy(alpha = 0.18f),
            ) {
              Text(
                text = PersianFormatters.formatTime(hour, minute),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = OutfitFontFamily),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }

          Box(
            modifier = Modifier.size(112.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(96.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.radialGradient(
                      colors = listOf(activePrimaryColor.copy(alpha = 0.25f), Color.Transparent)
                    )
                  )
            )
            LiquidGlassPillGraphic(
              shape = selectedShape,
              pattern = selectedPattern,
              primaryColor = activePrimaryColor,
              secondaryColor = activeSecondaryColor,
              size = 94.dp,
              contentDescription = stringResource(R.string.cd_pill_preview),
              modifier = Modifier.offset(y = floatOffset.dp),
            )
          }
        }
      }

      // Name, Dosage & Instructions Card
      LiquidGlassCard(contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          val fieldColors =
            OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = glass.glassBorderSubtle,
              focusedContainerColor = glass.glassFill.copy(alpha = 0.55f),
              unfocusedContainerColor = glass.glassFill.copy(alpha = 0.40f),
            )

          OutlinedTextField(
            value = name,
            onValueChange = {
              name = it
              if (showNameError && it.isNotBlank()) showNameError = false
            },
            label = { Text(stringResource(R.string.field_pill_name)) },
            placeholder = { Text(stringResource(R.string.hint_pill_name)) },
            singleLine = true,
            isError = showNameError,
            supportingText =
              if (showNameError) {
                { Text(stringResource(R.string.error_empty_name)) }
              } else null,
            shape = RoundedCornerShape(18.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("pill_name_input"),
          )

          OutlinedTextField(
            value = dosage,
            onValueChange = { dosage = it },
            label = { Text(stringResource(R.string.field_dosage)) },
            placeholder = { Text(stringResource(R.string.hint_dosage)) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("pill_dosage_input"),
          )

          OutlinedTextField(
            value = instructions,
            onValueChange = { instructions = it },
            label = { Text(stringResource(R.string.field_instructions)) },
            placeholder = { Text(stringResource(R.string.hint_instructions)) },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth().testTag("pill_instructions_input"),
          )
        }
      }

      // Time & Repeat Days Card
      LiquidGlassCard(accentColor = MaterialTheme.colorScheme.primary, contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
          Text(
            text = stringResource(R.string.section_time),
            style = MaterialTheme.typography.titleMedium,
          )

          Surface(
            onClick = { showTimeDialog = true },
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.20f else 0.12f),
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("pick_time_card"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.Schedule,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "تغییر ساعت یادآور",
                  style = MaterialTheme.typography.bodyLarge,
                )
              }
              Text(
                text = PersianFormatters.formatTime(hour, minute),
                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = OutfitFontFamily),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }

          // Quick Time Presets
          val quickTimes = listOf(8 to 0, 13 to 0, 18 to 0, 22 to 0)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            quickTimes.forEach { (qh, qm) ->
              LiquidGlassChip(
                label = PersianFormatters.formatTime(qh, qm),
                selected = hour == qh && minute == qm,
                onClick = {
                  hour = qh
                  minute = qm
                },
                modifier = Modifier.weight(1f),
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = stringResource(R.string.section_repeat_days),
            style = MaterialTheme.typography.titleMedium,
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            WeekDays.shortLabelRes.forEachIndexed { bitIdx, labelRes ->
              val selected = WeekDays.isDayEnabled(repeatMask, bitIdx)
              Surface(
                onClick = { repeatMask = WeekDays.toggleDay(repeatMask, bitIdx) },
                shape = CircleShape,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else glass.glassFill,
                border =
                  BorderStroke(
                    1.dp,
                    if (selected) MaterialTheme.colorScheme.primary else glass.glassBorderHighlight,
                  ),
                modifier = Modifier.size(44.dp).minimumInteractiveComponentSize(),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = stringResource(labelRes),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color =
                      if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      // Pill Shape Selector (8 Shapes)
      LiquidGlassCard(accentColor = activePrimaryColor, contentPadding = PaddingValues(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(
            text = stringResource(R.string.section_pill_shape),
            style = MaterialTheme.typography.titleMedium,
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(PillShape.entries) { shape ->
              val isSelected = shape == selectedShape
              Surface(
                onClick = { selectedShape = shape },
                shape = RoundedCornerShape(22.dp),
                color =
                  if (isSelected) activePrimaryColor.copy(alpha = if (glass.isDark) 0.30f else 0.18f)
                  else glass.glassFill,
                border =
                  BorderStroke(
                    width = if (isSelected) 1.6.dp else 1.dp,
                    color =
                      if (isSelected) activePrimaryColor else glass.glassBorderHighlight,
                  ),
                modifier = Modifier.minimumInteractiveComponentSize().testTag("shape_${shape.name}"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  LiquidGlassPillGraphic(
                    shape = shape,
                    pattern = selectedPattern,
                    primaryColor = activePrimaryColor,
                    secondaryColor = activeSecondaryColor,
                    size = 46.dp,
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = stringResource(shape.labelRes),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.section_pill_pattern),
            style = MaterialTheme.typography.titleMedium,
          )

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            PillPattern.entries.forEach { pattern ->
              LiquidGlassChip(
                label = stringResource(pattern.labelRes),
                selected = pattern == selectedPattern,
                onClick = { selectedPattern = pattern },
                accentColor = activePrimaryColor,
                modifier = Modifier.testTag("pattern_${pattern.name}"),
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.section_pill_color),
            style = MaterialTheme.typography.titleMedium,
          )

          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            PillPalettes.presets.forEach { preset ->
              val isSelected = preset.primaryHex == primaryColorHex
              Box(
                modifier =
                  Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.linearGradient(
                        listOf(preset.primaryColor, preset.secondaryColor)
                      )
                    )
                    .border(
                      width = if (isSelected) 3.dp else 1.2.dp,
                      color =
                        if (isSelected) MaterialTheme.colorScheme.onSurface
                        else Color.White.copy(alpha = 0.85f),
                      shape = CircleShape,
                    )
                    .clickable {
                      primaryColorHex = preset.primaryHex
                      secondaryColorHex = preset.secondaryHex
                    }
                    .testTag("color_${preset.id}"),
                contentAlignment = Alignment.Center,
              ) {
                if (isSelected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = preset.labelFa,
                    tint = Color(0xFF0F172A),
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Alarm Vibration Toggle
      LiquidGlassCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = stringResource(R.string.option_vibrate),
            style = MaterialTheme.typography.titleMedium,
          )
          Switch(
            checked = vibrateEnabled,
            onCheckedChange = { vibrateEnabled = it },
          )
        }
      }

      LiquidGlassPrimaryButton(
        text = stringResource(R.string.action_save_pill),
        icon = Icons.Rounded.Check,
        onClick = {
          if (name.isBlank()) {
            showNameError = true
          } else {
            onSave(
              existingMedication?.id ?: 0L,
              name,
              dosage,
              instructions,
              selectedShape,
              selectedPattern,
              primaryColorHex,
              secondaryColorHex,
              hour,
              minute,
              repeatMask,
              vibrateEnabled,
            )
          }
        },
        modifier = Modifier.fillMaxWidth().testTag("save_pill_button"),
      )

      Spacer(modifier = Modifier.height(24.dp))
    }
  }

  if (showTimeDialog) {
    val timePickerState =
      rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    Dialog(onDismissRequest = { showTimeDialog = false }) {
      LiquidGlassCard(elevated = true, contentPadding = PaddingValues(20.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = stringResource(R.string.section_time),
            style = MaterialTheme.typography.titleLarge,
          )
          Spacer(modifier = Modifier.height(16.dp))
          TimePicker(state = timePickerState)
          Spacer(modifier = Modifier.height(12.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(onClick = { showTimeDialog = false }) {
              Text(stringResource(R.string.action_cancel))
            }
            Spacer(modifier = Modifier.width(8.dp))
            TextButton(
              onClick = {
                hour = timePickerState.hour
                minute = timePickerState.minute
                showTimeDialog = false
              },
              modifier = Modifier.testTag("confirm_time_button"),
            ) {
              Text("تأیید")
            }
          }
        }
      }
    }
  }
}

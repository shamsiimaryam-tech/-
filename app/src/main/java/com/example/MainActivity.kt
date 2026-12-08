package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MedicationEntity
import com.example.ui.PillViewModel
import com.example.ui.components.GlassNavDestination
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.MedicationsScreen
import com.example.ui.screens.PillEditorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.GhorsYarTheme
import com.example.ui.theme.LocalLiquidGlassColors

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      GhorsYarTheme {
        GhorsYarRootApp()
      }
    }
  }
}

private enum class AppTab(val routeId: String) {
  TODAY("today"),
  MEDICATIONS("medications"),
  HISTORY("history"),
  SETTINGS("settings"),
}

@Composable
private fun GhorsYarRootApp(viewModel: PillViewModel = viewModel()) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  var currentTab by remember { mutableStateOf(AppTab.TODAY) }
  var isEditorOpen by remember { mutableStateOf(false) }
  var editingMedication by remember { mutableStateOf<MedicationEntity?>(null) }

  var hasNotificationPermission by remember {
    mutableStateOf(
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    )
  }

  val notifPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted
    }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshExactAlarmCapability()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          hasNotificationPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
              PackageManager.PERMISSION_GRANTED
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val openExactAlarmSettings = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      val intent =
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
          data = Uri.parse("package:${context.packageName}")
        }
      runCatching { context.startActivity(intent) }
    }
  }

  val destinations =
    listOf(
      GlassNavDestination(
        id = AppTab.TODAY.routeId,
        label = stringResource(R.string.nav_today),
        selectedIcon = Icons.Rounded.Today,
        unselectedIcon = Icons.Outlined.Today,
      ),
      GlassNavDestination(
        id = AppTab.MEDICATIONS.routeId,
        label = stringResource(R.string.nav_medications),
        selectedIcon = Icons.Rounded.Medication,
        unselectedIcon = Icons.Outlined.Medication,
      ),
      GlassNavDestination(
        id = AppTab.HISTORY.routeId,
        label = stringResource(R.string.nav_history),
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
      ),
      GlassNavDestination(
        id = AppTab.SETTINGS.routeId,
        label = stringResource(R.string.nav_settings),
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
      ),
    )

  val nextAccent = uiState.nextDose?.let { Color(it.medication.colorHex) }

  LiquidGlassBackground(pulseAccent = nextAccent) {
    if (isEditorOpen) {
      PillEditorScreen(
        existingMedication = editingMedication,
        onSave = { id, name, dosage, instr, shape, pattern, c1, c2, h, m, mask, vib ->
          viewModel.saveMedication(id, name, dosage, instr, shape, pattern, c1, c2, h, m, mask, vib)
          isEditorOpen = false
          editingMedication = null
        },
        onCancel = {
          isEditorOpen = false
          editingMedication = null
        },
      )
    } else {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val glass = LocalLiquidGlassColors.current

        if (useRail) {
          Row(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
          ) {
            NavigationRail(
              containerColor = glass.glassFillElevated.copy(alpha = 0.72f),
              modifier = Modifier.fillMaxHeight().padding(vertical = 12.dp),
            ) {
              Spacer(modifier = Modifier.weight(1f))
              destinations.forEach { dest ->
                val selected = dest.id == currentTab.routeId
                NavigationRailItem(
                  selected = selected,
                  onClick = {
                    currentTab = AppTab.entries.first { it.routeId == dest.id }
                  },
                  icon = {
                    Icon(
                      imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                      contentDescription = dest.label,
                    )
                  },
                  label = { Text(dest.label) },
                )
              }
              Spacer(modifier = Modifier.weight(1f))
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
              TabContent(
                currentTab = currentTab,
                uiState = uiState,
                needsNotifPermission = !hasNotificationPermission,
                onRequestNotifPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                },
                onRequestExactAlarm = openExactAlarmSettings,
                onOpenEditor = { med ->
                  editingMedication = med
                  isEditorOpen = true
                },
                viewModel = viewModel,
              )
            }
          }
        } else {
          Box(modifier = Modifier.fillMaxSize()) {
            Box(
              modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)
            ) {
              TabContent(
                currentTab = currentTab,
                uiState = uiState,
                needsNotifPermission = !hasNotificationPermission,
                onRequestNotifPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                },
                onRequestExactAlarm = openExactAlarmSettings,
                onOpenEditor = { med ->
                  editingMedication = med
                  isEditorOpen = true
                },
                viewModel = viewModel,
              )
            }

            LiquidGlassFloatingNavBar(
              destinations = destinations,
              selectedId = currentTab.routeId,
              onSelect = { id -> currentTab = AppTab.entries.first { it.routeId == id } },
              modifier = Modifier.align(Alignment.BottomCenter),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TabContent(
  currentTab: AppTab,
  uiState: com.example.ui.PillUiState,
  needsNotifPermission: Boolean,
  onRequestNotifPermission: () -> Unit,
  onRequestExactAlarm: () -> Unit,
  onOpenEditor: (MedicationEntity?) -> Unit,
  viewModel: PillViewModel,
) {
  AnimatedContent(
    targetState = currentTab,
    transitionSpec = { fadeIn() togetherWith fadeOut() },
    label = "tab_transition",
  ) { tab ->
    when (tab) {
      AppTab.TODAY ->
        TodayScreen(
          uiState = uiState,
          needsNotificationPermission = needsNotifPermission,
          onRequestNotificationPermission = onRequestNotifPermission,
          onRequestExactAlarmPermission = onRequestExactAlarm,
          onAddMedication = { onOpenEditor(null) },
          onEditMedication = { onOpenEditor(it) },
          onMarkTaken = { viewModel.markDoseTaken(it) },
          onUndoDose = { viewModel.undoTodayDose(it) },
          onTestAlarm = { viewModel.testAlarm(it) },
        )
      AppTab.MEDICATIONS ->
        MedicationsScreen(
          medications = uiState.allMedications,
          onAddMedication = { onOpenEditor(null) },
          onEditMedication = { onOpenEditor(it) },
          onToggleEnabled = { med, enabled -> viewModel.toggleMedicationEnabled(med, enabled) },
          onDeleteMedication = { viewModel.deleteMedication(it) },
          onTestAlarm = { viewModel.testAlarm(it) },
        )
      AppTab.HISTORY -> HistoryScreen(logs = uiState.recentLogs)
      AppTab.SETTINGS ->
        SettingsScreen(
          settings = uiState.alarmSettings,
          onSoundChanged = { viewModel.setSoundEnabled(it) },
          onVibrateChanged = { viewModel.setVibrateEnabled(it) },
          onSnoozeMinutesChanged = { viewModel.setSnoozeMinutes(it) },
          onPreviewAlarm = { viewModel.testSampleAlarm() },
        )
    }
  }
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.GhorsYarApplication
import com.example.alarm.PillAlarmScheduler
import com.example.data.AlarmSettings
import com.example.data.DoseStatus
import com.example.data.IntakeLogEntity
import com.example.data.MedicationEntity
import com.example.data.PillPalettes
import com.example.data.PillPattern
import com.example.data.PillShape
import com.example.data.WeekDays
import com.example.ui.components.PersianFormatters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayDoseItem(
  val medication: MedicationEntity,
  val status: DoseStatus,
  val nextTriggerMillis: Long,
)

data class PillUiState(
  val allMedications: List<MedicationEntity> = emptyList(),
  val todayDoses: List<TodayDoseItem> = emptyList(),
  val nextDose: TodayDoseItem? = null,
  val takenTodayCount: Int = 0,
  val totalTodayCount: Int = 0,
  val recentLogs: List<IntakeLogEntity> = emptyList(),
  val alarmSettings: AlarmSettings = AlarmSettings(),
  val canScheduleExactAlarms: Boolean = true,
)

class PillViewModel(application: Application) : AndroidViewModel(application) {
  private val app = application as GhorsYarApplication
  private val repository = app.repository
  private val scheduler = app.alarmScheduler
  private val settingsStore = app.settingsStore

  private val exactAlarmAllowed = MutableStateFlow(scheduler.canScheduleExactAlarms())

  val uiState: StateFlow<PillUiState> =
    combine(
        repository.allMedications,
        repository.observeTodayLogs(),
        repository.recentLogs,
        settingsStore.settingsFlow,
        exactAlarmAllowed,
      ) { meds, todayLogs, recentLogs, settings, canExact ->
        val todayBit = PersianFormatters.todayBitIndex()
        val todayLogMap = todayLogs.associateBy { it.medicationId }
        val now = System.currentTimeMillis()

        val todayDoses =
          meds
            .filter { it.isEnabled && WeekDays.isDayEnabled(it.repeatDaysMask, todayBit) }
            .map { med ->
              val log = todayLogMap[med.id]
              val status = log?.let { DoseStatus.fromName(it.status) } ?: DoseStatus.PENDING
              val nextTrigger =
                PillAlarmScheduler.computeNextTriggerMillis(
                  hour = med.hour,
                  minute = med.minute,
                  repeatDaysMask = med.repeatDaysMask,
                  nowMillis = now,
                )
              TodayDoseItem(medication = med, status = status, nextTriggerMillis = nextTrigger)
            }
            .sortedWith(compareBy({ it.medication.hour }, { it.medication.minute }))

        val nextDose =
          todayDoses
            .filter { it.status == DoseStatus.PENDING }
            .minByOrNull { it.nextTriggerMillis }

        val takenCount = todayDoses.count { it.status == DoseStatus.TAKEN }

        PillUiState(
          allMedications = meds,
          todayDoses = todayDoses,
          nextDose = nextDose,
          takenTodayCount = takenCount,
          totalTodayCount = todayDoses.size,
          recentLogs = recentLogs,
          alarmSettings = settings,
          canScheduleExactAlarms = canExact,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PillUiState(),
      )

  fun refreshExactAlarmCapability() {
    exactAlarmAllowed.value = scheduler.canScheduleExactAlarms()
  }

  fun saveMedication(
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
  ) {
    viewModelScope.launch {
      val cleanName = name.trim()
      if (cleanName.isEmpty()) return@launch
      val cleanDosage = dosage.trim().ifEmpty { "۱ عدد" }
      val cleanInstructions = instructions.trim()

      val entity =
        MedicationEntity(
          id = existingId,
          name = cleanName,
          dosage = cleanDosage,
          instructions = cleanInstructions,
          shape = shape.name,
          pattern = pattern.name,
          colorHex = primaryColorHex,
          secondaryColorHex = secondaryColorHex,
          hour = hour,
          minute = minute,
          repeatDaysMask = repeatDaysMask,
          isEnabled = true,
          vibrateEnabled = vibrateEnabled,
        )
      val savedId = repository.saveMedication(entity)
      scheduler.scheduleMedicationAlarm(entity.copy(id = savedId))
    }
  }

  fun toggleMedicationEnabled(medication: MedicationEntity, enabled: Boolean) {
    viewModelScope.launch {
      repository.setMedicationEnabled(medication.id, enabled)
      if (enabled) {
        scheduler.scheduleMedicationAlarm(medication.copy(isEnabled = true))
      } else {
        scheduler.cancelAlarm(medication.id)
      }
    }
  }

  fun deleteMedication(medication: MedicationEntity) {
    viewModelScope.launch {
      scheduler.cancelAlarm(medication.id)
      repository.deleteMedication(medication.id)
    }
  }

  fun markDoseTaken(medication: MedicationEntity) {
    viewModelScope.launch { repository.markDoseStatus(medication, DoseStatus.TAKEN) }
  }

  fun markDoseSkipped(medication: MedicationEntity) {
    viewModelScope.launch { repository.markDoseStatus(medication, DoseStatus.SKIPPED) }
  }

  fun undoTodayDose(medicationId: Long) {
    viewModelScope.launch { repository.clearTodayDoseStatus(medicationId) }
  }

  fun testAlarm(medication: MedicationEntity) {
    scheduler.triggerImmediateTestAlarm(medication)
  }

  fun testSampleAlarm() {
    val firstMed = uiState.value.allMedications.firstOrNull()
    if (firstMed != null) {
      scheduler.triggerImmediateTestAlarm(firstMed)
    } else {
      val preset = PillPalettes.presets.first()
      val sample =
        MedicationEntity(
          id = -1L,
          name = "ویتامین D3",
          dosage = "۱ عدد کپسول",
          instructions = "بعد از غذا با آب میل شود",
          shape = PillShape.CAPSULE.name,
          pattern = PillPattern.TWO_TONE.name,
          colorHex = preset.primaryHex,
          secondaryColorHex = preset.secondaryHex,
          hour = 9,
          minute = 0,
        )
      scheduler.triggerImmediateTestAlarm(sample)
    }
  }

  fun setSoundEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsStore.setSoundEnabled(enabled) }
  }

  fun setVibrateEnabled(enabled: Boolean) {
    viewModelScope.launch { settingsStore.setVibrateEnabled(enabled) }
  }

  fun setSnoozeMinutes(minutes: Int) {
    viewModelScope.launch { settingsStore.setSnoozeMinutes(minutes) }
  }
}

package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow

class MedicationRepository(private val dao: MedicationDao) {

  val allMedications: Flow<List<MedicationEntity>> = dao.observeAllMedications()
  val recentLogs: Flow<List<IntakeLogEntity>> = dao.observeRecentLogs()

  fun observeTodayLogs(): Flow<List<IntakeLogEntity>> = dao.observeLogsForDate(todayDateKey())

  suspend fun getEnabledMedications(): List<MedicationEntity> = dao.getEnabledMedications()

  suspend fun getMedicationById(id: Long): MedicationEntity? = dao.getMedicationById(id)

  suspend fun saveMedication(medication: MedicationEntity): Long {
    return if (medication.id == 0L) {
      dao.insertMedication(medication)
    } else {
      dao.updateMedication(medication)
      medication.id
    }
  }

  suspend fun deleteMedication(id: Long) {
    dao.deleteMedicationById(id)
  }

  suspend fun setMedicationEnabled(id: Long, enabled: Boolean) {
    dao.setMedicationEnabled(id, enabled)
  }

  suspend fun markDoseStatus(medication: MedicationEntity, status: DoseStatus) {
    val dateKey = todayDateKey()
    val existing = dao.getLogForMedicationOnDate(medication.id, dateKey)
    val log =
      IntakeLogEntity(
        id = existing?.id ?: 0L,
        medicationId = medication.id,
        medicationName = medication.name,
        dosage = medication.dosage,
        shape = medication.shape,
        pattern = medication.pattern,
        colorHex = medication.colorHex,
        secondaryColorHex = medication.secondaryColorHex,
        dateKey = dateKey,
        scheduledHour = medication.hour,
        scheduledMinute = medication.minute,
        status = status.name,
        actionTimestamp = System.currentTimeMillis(),
      )
    dao.insertLog(log)
  }

  suspend fun clearTodayDoseStatus(medicationId: Long) {
    dao.deleteLogForMedicationOnDate(medicationId, todayDateKey())
  }

  companion object {
    fun todayDateKey(): String {
      val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      return sdf.format(Date())
    }
  }
}

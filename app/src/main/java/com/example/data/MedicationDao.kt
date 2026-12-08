package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {
  @Query("SELECT * FROM medications ORDER BY hour ASC, minute ASC, createdAt ASC")
  fun observeAllMedications(): Flow<List<MedicationEntity>>

  @Query("SELECT * FROM medications WHERE isEnabled = 1")
  suspend fun getEnabledMedications(): List<MedicationEntity>

  @Query("SELECT * FROM medications WHERE id = :id LIMIT 1")
  suspend fun getMedicationById(id: Long): MedicationEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMedication(medication: MedicationEntity): Long

  @Update
  suspend fun updateMedication(medication: MedicationEntity)

  @Query("DELETE FROM medications WHERE id = :id")
  suspend fun deleteMedicationById(id: Long)

  @Query("UPDATE medications SET isEnabled = :enabled WHERE id = :id")
  suspend fun setMedicationEnabled(id: Long, enabled: Boolean)

  @Query("SELECT * FROM intake_logs WHERE dateKey = :dateKey ORDER BY actionTimestamp DESC")
  fun observeLogsForDate(dateKey: String): Flow<List<IntakeLogEntity>>

  @Query("SELECT * FROM intake_logs ORDER BY actionTimestamp DESC LIMIT 100")
  fun observeRecentLogs(): Flow<List<IntakeLogEntity>>

  @Query("SELECT * FROM intake_logs WHERE medicationId = :medId AND dateKey = :dateKey LIMIT 1")
  suspend fun getLogForMedicationOnDate(medId: Long, dateKey: String): IntakeLogEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: IntakeLogEntity): Long

  @Query("DELETE FROM intake_logs WHERE medicationId = :medId AND dateKey = :dateKey")
  suspend fun deleteLogForMedicationOnDate(medId: Long, dateKey: String)
}

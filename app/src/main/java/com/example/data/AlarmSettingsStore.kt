package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.alarmPrefsDataStore by preferencesDataStore(name = "alarm_settings")

data class AlarmSettings(
  val soundEnabled: Boolean = true,
  val vibrateEnabled: Boolean = true,
  val snoozeMinutes: Int = 10,
)

class AlarmSettingsStore(private val context: Context) {
  private object Keys {
    val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
    val VIBRATE_ENABLED = booleanPreferencesKey("vibrate_enabled")
    val SNOOZE_MINUTES = intPreferencesKey("snooze_minutes")
  }

  val settingsFlow: Flow<AlarmSettings> =
    context.alarmPrefsDataStore.data.map { prefs ->
      AlarmSettings(
        soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
        vibrateEnabled = prefs[Keys.VIBRATE_ENABLED] ?: true,
        snoozeMinutes = prefs[Keys.SNOOZE_MINUTES] ?: 10,
      )
    }

  suspend fun getCurrentSettings(): AlarmSettings = settingsFlow.first()

  suspend fun setSoundEnabled(enabled: Boolean) {
    context.alarmPrefsDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
  }

  suspend fun setVibrateEnabled(enabled: Boolean) {
    context.alarmPrefsDataStore.edit { it[Keys.VIBRATE_ENABLED] = enabled }
  }

  suspend fun setSnoozeMinutes(minutes: Int) {
    context.alarmPrefsDataStore.edit { it[Keys.SNOOZE_MINUTES] = minutes.coerceIn(5, 30) }
  }
}

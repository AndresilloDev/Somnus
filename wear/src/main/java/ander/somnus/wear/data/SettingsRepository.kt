package ander.somnus.wear.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.Calendar

private const val USER_PREFERENCES_NAME = "somnus_user_settings"

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = USER_PREFERENCES_NAME
)

class SettingsRepository(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        const val TAG = "SettingsRepository"
        // Valores predeterminados
        const val DEFAULT_WINDOW_MINUTES = 30
    }

    private object PreferencesKeys {
        val ALARM_TARGET_TIME_MILLIS = longPreferencesKey("alarm_target_time_millis")
        val ALARM_WINDOW_MINUTES = intPreferencesKey("alarm_window_minutes")
        val IS_ALARM_ENABLED = booleanPreferencesKey("is_alarm_enabled")
    }

    private fun getDefaultTargetTime(): Long {
        return Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val userSettingsFlow: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                Log.e(TAG, "Error leyendo preferencias.", exception)
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val targetTime = preferences[PreferencesKeys.ALARM_TARGET_TIME_MILLIS] ?: getDefaultTargetTime()
            val window = preferences[PreferencesKeys.ALARM_WINDOW_MINUTES] ?: DEFAULT_WINDOW_MINUTES
            val isEnabled = preferences[PreferencesKeys.IS_ALARM_ENABLED] ?: false

            UserSettings(targetTime, window, isEnabled)
        }

    suspend fun updateSettings(targetTimeMillis: Long, windowMinutes: Int, isEnabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ALARM_TARGET_TIME_MILLIS] = targetTimeMillis
            preferences[PreferencesKeys.ALARM_WINDOW_MINUTES] = windowMinutes
            preferences[PreferencesKeys.IS_ALARM_ENABLED] = isEnabled
        }
        Log.d(TAG, "Configuración actualizada. Habilitada: $isEnabled")
    }

    suspend fun fetchInitialSettings(): UserSettings {
        return userSettingsFlow.first()
    }
}
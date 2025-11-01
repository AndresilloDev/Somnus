package ander.somnus.wear.presentation

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ander.somnus.wear.SomnusApplication
import ander.somnus.wear.alarm.AlarmScheduler
import ander.somnus.wear.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = (application as SomnusApplication).settingsRepository
    private val alarmScheduler = AlarmScheduler

    companion object {
        const val TAG = "MainViewModel"
    }

    val userSettingsFlow: StateFlow<UserSettings> = settingsRepository.userSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = run {
                val defaultTime = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 7)
                    set(Calendar.MINUTE, 30)
                }.timeInMillis
                UserSettings(defaultTime, 30, false)
            }
        )

    fun scheduleAlarm(targetTimeMillis: Long) {
        viewModelScope.launch {
            try {
                val windowMinutes = userSettingsFlow.value.windowMinutes
                val windowStartTimeMillis = targetTimeMillis - (windowMinutes * 60 * 1000)

                settingsRepository.updateSettings(
                    targetTimeMillis = targetTimeMillis,
                    windowMinutes = windowMinutes,
                    isEnabled = true
                )

                alarmScheduler.schedule(
                    context = getApplication(),
                    windowStartTimeMillis = windowStartTimeMillis,
                    failsafeTimeMillis = targetTimeMillis
                )
                Log.d(TAG, "Alarma activada y programada.")

            } catch (e: Exception) {
                Log.e(TAG, "Error al programar la alarma", e)
            }
        }
    }

    fun cancelAlarm() {
        viewModelScope.launch {
            try {
                alarmScheduler.cancel(context = getApplication())

                val currentSettings = userSettingsFlow.value
                settingsRepository.updateSettings(
                    targetTimeMillis = currentSettings.targetTimeMillis,
                    windowMinutes = currentSettings.windowMinutes,
                    isEnabled = false
                )
                Log.d(TAG, "Alarma cancelada.")

            } catch (e: Exception) {
                Log.e(TAG, "Error al cancelar la alarma", e)
            }
        }
    }
}
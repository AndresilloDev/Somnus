package ander.somnus.wear.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Picker
import androidx.wear.compose.material.rememberPickerState
import ander.somnus.wear.data.UserSettings
import ander.somnus.wear.presentation.theme.SomnusTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings by viewModel.userSettingsFlow.collectAsState()

            WearApp(
                settings = settings,
                onScheduleAlarm = { timeMillis -> viewModel.scheduleAlarm(timeMillis) },
                onCancelAlarm = { viewModel.cancelAlarm() }
            )
        }
    }
}

@Composable
fun WearApp(
    settings: UserSettings,
    onScheduleAlarm: (Long) -> Unit,
    onCancelAlarm: () -> Unit
) {
    SomnusTheme {
        Scaffold(
            timeText = { TimeText() }
        ) {
            if (settings.isAlarmEnabled) {
                AlarmActiveScreen(
                    targetTimeMillis = settings.targetTimeMillis,
                    onCancel = onCancelAlarm
                )
            } else {
                SetAlarmScreen(
                    initialTargetTimeMillis = settings.targetTimeMillis,
                    onSet = onScheduleAlarm
                )
            }
        }
    }
}

@Composable
fun SetAlarmScreen(
    initialTargetTimeMillis: Long,
    onSet: (Long) -> Unit
) {
    val initialCalendar = Calendar.getInstance().apply { timeInMillis = initialTargetTimeMillis }

    var selectedHour by remember { mutableStateOf(initialCalendar.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember { mutableStateOf(initialCalendar.get(Calendar.MINUTE)) }

    val hourPickerState = rememberPickerState(
        initialNumberOfOptions = 24,
        initiallySelectedOption = selectedHour
    )
    val minutePickerState = rememberPickerState(
        initialNumberOfOptions = 60,
        initiallySelectedOption = selectedMinute
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Despertar sobre las:",
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        androidx.compose.foundation.layout.Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Picker(
                state = hourPickerState,
                modifier = Modifier.weight(1f),
                contentDescription = "Horas"
            ) { hour ->
                Text(
                    text = "%02d".format(hour),
                    style = MaterialTheme.typography.display1
                )
            }

            Text(
                text = ":",
                style = MaterialTheme.typography.display1,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Picker(
                state = minutePickerState,
                modifier = Modifier.weight(1f),
                contentDescription = "Minutos"
            ) { minute ->
                Text(
                    text = "%02d".format(minute),
                    style = MaterialTheme.typography.display1
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                selectedHour = hourPickerState.selectedOption
                selectedMinute = minutePickerState.selectedOption

                val selectedCalendar = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, selectedHour)
                    set(Calendar.MINUTE, selectedMinute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (selectedCalendar.timeInMillis < System.currentTimeMillis()) {
                    selectedCalendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                onSet(selectedCalendar.timeInMillis)
            },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Text("Activar")
        }
    }
}

@Composable
fun AlarmActiveScreen(
    targetTimeMillis: Long,
    onCancel: () -> Unit
) {
    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }
    val formattedTime = timeFormatter.format(targetTimeMillis)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Alarma Activada",
            color = MaterialTheme.colors.primary,
            fontSize = 16.sp,
            style = MaterialTheme.typography.title3
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "~${formattedTime}",
            textAlign = TextAlign.Center,
            fontSize = 24.sp,
            style = MaterialTheme.typography.display2
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = Color(0xFFB00020)
            )
        ) {
            Text("Cancelar")
        }
    }
}
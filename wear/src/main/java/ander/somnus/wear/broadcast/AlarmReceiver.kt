package ander.somnus.wear.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import ander.somnus.wear.service.SleepMonitoringService

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "Alarma recibida. Iniciando SleepMonitoringService...")

        val serviceIntent = Intent(context, SleepMonitoringService::class.java)

        context.startForegroundService(serviceIntent)
    }
}
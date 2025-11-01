package ander.somnus.wear.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import ander.somnus.wear.broadcast.AlarmReceiver
import java.util.Calendar

object AlarmScheduler {

    const val TAG = "AlarmScheduler"

    private const val REQUEST_CODE_WINDOW_START = 100
    private const val REQUEST_CODE_FAILSAFE = 101

    fun schedule(context: Context, windowStartTimeMillis: Long, failsafeTimeMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { // Android 12+
            if (!alarmManager.canScheduleExactAlarms()) {
                Log.w(TAG, "No se tiene permiso SCHEDULE_EXACT_ALARM. Se necesita solicitar al usuario.")
            }
        }

        val windowStartIntent = createPendingIntent(context, REQUEST_CODE_WINDOW_START)

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            windowStartTimeMillis,
            windowStartIntent
        )
        Log.d(TAG, "Alarma de inicio de ventana programada para: ${formatTime(windowStartTimeMillis)}")

        val failsafeIntent = createPendingIntent(context, REQUEST_CODE_FAILSAFE)

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            failsafeTimeMillis,
            failsafeIntent
        )
        Log.d(TAG, "Alarma de seguridad (failsafe) programada para: ${formatTime(failsafeTimeMillis)}")
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        Log.d(TAG, "Cancelando todas las alarmas...")

        val windowStartIntent = createPendingIntent(context, REQUEST_CODE_WINDOW_START)
        alarmManager.cancel(windowStartIntent)

        val failsafeIntent = createPendingIntent(context, REQUEST_CODE_FAILSAFE)
        alarmManager.cancel(failsafeIntent)
    }

    private fun createPendingIntent(context: Context, requestCode: Int): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)

        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun formatTime(timeMillis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = timeMillis }
        return "${c.get(Calendar.HOUR_OF_DAY)}:${c.get(Calendar.MINUTE)}:${c.get(Calendar.SECOND)}"
    }
}
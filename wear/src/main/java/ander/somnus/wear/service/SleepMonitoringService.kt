package ander.somnus.wear.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import ander.somnus.wear.presentation.MainActivity
import ander.somnus.wear.R

class SleepMonitoringService : LifecycleService() {

    companion object {
        const val TAG = "SleepMonitoringService"
        const val NOTIFICATION_CHANNEL_ID = "SOMNUS_SERVICE_CHANNEL"
        const val NOTIFICATION_ID = 1
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Servicio creado.")
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        Log.d(TAG, "Iniciando servicio en primer plano...")

        val notification = createNotification()

        try {
            startForeground(NOTIFICATION_ID, notification)

            startMonitoring()

        } catch (e: Exception) {
            Log.e(TAG, "Error al iniciar servicio en primer plano", e)
            stopSelf()
        }

        return START_NOT_STICKY
    }

    private fun startMonitoring() {
        Log.d(TAG, "Comienza el monitoreo del sueño...")
    }

    private fun createNotification(): Notification {
        val pendingIntent: PendingIntent = Intent(this, MainActivity::class.java).let { notificationIntent ->
            PendingIntent.getActivity(this, 0, notificationIntent,
                PendingIntent.FLAG_IMMUTABLE)
        }

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Somnus está activo")
            .setContentText("Monitoreando tu sueño para un despertar óptimo.")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Somnus Service"
            val descriptionText = "Notificación que se muestra mientras Somnus monitorea el sueño."
            val importance = NotificationManager.IMPORTANCE_LOW

            val channel = NotificationChannel(NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }

            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        Log.d(TAG, "Servicio destruido.")
        super.onDestroy()
    }
}
package com.verdia.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.verdia.app.MainActivity
import com.verdia.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

object NotificationHelper {
    const val CHANNEL_ID = "watering_reminders"

    /** Crea el canal de notificaciones (obligatorio desde Android 8). */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = context.getString(R.string.notification_channel_description) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    fun show(context: Context, id: Int, title: String, text: String) {
        if (!canNotify(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (e: SecurityException) {
            // El usuario revocó el permiso entre la comprobación y el envío
        }
    }
}

/** Worker que se ejecuta pasado el retraso programado y lanza la notificación de riego. */
class WateringReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val plantId = inputData.getLong(KEY_PLANT_ID, 0L)
        val plantName = inputData.getString(KEY_PLANT_NAME) ?: "tu planta"
        NotificationHelper.show(
            applicationContext,
            id = plantId.toInt(),
            title = "Hora de regar 💧",
            text = "Tu $plantName necesita agua. Ábrela en Verdia y registra el riego."
        )
        return Result.success()
    }

    companion object {
        const val KEY_PLANT_ID = "plant_id"
        const val KEY_PLANT_NAME = "plant_name"
    }
}

/** Abstracción para programar recordatorios (permite sustituirla en tests). */
interface ReminderScheduler {
    fun schedule(plantId: Long, plantName: String, delay: Long, unit: TimeUnit)
    fun cancel(plantId: Long)
}

@Singleton
class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : ReminderScheduler {

    override fun schedule(plantId: Long, plantName: String, delay: Long, unit: TimeUnit) {
        val request = OneTimeWorkRequestBuilder<WateringReminderWorker>()
            .setInitialDelay(delay, unit)
            .setInputData(
                workDataOf(
                    WateringReminderWorker.KEY_PLANT_ID to plantId,
                    WateringReminderWorker.KEY_PLANT_NAME to plantName
                )
            )
            .build()
        WorkManager.getInstance(context)
            .enqueueUniqueWork(workName(plantId), ExistingWorkPolicy.REPLACE, request)
    }

    override fun cancel(plantId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(plantId))
    }

    private fun workName(plantId: Long) = "watering_reminder_$plantId"
}

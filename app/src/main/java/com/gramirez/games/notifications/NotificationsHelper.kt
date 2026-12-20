package com.gramirez.games.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.gramirez.games.MainActivity
import com.gramirez.games.R
import com.gramirez.games.worker.HoroscopeReminderWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Punto único donde se crean los canales, se publican las notificaciones y se
 * programa el recordatorio diario del horóscopo con WorkManager.
 */
object NotificationsHelper {

    const val CHANNEL_HOROSCOPE = "horoscope_reminder"
    const val CHANNEL_LOTTERY = "lottery_numbers"

    const val WORK_NAME = "horoscope_daily_reminder"

    const val DEEP_LINK_HOROSCOPE = "games://app/horoscope"
    const val DEEP_LINK_LOTTERY = "games://app/lottery"

    /**
     * Ruta de la pantalla que abre un deep link. NavHost recibe el URI, pero
     * navController.navigate(String) interpreta su argumento como ruta, así que
     * la traducción tiene que hacerse antes de navegar.
     */
    fun routeFor(uri: String?): String? = when (uri) {
        DEEP_LINK_HOROSCOPE -> "horoscope"
        DEEP_LINK_LOTTERY -> "lottery"
        else -> null
    }

    private const val NOTIF_HOROSCOPE = 100
    private const val NOTIF_LOTTERY = 101

    /** La hora a la que queremos el recordatorio (WorkManager no garantiza el minuto exacto). */
    private const val REMINDER_HOUR = 8

    /**
     * IMPORTANCE_HIGH y no DEFAULT: Android solo muestra el banner flotante (heads-up) con
     * importancia alta; con DEFAULT la notificación suena y se acumula en la bandeja, pero no se ve.
     */
    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(NotificationManager::class.java)

        val horoscope = NotificationChannel(
            CHANNEL_HOROSCOPE,
            context.getString(R.string.channel_horoscope_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_horoscope_desc)
        }

        val lottery = NotificationChannel(
            CHANNEL_LOTTERY,
            context.getString(R.string.channel_lottery_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_lottery_desc)
        }

        manager.createNotificationChannels(listOf(horoscope, lottery))
    }

    /** Abre la app directamente en la pantalla indicada por el deep link. */
    private fun deepLinkPendingIntent(context: Context, uri: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            data = Uri.parse(uri)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun canPostNotifications(context: Context): Boolean {
        val permissionOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

        return permissionOk && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /**
     * Recordatorio diario: lo publica el Worker. Devuelve si realmente se mostró, para que
     * el botón de la pantalla principal pueda avisar cuando faltan los permisos.
     */
    fun showDailyReminder(context: Context): Boolean {
        if (!canPostNotifications(context)) return false

        val notification = NotificationCompat.Builder(context, CHANNEL_HOROSCOPE)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_horoscope_title))
            .setContentText(context.getString(R.string.notif_horoscope_text))
            .setContentIntent(deepLinkPendingIntent(context, DEEP_LINK_HOROSCOPE))
            .setColor(context.getColor(R.color.notification_accent))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_HOROSCOPE, notification)
        return true
    }

    /** Combinación generada, visible sin abrir la app gracias al texto expandido. */
    fun showLotteryNumbers(context: Context, numbers: List<Int>) {
        if (numbers.isEmpty() || !canPostNotifications(context)) return

        val combination = numbers.joinToString("  ·  ")

        val notification = NotificationCompat.Builder(context, CHANNEL_LOTTERY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.notif_lottery_title))
            .setContentText(combination)
            .setStyle(NotificationCompat.BigTextStyle().bigText(combination))
            .setContentIntent(deepLinkPendingIntent(context, DEEP_LINK_LOTTERY))
            .setColor(context.getColor(R.color.notification_accent))
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIF_LOTTERY, notification)
    }

    fun scheduleDailyReminder(context: Context) {
        val request = PeriodicWorkRequestBuilder<HoroscopeReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(millisUntilNextReminder(), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancelDailyReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        NotificationManagerCompat.from(context).cancel(NOTIF_HOROSCOPE)
    }

    /**
     * El estado real del interruptor es si el trabajo único sigue en cola: así no hace
     * falta guardar un flag aparte y sobrevive al reinicio de la app.
     */
    suspend fun isReminderScheduled(context: Context): Boolean =
        withContext(Dispatchers.IO) {
            val infos = WorkManager.getInstance(context)
                .getWorkInfosForUniqueWork(WORK_NAME)
                .get()

            infos.any { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.RUNNING }
        }

    private fun millisUntilNextReminder(): Long {
        val now = Calendar.getInstance()
        val next = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, REMINDER_HOUR)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        return next.timeInMillis - now.timeInMillis
    }
}

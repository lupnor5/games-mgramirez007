package com.gramirez.games.worker

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.gramirez.games.notifications.NotificationsHelper

/**
 * Publica el recordatorio diario del horóscopo. No necesita red ni conocer el signo:
 * solo avisa al usuario de que puede pasarse por la app.
 */
class HoroscopeReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        // El proceso puede arrancarse solo para correr este Worker, sin pasar por
        // MainActivity: el canal tiene que existir antes de publicar.
        NotificationsHelper.createChannels(applicationContext)
        NotificationsHelper.showDailyReminder(applicationContext)
        return Result.success()
    }
}

package com.example.newsflash

import android.app.Application
import com.example.newsflash.notifications.NotificationHelper
import com.example.newsflash.work.NewsWorkScheduler

/**
 * Clase Application: se ejecuta al arrancar la app (incluso en segundo plano).
 * Crea el canal de notificacion y programa la tarea periodica de WorkManager.
 */
class NewsFlashApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper(this).createNotificationChannel()
        NewsWorkScheduler.schedulePeriodicCheck(this)
    }
}

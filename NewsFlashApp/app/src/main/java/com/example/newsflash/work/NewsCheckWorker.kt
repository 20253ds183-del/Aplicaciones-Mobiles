package com.example.newsflash.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.newsflash.data.NewsRepository
import com.example.newsflash.notifications.NotificationHelper

/**
 * Tarea en segundo plano (WorkManager).
 * Se ejecuta cada 15 minutos, consulta Firestore y, si hay una noticia
 * de ultima hora nueva, dispara la notificacion.
 *
 * Se guarda el id de la ultima noticia notificada en SharedPreferences
 * para no repetir la misma alerta.
 */
class NewsCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val PREFS_NAME = "newsflash_prefs"
        const val KEY_LAST_NOTIFIED_ID = "last_notified_news_id"
        const val KEY_LAST_SYNC = "last_sync_millis"
    }

    override suspend fun doWork(): Result {
        return try {
            val repository = NewsRepository()
            val latest = repository.getLatestBreakingNews()
            val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val lastNotifiedId = prefs.getString(KEY_LAST_NOTIFIED_ID, null)

            if (latest != null && latest.id != lastNotifiedId) {
                // Noticia nueva: notificar y guardar su id.
                NotificationHelper(applicationContext).showBreakingNewsNotification(latest)
                prefs.edit().putString(KEY_LAST_NOTIFIED_ID, latest.id).apply()
            }
            // Guardar siempre la hora de la ultima sincronizacion correcta.
            prefs.edit().putLong(KEY_LAST_SYNC, System.currentTimeMillis()).apply()
            Result.success()
        } catch (e: Exception) {
            // Error de red o de Firestore: reintentar segun la politica de WorkManager.
            Result.retry()
        }
    }
}

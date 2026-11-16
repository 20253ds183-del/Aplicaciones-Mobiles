package com.example.newsflash.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Programa la tarea periodica de NewsFlash.
 * Intervalo: 15 minutos (el minimo permitido por WorkManager).
 * Restriccion: solo con conexion a internet (NetworkType.CONNECTED).
 * Politica: KEEP, para no duplicar el trabajo si ya estaba programado.
 */
object NewsWorkScheduler {

    const val UNIQUE_WORK_NAME = "newsflash_periodic_check"

    fun schedulePeriodicCheck(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<NewsCheckWorker>(15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Comprobacion manual inmediata, para probar sin esperar 15 minutos. */
    fun checkNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<NewsCheckWorker>().build()
        WorkManager.getInstance(context).enqueue(request)
    }
}

package com.example.newsflash.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.newsflash.MainActivity
import com.example.newsflash.model.NewsItem

/**
 * Crea el canal y construye las notificaciones de NewsFlash.
 * El canal es de IMPORTANCE_HIGH para que la notificacion sea visible
 * y suene incluso con la aplicacion cerrada.
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "newsflash_urgente"
        const val CHANNEL_NAME = "Noticias de última hora"
        const val NOTIFICATION_ID = 1001
    }

    /** Crea el canal de notificacion (obligatorio desde Android 8.0 / API 26). */
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas de noticias de última hora de NewsFlash"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500)
                enableLights(true)
                setSound(soundUri, audioAttributes)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /** Muestra la notificacion de una noticia de ultima hora. */
    fun showBreakingNewsNotification(news: NewsItem) {
        createNotificationChannel()
        // Al tocar la notificacion se abre MainActivity con el id de la noticia.
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("news_id", news.id)
            putExtra("news_url", news.url)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(news.title)
            .setContentText(news.summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(news.summary))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    /** Notificacion de prueba, para comprobar el canal sin esperar a Firestore. */
    fun showTestNotification() {
        showBreakingNewsNotification(
            NewsItem(
                id = "prueba",
                title = "NewsFlash: notificación de prueba",
                summary = "Si ves este mensaje, el canal newsflash_urgente funciona correctamente.",
                url = "",
                isBreaking = true
            )
        )
    }
}

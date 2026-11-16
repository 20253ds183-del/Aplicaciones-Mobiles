package com.example.newsflash.fcm

import android.util.Log
import com.example.newsflash.model.NewsItem
import com.example.newsflash.notifications.NotificationHelper
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Servicio de Firebase Cloud Messaging (FCM).
 * Recibe mensajes push enviados desde Firebase Console o desde el servidor,
 * incluso con la aplicacion cerrada, y muestra la notificacion.
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "NewsFlashFCM"
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        // Mensaje con datos (data payload): se construye la noticia y se notifica.
        val title = message.data["title"] ?: message.notification?.title ?: "NewsFlash"
        val body = message.data["summary"] ?: message.notification?.body ?: ""
        val url = message.data["url"] ?: ""
        val news = NewsItem(
            id = message.data["id"] ?: "fcm-${System.currentTimeMillis()}",
            title = title,
            summary = body,
            url = url,
            isBreaking = true
        )
        NotificationHelper(this).showBreakingNewsNotification(news)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // El token identifica este dispositivo para enviarle push desde Firebase.
        Log.d(TAG, "Nuevo token FCM: $token")
        getSharedPreferences("newsflash_prefs", MODE_PRIVATE)
            .edit().putString("fcm_token", token).apply()
    }
}

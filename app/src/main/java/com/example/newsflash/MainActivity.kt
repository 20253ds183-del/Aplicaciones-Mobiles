package com.example.newsflash

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.newsflash.data.NewsRepository
import com.example.newsflash.model.NewsItem
import com.example.newsflash.notifications.NotificationHelper
import com.example.newsflash.work.NewsCheckWorker
import com.example.newsflash.work.NewsWorkScheduler
import kotlinx.coroutines.launch
import java.util.Date

/**
 * Pantalla principal de NewsFlash (Jetpack Compose).
 * Muestra las noticias de Firestore, la ultima sincronizacion,
 * el estado de la tarea en segundo plano y botones de prueba.
 */
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* El usuario puede conceder o denegar el permiso de notificacion. */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Permiso de notificaciones, obligatorio desde Android 13 (API 33).
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NewsFlashScreen()
                }
            }
        }
    }
}

@Composable
fun NewsFlashScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { NewsRepository() }
    var news by remember { mutableStateOf<List<NewsItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var lastSyncText by remember { mutableStateOf("Aún no hay sincronización") }

    fun loadNews() {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                news = repository.getLatestNews()
                val prefs = context.getSharedPreferences(
                    NewsCheckWorker.PREFS_NAME, android.content.Context.MODE_PRIVATE
                )
                val millis = prefs.getLong(NewsCheckWorker.KEY_LAST_SYNC, 0L)
                lastSyncText = if (millis > 0) {
                    "Última sincronización: " +
                        DateFormat.format("dd/MM/yyyy HH:mm", Date(millis))
                } else {
                    "Última sincronización: ahora mismo"
                }
            } catch (e: Exception) {
                errorMessage = "No se pudieron cargar las noticias. Revisa la conexión y Firebase."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { loadNews() }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("NewsFlash", style = MaterialTheme.typography.headlineMedium)
        Text("Alertas de noticias de última hora", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Tarea en segundo plano: programada cada 15 minutos (WorkManager).")
        Text(lastSyncText)
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                NewsWorkScheduler.checkNow(context)
                loadNews()
            }) { Text("Buscar ahora") }
            OutlinedButton(onClick = {
                NewsWorkScheduler.schedulePeriodicCheck(context)
            }) { Text("Programar verificación") }
            OutlinedButton(onClick = {
                NotificationHelper(context).showTestNotification()
            }) { Text("Notificación de prueba") }
        }
        Spacer(modifier = Modifier.height(12.dp))
        when {
            isLoading -> CircularProgressIndicator()
            errorMessage != null -> Text(errorMessage ?: "")
            news.isEmpty() -> Text("No hay noticias todavía. Importa el archivo newsflash_seed.json en Firestore.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(news) { item -> NewsCard(item) }
            }
        }
    }
}

@Composable
fun NewsCard(item: NewsItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(item.summary, style = MaterialTheme.typography.bodyMedium)
            if (item.isBreaking) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("ÚLTIMA HORA", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

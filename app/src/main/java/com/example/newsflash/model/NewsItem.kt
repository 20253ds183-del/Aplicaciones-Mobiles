package com.example.newsflash.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

/**
 * Modelo de una noticia de NewsFlash.
 * Los nombres de los campos coinciden con los documentos de Firestore
 * (coleccion "news") para que Firestore pueda convertirlos automaticamente.
 */
data class NewsItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val summary: String = "",
    val url: String = "",
    val publishedAt: Timestamp? = null,
    val isBreaking: Boolean = false,
    val source: String = "NewsFlash"
)

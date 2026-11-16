package com.example.newsflash.data

import com.example.newsflash.model.NewsItem
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Repositorio de noticias en la nube (Firebase Firestore).
 * Coleccion: "news" | Orden: publishedAt descendente | Limite: 20.
 */
class NewsRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        const val COLLECTION_NEWS = "news"
        const val FIELD_PUBLISHED_AT = "publishedAt"
        const val FIELD_IS_BREAKING = "isBreaking"
    }

    /** Devuelve las noticias mas recientes, ordenadas por fecha de publicacion. */
    suspend fun getLatestNews(limit: Long = 20): List<NewsItem> {
        val snapshot = db.collection(COLLECTION_NEWS)
            .orderBy(FIELD_PUBLISHED_AT, Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .await()
        return snapshot.toObjects(NewsItem::class.java)
    }

    /** Devuelve la noticia de ultima hora mas reciente, o null si no hay ninguna.
     *
     * Nota: se filtra solo por isBreaking y se ordena en el dispositivo.
     * Combinar whereEqualTo(isBreaking) con orderBy(publishedAt) en Firestore
     * exige crear un indice compuesto en la consola; sin el, la consulta
     * falla con FAILED_PRECONDITION y el trabajador reintentaria sin
     * notificar nunca. Con el orden local no hace falta ningun indice. */
    suspend fun getLatestBreakingNews(): NewsItem? {
        val snapshot = db.collection(COLLECTION_NEWS)
            .whereEqualTo(FIELD_IS_BREAKING, true)
            .limit(20)
            .get()
            .await()
        return snapshot.toObjects(NewsItem::class.java)
            .sortedByDescending { it.publishedAt?.seconds ?: Long.MIN_VALUE }
            .firstOrNull()
    }
}

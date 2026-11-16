# Reglas ProGuard de NewsFlash (version de lanzamiento).
# No se ofuscan las clases de datos de Firestore.
-keep class com.example.newsflash.model.** { *; }

# WalletView — Dashboard Financiero (AVS.03.06.01)

App Android en Kotlin + Jetpack Compose que muestra un resumen de gastos
mensuales con graficas de pastel y de barras, usando MPAndroidChart v3.1.0.

## Como abrirlo en Android Studio
1. Descomprime el ZIP y abre Android Studio > Open > carpeta `WalletViewApp`.
2. Espera el Gradle sync. Si te pide JVM, elige **Use JVM 21** (Gradle 8.7 no acepta Java 25).
3. La primera vez necesita internet: Gradle baja MPAndroidChart desde JitPack.
4. Corre la app en un emulador con Play Store o en tu celular fisico.

## Que trae
- Grafica de pastel: gastos del mes por categoria (Renta, Comida, Transporte,
  Servicios, Ocio). Total: $10,800.
- Grafica de barras dinamica: botones "Por mes" (ultimos 6 meses) y
  "Por semana" (4 semanas del mes). Tocar una barra o una rebanada muestra su valor.
- Libreria: `com.github.PhilJay:MPAndroidChart:v3.1.0` en `app/build.gradle.kts`,
  y el repositorio JitPack en `settings.gradle.kts`.

## Archivos de la libreria
- `settings.gradle.kts`: `maven { url = uri("https://jitpack.io") }`
- `app/build.gradle.kts`: `implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")`
- `ui/Graficas.kt`: `GraficaPastel` y `GraficaBarras` con AndroidView.
- `data/DatosGastos.kt`: datos de ejemplo del mes.

## Pendiente (solo lo puede hacer Cristian)
1. Correr la app y tomar las capturas de las graficas para el reporte.
2. Subir el proyecto a GitHub (repo nuevo, por ejemplo `WalletView`) y
   poner la URL real en el reporte donde dice [COMPLETAR CON LA URL DE GITHUB].
3. Ponerle su portada al reporte y guardarlo como PDF con el nombre que
   pide la plataforma: AVS.03.06.01_<ApellidoPaternoApellidoMaternoNombre>.pdf

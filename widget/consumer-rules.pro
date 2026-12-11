# WorkManager crea esta clase por reflexión para la tarea que dibuja los widgets: sin esto, R8 borra su
# constructor y los widgets se quedan cargando solo en release.
-keep class * extends androidx.work.InputMerger { <init>(); }

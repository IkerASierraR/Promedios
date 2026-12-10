

# ML Kit crea sus componentes por reflexión a partir del manifest: sin esto, R8 borra sus constructores
# y la lectura de fotos falla solo en release.
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }

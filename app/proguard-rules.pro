# Room, Compose, Hilt y ML Kit traen sus reglas (las propias de :data están en data/consumer-rules.pro).

# En release no queda ningún registro en logcat, ni de la app ni de las librerías.
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
    public static int wtf(...);
    public static int println(...);
}

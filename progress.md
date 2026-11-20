# progress.md — Seguimiento

## Estado actual
- **Fase:** 5 — Cierre
- **Última tarea completada:** T5.2
- **Siguiente tarea:** T5.1 (probar en celular físico) y T5.3 (firmar APK)
- **Bloqueos:** T5.3 necesita un keystore propio (contraseñas tuyas). T0.5 (Stitch) es opcional/externa.

## Checkpoints
| # | Checkpoint | Criterio para darlo por cumplido | Estado |
|---|---|---|---|
| C1 | Proyecto compila | App vacía abre en el celular/emulador | ✅ |
| C2 | Cálculo correcto | Todos los tests de T1.7 pasan | ✅ |
| C3 | Datos persisten | Crear un curso, cerrar la app, reabrir y sigue ahí | ✅ |
| C4 | Flujo principal | Crear ciclo → curso → unidades → evaluaciones → ver promedio | ✅ |
| C5 | Valor central | "¿Cuánto necesito?" responde bien con un curso real | ✅ |
| C6 | MVP terminado | Historial, ajustes y APK instalado | 🟡 |

## Reglas para la IA (pegar al inicio de cada sesión)
1. Lee `spec.md`, `plan.md`, `tasks.md` y este archivo antes de escribir código.
2. Trabaja **una tarea a la vez**, en el orden de `tasks.md`.
3. **Nunca uses `Double` ni `Float` para notas o porcentajes.** Usa `Long` en milésimas y `BigDecimal`.
4. Nada de internet, librerías de red ni analítica.
5. Al terminar una tarea: marca `[x]` en `tasks.md`, actualiza "Estado actual" y agrega una entrada al registro.
6. Si una regla de `spec.md` no está clara, pregunta antes de inventar.

## Registro de sesiones
<!-- Agrega una entrada por sesión, la más reciente arriba -->

### 2026-11-19 — Sesión 3 (2 decimales y Material You fijo)
- **Hecho:** todas las notas, porcentajes, nota aprobatoria, promedios y nota necesaria pasan a **2 decimales** (entrada máx. 2 decimales, promedios truncados, nota necesaria hacia arriba). Se quitó el interruptor de Material You: el diseño queda siempre activo (paleta índigo en Android 8–11). Versión 1.1.
- **Decisiones:** se sigue guardando en milésimas (sin migración de base de datos); un valor antiguo con 3 decimales se muestra truncado a 2.
- **Pruebas:** 11/11 tests actualizados a 2 decimales; en emulador: "Máximo 2 decimales" con `10.555`, Cálculo II 9.39 → "Necesitas 3.97", Programación Web → "Necesitas 10.00". Sin crashes.

### 2026-11-19 — Sesión 2 (Material You)
- **Hecho:** color dinámico Material You en toda la app (Android 12+, tomado del fondo de pantalla) con interruptor en Ajustes (activo por defecto); en Android 8–11 o con el interruptor apagado se usa la paleta índigo de `design.md`, ahora con todos los roles M3 definidos. Tarjetas tonales (`surfaceContainerLow`, sin sombra), selector de tema con botones segmentados, resultado "Necesitas…" en `primaryContainer`, ícono temático (monochrome, Android 13+) y tema de ventana día/noche.
- **Decisiones:** los colores de estado (Aprobado/En curso/Desaprobado) y la advertencia se mantienen fijos para que su significado no cambie con el fondo.
- **Pruebas:** 11/11 tests, debug y release compilan, revisado en emulador con Material You activado y desactivado, sin crashes.

### 2026-11-19 — Sesión 1
- **Tareas:** T0.1–T0.4, T1.1–T1.7, T2.1–T2.6, T3.1–T3.4, T4.1–T4.6, T5.2.
- **Hecho:**
  - Proyecto Gradle (AGP 9.2.1, Kotlin 2.4.10, Compose BOM 2026.09.00, Room 2.8.5 + KSP, DataStore, Navigation). Min SDK 26, target 37. Sin permiso INTERNET (verificado en el APK con `aapt`).
  - Dominio puro (`domain/`): `DecimalParser`, modelos, `Calculadora` con BigDecimal exacto (truncado al mostrar, techo en nota necesaria).
  - 11 tests JUnit (los 8 de T1.7 + 3 extra): **11/11 pasan**.
  - Room (CASCADE), DataStore, repositorios, `AppContainer`, ViewModels con `StateFlow`.
  - UI: primer arranque, Inicio, Detalle de curso, formularios en bottom sheets, "¿Cuánto necesito?", Historial, Ciclo pasado (solo lectura + reactivar), Ajustes, tema claro/oscuro/sistema.
  - Prueba en emulador (API 37): onboarding con validación, ciclo→curso→unidades→evaluaciones, promedio 7.200, "Necesitas 11.000 en Examen final" (caso del spec), con aprobatoria 11 → 12.667, persistencia tras cerrar la app, cerrar/reactivar ciclo, tema oscuro, eliminar con confirmación + advertencia de %. Sin crashes.
- **Problemas / decisiones:**
  - Un curso sin unidades se muestra "Desaprobado" (coherente con R12: ni con 20 en todo llega).
  - Advertencia de evaluaciones solo si la unidad tiene al menos una evaluación.
  - Abrir un curso de un ciclo cerrado es solo lectura (la calculadora sí se puede usar).
  - Crear un ciclo nuevo pasa el activo al historial.
  - `Float` solo aparece en transparencias de color de la UI, nunca en notas/porcentajes.
- **Siguiente:**
  - T5.3: crear keystore (`keytool -genkeypair -v -keystore promedio.jks -keyalg RSA -keysize 2048 -validity 10000 -alias promedio`) y un `keystore.properties` en la raíz con `storeFile`, `storePassword`, `keyAlias`, `keyPassword`; luego `./gradlew assembleRelease`.
  - T5.1: instalar en el celular y probar con un curso real.
- **Tareas:** 
- **Hecho:** 
- **Problemas / decisiones:** 
- **Siguiente:** 

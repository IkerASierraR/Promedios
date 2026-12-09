# plan.md — Plan técnico

## 1. Stack
| Capa | Elección | Motivo |
|---|---|---|
| Lenguaje | Kotlin | Pedido del usuario |
| UI | Jetpack Compose + Material 3 | Estándar actual, bien soportado por IA |
| Navegación | Navigation Compose | Simple, oficial |
| Persistencia | Room (SQLite) | Datos relacionales locales |
| Preferencias | DataStore (Preferences) | Nota aprobatoria y tema |
| Arquitectura | MVVM + repositorio | Separación clara, fácil de testear |
| Inyección | Manual (`AppContainer`) | Evita complejidad de Hilt en un MVP |
| Pruebas | JUnit 4 | Lógica de cálculo |
| Diseño UI | Google Stitch (ver `design.md`) | Elegido por el usuario |
| Min SDK / Target | 26 / última estable | Cubre casi todos los equipos |

Costo: 0. Sin servicios externos.

## 2. Arquitectura
```
ui/            Pantallas Compose + ViewModels (un ViewModel por pantalla)
domain/        Calculadora pura (sin Android): promedios, estado, nota necesaria
data/
  db/          Room: entidades, DAOs, AppDatabase
  prefs/       DataStore: nota aprobatoria, tema, primer arranque
  repo/        AcademicRepository, SettingsRepository
AppContainer   Crea DB, repositorios y los entrega a los ViewModels
```
- `domain/` no depende de Room ni Compose: recibe modelos simples y devuelve resultados. Es lo que se testea.
- Los ViewModels exponen `StateFlow<UiState>`.

## 3. Precisión numérica
- Notas y porcentajes se guardan como **`Long` en milésimas** (`10.5` → `10500`, `30%` → `30000`). Sin errores de coma flotante.
- Los cálculos usan `BigDecimal` con escala suficiente (≥ 10) y se aplica:
  - Promedios: `RoundingMode.DOWN` a 2 decimales (truncar).
  - Nota necesaria: `RoundingMode.UP` (ceiling) a 2 decimales.
- Utilidad `DecimalParser`: acepta `,` o `.`, máximo 2 decimales, rango validado.

## 4. Entidades (Room)
### Ciclo
| Campo | Tipo | Nota |
|---|---|---|
| id | Long PK autogen | |
| nombre | String | ej. "2026-II" |
| activo | Boolean | solo uno en `true` |
| creadoEn | Long (epoch ms) | orden del historial |

### Curso
| Campo | Tipo | Nota |
|---|---|---|
| id | Long PK | |
| cicloId | Long FK → Ciclo (CASCADE) | |
| nombre | String | |
| orden | Int | |

### Unidad
| Campo | Tipo | Nota |
|---|---|---|
| id | Long PK | |
| cursoId | Long FK → Curso (CASCADE) | |
| nombre | String | ej. "Unidad 1" |
| porcentajeMil | Long | % sobre el curso, en milésimas |
| orden | Int | |

### Evaluacion
| Campo | Tipo | Nota |
|---|---|---|
| id | Long PK | |
| unidadId | Long FK → Unidad (CASCADE) | |
| nombre | String | ej. "Examen parcial" |
| porcentajeMil | Long | % sobre la unidad, en milésimas |
| notaMil | Long? | `null` = pendiente |
| orden | Int | |

### DataStore
| Clave | Tipo | Default |
|---|---|---|
| notaAprobatoriaMil | Long? | `null` → fuerza pantalla de primer arranque |
| tema | String | `"sistema"` (`claro` / `oscuro` / `sistema`) |

## 5. Lógica de dominio (`domain/Calculadora.kt`)
- `promedioUnidad(evaluaciones): BigDecimal`
- `promedioCurso(unidades): BigDecimal` — pendientes = 0
- `estadoCurso(curso, aprobatoria): Estado` — prueba escenarios todo-0 y todo-20
- `notaNecesaria(curso, objetivoId, hipoteticas: Map<id, nota>, aprobatoria): Resultado`
  - `Resultado.Necesita(valor)`, `.YaAprobado`, `.Imposible`, `.PesoCero`
- `validarPorcentajes(curso): List<Advertencia>`

## 6. Pantallas y navegación
```
Primer arranque (si no hay nota aprobatoria)
        ↓
[Barra inferior] Inicio | Historial | Ajustes
Inicio → Detalle de curso → hoja "¿Cuánto necesito?"
Historial → Ciclo pasado (solo lectura + reactivar)
```
| Ruta | Pantalla |
|---|---|
| `onboarding` | Configurar nota aprobatoria |
| `inicio` | Ciclo activo y sus cursos |
| `curso/{id}` | Unidades, evaluaciones, promedio, estado |
| `historial` | Lista de ciclos inactivos |
| `ciclo/{id}` | Cursos de un ciclo pasado |
| `ajustes` | Nota aprobatoria, tema |

Los formularios (crear/editar ciclo, curso, unidad, evaluación) son **bottom sheets** dentro de cada pantalla.

## 7. Seguridad y privacidad
- Sin permiso `INTERNET` en el manifiesto.
- Sin analítica, anuncios ni SDKs de terceros.
- Datos solo en almacenamiento privado de la app.
- `android:allowBackup` en `true` para que el respaldo propio de Android (si el usuario lo tiene activado) conserve los datos al cambiar de celular. Es decisión del sistema, no de la app.
- Validación de entradas en todos los formularios (rango 0–20, % 0–100, máx. 2 decimales, nombres no vacíos).

## 8. Riesgos
| Riesgo | Mitigación |
|---|---|
| Errores de redondeo | Milésimas + BigDecimal + tests |
| Borrado accidental | Confirmación antes de eliminar |
| IA genera código con `Double` | Regla explícita en `progress.md` y tests que fallan con `Double` |

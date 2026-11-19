# tasks.md — Tareas priorizadas

Orden pensado para trabajar con IA: primero la lógica (testeable), luego datos, luego UI. Marca `[x]` al terminar y actualiza `progress.md`.

## Fase 0 — Preparación
- [x] T0.1 Crear proyecto Android Studio "Empty Activity (Compose)", Kotlin, min SDK 26.
- [x] T0.2 Agregar dependencias: Room (+ KSP), DataStore, Navigation Compose, Material 3.
- [x] T0.3 Crear estructura de paquetes `ui/`, `domain/`, `data/db`, `data/prefs`, `data/repo`.
- [x] T0.4 Quitar permiso `INTERNET` si aparece en el manifiesto.
- [ ] T0.5 Diseñar las pantallas en Stitch usando `design.md` y guardar capturas de referencia. *(Pendiente: herramienta externa; la UI se implementó directamente siguiendo `design.md`.)*

## Fase 1 — Dominio (núcleo del valor)
- [x] T1.1 `DecimalParser`: texto ↔ milésimas, acepta `,` y `.`, máx. 3 decimales.
- [x] T1.2 Modelos de dominio simples (`CursoCalc`, `UnidadCalc`, `EvalCalc`).
- [x] T1.3 `promedioUnidad` y `promedioCurso` con BigDecimal, truncado a 3 decimales.
- [x] T1.4 `estadoCurso` (Aprobado / En curso / Desaprobado).
- [x] T1.5 `notaNecesaria` con hipotéticas y resultado ceiling a 3 decimales.
- [x] T1.6 `validarPorcentajes` (unidades y evaluaciones ≠ 100).
- [x] T1.7 Tests JUnit — casos mínimos:
  - [x] Unidad 1 (40%): Práctica 40% = 12, Examen 60% = 14 → promedio unidad 13.200.
  - [x] Promedio que da 10.4999… se muestra 10.499 y **no** aprueba con 10.5.
  - [x] Aprobatoria 10.5, todo calificado salvo un examen de peso efectivo 0.3, aporte actual 7.2 → necesita 11.000.
  - [x] Necesaria > 20 → `Imposible`.
  - [x] Necesaria ≤ 0 → `YaAprobado`.
  - [x] Peso efectivo 0 → `PesoCero`.
  - [x] Porcentajes que suman 90 → advertencia, cálculo sin normalizar.
  - [x] `10,5` y `10.5` se parsean igual; `10.5555` se rechaza.

## Fase 2 — Datos
- [x] T2.1 Entidades Room (`Ciclo`, `Curso`, `Unidad`, `Evaluacion`) con FK en CASCADE.
- [x] T2.2 DAOs con `Flow` (incluye consultas con relaciones curso→unidades→evaluaciones).
- [x] T2.3 `AppDatabase` y `AppContainer`.
- [x] T2.4 `SettingsRepository` (DataStore): nota aprobatoria, tema.
- [x] T2.5 `AcademicRepository`: CRUD + "activar ciclo" (desactiva los demás en una transacción).
- [x] T2.6 Mapeo entidades → modelos de dominio.

## Fase 3 — UI base
- [x] T3.1 Tema Material 3 (colores y tipografía de `design.md`), claro/oscuro.
- [x] T3.2 Navegación con barra inferior: Inicio, Historial, Ajustes.
- [x] T3.3 Pantalla Primer arranque (nota aprobatoria obligatoria).
- [x] T3.4 Componentes compartidos: `NotaChip`, `EstadoBadge`, `AdvertenciaBanner`, `CampoDecimal`, `DialogoConfirmar`.

## Fase 4 — Pantallas
- [x] T4.1 Inicio: ciclo activo, lista de cursos con promedio y estado, crear ciclo/curso, estado vacío.
- [x] T4.2 Detalle de curso: unidades expandibles, evaluaciones, promedio, estado, advertencias.
- [x] T4.3 Hojas de formulario: unidad y evaluación (crear/editar/eliminar).
- [x] T4.4 Hoja "¿Cuánto necesito?": elegir objetivo, editar hipotéticas, ver resultado en vivo.
- [x] T4.5 Historial y vista de ciclo pasado (solo lectura + reactivar).
- [x] T4.6 Ajustes: editar nota aprobatoria, tema.

## Fase 5 — Cierre
- [ ] T5.1 Probar flujo completo en el celular con un curso real. *(Probado completo en emulador API 37; falta en celular físico.)*
- [x] T5.2 Revisar que no existan `Double`/`Float` en cálculos de notas.
- [ ] T5.3 Generar APK de release firmado e instalarlo. *(Release compila sin firmar; falta crear tu keystore — ver progress.md.)*

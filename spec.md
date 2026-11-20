# spec.md — Calculadora de Promedio Académico (MVP)

## 1. Visión
App Android personal, 100% local y gratuita, para registrar mis notas por ciclo, curso, unidad y evaluación, ver mi promedio exacto (2 decimales, sin redondeo) y saber cuánto necesito sacar en una evaluación pendiente para aprobar el curso.

## 2. Problema
No sé qué nota tengo que sacar en las evaluaciones que faltan para aprobar un curso. Hacer el cálculo a mano con porcentajes anidados (unidad → evaluación) es lento y propenso a errores.

## 3. Usuario
- **Único usuario:** yo (estudiante).
- Sin cuentas, sin login, sin roles ni permisos.
- Beneficio: ahorrar tiempo (a) y evitar errores de cálculo (c).

## 4. Conceptos
| Concepto | Descripción |
|---|---|
| Ciclo | Periodo académico (ej. "2026-II"). Solo uno está **activo**; los demás forman el historial. |
| Curso | Pertenece a un ciclo. Tiene unidades. |
| Unidad | Pertenece a un curso. Tiene un **porcentaje sobre el curso**. |
| Evaluación | Pertenece a una unidad. Tiene un **porcentaje sobre la unidad** y una nota (o queda pendiente). |
| Nota aprobatoria | Valor global configurable (ej. 10.5 u 11). Queda fijo hasta cambiarlo en Configuración. |

## 5. Reglas de negocio
### 5.1 Escala y precisión
- **R1.** Escala de notas: 0.000 a 20.000.
- **R2.** Notas, porcentajes y nota aprobatoria aceptan hasta **2 decimales**. Se admite coma o punto como separador (`10,5` = `10.5`).
- **R3.** **Nunca se redondea.** Los cálculos internos son exactos (aritmética decimal, no `float`/`double`).
- **R4.** Promedios mostrados: se **truncan** a 2 decimales (10.499… se muestra 10.49).
- **R5.** Nota necesaria mostrada: se ajusta **hacia arriba** a 2 decimales, para que sacar esa nota garantice aprobar.

### 5.2 Cálculo del promedio
- **R6.** Promedio de unidad = Σ (nota × % evaluación / 100), solo con evaluaciones con nota.
- **R7.** Promedio del curso = Σ (promedio unidad × % unidad / 100).
- **R8.** Peso efectivo de una evaluación en el curso = % unidad × % evaluación / 10 000.
- **R9.** El promedio "actual" cuenta las evaluaciones pendientes como 0 (muestra lo asegurado hasta hoy).
- **R10.** No se calcula promedio de ciclo ni acumulado (fuera de alcance).

### 5.3 Aprobación
- **R11.** El curso aprueba si promedio ≥ nota aprobatoria (comparación exacta).
- **R12.** Estado del curso:
  - **Aprobado:** aprueba aunque todas las pendientes sean 0.
  - **Desaprobado:** no aprueba aunque todas las pendientes sean 20.
  - **En curso:** depende de las evaluaciones pendientes.

### 5.4 Nota necesaria ("¿Cuánto necesito?")
- **R13.** Elijo **una evaluación pendiente** como objetivo.
- **R14.** Puedo poner una **nota hipotética** a las demás evaluaciones pendientes (por defecto 0). Las hipotéticas no se guardan.
- **R15.** Nota necesaria = (aprobatoria − aporte de notas reales − aporte de hipotéticas) / peso efectivo del objetivo.
- **R16.** Mensajes simples:
  - Resultado > 20 → "Ya no alcanza aunque saques 20".
  - Resultado ≤ 0 → "Ya aprobaste aunque saques 0".
  - En otro caso → "Necesitas X.XX en [evaluación]".
- **R17.** Si la evaluación objetivo tiene peso efectivo 0, no se calcula y se avisa.

### 5.5 Porcentajes
- **R18.** Si los % de unidades de un curso, o los % de evaluaciones de una unidad, no suman 100, se **permite guardar** pero se muestra una advertencia visible.
- **R19.** Con porcentajes incompletos, el cálculo usa los valores tal cual (no se normaliza), así la advertencia es coherente con el resultado.

### 5.6 Configuración
- **R20.** En el primer arranque se pide la nota aprobatoria (obligatoria).
- **R21.** La nota aprobatoria se guarda y no cambia hasta editarla en Configuración.

### 5.7 Datos
- **R22.** Todo se guarda solo en el teléfono. La app no usa internet.
- **R23.** Puedo agregar, editar y eliminar ciclos, cursos, unidades y evaluaciones. Eliminar pide confirmación y borra en cascada.

## 6. Alcance MVP
### Entra
- CRUD de ciclos, cursos, unidades y evaluaciones.
- Promedio por curso con 2 decimales sin redondeo.
- Estado del curso (Aprobado / En curso / Desaprobado).
- Calculadora "¿Cuánto necesito?" con notas hipotéticas.
- Nota aprobatoria configurable y persistente.
- Historial de ciclos pasados (cerrar ciclo / reactivar).
- Advertencias de porcentajes que no suman 100.
- Tema claro / oscuro con diseño Material You (colores del fondo de pantalla en Android 12+).

### No entra
- Promedio de ciclo o acumulado / créditos.
- Nube, cuentas, sincronización, respaldo remoto.
- Compartir, exportar, notificaciones.
- Importar notas de la web de la universidad.
- Escalas distintas a 0–20.

## 7. Criterios de éxito
- Con un curso cargado, sé en menos de 10 segundos cuánto necesito en una evaluación pendiente.
- Los resultados coinciden con un cálculo manual exacto en los casos de prueba de `tasks.md`.

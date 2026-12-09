# design.md — Diseño UI (para Google Stitch)

## 1. Estilo visual
- **Personalidad:** limpia, tranquila, de estudio. Los números son protagonistas. Identidad "Cuaderno": tinta índigo sobre papel cálido con un acento ámbar de resaltador.
- **Íconos:** solo íconos de Material Symbols (sin emojis).
- **Sistema:** Material 3 con paleta propia; los colores del fondo de pantalla (Material You, Android 12+) son opcionales desde Ajustes. Móvil Android, vertical.
- **Tipografía de la app:** Nunito (incluida en `res/font`, licencia OFL en `docs/fonts/`), redondeada e informal; números con cifras tabulares.
- **Tipografía:** sans-serif (Roboto o Inter). Números con cifras tabulares para que los decimales se alineen.
  - Promedio grande: 40–48 sp, peso semibold.
  - Títulos: 20–22 sp. Texto: 14–16 sp.
- **Colores (claro):**
  - Primario: azul índigo `#3F51B5`
  - Fondo: `#F7F8FC` · Superficie: `#FFFFFF`
  - Aprobado: verde `#2E7D32` · En curso: ámbar `#F9A825` · Desaprobado: rojo `#C62828`
  - Advertencia de porcentajes: fondo ámbar suave `#FFF8E1`
- **Colores (oscuro):** fondo `#121318`, superficie `#1E1F26`, mismos tonos de estado aclarados.
- **Accesibilidad:** el estado nunca se comunica solo por color; siempre lleva texto ("Aprobado", "En curso", "Desaprobado") e ícono.
- **Formas:** tarjetas con esquinas de 16 dp, espaciado base de 8 dp, márgenes laterales de 16 dp.

## 2. Componentes
| Componente | Uso |
|---|---|
| `EstadoBadge` | Pastilla con ícono + texto del estado del curso |
| `NotaChip` | Nota con 2 decimales; si está pendiente muestra "—" en gris |
| `CursoCard` | Nombre del curso, promedio grande, `EstadoBadge` |
| `UnidadCard` | Expandible: nombre, % del curso, promedio de unidad, lista de evaluaciones |
| `EvaluacionRow` | Nombre, % de la unidad, `NotaChip`, toque para editar |
| `AdvertenciaBanner` | "Los porcentajes suman 90%, no 100%" |
| `CampoDecimal` | Campo numérico que acepta `,` o `.`, máx. 2 decimales, error en línea |
| `BottomSheetForm` | Crear/editar ciclo, curso, unidad, evaluación |
| `ResultadoNecesario` | Bloque grande con la nota necesaria o el mensaje especial |
| `FAB` | Acción de agregar en Inicio y Detalle de curso |
| `BarraInferior` | Inicio · Historial · Ajustes |

## 3. Pantallas

### 3.1 Primer arranque
- **Muestra:** saludo breve, explicación de una línea, `CampoDecimal` "Nota aprobatoria" (ej. 10.5), nota: "Puedes cambiarla luego en Ajustes".
- **Acción principal:** botón "Guardar y empezar" (deshabilitado hasta que el valor sea válido).

### 3.2 Inicio (ciclo activo)
- **Encabezado:** nombre del ciclo activo + menú (editar, cerrar ciclo).
- **Cuerpo:** lista de `CursoCard`.
- **Acción principal:** FAB "Agregar curso".
- **Estados:**
  - Sin ciclo: ilustración simple + "Crea tu primer ciclo" + botón.
  - Ciclo sin cursos: "Agrega tu primer curso".

### 3.3 Detalle de curso
- **Encabezado:** nombre del curso, promedio grande (2 decimales), `EstadoBadge`, texto pequeño "Aprobatoria: 10.50".
- **Banner:** `AdvertenciaBanner` si algún porcentaje no suma 100.
- **Cuerpo:** lista de `UnidadCard` expandibles con sus `EvaluacionRow` y botón "Agregar evaluación" dentro de cada unidad.
- **Acciones:** FAB "Agregar unidad" y, encima, FAB "Foto" (tomar o subir); botón destacado "¿Cuánto necesito?" (visible solo si hay evaluaciones pendientes).
- **Estados:** sin unidades → "Agrega la primera unidad y su porcentaje".

### 3.4 Hoja "¿Cuánto necesito?"
- **Paso 1:** elegir la evaluación objetivo (lista de pendientes agrupada por unidad).
- **Paso 2:** las demás pendientes aparecen con `CampoDecimal` "Nota supuesta" (valor inicial 0).
- **Resultado (`ResultadoNecesario`), se actualiza al escribir:**
  - "Necesitas **12.35** en Examen final".
  - "Ya no alcanza aunque saques 20" (rojo).
  - "Ya aprobaste aunque saques 0" (verde).
  - "Esta evaluación no tiene peso" (gris).
- **Nota:** las notas supuestas no se guardan.

### 3.5 Formularios (bottom sheets)
- **Ciclo:** nombre.
- **Curso:** nombre.
- **Unidad:** al crear solo se pide el % sobre el curso; el nombre se asigna solo ("Unidad 1", "Unidad 2"…). Opción "Mismas evaluaciones que [unidad anterior]": copia nombres y % internos de sus evaluaciones, sin notas. Al editar se puede cambiar nombre y %.
- **Evaluación:** nombre, % sobre la unidad, nota (opcional; vacío = pendiente).
- **Acciones:** Guardar · Cancelar · Eliminar (solo al editar, con confirmación "Se borrará también todo lo que contiene").

### 3.5b Agregar desde una foto
- **Hoja:** "Tomar foto" · "Subir imagen". La lectura ocurre en el celular (ML Kit con modelo incluido), sin internet.
- **Revisión a pantalla completa:** franja compacta de tinta con el promedio en vivo y si cuadra con la foto; debajo, una tarjeta por unidad con cabecera índigo suave, su promedio como sello, su % y sus evaluaciones (nombre, peso, nota), todo editable. Notas en lila, pendientes en ámbar.
- **Eliminar:** la X de una unidad o evaluación pide confirmación antes de quitarla.
- **Guardado:** Nada se guarda hasta tocar "Guardar N unidades".
- **Comprobación:** si la foto trae el promedio impreso de la unidad, se compara con el calculado y se avisa si no coincide.
- **Unidad repetida:** si ya existe una con el mismo nombre, se avisa y sus evaluaciones se reemplazan.

### 3.6 Historial
- **Muestra:** lista de ciclos cerrados (nombre, cantidad de cursos), del más reciente al más antiguo.
- **Acción:** tocar abre el ciclo pasado.
- **Estado vacío:** "Aún no tienes ciclos cerrados".

### 3.7 Ciclo pasado
- Igual que Inicio pero **solo lectura** (sin FAB).
- Menú: "Reactivar ciclo" (pasa a ser el activo).

### 3.8 Ajustes
- Nota aprobatoria (`CampoDecimal` + Guardar).
- Tema: Claro / Oscuro / Sistema.
- Texto: "Tus datos solo se guardan en este celular".

## 4. Prompts sugeridos para Stitch
Usar uno por pantalla, adjuntando la sección correspondiente de este documento.

- **Inicio:** "Pantalla móvil Android Material 3 en español, app de promedio académico. Encabezado con nombre del ciclo '2026-II'. Lista de tarjetas de curso: nombre del curso, promedio grande con 2 decimales (ej. 13.25) y una pastilla de estado con ícono y texto (Aprobado verde, En curso ámbar, Desaprobado rojo). Botón flotante 'Agregar curso'. Barra inferior: Inicio, Historial, Ajustes. Estilo limpio, azul índigo, fondo claro."
- **Detalle de curso:** "Pantalla de detalle de curso. Arriba: nombre, promedio grande 2 decimales, pastilla de estado, texto pequeño 'Aprobatoria: 10.50'. Banner ámbar opcional de advertencia de porcentajes. Tarjetas expandibles por unidad (nombre, 30% del curso, promedio de unidad) con filas de evaluaciones (nombre, % de la unidad, nota o '—' si está pendiente). Botón destacado '¿Cuánto necesito?' y botón flotante 'Agregar unidad'."
- **¿Cuánto necesito?:** "Bottom sheet en español. Selector de evaluación objetivo agrupado por unidad. Debajo, campos 'Nota supuesta' para las otras evaluaciones pendientes. Bloque de resultado grande: 'Necesitas 12.35 en Examen final'."
- **Primer arranque:** "Pantalla de bienvenida simple: título, una línea de explicación, campo numérico 'Nota aprobatoria', botón 'Guardar y empezar'."
- **Ajustes:** "Pantalla de ajustes Material 3: campo nota aprobatoria, selector de tema claro/oscuro/sistema, texto informativo de privacidad local."

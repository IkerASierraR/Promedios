# Cambios

## 2.0

Se instala encima de la v1.3 y conserva ciclos, cursos, notas y ajustes.

### Nuevo
- **Evolución:** gráfico de promedios del ciclo, de cada curso y entre ciclos.
- **Resumen del ciclo** al cerrarlo, y desde Historial con *Ver resumen*.
- **Papelera** en cada curso: restaura unidades y evaluaciones o elimínalas definitivamente.
- **Escala de notas:** 0–20, 0–10, 1–7, 0–100 o personalizada, con su nota aprobatoria.
- **Widgets:** *Ciclo actual* (2x1) y *Cursos que más necesitan* (2x2).
- **Accesos directos** en el ícono: *Agregar nota*, *Ver ciclo actual* y *Evolución*.
- **Acerca de**, desde Ajustes.

### Cambia
- Los estados ahora son *Aprobado*, *En camino*, *En riesgo*, *Perdido* y *Sin datos*. Reemplazan a *En curso* y *Desaprobado*.
- Al importar una foto, las evaluaciones reemplazadas van a la papelera.
- Los datos quedan solo en el celular: se desactivaron las copias de seguridad del sistema. Si desinstalas la app, no se pueden recuperar.

### Corregido
- Con el tema oscuro elegido en Ajustes y el celular en claro, la hora y la batería no se veían.

### Interno
- Clean Architecture en `:domain`, `:data`, `:app` y `:widget`, con Hilt.
- Base de datos versión 2, con migración explícita y pruebas de migración.
- Pruebas de seguridad en `./gradlew check` y CI con GitHub Actions.

## 1.3
- Notas desde una foto, con revisión antes de guardar y comprobación del promedio.
- Opción *Mismas evaluaciones que la unidad anterior*.

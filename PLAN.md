# PLAN — Promedio v2.0

Evolución de la v1.3 (`versionCode` 4) a la v2.0 (`versionCode` 5). El plan original está en [docs/plan-v1.md](docs/plan-v1.md).

## Reglas
- No cambian `applicationId`, `promedio.db`, las claves de DataStore ni la firma. Instalar encima de la v1.3 conserva todo.
- Cada cambio de esquema lleva su `Migration`; nunca `fallbackToDestructiveMigration`.
- Diseño: solo el tema "Cuaderno" que ya existe (índigo, papel, ámbar, Nunito). Sin colores nuevos.

## Módulos
```
:app ──┐
       ├──► :domain ◄── :data
:widget┘
```
`:app` además incluye `:data` y `:widget` para armar el APK y el grafo de Hilt; su código solo usa `:domain`.

## Pasos (un commit por paso, pruebas en verde antes de seguir)
1. Esquemas de Room de la v1.3 en `/schemas`.
2. Clean Architecture: `:domain`, `:data`, `:app`, `:widget`, con Hilt.
3. Datos solo en el celular.
4. Escala de notas.
5. Papelera por curso (`MIGRACION_1_2`).
6. Estado del curso.
7. Gráfico de evolución.
8. Widgets 2x1 y 2x2.
9. Accesos directos.
10. Resumen al cerrar el ciclo.
11. Acerca de.
12. Pruebas de seguridad.
13. CI.

## Decisiones
| Tema | Decisión |
|---|---|
| Pendientes | Cuentan la nota mínima de la escala (antes 0, igual en 0–20). |
| Cambiar de escala | No convierte las notas guardadas; si alguna queda fuera, se avisa antes de guardar. |
| Promedio actual | Promedio ponderado solo de lo ya calificado. Decide entre "En camino" y "En riesgo". |
| Estado del ciclo | Las mismas reglas aplicadas al promedio de sus cursos con notas. |
| Importar una foto | Las evaluaciones que reemplaza van a la papelera. |
| Papelera de una unidad | Se marca solo la unidad; sus evaluaciones vuelven con ella. |

## Pendiente
- Ejecutar `ci.yml` y `release.yml` en GitHub por primera vez: se revisaron en la PC, pero solo corren al subir los cambios.
- Agregar los cuatro secretos de firma en GitHub (ver README).
- La prueba de actualización v1.3 → v2.0 se hizo a mano en el emulador. En cada cambio se prueban las migraciones, pero no la instalación de un APK sobre otro.
- Las unidades que aún no registras no cuentan como pendientes: un curso con unidades que suman menos de 100% puede salir *Perdido* antes de tiempo. La app avisa que los porcentajes no suman 100%.
- Los cursos y ciclos se eliminan definitivamente: la papelera solo guarda unidades y evaluaciones.

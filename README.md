<div align="center">

<img src="docs/logo.svg" width="110" alt="Logo de Promedio" />

# Promedio Académico

**Registra tus notas, mira tu promedio exacto y descubre cuánto necesitas para aprobar.**

<sub>App Android personal, 100% local y gratuita · Kotlin + Jetpack Compose</sub>

<br/>

[![Descargar APK](https://img.shields.io/badge/Descargar-APK%20v1.2-3B36B8?style=for-the-badge&logo=android&logoColor=white)](https://github.com/IkerASierraR/Promedios/releases/latest)

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Sin internet](https://img.shields.io/badge/Internet-no%20requerido-2E7D32?style=flat-square)

</div>

---

<div align="center">

| Inicio | Detalle del curso | ¿Cuánto necesito? |
|:---:|:---:|:---:|
| <img src="docs/screenshots/inicio.png" width="230" alt="Inicio" /> | <img src="docs/screenshots/curso.png" width="230" alt="Detalle del curso" /> | <img src="docs/screenshots/cuanto-necesito.png" width="230" alt="¿Cuánto necesito?" /> |
| Tus cursos con su promedio y estado | Promedio, regla 0–20 y unidades | La nota exacta que te falta |

</div>

## Funciones

- **¿Cuánto necesito?** Elige una evaluación pendiente y la app te dice la nota exacta para aprobar. Puedes poner notas supuestas a las demás y el resultado cambia mientras escribes.
- **Promedio exacto.** 2 decimales y sin redondeo: `10.499…` se muestra `10.49` y no aprueba con `10.5`. Los cálculos usan `BigDecimal`.
- **Unidades rápidas.** Al agregar una unidad solo escribes su porcentaje; se nombra sola (*Unidad 1, Unidad 2…*) y luego puedes renombrarla.
- **Estado de cada curso.** *Aprobado*, *En curso* o *Desaprobado*, siempre con ícono y texto, no solo color.
- **Organizado por ciclos.** Ciclo → curso → unidad → evaluación. Cierra un ciclo, consúltalo en el historial y reactívalo cuando quieras.
- **Privada y offline.** Sin cuentas, sin anuncios y sin permiso de internet. Todo se guarda en tu celular.
- **A tu gusto.** Modo claro, oscuro o del sistema, y opción de usar los colores de tu fondo de pantalla (Android 12+).

## Novedades de la v1.2

- Nuevo diseño: tipografía Nunito, paleta propia, íconos en lugar de emojis.
- Anillo de progreso en cada curso y regla 0–20 con la marca de la nota aprobatoria.
- El recuadro de cada unidad muestra su nota; debajo va su porcentaje.
- Unidades con nombre automático: solo se pide el porcentaje.

## Instalar

1. Descarga **`promedio-v1.2.apk`** desde [Releases](https://github.com/IkerASierraR/Promedios/releases/latest).
2. Ábrelo en tu Android (8.0 o superior) y permite instalar apps de orígenes desconocidos si te lo pide.

> **¿Tenías la v1.0?** Desde la v1.2 la app se firma con una clave propia, así que esta vez debes **desinstalar la v1.0 antes** de instalarla (se borran los datos de esa versión). Las próximas versiones se instalarán como actualización normal, conservando tus notas.

## Cómo se calcula

```text
Promedio de unidad   = Σ (nota × % evaluación / 100)           ← pendientes cuentan 0
Promedio del curso   = Σ (promedio unidad × % unidad / 100)
Peso efectivo        = % unidad × % evaluación / 10 000
Nota necesaria       = (aprobatoria − aporte real − aporte supuesto) / peso efectivo
```

La nota necesaria se redondea **hacia arriba** a 2 decimales, para que sacar esa nota te asegure aprobar. Si da más de 20 verás *Ya no alcanza aunque saques 20*; si da 0 o menos, *Ya aprobaste aunque saques 0*. Si los porcentajes no suman 100%, la app te avisa pero calcula con los valores tal cual.

## Compilar desde el código

Requisitos: Android Studio (con su JDK) y Android SDK 37.

```bash
git clone https://github.com/IkerASierraR/Promedios.git
cd Promedios
./gradlew testDebugUnitTest   # pruebas del cálculo
./gradlew assembleDebug       # APK en app/build/outputs/apk/debug/
```

Para firmar el release, crea `keystore.properties` en la raíz con `storeFile`, `storePassword`, `keyAlias` y `keyPassword` (no se sube a git). Sin ese archivo, el release se firma con la clave debug.

| Capa | Tecnología |
|---|---|
| UI | Jetpack Compose + Material 3, fuente Nunito |
| Datos | Room (SQLite) + DataStore Preferences |
| Arquitectura | MVVM + repositorio, dependencias en `AppContainer` |
| Precisión | Notas y porcentajes como `Long` en milésimas + `BigDecimal` |
| Pruebas | JUnit 4 |

Más detalle en [`spec.md`](spec.md), [`design.md`](design.md), [`plan.md`](plan.md) y [`tasks.md`](tasks.md).

<div align="center">
<br/>
<sub>Hecho por <a href="https://github.com/IkerASierraR">IkerASierraR</a> · Fuente Nunito bajo licencia <a href="docs/fonts/Nunito-OFL.txt">SIL OFL 1.1</a></sub>
</div>

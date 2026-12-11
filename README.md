<div align="center">

<img src="docs/logo.svg" width="110" alt="Logo de Promedio" />

# Promedio Académico

**Registra tus notas, mira tu promedio exacto y descubre cuánto necesitas para aprobar.**

<sub>App Android personal, 100% local y gratuita · Kotlin + Jetpack Compose</sub>

<br/>

[![Descargar APK](https://img.shields.io/badge/Descargar-APK%20v2.0-3B36B8?style=for-the-badge&logo=android&logoColor=white)](https://github.com/IkerASierraR/Promedios/releases/latest)

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Sin internet](https://img.shields.io/badge/Internet-no%20requerido-2E7D32?style=flat-square)

</div>

---

<div align="center">

| Inicio | Detalle del curso | Evolución |
|:---:|:---:|:---:|
| <img src="docs/screenshots/inicio.png" width="220" alt="Inicio" /> | <img src="docs/screenshots/curso.png" width="220" alt="Detalle del curso" /> | <img src="docs/screenshots/evolucion.png" width="220" alt="Gráfico de evolución" /> |
| Tus cursos con su promedio y estado | Promedio, regla y unidades | Tus promedios por curso y por ciclo |

| Resumen del ciclo | Notas desde una foto | ¿Cuánto necesito? |
|:---:|:---:|:---:|
| <img src="docs/screenshots/resumen.png" width="220" alt="Resumen del ciclo" /> | <img src="docs/screenshots/foto.png" width="220" alt="Revisión de lo leído en la foto" /> | <img src="docs/screenshots/cuanto-necesito.png" width="220" alt="¿Cuánto necesito?" /> |
| Cómo te fue al cerrar el ciclo | Revisa lo leído antes de guardar | La nota exacta que te falta |

</div>

## Funciones

- **Notas desde una foto.** Toma una foto o sube una captura de tu tabla de notas y la app lee unidades, pesos y notas. Lo revisas, corriges lo que haga falta y recién ahí se guarda.
- **¿Cuánto necesito?** Elige una evaluación pendiente y la app te dice la nota exacta para aprobar. Puedes poner notas supuestas a las demás y el resultado cambia mientras escribes.
- **Promedio exacto.** 2 decimales y sin redondeo: `10.499…` se muestra `10.49` y no aprueba con `10.5`. Los cálculos usan `BigDecimal`.
- **Unidades rápidas.** Al agregar una unidad solo escribes su porcentaje; se nombra sola (*Unidad 1, Unidad 2…*) y puede copiar las evaluaciones y pesos de la unidad anterior.
- **Estado de cada curso.** *Aprobado*, *En camino*, *En riesgo*, *Perdido* o *Sin datos*, siempre con ícono y texto, no solo color.
- **Evolución.** Gráfico de tus promedios en el ciclo, dentro de cada curso y entre ciclos.
- **Resumen del ciclo.** Al cerrarlo ves el promedio final, los cursos aprobados, el mejor, el más bajo y la diferencia con el ciclo anterior.
- **Papelera por curso.** Lo que eliminas se puede restaurar.
- **Tu escala de notas.** 0–20, 0–10, 1–7, 0–100 o una personalizada.
- **Widgets y accesos directos.** Tu promedio en la pantalla de inicio (2x1) y los cursos que más nota necesitan (2x2). Mantén pulsado el ícono para agregar una nota al momento.
- **Organizado por ciclos.** Ciclo → curso → unidad → evaluación. Cierra un ciclo, consúltalo en el historial y reactívalo cuando quieras.
- **Privada y offline.** Sin cuentas, sin anuncios, sin permiso de internet y sin copias de seguridad. Todo se guarda en tu celular, y las fotos también se leen ahí mismo. Si desinstalas la app, tus notas no se pueden recuperar.
- **A tu gusto.** Modo claro, oscuro o del sistema, y opción de usar los colores de tu fondo de pantalla (Android 12+).

Los cambios de cada versión están en [`CHANGELOG.md`](CHANGELOG.md).

### Consejos para la foto

- Una **captura de pantalla** es lo más exacto. Si usas la cámara: de frente, con buena luz y la tabla completa.
- Funciona con tablas impresas o digitales que tengan *unidad, evaluación, peso (%) y nota*. La letra a mano no se lee bien.
- A veces se escapa una nota de un solo dígito: queda como pendiente y, si la tabla trae el promedio de la unidad, la app te avisa.
- Si el curso ya tiene esa unidad, sus evaluaciones pasan a la papelera y entran las de la foto (se avisa antes de guardar).

## Documentación

La [wiki](https://github.com/IkerASierraR/Promedios/wiki) tiene la guía completa:

- **Usar la app:** [guía de uso](https://github.com/IkerASierraR/Promedios/wiki/Guía-de-uso), [notas desde una foto](https://github.com/IkerASierraR/Promedios/wiki/Notas-desde-una-foto) y [preguntas frecuentes](https://github.com/IkerASierraR/Promedios/wiki/Preguntas-frecuentes).
- **Entender el proyecto:** [cómo se calcula](https://github.com/IkerASierraR/Promedios/wiki/Cómo-se-calcula), [arquitectura](https://github.com/IkerASierraR/Promedios/wiki/Arquitectura) y [base de datos](https://github.com/IkerASierraR/Promedios/wiki/Base-de-datos).
- **Participar:** [cómo contribuir](CONTRIBUTING.md).

## Instalar

1. Descarga **`promedio-v2.0.apk`** desde [Releases](https://github.com/IkerASierraR/Promedios/releases/latest).
2. Ábrelo en tu Android (8.0 o superior) y permite instalar apps de orígenes desconocidos si te lo pide.

> **¿Tienes la v1.3?** Instálala encima: se actualiza y conserva tus notas.
>
> **¿Tienes la v1.0?** Está firmada con otra clave, así que debes **desinstalarla antes** (se borran los datos de esa versión).

## Cómo se calcula

```text
Promedio de unidad   = Σ (nota × % evaluación / 100)           ← pendientes cuentan el mínimo de la escala
Promedio del curso   = Σ (promedio unidad × % unidad / 100)
Peso efectivo        = % unidad × % evaluación / 10 000
Nota necesaria       = (aprobatoria − aporte real − aporte supuesto) / peso efectivo
```

La nota necesaria se redondea **hacia arriba** a 2 decimales, para que sacar esa nota te asegure aprobar. Si da más del máximo de tu escala verás que ya no alcanza; si da el mínimo o menos, que ya aprobaste. Si los porcentajes no suman 100%, la app te avisa pero calcula con los valores tal cual.

## Compilar desde el código

Requisitos: Android Studio (con su JDK) y Android SDK 37.

```bash
git clone https://github.com/IkerASierraR/Promedios.git
cd Promedios
./gradlew check                            # pruebas, seguridad y lint
./gradlew :data:connectedDebugAndroidTest  # base de datos y migraciones en un celular o emulador
./gradlew assembleDebug                    # APK en app/build/outputs/apk/debug/
```

> En Windows, `check` omite las pruebas de `:data` (el sistema puede bloquear el SQLite de Robolectric) y lo avisa: córrelas con el segundo comando. En Linux, macOS y CI sí se incluyen.

### Arquitectura

<img src="docs/arquitectura.svg" width="560" alt="Los módulos :app, :data y :widget dependen de :domain" />

| Módulo | Contiene |
|---|---|
| `:domain` | Cálculos, escala, estados y casos de uso. Kotlin puro, sin Android |
| `:data` | Room, DataStore y lectura de fotos. Implementa las interfaces de `:domain` |
| `:app` | Pantallas en Compose, ViewModels y navegación. Arma el APK con Hilt |
| `:widget` | Widgets de la pantalla de inicio con Glance |

Los esquemas de la base están en [`schemas/`](schemas). Cada cambio de esquema lleva su `Migration` y su prueba.

### Generar el release firmado

En tu PC, crea `keystore.properties` en la raíz (no se sube a git) y ejecuta `./gradlew assembleRelease bundleRelease`:

```properties
storeFile=C:/ruta/a/tu/clave.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Sin ese archivo, el release se firma con la clave debug y **no** sirve para actualizar la app publicada.

En GitHub, agrega estos secretos en *Settings → Secrets and variables → Actions*:

| Secreto | Valor |
|---|---|
| `KEYSTORE_BASE64` | El archivo `.jks` en base64 |
| `KEYSTORE_PASSWORD` | Clave del almacén |
| `KEY_ALIAS` | Alias de la clave |
| `KEY_PASSWORD` | Clave del alias |

Luego sube `versionCode` y `versionName` en `app/build.gradle.kts` y crea el tag, por ejemplo `v2.0`. El flujo [`release.yml`](.github/workflows/release.yml) ejecuta las pruebas, firma, y deja el APK y el AAB como archivos descargables de esa ejecución. Falla si `versionCode` no es mayor que el de la versión anterior, si el tag no coincide con `versionName` o si la firma no es la de Promedio.

### Tecnología

| Capa | Tecnología |
|---|---|
| UI | Jetpack Compose + Material 3, fuente Nunito |
| Datos | Room (SQLite) + DataStore Preferences |
| Lectura de fotos | ML Kit Text Recognition con el modelo incluido en el APK (sin internet) |
| Arquitectura | Clean Architecture en 4 módulos, MVVM e inyección con Hilt |
| Widgets | Glance |
| Precisión | Notas y porcentajes como `Long` en milésimas + `BigDecimal` |
| Pruebas | JUnit 4, Robolectric y `MigrationTestHelper`; CI con GitHub Actions |

Decisiones de la v2.0 en [`PLAN.md`](PLAN.md). Documentos de la v1: [`spec.md`](spec.md), [`design.md`](design.md) y [`tasks.md`](tasks.md).

<div align="center">
<br/>
<sub>Hecho por <a href="https://github.com/IkerASierraR">IkerASierraR</a> · Fuente Nunito bajo licencia <a href="docs/fonts/Nunito-OFL.txt">SIL OFL 1.1</a></sub>
</div>

<div align="center">

<img src="docs/logo.svg" width="110" alt="Logo de Promedio" />

# Promedio Académico

**Registra tus notas, mira tu promedio exacto y descubre cuánto necesitas para aprobar.**

<sub>App Android personal, 100% local y gratuita · Hecha con Kotlin, Jetpack Compose y Material You</sub>

<br/>

[![Descargar APK](https://img.shields.io/badge/Descargar-APK%20v1.0-3F51B5?style=for-the-badge&logo=android&logoColor=white)](https://github.com/IkerASierraR/promedio/releases/latest)

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Material You](https://img.shields.io/badge/Material%20You-color%20din%C3%A1mico-6750A4?style=flat-square&logo=materialdesign&logoColor=white)
![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-SQLite-003B57?style=flat-square&logo=sqlite&logoColor=white)
![Sin internet](https://img.shields.io/badge/Internet-no%20requerido-2E7D32?style=flat-square&logo=shield&logoColor=white)
![Tests](https://img.shields.io/badge/tests-11%2F11-2E7D32?style=flat-square&logo=junit5&logoColor=white)

</div>

---

## 📱 Así se ve

<div align="center">

| Inicio | Detalle del curso | ¿Cuánto necesito? |
|:---:|:---:|:---:|
| <img src="docs/screenshots/02-inicio.png" width="230" alt="Inicio" /> | <img src="docs/screenshots/03-curso.png" width="230" alt="Detalle del curso" /> | <img src="docs/screenshots/04-cuanto-necesito.png" width="230" alt="¿Cuánto necesito?" /> |
| Tus cursos del ciclo con promedio y estado | Unidades, evaluaciones y advertencias | La nota que te falta, al instante |

| Modo oscuro | Notas supuestas | Historial | Ajustes |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/07-inicio-oscuro.png" width="170" alt="Modo oscuro" /> | <img src="docs/screenshots/08-necesito-oscuro.png" width="170" alt="Notas supuestas" /> | <img src="docs/screenshots/05-historial.png" width="170" alt="Historial" /> | <img src="docs/screenshots/06-ajustes.png" width="170" alt="Ajustes" /> |

</div>

---

## ✨ Funciones

<table>
<tr>
<td width="50%" valign="top">

### 🎯 ¿Cuánto necesito?
Elige una evaluación pendiente y la app te dice la nota exacta que necesitas para aprobar. Puedes ponerles **notas supuestas** a las demás pendientes y el resultado se actualiza mientras escribes.

</td>
<td width="50%" valign="top">

### 🔢 Promedio exacto
Hasta **3 decimales y sin redondeo**: `10.4999…` se muestra `10.499` y **no** aprueba con `10.5`. Los cálculos usan `BigDecimal`, nunca `Double` ni `Float`.

</td>
</tr>
<tr>
<td valign="top">

### 🚦 Estado de cada curso
- ✅ **Aprobado**: apruebas aunque saques 0 en lo que falta
- 🔄 **En curso**: depende de lo que falta
- ❌ **Desaprobado**: no alcanza aunque saques 20

</td>
<td valign="top">

### 🗂️ Organizado por ciclos
Ciclo → curso → unidad → evaluación, cada uno con su porcentaje. Puedes cerrar un ciclo, verlo luego en el **historial** en modo solo lectura y reactivarlo.

</td>
</tr>
<tr>
<td valign="top">

### 🎨 Material You
Toma los colores de tu fondo de pantalla (Android 12+), tiene modo claro, oscuro o del sistema y un ícono temático. Si lo prefieres, puedes volver a la paleta índigo clásica.

</td>
<td valign="top">

### 🔒 Privada y offline
Sin cuentas, sin anuncios y **sin permiso de internet**. Todo se guarda solo en tu celular.

</td>
</tr>
</table>

---

## 🧮 Cómo se calcula

```text
Promedio de unidad   = Σ (nota × % evaluación / 100)           ← pendientes cuentan 0
Promedio del curso   = Σ (promedio unidad × % unidad / 100)
Peso efectivo        = % unidad × % evaluación / 10 000
Nota necesaria       = (aprobatoria − aporte real − aporte supuesto) / peso efectivo
```

| Resultado | Mensaje |
|---|---|
| Necesaria > 20 | 🟥 *Ya no alcanza aunque saques 20* |
| Necesaria ≤ 0 | 🟩 *Ya aprobaste aunque saques 0* |
| Peso efectivo = 0 | ⬜ *Esta evaluación no tiene peso* |
| En otro caso | 🟦 *Necesitas **X.XXX** en [evaluación]*, redondeado **hacia arriba** para que esa nota te asegure aprobar |

> **Ejemplo:** con aprobatoria `10.5`, un aporte actual de `7.2` y un examen pendiente con peso efectivo `0.3`:
> `(10.5 − 7.2) / 0.3 =` **`11.000`**

Si los porcentajes de una unidad o curso no suman 100%, la app te deja guardar, pero muestra una advertencia 🟨 y calcula con los valores tal cual, sin normalizarlos.

---

## 🏗️ Arquitectura

```mermaid
flowchart LR
    UI["🖼️ ui/<br/>Compose + ViewModels"] --> REPO["📦 data/repo<br/>Repositorios"]
    UI --> DOM["🧮 domain/<br/>Calculadora pura"]
    REPO --> DB[("🗄️ Room<br/>SQLite")]
    REPO --> DS[("⚙️ DataStore<br/>Ajustes")]
    REPO -. mapea a .-> DOM

    style UI fill:#3F51B5,color:#fff,stroke:#283593
    style DOM fill:#2E7D32,color:#fff,stroke:#1B5E20
    style REPO fill:#F9A825,color:#000,stroke:#F57F17
    style DB fill:#455A64,color:#fff,stroke:#263238
    style DS fill:#455A64,color:#fff,stroke:#263238
```

| Capa | Tecnología |
|---|---|
| Lenguaje | Kotlin 2.4 |
| UI | Jetpack Compose + Material 3 (Material You) |
| Navegación | Navigation Compose |
| Datos | Room (SQLite) + DataStore Preferences |
| Arquitectura | MVVM + repositorio, dependencias en `AppContainer` (sin Hilt) |
| Precisión | Notas y porcentajes guardados como `Long` en milésimas + `BigDecimal` |
| Pruebas | JUnit 4 |

```text
app/src/main/java/com/promedio/app/
├── domain/        Calculadora, DecimalParser, modelos (sin Android, con tests)
├── data/
│   ├── db/        Entidades, DAOs y AppDatabase (Room)
│   ├── prefs/     SettingsRepository (DataStore)
│   └── repo/      AcademicRepository + mapeo a dominio
└── ui/            Tema, componentes, ViewModels y pantallas
```

---

## 🚀 Instalar

1. Descarga **`promedio-v1.0.apk`** desde [Releases](https://github.com/IkerASierraR/promedio/releases/latest).
2. Ábrelo en tu Android (8.0 o superior).
3. Si te lo pide, permite instalar apps de orígenes desconocidos.

## 🛠️ Compilar desde el código

Requisitos: Android Studio (con su JDK) y Android SDK 37.

```bash
git clone https://github.com/IkerASierraR/promedio.git
cd promedio
./gradlew testDebugUnitTest   # pruebas del cálculo
./gradlew assembleDebug       # APK en app/build/outputs/apk/debug/
```

Para firmar el release con tu propia clave, crea `keystore.properties` en la raíz con `storeFile`, `storePassword`, `keyAlias` y `keyPassword`. Sin ese archivo, el release se firma con la clave debug.

---

## 📚 Documentación del proyecto

| Archivo | Contenido |
|---|---|
| [`spec.md`](spec.md) | Visión, reglas de negocio (R1–R23) y alcance del MVP |
| [`design.md`](design.md) | Estilo visual, componentes y pantallas |
| [`plan.md`](plan.md) | Stack, arquitectura, entidades y navegación |
| [`tasks.md`](tasks.md) | Tareas por fase |
| [`progress.md`](progress.md) | Checkpoints y registro de sesiones |

<div align="center">
<br/>
<sub>Hecho con 📐 y ☕ por <a href="https://github.com/IkerASierraR">IkerASierraR</a></sub>
</div>

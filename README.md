# 🌿 Verdia — tu jardín en el bolsillo

Aplicación Android para cuidar plantas de interior y exterior: catálogo con fichas de cuidados, jardín personal con fotos, registro de riegos con recordatorios, **luxómetro** con el sensor de luz del móvil y **estadísticas** con gráficos.

Práctica final de *Aplicaciones para dispositivos móviles* — Grado en Ingeniería Informática (UCAM).

## Funcionalidades

| Pantalla | Qué hace |
|---|---|
| Login / Registro | Autenticación local con Room; contraseñas con hash SHA‑256 + sal; validación de formularios |
| Inicio | Catálogo en `LazyVerticalGrid` adaptativo, búsqueda, filtros por categoría (`LazyRow`) y carrusel de plantas fáciles |
| Detalle | Recibe `plantId` por navegación; fichas de cuidados, foto con la **cámara**, registro de riegos e historial |
| Mi jardín | Plantas del usuario ordenadas por urgencia de riego, riego rápido |
| Luz (avanzada) | **Sensor de luz** en tiempo real, indicador y gráfica, recomendación de plantas según la luz |
| Estadísticas (avanzada) | **Gráficos** con Canvas: riegos de los 7 últimos días, reparto por luz, racha |
| Perfil / Ajustes | Datos del usuario, tema claro/oscuro/sistema, Material You, recordatorios, cerrar sesión, borrar cuenta |

Funcionalidades avanzadas: cámara · sensor de luz · gráficos · notificaciones programadas (WorkManager).

## Arquitectura

```
UI (Compose) → ViewModel (StateFlow) → Repository (interfaz) → Fuente de datos (Room / DataStore / Sensor)
```

```
com.verdia.app
├── data
│   ├── local          Room: entidades, DAOs, base de datos, conversores, datos semilla
│   ├── preferences    DataStore: sesión y ajustes
│   └── repository     AuthRepository, PlantRepository, SettingsRepository
├── di                 Módulos de Hilt
├── domain/model       Modelos de dominio
├── notifications      Canal, Worker y planificador de recordatorios
├── sensors            Sensor de luz como Flow
├── ui
│   ├── components     Componentes reutilizables y gráficos
│   ├── navigation     Rutas type-safe y NavHost adaptativo
│   ├── screens        auth, home, detail, garden, light, stats, profile
│   └── theme          Material 3
└── util               Hash de contraseñas, validadores, fechas, fotos
```

## Tecnologías

Kotlin 2.0 · Jetpack Compose · Material 3 · Navigation Compose (rutas type-safe) · ViewModel + StateFlow · Hilt · Room · DataStore · WorkManager · Coil · Window Size Classes

## Cómo ejecutarla

1. Abrir la carpeta en **Android Studio** (Ladybug o posterior) y esperar a que sincronice Gradle.
2. Ejecutar en un emulador o móvil con Android 8.0 (API 26) o superior.
3. Crear una cuenta en la pantalla de registro.

En el emulador, el sensor de luz se controla desde *Extended controls → Virtual sensors → Additional sensors → Light*. Si el dispositivo no tiene sensor, la pantalla ofrece un modo simulación.

Tests unitarios: `./gradlew test`

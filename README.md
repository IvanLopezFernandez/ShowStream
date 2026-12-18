# ShowStream

App Android para explorar un catálogo de series (práctica Endterm M07).

## Tecnologías

- Kotlin 2.2 + Jetpack Compose (Material 3)
- Arquitectura MVVM con repositorios
- Retrofit + OkHttp (API de TV Maze y servicio de login)
- Room (caché local para uso sin conexión)
- DataStore (sesión del usuario)
- Coil 3 (carga de imágenes)
- Navigation Compose

## Puesta en marcha

1. Abrir el proyecto con Android Studio.
2. Añadir en `local.properties` (este fichero no se sube al repositorio):

   ```
   AUTH_API_KEY=<clave del servicio de login>
   ```

3. Sincronizar Gradle y ejecutar la configuración `app`.

Usuario de prueba: `admin@lasalle.es` / `admin1234`.

## Estructura

```
com.showstream.app
├── data
│   ├── local        Room (ShowEntity, ShowDao, AppDatabase) y DataStore (SessionManager)
│   ├── remote       Retrofit (TvMazeApi, AuthApi, DTOs, interceptor de la API key)
│   ├── mapper       DTO → Entity → modelo de dominio
│   └── repository   ShowRepository, AuthRepository
├── di               AppContainer (dependencias manuales)
├── domain/model     Show
├── ui               Pantallas Compose + ViewModels (splash, login, register, list, detail)
└── util             Validación de formularios y limpieza de HTML
```

## Tests

- Unitarios (`app/src/test`): validación de credenciales y limpieza de HTML.
- UI con Compose (`app/src/androidTest`): login válido → lista, y lista → detalle.

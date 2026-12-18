# ShowStream

Aplicación Android de catálogo de series hecha para la práctica Endterm de M07 (2º DAM). Permite iniciar sesión, ver el listado de series obtenido de TV Maze, consultarlo también sin conexión gracias a la caché local en Room y abrir la ficha completa de cada serie con enlace a su web oficial.

## Stack utilizado

- Kotlin 2.2 y Jetpack Compose (Material 3)
- Arquitectura MVVM con repositorios e inyección manual (`AppContainer`)
- Retrofit + Gson y OkHttp para las peticiones de red
- Room (KSP) para guardar el catálogo en local
- DataStore Preferences para mantener la sesión
- Coil 3 para cargar los pósters
- Navigation Compose

## Cómo ejecutar el proyecto

1. Abre la carpeta del proyecto en Android Studio.
2. En `local.properties` (ignorado por Git) añade la clave del servicio de login:

   ```properties
   AUTH_API_KEY=<clave_del_servicio>
   ```

3. Sincroniza Gradle y ejecuta la app en un emulador o móvil.
4. Credenciales de prueba: `admin@lasalle.es` / `admin1234` (también se pueden crear cuentas nuevas desde la pantalla de registro).

## Organización del código

- `data/local`: base de datos Room (`ShowEntity`, `ShowDao`, `AppDatabase`) y `SessionManager` con DataStore.
- `data/remote`: clientes Retrofit (`TvMazeApi`, `AuthApi`), DTOs e interceptor para `X-Api-Key`.
- `data/mapper`: conversión de DTO a entidad de Room y modelo de dominio.
- `data/repository`: `ShowRepository` y `AuthRepository`.
- `di`: `AppContainer` para crear y compartir las dependencias.
- `domain/model`: modelo `Show` usado por la interfaz.
- `ui`: pantallas y ViewModels (`splash`, `login`, `register`, `list`, `detail`), navegación y componentes comunes.
- `util`: validación del formulario y limpieza de etiquetas HTML del resumen.

## Pruebas

- Tests unitarios (`app/src/test`): validación de email/contraseña y limpieza de HTML.
- Tests de UI (`app/src/androidTest`): flujo de login válido hacia la lista y apertura del detalle al pulsar una serie.

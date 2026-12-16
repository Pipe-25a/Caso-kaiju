# Kaiju App - Gestión y Trazabilidad de Inventario

Aplicación móvil Android (Kotlin + Jetpack Compose + Material 3) para gestionar el catálogo de productos, registrar movimientos de inventario con trazabilidad y administrar usuarios mediante un backend propio (Spring Boot + PostgreSQL en AWS EC2).

**Asignatura:** DSY1105 · Desarrollo de Aplicaciones Móviles · Sección 002D · EFT
**Equipo:** `<NOMBRE_EQUIPO>` (Equipo `<NN>`)

## Integrantes

- Felipe Droguett
- Benjamin Venegas
- Felipe Perez

## Enlaces del proyecto

> Reemplazar cada marcador por el enlace real antes de entregar y comprobar que abre en una ventana de incógnito.

| Recurso | Enlace |
| --- | --- |
| Repositorio de la app móvil | `<PEGAR_URL_REPO_APP>` |
| Repositorio del backend | `<PEGAR_URL_REPO_BACKEND>` |
| Video EFT | `<PEGAR_URL_VIDEO>` |
| Documentación técnica (PDF) | `<PEGAR_URL_DOCUMENTACION>` |
| Informe de testing (PDF) | `<PEGAR_URL_INFORME_TESTING>` |
| Carpeta Drive | `<PEGAR_URL_DRIVE>` |
| Tablero Trello | `<PEGAR_URL_TRELLO>` |

## Funcionalidades

- **Autenticación y sesión:** login con correo electrónico y contraseña contra el backend, usando JWT. El token se guarda en memoria. Si el backend responde 401, se cierra la sesión y se vuelve al login.
- **Catálogo de productos:** listado con fotos, buscador y filtro por categoría. Precios en pesos chilenos (CLP). El código del producto no puede repetirse.
- **Movimientos de inventario:** entradas, salidas y ajustes con actualización automática del stock e historial de movimientos (fecha, motivo y usuario responsable). Los movimientos no se pueden editar ni borrar.
- **Alertas de stock bajo:** pantalla de alertas y notificaciones del sistema cuando `stockActual <= stockMin`.
- **Administración de usuarios (solo Administrador):** crear, listar, editar y eliminar usuarios en el backend.
- **Navegación por rol:** el menú y las acciones disponibles cambian según el perfil.
- **API externa:** botón **"Radar Kaiju (API Externa)"** en el menú principal, que consulta la PokeAPI y muestra estados de carga, éxito y error.
- **Recursos nativos:** notificaciones (con manejo de rechazo del permiso) y selector de fotos de la galería para las imágenes de producto.

## Permisos por rol

| Acción | Administrador | Encargado | Vendedor |
| --- | :---: | :---: | :---: |
| Consultar catálogo y detalle de producto | ✔ | ✔ | ✔ |
| Crear, editar y eliminar productos | ✔ | ✘ | ✘ |
| Registrar entradas y ajustes | ✔ | ✔ | ✘ |
| Registrar salidas | ✔ | ✔ | ✔ |
| Ver alertas de stock | ✔ | ✔ | ✘ |
| Administrar usuarios | ✔ | ✘ | ✘ |

Los roles `ADMIN`, `ENCARGADO` y `VENDEDOR` existen en el backend y se muestran en la app como Administrador, Encargado y Vendedor.

## Arquitectura

- **UI:** Jetpack Compose + Navigation Compose (`ui/screen`, `ui/components`, `navigation`).
- **ViewModels:** estado de pantallas y sesión (`viewmodel`).
- **Repositorios:** acceso a datos con el DAO o la API por constructor (`repository`, `ServiceLocator`).
- **Reglas de negocio:** `ReglasInventario` (validación de movimientos, cálculo de stock y stock bajo).
- **Datos locales:** Room (`data/local`) para productos y movimientos, con migración y esquema exportado en `app/schemas`.
- **Datos remotos:** Retrofit + Gson (`data/remote`) para el backend propio y la PokeAPI.

## Endpoints utilizados

### Backend propio

Base: `http://34.229.47.180:8080/api/v1/` (configurable con `BASE_URL`, `BASE_URL_SERVER` o `BASE_URL_EMULATOR` en `local.properties`).

| Método | Endpoint | Uso | Acceso |
| --- | --- | --- | --- |
| POST | `auth/login` | Iniciar sesión y obtener JWT | Público |
| GET | `users` | Listar usuarios | Administrador |
| POST | `users` | Crear usuario con rol | Administrador |
| PUT | `users/{id}` | Editar usuario o rol | Administrador |
| DELETE | `users/{id}` | Eliminar usuario | Administrador |
| GET | `roles` | Consultar roles | Administrador |

### API externa

- `GET https://pokeapi.co/api/v2/pokemon/{id}`: datos del Pokémon mostrado en "Radar Kaiju".

## Cómo ejecutar el proyecto

1. Clonar el repositorio: `git clone <PEGAR_URL_REPO_APP>`.
2. Abrir la carpeta en Android Studio y esperar el **Gradle Sync**.
3. Verificar que exista `local.properties` con `sdk.dir` (Android Studio lo crea solo).
4. Elegir un emulador (API 24+) o un dispositivo y presionar **Run**.

Para correr las pruebas unitarias: `gradlew.bat testDebugUnitTest` (Windows) o `./gradlew testDebugUnitTest`.

## Generar el APK firmado (release)

La llave de firma (`Kaiju.jks`) y sus contraseñas **no se publican en el repositorio**: se entregan al docente por el canal restringido que indica la guía.

1. Copiar `local.properties.example` como `local.properties`.
2. Completar `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`. También se leen desde variables de entorno o desde `~/.gradle/gradle.properties`.
3. Dejar el archivo `.jks` en la raíz del proyecto (o indicar su ruta en `KEYSTORE_FILE`).
4. Ejecutar `gradlew.bat assembleRelease`. El APK queda en `app/build/outputs/apk/release/`.

Si faltan las credenciales o el keystore, Gradle muestra un aviso y el APK release se genera **sin firmar**.

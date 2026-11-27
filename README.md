# Kaiju App - Sistema de Gestión y Trazabilidad de Inventario

Aplicación móvil desarrollada en **Kotlin** y **Jetpack Compose** para la gestión integral de inventario, trazabilidad de movimientos y administración de usuarios conectada a un backend Spring Boot en AWS EC2.

---

## 👥 Integrantes
- **Felipe Droguett**
- **Benjamin Venegas**
- **Felipe Perez**

---

## 🚀 Funcionalidades de la Aplicación

- **Autenticación y Sesión:**
  - Login seguro contra backend Spring Boot usando **JWT (JSON Web Tokens)**.
  - Cierre de sesión y persistencia de token Bearer en memoria (`TokenStore`).
- **Gestión de Inventario (Catálogo):**
  - Listado de productos con fotos, buscador en tiempo real y filtro por categorías.
  - Creación, modificación y eliminación de productos (para Administradores y Encargados).
  - Formato de precios en **Pesos Chilenos (CLP)** y cálculo de stock min/max.
  - Ficha detallada de producto con historial cronológico de sus movimientos.
- **Trazabilidad de Movimientos:**
  - Registro de Entradas, Salidas y Ajustes de inventario con actualización automática del stock.
  - Historial global de movimientos con detalles de fecha, motivo y usuario responsable.
- **Alertas de Stock Bajo:**
  - Pantalla dedicada y alertas automáticas mediante Notificaciones del Sistema cuando `stockActual <= stockMin`.
- **Administración de Usuarios (CRUD Backend - Solo Admin):**
  - Listado, creación, edición y eliminación de usuarios directamente en la base de datos remota en AWS.
  - Mapeo dinámico de roles (`Administrador`, `Encargado`, `Vendedor`).
- **Navegación Adaptativa por Rol:**
  - Menú principal e interfaz personalizada con permisos dinámicos según el perfil del usuario autenticado.
- **API Externa (Easter Egg Pokémon):**
  - Al presionar 7 veces consecutivas el logo de Kaiju en la pantalla de menú, se invoca a la PokeAPI pública para mostrar un Pokémon aleatorio estilo Kaiju.

---

## 🌐 Endpoints Utilizados y Repositorios

### 🔗 Repositorio del Backend
- **Repositorio Backend (Spring Boot / PostgreSQL):** [https://github.com/](https://github.com/) *(Añadir enlace del repo backend)*

### 📡 Endpoints del Backend Propio (Base: `http://ec2-52-91-155-122.compute-1.amazonaws.com:8080/api/v1/`)
- `POST /auth/login`: Autenticación de usuario y emisión de JWT.
- `GET /users`: Listar usuarios registrados en la base de datos.
- `POST /users`: Registrar un nuevo usuario con rol asignado.
- `PUT /users/{id}`: Actualizar información o rol de un usuario existente.
- `DELETE /users/{id}`: Eliminar un usuario.
- `GET /roles`: Consultar catálogo de roles en la base de datos.

### 🍃 Endpoints de la API Externa (PokeAPI)
- `GET https://pokeapi.co/api/v2/pokemon/{id}`: Obtener detalles del Pokémon invocado en el Easter Egg.

---

## 🛠️ Pasos para Ejecutar el Proyecto

1. **Clonar el Repositorio:**
   ```bash
   git clone <URL_DEL_REPOSITORIO_MÓVIL>
   ```
2. **Abrir en Android Studio:**
   - Abrir el proyecto en Android Studio Ladybug / 2024.2.1+.
   - Realizar un **Gradle Sync** para descargar dependencias.
3. **Ejecutar la App:**
   - Seleccionar un emulador Android (API 24+) o un dispositivo físico.
   - Presionar `Run` (`Shift + F10`).
   - La app se conectará automáticamente al servidor AWS EC2.

---

## 🔐 Certificación del APK Firmado y Llave JKS

El proyecto incluye la clave de firma y el ejecutable firmado en modo **Release**:

- **Archivo Keystore (`.jks`):** [`Kaiju.jks`](./Kaiju.jks) (Ubicado en la raíz del repositorio).
- **APK Firmado (`Release`):** [`app-release.apk`](./app-release.apk) (Ubicado en la raíz del repositorio).
- **Configuración Gradle:** Firma configurada en [`app/build.gradle.kts`](./app/build.gradle.kts) mediante `signingConfigs`.

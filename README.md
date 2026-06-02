# Net-Inventory (Reconstrucción en Vue.js + Java Spring Boot + SQLite)

Este proyecto es una reconstrucción del sistema de administración y control de inventario de equipos tecnológicos (`Net-Inventory`), desarrollado utilizando **Vue.js 3** en el frontend, **Java Spring Boot 3** en el backend y **SQLite** como motor de base de datos relacional. El diseño visual implementa un estilo moderno y traslúcido (**Glassmorphism**) con soporte de seguridad y accesos basados en roles.

---

## 🛠️ Requisitos Previos

Antes de ejecutar la aplicación, asegúrate de tener instalado en tu sistema:
1. **Java Development Kit (JDK)** versión 21 o superior (se recomienda Java 23).
2. **Node.js** (versión LTS recomendada) para el gestor de paquetes del frontend.
3. **Visual Studio Code** (opcional, como editor recomendado).

> [!TIP]
> **Extensión de Visual Studio Code para SQLite**:
> Para ver e interactuar con la base de datos de manera gráfica y cómoda sin usar la terminal de comandos, te recomendamos instalar la extensión **"SQLite Viewer"** (de *Florian Klampfer*) o **"SQLite"** (de *alexcvq*) en VS Code. 
> Una vez instalada, solo debes hacer clic derecho sobre el archivo `backend/netinventory.db` y seleccionar **"Open With... -> SQLite Viewer"** para explorar las tablas, vistas y datos en una interfaz limpia.

---

## 🚀 Instrucciones de Ejecución

El proyecto está dividido en dos partes principales dentro de la carpeta raíz `Proyecto64-8`:

### 1. Levantar el Backend (Servidor Spring Boot + SQLite)
El backend utiliza un empaquetador Maven local portable preconfigurado en la carpeta del proyecto.
1. Abre una terminal (PowerShell o CMD) y navega al directorio del backend:
   ```bash
   cd backend
   ```
2. Ejecuta el servidor usando el Maven local:
   ```powershell
   .\maven\bin\mvn.cmd spring-boot:run
   ```
3. El servidor iniciará en el puerto **`5219`**. Al arrancar, creará automáticamente el archivo de base de datos `netinventory.db`, ejecutará la creación de las tablas, generará la vista SQL relacional `v_prestamos_detalles` y sembrará los registros semilla de prueba.

---

### 2. Levantar el Frontend (Cliente Vue.js)
1. Abre otra terminal independiente y navega al directorio del frontend:
   ```bash
   cd frontend
   ```
2. Instala las dependencias necesarias de Node (si es la primera vez que lo corres):
   ```bash
   npm install
   ```
3. Inicia el servidor de desarrollo Vite:
   ```bash
   npm run dev
   ```
4. El frontend estará disponible en el puerto local: [http://localhost:5173/](http://localhost:5173/).

---

## 🔐 Cuentas de Demostración para Pruebas (Roles)

Puedes iniciar sesión en la aplicación utilizando cualquiera de los siguientes usuarios de prueba (todos comparten la contraseña **`123`**):

### 1. Rol Administrador
* **Email**: `admin@test.com`
* **Contraseña**: `123`
* **Capacidades**:
  - Registrar y modificar equipos en el catálogo.
  - Registrar y gestionar proveedores.
  - Acceder al menú **Usuarios** para ver detalles y crear nuevas cuentas.
  - Asignar o actualizar el **Estado** de las opiniones en la sección de **Reseñas** directamente desde las tarjetas de la interfaz (sin poder alterar el comentario del empleado).

### 2. Rol Técnico
* **Email**: `tecnico@test.com`
* **Contraseña**: `123`
* **Capacidades**:
  - Registrar nuevos **Préstamos** de equipos físicos a empleados.
  - Cambiar el estado físico de los equipos en el catálogo (lo cual cierra automáticamente su préstamo correspondiente si pasa a estar "Disponible" o "Mantenimiento").
  - **Editar reseñas** (modificando comentario y equipo asociado) mediante el botón "Editar", con la opción de estado oculta.

### 3. Rol Usuario General
* **Email**: `usuario@test.com`
* **Contraseña**: `123`
* **Capacidades**:
  - Consultar de solo lectura el catálogo de equipos disponibles.
  - Escribir y enviar opiniones en la sección de **Reseñas**, pudiendo **asociar un equipo (opcional)** de la lista. Las reseñas creadas no llevan estado inicial hasta que el Admin las califique.

---

## 📂 Arquitectura del Proyecto

* **`backend/src/main/java/com/netinventory/api/`**:
  - **`models/`**: Entidades mapeadas con JPA (`User.java`, `Equipment.java`, `Loan.java`, `Review.java`, `Provider.java`).
  - **`repositories/`**: Interfaces de persistencia JPA para consultas automáticas a SQLite.
  - **`services/`**: Lógica de negocio de la aplicación, incluyendo el servicio de inicialización y población de datos (`DbSeederService.java`).
  - **`controllers/`**: Endpoints REST de la API.
  - **`config/`**: Configuración global de la aplicación (CORS).
* **`frontend/src/`**:
  - **`pages/`**: Vistas principales de la interfaz (`Login.vue`, `Dashboard.vue`, `Loans.vue`, `Providers.vue`, `Reviews.vue`, `Users.vue`).
  - **`components/`**: Componentes reutilizables de UI (`Sidebar.vue`).
  - **`store/`**: Estado reactivo centralizado de autenticación (`auth.js`).
  - **`router/`**: Módulo de rutas y guardias de seguridad (`index.js`).

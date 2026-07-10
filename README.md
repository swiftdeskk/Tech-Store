# STG Inventory Control System

Sistema web de **gestión y control de inventarios** para la empresa **STG Technology & Logistics S.A.C**

Arquitectura desacoplada: **SPA en React** (frontend) + **API REST en Spring Boot** (backend) sobre **PostgreSQL**.

---

## 📋 Descripción

Aplicación que optimiza el control de inventarios de una tienda de tecnología, garantizando:

✅ **Trazabilidad completa** de entradas y salidas de mercadería
✅ **Registro inalterable** en Kardex para auditoría
✅ **Precisión del stock** en tiempo real
✅ **Alertas automáticas** de reabastecimiento (stock bajo)
✅ **Gestión de usuarios** con roles (Administrador, Almacenero, Vendedor)

---

## 🏗️ Arquitectura

```
┌──────────────────────┐        /api/*  (JSON)        ┌──────────────────────────┐
│   Frontend (React)   │ ───────────────────────────► │   Backend (Spring Boot)  │
│   Vite · puerto 5173 │ ◄─────────────────────────── │   API REST · puerto 8080 │
└──────────────────────┘        sesión (cookie)       └────────────┬─────────────┘
                                                                    │ JPA / Hibernate
                                                                    ▼
                                                          ┌──────────────────┐
                                                          │   PostgreSQL 15  │
                                                          │   (Docker)       │
                                                          └──────────────────┘
```

- **React** renderiza toda la interfaz en el navegador.
- **Spring Boot** expone únicamente endpoints REST (`/api/*`) que devuelven JSON.
- La autenticación usa **sesión HTTP + cookies** (Spring Security), compartida entre login y llamadas del SPA.
- En desarrollo, Vite hace **proxy** de `/api` y `/export` hacia el backend (sin CORS).

---

## 🛠️ Stack Tecnológico

### Backend
- **Java 21** · **Spring Boot 4**
- **Spring Web** (API REST) · **Spring Security** (auth, roles, BCrypt)
- **Spring Data JPA** / Hibernate
- **PostgreSQL 15**
- **Apache POI** (exportación a Excel `.xlsx`)
- **Maven**

### Frontend
- **React 19** · **Vite 6**
- **React Router 7** (navegación SPA)
- **Bootstrap 5** · **Font Awesome 6** (estilos e iconos)
- **Chart.js 4** + **react-chartjs-2** (gráficas del dashboard)

---

## 📦 Instalación y ejecución

### Prerequisitos
- Java 21+
- Maven 3.9+ (o el wrapper `./mvnw` incluido)
- Node.js 18+ y npm
- Docker (para PostgreSQL) — o una instancia local de PostgreSQL 15

### 1. Clonar el repositorio
```bash
git clone https://github.com/swiftdeskk/stg-inventory-control.git
cd stg-inventory-control
```

### 2. Levantar la base de datos (Docker)
```bash
docker-compose up -d
```
Esto crea PostgreSQL con la base `techstore_db` (usuario `admin_techstore` / `password123`).
La configuración vive en [`src/main/resources/application.properties`](src/main/resources/application.properties).

### 3. Levantar el backend (API REST — puerto 8080)
```bash
./mvnw spring-boot:run
```
Al primer arranque se crean los roles y el usuario administrador por defecto.

### 4. Levantar el frontend (React — puerto 5173)
```bash
cd frontend
npm install
npm run dev
```

### 5. Abrir la aplicación
```
http://localhost:5173
```

---

## 👤 Usuario por defecto

Al iniciar el backend por primera vez se crea automáticamente:

| Usuario | Contraseña | Rol   |
|---------|------------|-------|
| `admin` | `123456`   | ADMIN |

Los usuarios **Almacenero** y **Vendedor** se crean desde el módulo *Usuarios* con la cuenta de administrador.

---

## 🔌 API REST (resumen)

| Recurso        | Endpoints principales                                                        | Acceso                          |
|----------------|------------------------------------------------------------------------------|---------------------------------|
| Autenticación  | `POST /api/auth/login` · `POST /api/auth/logout` · `GET /api/auth/me`        | Público / autenticado           |
| Dashboard      | `GET /api/dashboard` · `GET /api/dashboard/stock-bajo[/count]`               | Autenticado                     |
| Categorías     | `GET/POST/PUT/DELETE /api/categorias` · `POST /api/categorias/{id}/estado`   | ADMIN, ALMACENERO               |
| Marcas         | `GET/POST/PUT/DELETE /api/marcas` · `POST /api/marcas/{id}/estado`           | ADMIN, ALMACENERO               |
| Productos      | `GET /api/productos[/activos]` · `POST/PUT/DELETE` · `GET /validar-sku`      | Lectura: autenticado · Escritura: ADMIN, ALMACENERO |
| Entradas       | `GET/POST /api/entradas`                                                     | ADMIN, ALMACENERO               |
| Salidas        | `GET/POST /api/salidas`                                                      | ADMIN, ALMACENERO, VENDEDOR     |
| Movimientos    | `GET /api/movimientos`                                                       | Autenticado                     |
| Usuarios       | `GET/POST/PUT /api/usuarios` · `POST /api/usuarios/{id}/bloqueo`             | ADMIN                           |
| Roles          | `GET /api/roles[/activos]` · `POST/PUT`                                      | ADMIN                           |
| Exportación    | `GET /export/productos.xlsx` · `GET /export/movimientos.xlsx`               | Autenticado                     |

Respuestas de error uniformes en JSON: `{ "mensaje": "..." }` con el código HTTP correspondiente (400/401/403/500).

---

## 📂 Estructura del proyecto

```
stg-inventory-control/
├── docker-compose.yml              # PostgreSQL
├── pom.xml                         # Backend (Maven)
├── src/main/java/com/techstore/tech_store_project/
│   ├── controller/
│   │   ├── api/                    # @RestController — endpoints /api/* (JSON)
│   │   └── ExportController.java   # Exportación a Excel (.xlsx)
│   ├── model/                      # Entidades JPA
│   ├── repository/                # Repositorios Spring Data
│   ├── service/                    # Lógica de negocio y listeners de login
│   └── config/                     # SecurityConfig, DataInitializer, manejo de errores
├── src/main/resources/
│   └── application.properties      # Configuración de BD y JPA
└── frontend/                       # SPA React (Vite)
    ├── package.json
    ├── vite.config.js              # Proxy /api y /export → :8080
    └── src/
        ├── api/                    # Cliente HTTP central
        ├── context/               # Auth y tema
        ├── components/            # Layout, Navbar, Sidebar, Modal, etc.
        └── pages/                 # Login, Dashboard, Productos, Categorías…
```

---

## 🔑 Características destacadas

### Seguridad
- Contraseñas cifradas con **BCrypt**
- **Bloqueo de cuenta** tras 3 intentos fallidos
- Control de acceso por **roles** (ADMIN / ALMACENERO / VENDEDOR)
- API sin estado de vistas: respuestas **401/403 en JSON**

### Kardex (movimientos)
- Registro **inalterable** de entradas y salidas
- Trazabilidad: fecha, hora, usuario, producto y cantidad
- Validación de stock disponible en las salidas
- Consulta e historial con filtros

### Dashboard
- Totales de productos, categorías, marcas, entradas y salidas
- Valor total del inventario
- Gráfica de productos por categoría y movimientos por mes
- **Alertas de stock bajo** en tiempo real

---

## 👨‍💻 Autores

- Quispe Sánchez Juan André
- Mauricio Lopez Sebastian Alessandro
- Salazar Bustamante Angelo Gianpiero
- Cerna Martinez Arian
- Sullcapuma Bustamante Jaren John

---

## 📄 Licencia

Proyecto académico — UTP 2026

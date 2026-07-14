# STG Inventory Control System

Web-based inventory management and control system for the company STG Technology & Logistics S.A.C.

Decoupled architecture: React SPA (frontend) + Spring Boot REST API (backend) on top of PostgreSQL.

---

## Description

Application that streamlines inventory control for a tech store, providing full traceability of incoming and outgoing merchandise, an unalterable Kardex log for auditing, real-time stock accuracy, automatic restocking alerts for low stock, and role-based user management (Administrator, Warehouse staff, Salesperson).

---

## Architecture

```
┌─────────────────────┐ /api/* (JSON) ┌────────────────────────┐
│ Frontend (React) │ ───────────────────────► │ Backend (Spring Boot) │
│ Vite · port 5173 │ ◄─────────────────────── │ REST API · port 8080 │
└─────────────────────┘ session (cookie) └──────────┬───────────┘
 │ JPA / Hibernate
 ▼
 ┌────────────────┐
 │ PostgreSQL 15 │
 │ (Docker) │
 └────────────────┘
```

React renders the entire UI in the browser. Spring Boot only exposes REST endpoints (`/api/*`) that return JSON. Authentication uses an HTTP session with cookies (Spring Security), shared between login and SPA calls. In development, Vite proxies `/api` and `/export` to the backend (no CORS needed).

---

## Tech Stack

### Backend

Java 21, Spring Boot 4, Spring Web for the REST API, Spring Security for auth/roles/BCrypt, Spring Data JPA with Hibernate, PostgreSQL 15, Apache POI for Excel (.xlsx) export, and Maven.

### Frontend

React 19, Vite 6, React Router 7 for SPA navigation, Bootstrap 5 and Font Awesome 6 for styling and icons, and Chart.js 4 with react-chartjs-2 for the dashboard charts.

---

## Installation and setup

### Prerequisites

Java 21+, Maven 3.9+ (or the included `./mvnw` wrapper), Node.js 18+ with npm, and Docker for PostgreSQL (or a local PostgreSQL 15 instance).

### 1. Clone the repository

```bash
git clone https://github.com/swiftdeskk/stg-inventory-control.git
cd stg-inventory-control
```

### 2. Start the database (Docker)

```bash
docker-compose up -d
```

This creates PostgreSQL with the `techstore_db` database (user `admin_techstore` / password `password123`). The configuration lives in `src/main/resources/application.properties`.

### 3. Start the backend (REST API, port 8080)

```bash
./mvnw spring-boot:run
```

On first startup, the default roles and administrator user are created automatically.

### 4. Start the frontend (React, port 5173)

```bash
cd frontend
npm install
npm run dev
```

### 5. Open the application

`http://localhost:5173`

## Default user

The first time the backend starts, a default administrator account is created automatically with username `admin` and password `123456`. Warehouse staff and Salesperson users are created from the Users module using the administrator account.

---

## REST API (overview)

Authentication endpoints (`POST /api/auth/login`, `POST /api/auth/logout`, `GET /api/auth/me`) are public or authenticated depending on the action. The Dashboard (`GET /api/dashboard`, `GET /api/dashboard/stock-bajo`) requires authentication. Categories and Brands (`/api/categorias`, `/api/marcas`) support full CRUD plus a status toggle, restricted to ADMIN and ALMACENERO. Products (`/api/productos`) allow authenticated reads and restrict writes to ADMIN and ALMACENERO. Incoming stock entries (`/api/entradas`) are restricted to ADMIN and ALMACENERO, while outgoing entries (`/api/salidas`) also allow VENDEDOR. Movements (`/api/movimientos`) are available to any authenticated user. Users and Roles endpoints are restricted to ADMIN. Excel exports are available at `/export/productos.xlsx` and `/export/movimientos.xlsx` for authenticated users.

Error responses are returned as uniform JSON (`{ "mensaje": "..." }`) with the corresponding HTTP status code (400/401/403/500).

---

## Project structure

```
stg-inventory-control/
├── docker-compose.yml       # PostgreSQL
├── pom.xml                  # Backend (Maven)
├── src/main/java/com/techstore/tech_store_project/
│   ├── controller/
│   │   ├── api/             # @RestController — /api/* endpoints (JSON)
│   │   └── ExportController.java  # Excel (.xlsx) export
│   ├── model/               # JPA entities
│   ├── repository/          # Spring Data repositories
│   ├── service/             # Business logic and login listeners
│   └── config/              # SecurityConfig, DataInitializer, error handling
├── src/main/resources/
│   └── application.properties  # DB and JPA configuration
└── frontend/                # React SPA (Vite)
    ├── package.json
    ├── vite.config.js       # Proxies /api and /export to :8080
    └── src/
        ├── api/             # Central HTTP client
        ├── context/         # Auth and theme
        ├── components/      # Layout, Navbar, Sidebar, Modal, etc.
        └── pages/           # Login, Dashboard, Products, Categories...
```

---

## Key features

### Security

Passwords are encrypted with BCrypt, accounts lock after 3 failed login attempts, access control is role-based (ADMIN / ALMACENERO / VENDEDOR), and the API is view-stateless, returning 401/403 responses in JSON.

### Kardex (movements)

Incoming and outgoing movements are recorded in an unalterable log with full traceability of date, time, user, product and quantity. Available stock is validated on every outgoing movement, and history can be queried with filters.

### Dashboard

Shows totals for products, categories, brands, incoming and outgoing movements, the total inventory value, a chart of products by category and movements by month, and real-time low-stock alerts.

---

## Authors

Quispe Sánchez Juan André, Mauricio Lopez Sebastian Alessandro, Salazar Bustamante Angelo Gianpiero, Cerna Martinez Arian, Sullcapuma Bustamante Jaren John.

## License

Academic project — UTP 2026

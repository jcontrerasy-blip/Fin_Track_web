# 💰 FinTrack

Aplicación web fullstack para la **gestión de finanzas personales**. Permite registrar ingresos y gastos, visualizar reportes mensuales y analizar el comportamiento financiero por categoría.

***

## 🖥️ Demo

> Proyecto en desarrollo local. Backend en `http://localhost:8080` · Frontend en `http://localhost:5173`

***

## 🧱 Stack Tecnológico

### Frontend
| Tecnología | Versión | Propósito |
|---|---|---|
| **React** | 18 | Librería UI |
| **Vite** | 5 | Bundler y dev server |
| **TypeScript** | 5 | Tipado estático |
| **Tailwind CSS** | 4 | Estilos utilitarios |
| **React Router DOM** | 6 | Enrutamiento SPA |
| **Axios** | Latest | Cliente HTTP |
| **TanStack React Query** | 5 | Estado del servidor y caché |
| **React Hook Form** | Latest | Manejo de formularios |
| **Zod** | Latest | Validación de esquemas |
| **Heroicons** | Latest | Iconografía |

### Backend
| Tecnología | Versión | Propósito |
|---|---|---|
| **Java** | 21 | Lenguaje de programación |
| **Spring Boot** | 3.5.13 | Framework principal |
| **Spring Security** | Latest | Autenticación y autorización |
| **Spring Data JPA** | Latest | Acceso a datos |
| **JJWT** | 0.12.6 | Generación y validación JWT |
| **PostgreSQL** | 14+ | Base de datos relacional |
| **SpringDoc OpenAPI** | 2.8.9 | Documentación Swagger UI |
| **Lombok** | Latest | Reducción de boilerplate |

***

## ✅ Funcionalidades

- **Autenticación JWT** — Registro, login y cambio de contraseña con tokens de 24h
- **Gestión de transacciones** — Crear, listar, editar y eliminar ingresos y gastos
- **Filtro por mes** — Visualización de transacciones por año y mes
- **11 categorías predefinidas** — Salario, Freelance, Alimentación, Transporte y más
- **Reportes mensuales** — Resumen de ingresos, gastos y balance del período
- **Desglose por categoría** — Análisis de distribución de movimientos financieros
- **Rutas protegidas** — Acceso restringido a usuarios autenticados
- **Diseño responsive** — Adaptado para desktop y móvil

***

## 📁 Estructura del Proyecto

```
fin_track_frontend/
└── src/
    ├── app/               # Router y configuración global
    ├── config/            # Variables de entorno tipadas
    ├── lib/               # Axios (instancia + interceptores JWT) y storage
    ├── types/             # Tipos globales (ApiErrorResponse, PageResponse)
    ├── utils/             # Funciones puras (formatters, errorHandler, cn)
    ├── hooks/             # Hooks compartidos (useAuth)
    ├── components/
    │   ├── ui/            # Button, Input, Badge, Spinner, Card, Modal
    │   ├── layout/        # AppLayout, Sidebar, Navbar, ProtectedRoute
    │   └── feedback/      # EmptyState, PageHeader, Alert, ErrorMessage
    └── features/
        ├── auth/          # Login, Registro, Cambio de contraseña
        ├── transactions/  # CRUD completo de transacciones
        ├── categories/    # Lista de categorías predefinidas
        ├── reports/       # Resumen mensual y desglose por categoría
        └── dashboard/     # KPIs del mes y transacciones recientes
```

***

## 🗺️ Mapa de Rutas

| Ruta | Protegida | Descripción |
|---|---|---|
| `/login` | ❌ | Inicio de sesión |
| `/register` | ❌ | Registro de usuario |
| `/dashboard` | ✅ | Panel principal con KPIs |
| `/transactions` | ✅ | Lista de transacciones por mes |
| `/transactions/new` | ✅ | Crear nueva transacción |
| `/transactions/:id/edit` | ✅ | Editar transacción existente |
| `/reports` | ✅ | Reportes mensuales y por categoría |
| `/settings` | ✅ | Perfil y cambio de contraseña |

***

## 🚀 Instalación y Configuración

### Prerrequisitos

- Node.js 18+
- Java 21
- PostgreSQL 14+

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/fintrack.git
cd fintrack
```

### 2. Configurar el Backend

```bash
cd fin_track_backend

# Crear base de datos en PostgreSQL
createdb fintrack_db

# Configurar application.yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fintrack_db
    username: tu_usuario
    password: tu_contraseña

# Ejecutar
./mvnw spring-boot:run
```

El backend estará disponible en `http://localhost:8080`
Swagger UI en `http://localhost:8080/swagger-ui.html`

### 3. Configurar el Frontend

```bash
cd fin_track_frontend

# Instalar dependencias
npm install

# Crear archivo de entorno
cp .env.example .env.local
```

Editar `.env.local`:

```env
VITE_API_BASE_URL=http://localhost:8080/api
VITE_APP_ENV=development
```

```bash
# Ejecutar
npm run dev
```

El frontend estará disponible en `http://localhost:5173`

***

## 🔐 API Endpoints Principales

### Autenticación
```
POST /api/auth/register   → Registro de usuario
POST /api/auth/login      → Login y obtención de JWT
GET  /api/users/me        → Perfil del usuario autenticado
PUT  /api/users/me/password → Cambio de contraseña
```

### Transacciones
```
GET    /api/transactions                    → Todas las transacciones
GET    /api/transactions?year=X&month=Y     → Filtrar por mes
POST   /api/transactions                    → Crear transacción
PUT    /api/transactions/{id}               → Actualizar transacción
DELETE /api/transactions/{id}               → Eliminar transacción
```

### Reportes
```
GET /api/reports/monthly?year=X&month=Y      → Resumen mensual
GET /api/reports/by-category?year=X&month=Y → Desglose por categoría
```

### Categorías
```
GET /api/categories   → Lista de 11 categorías predefinidas
```

> Todos los endpoints excepto `/api/auth/*` requieren el header:
> `Authorization: Bearer <JWT_TOKEN>`

***

## 🏦 Categorías Predefinidas

| # | Nombre | Tipo |
|---|---|---|
| 1 | Salario | INCOME |
| 2 | Freelance | INCOME |
| 3 | Inversiones | INCOME |
| 4 | Bonificación | INCOME |
| 5 | Otros Ingresos | INCOME |
| 6 | Alimentación | EXPENSE |
| 7 | Transporte | EXPENSE |
| 8 | Entretenimiento | EXPENSE |
| 9 | Servicios | EXPENSE |
| 10 | Otros Gastos | EXPENSE |
| 11 | Sin Clasificar | OTHER |

***

## 🛡️ Seguridad

- Contraseñas encriptadas con **BCrypt**
- Tokens **JWT** con expiración de 24 horas
- Aislamiento de datos por usuario — cada usuario solo accede a sus propias transacciones
- Verificación de propiedad en operaciones de actualización y eliminación
- Redirección automática a `/login` ante token expirado o inválido (401)

***

## 👤 Autor

Desarrollado como proyecto personal de portafolio.

***

## 📄 Licencia

MIT
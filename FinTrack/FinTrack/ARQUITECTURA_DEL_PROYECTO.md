# 🏗️ DOCUMENTACIÓN DE ARQUITECTURA - FinTrack Backend

**Proyecto:** FinTrack - API REST para Gestor de Finanzas Personales  
**Versión:** 0.1.0  
**Java:** 21 | **Spring Boot:** 3.5.13 | **Base de Datos:** PostgreSQL

---

## 📑 TABLA DE CONTENIDOS

1. [Árbol de Paquetería](#árbol-de-paquetería)
2. [Descripción General](#descripción-general)
3. [Arquitectura del Proyecto](#arquitectura-del-proyecto)
4. [Componentes Principales](#componentes-principales)
5. [Lógica de Transacciones](#lógica-de-transacciones)
6. [Flujos de Datos](#flujos-de-datos)
7. [Stack Tecnológico](#stack-tecnológico)

---

## 📁 ÁRBOL DE PAQUETERÍA

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── FinTrack/
│   │           ├── auth/
│   │           │   ├── AuthController.java
│   │           │   ├── AuthService.java
│   │           │   └── dto/
│   │           │       ├── AuthResponseDTO.java
│   │           │       ├── LoginRequestDTO.java
│   │           │       └── RegisterRequestDTO.java
│   │           │
│   │           ├── category/
│   │           │   ├── Category.java              (JPA Entity)
│   │           │   ├── CategoryController.java
│   │           │   ├── CategoryRepository.java
│   │           │   ├── CategoryService.java
│   │           │   ├── CategoryType.java          (Enum)
│   │           │   └── dto/
│   │           │       └── CategoryResponseDTO.java
│   │           │
│   │           ├── config/
│   │           │   ├── ApplicationConfig.java     (Beans de autenticación)
│   │           │   ├── JwtConfig.java
│   │           │   ├── OpenApiConfig.java         (Swagger)
│   │           │   └── SecurityConfig.java        (Spring Security)
│   │           │
│   │           ├── exception/
│   │           │   ├── ApiError.java              (Response model)
│   │           │   ├── BusinessException.java
│   │           │   ├── GlobalExceptionHandler.java
│   │           │   ├── ResourceNotFoundException.java
│   │           │   └── UnauthorizedException.java
│   │           │
│   │           ├── report/
│   │           │   ├── ReportController.java
│   │           │   ├── ReportService.java
│   │           │   └── dto/
│   │           │       ├── CategorySummaryDTO.java
│   │           │       └── MonthlySummaryDTO.java
│   │           │
│   │           ├── security/
│   │           │   ├── JwtAuthenticationFilter.java
│   │           │   ├── JwtService.java            (Token generation/validation)
│   │           │   └── UserDetailsServiceImpl.java
│   │           │
│   │           ├── transaction/              ⭐ LÓGICA PRINCIPAL
│   │           │   ├── Transaction.java          (JPA Entity)
│   │           │   ├── TransactionController.java
│   │           │   ├── TransactionRepository.java
│   │           │   ├── TransactionService.java   (Business logic)
│   │           │   ├── TransactionType.java      (Enum)
│   │           │   └── dto/
│   │           │       ├── TransactionRequestDTO.java
│   │           │       └── TransactionResponseDTO.java
│   │           │
│   │           ├── user/
│   │           │   ├── User.java                 (JPA Entity + UserDetails)
│   │           │   ├── UserController.java
│   │           │   ├── UserRepository.java
│   │           │   ├── UserService.java
│   │           │   └── dto/
│   │           │       ├── ChangePasswordDTO.java
│   │           │       └── UserResponseDTO.java
│   │           │
│   │           └── FinTrackApplication.java      (Entry point)
│   │
│   └── resources/
│       ├── application.yaml        (Configuración principal)
│       ├── application-dev.properties
│       ├── application-prod.properties
│       └── db/
│           └── data.sql            (Seed de categorías)
│
├── test/
│   └── java/
│       └── com/
│           └── FinTrack/
│               ├── FinTrackApplicationTests.java
│               ├── auth/
│               │   └── AuthServiceTest.java
│               ├── integration/
│               │   └── AuthenticationTransactionFlowTest.java
│               └── transaction/
│                   └── TransactionServiceTest.java
│
└── pom.xml                         (Dependencias Maven)
```

---

## 📋 DESCRIPCIÓN GENERAL

FinTrack es una **API REST basada en Spring Boot** que implementa un gestor de finanzas personales con:

- ✅ **Autenticación JWT** segura
- ✅ **Gestión de transacciones** (INCOME/EXPENSE)
- ✅ **Categorización** de gastos
- ✅ **Reportes mensuales** y análisis
- ✅ **Aislamiento de datos** por usuario
- ✅ **Validaciones robustas** en múltiples capas

---

## 🏛️ ARQUITECTURA DEL PROYECTO

### Patrón Arquitectónico: **LAYERED (Por Capas)**

```
┌─────────────────────────────────────────────────────────────┐
│                      CLIENTE (Frontend/Mobile)              │
└────────────────────────┬────────────────────────────────────┘
                         │
                    HTTP REST API
                         │
┌────────────────────────▼────────────────────────────────────┐
│              PRESENTATION LAYER (REST Controllers)          │
│  • AuthController    • TransactionController                │
│  • UserController    • CategoryController                   │
│  • ReportController                                         │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│           BUSINESS LOGIC LAYER (Services)                   │
│  • AuthService         • TransactionService ⭐              │
│  • UserService         • CategoryService                    │
│  • ReportService                                            │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│              DATA ACCESS LAYER (Repositories)               │
│  • UserRepository      • TransactionRepository ⭐           │
│  • CategoryRepository                                       │
└────────────────────────┬────────────────────────────────────┘
                         │
┌────────────────────────▼────────────────────────────────────┐
│                  DATABASE (PostgreSQL)                      │
│  Tables: users, transactions, categories                    │
└─────────────────────────────────────────────────────────────┘
```

### Capas del Proyecto

| Capa | Responsabilidad | Componentes |
|------|-----------------|-------------|
| **Controllers** | Recibir requests HTTP, validar entrada, devolver respuestas | `*Controller.java` |
| **Services** | Lógica de negocio, validaciones, orquestación | `*Service.java` |
| **Repositories** | Acceso a datos, queries SQL | `*Repository.java` |
| **Entities** | Modelos de base de datos | `*.java` (con @Entity) |
| **DTOs** | Transferencia de datos entre capas | `*DTO.java` |
| **Config** | Configuración de seguridad, JWT, etc | `*Config.java` |
| **Security** | Autenticación y autorización | `JwtService`, `JwtAuthenticationFilter` |
| **Exception** | Manejo centralizado de errores | `GlobalExceptionHandler` |

---

## 🔑 COMPONENTES PRINCIPALES

### 1. AUTENTICACIÓN Y SEGURIDAD

```
┌─────────────────────────────────────────────────────────┐
│ COMPONENTES DE SEGURIDAD                                │
├─────────────────────────────────────────────────────────┤
│                                                         │
│ ApplicationConfig.java                                  │
│  ├─ UserDetailsService (busca Users en BD)             │
│  ├─ PasswordEncoder (BCryptPasswordEncoder)            │
│  ├─ AuthenticationProvider (DaoAuthenticationProvider) │
│  └─ AuthenticationManager                              │
│                                                         │
│ SecurityConfig.java                                     │
│  ├─ SecurityFilterChain                                │
│  ├─ CORS Configuration                                 │
│  ├─ Rutas públicas vs protegidas                       │
│  └─ SessionCreationPolicy.STATELESS                    │
│                                                         │
│ JwtService.java                                         │
│  ├─ generateToken(UserDetails) → JWT string           │
│  ├─ isTokenValid(token, userDetails) → boolean        │
│  ├─ extractUsername(token) → email                     │
│  └─ Manejo de claims y firma                           │
│                                                         │
│ JwtAuthenticationFilter.java                            │
│  ├─ Extrae header "Authorization: Bearer <token>"     │
│  ├─ Decodifica y valida JWT                            │
│  ├─ Carga User en SecurityContext                      │
│  └─ Propaga al siguiente filtro                        │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

### 2. ENTIDADES JPA

```
┌─────────────────────────────────────────────────────────┐
│ USER                                                    │
├─────────────────────────────────────────────────────────┤
│ id (PK)                                                 │
│ email (UNIQUE)                                          │
│ password (BCrypt hash)                                  │
│ fullName                                                │
│ createdAt (TIMESTAMP)                                   │
│ updatedAt (TIMESTAMP)                                   │
│ Implements: UserDetails                                 │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│ CATEGORY                                                │
├─────────────────────────────────────────────────────────┤
│ id (PK)                                                 │
│ name (UNIQUE)                                           │
│ type (INCOME, EXPENSE, OTHER)                          │
│ icon (emoji)                                            │
│ description                                             │
│ Pre-cargadas: 11 categorías                             │
└─────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────┐
│ TRANSACTION                           ⭐ PRINCIPAL       │
├─────────────────────────────────────────────────────────┤
│ id (PK)                                                 │
│ amount (NUMERIC 15,2)                                   │
│ description (VARCHAR 255)                               │
│ type (INCOME, EXPENSE)                                  │
│ date (DATE, no futura)                                  │
│ user_id (FK → User)                                     │
│ category_id (FK → Category)                             │
│ createdAt (TIMESTAMP)                                   │
│ updatedAt (TIMESTAMP)                                   │
│ Índices: user_id, date                                  │
└─────────────────────────────────────────────────────────┘
```

---

## ⭐ LÓGICA DE TRANSACCIONES

### Clases Involucradas

| Clase | Responsabilidad |
|-------|-----------------|
| **TransactionController** | Recibe requests HTTP del cliente |
| **TransactionService** | Valida reglas de negocio, orquesta operaciones |
| **TransactionRepository** | Queries SQL especializadas |
| **Transaction** | Modelo JPA de datos |
| **TransactionRequestDTO** | Validación de input (anotaciones) |
| **TransactionResponseDTO** | Mapeo a respuesta JSON |

### Flujo de Creación de Transacción

```
CLIENT REQUEST: POST /api/transactions
  │
  ├─ Header: Authorization: Bearer <JWT>
  ├─ Body: {amount, description, type, date, categoryId}
  │
  └──▶ TransactionController.create()
      │
      ├─ @AuthenticationPrincipal User currentUser
      │  (Extrae User del SecurityContext automáticamente)
      │
      └──▶ TransactionService.createTransaction(currentUser, dto)
          │
          ├─ Step 1: validateRules(dto)
          │  ├─ if (date.isAfter(today)) → BusinessException
          │  └─ if (amount ≤ 0) → BusinessException
          │
          ├─ Step 2: Validaciones de anotaciones @Valid
          │  ├─ @NotNull, @DecimalMin, @Digits, etc
          │  └─ Si alguna falla → MethodArgumentNotValidException
          │
          ├─ Step 3: findCategory(categoryId)
          │  └─ Si no existe → ResourceNotFoundException
          │
          ├─ Step 4: Crear entity Transaction
          │  ├─ amount = dto.amount
          │  ├─ description = dto.description.trim()
          │  ├─ type = dto.type
          │  ├─ date = dto.date
          │  ├─ user = currentUser (👈 USUARIO AUTENTICADO)
          │  └─ category = found category
          │
          ├─ Step 5: @Transactional transactionRepository.save()
          │  └─ INSERT INTO transactions(...)
          │
          ├─ Step 6: @PrePersist Hook
          │  ├─ createdAt = NOW()
          │  └─ updatedAt = NOW()
          │
          └──▶ return mapToDTO(transaction)
              │
              └──▶ 201 CREATED
                  Response: TransactionResponseDTO {...}
```

### Operaciones CRUD de Transacciones

#### CREATE - Crear Transacción
```java
// TransactionService.createTransaction(User user, TransactionRequestDTO dto)
// • Valida rules
// • Crea entidad con user_id = user.id ✅
// • Persist con @Transactional
// • Response: 201 Created
```

#### READ - Listar Transacciones
```java
// TransactionService.getTransactionsByMonth(User user, Integer year, Integer month)
// • SELECT * FROM transactions WHERE user_id = user.id
// • Aislamiento: Solo ve sus transacciones ✅
// • Response: 200 OK [...]
```

#### UPDATE - Actualizar Transacción
```java
// TransactionService.updateTransaction(User user, Long id, TransactionRequestDTO dto)
// • ownershipCheck(id, user.id) ← Verifica que sea propietario
// •   if (transaction.user_id != user.id) → 403 Forbidden ✅
// • Actualiza campos
// • @PreUpdate: updatedAt = NOW()
// • Response: 200 OK
```

#### DELETE - Eliminar Transacción
```java
// TransactionService.deleteTransaction(User user, Long id)
// • ownershipCheck(id, user.id) ← Verifica que sea propietario
// •   if (transaction.user_id != user.id) → 403 Forbidden ✅
// • DELETE FROM transactions WHERE id = id
// • Response: 204 No Content
```

### Validaciones en Transacciones

```
┌──────────────────────────────────────────────────┐
│ VALIDACIONES - 3 CAPAS                           │
├──────────────────────────────────────────────────┤
│                                                  │
│ CAPA 1: ANOTACIONES (@Valid en DTO)             │
│  @NotNull(amount, type, date, categoryId)        │
│  @DecimalMin("0.01")                             │
│  @Digits(13, 2)                                  │
│  @NotBlank(description)                          │
│  @Size(1, 255)                                   │
│  @PastOrPresent(date)                            │
│  @JsonFormat(pattern = "yyyy-MM-dd")            │
│                                                  │
│ CAPA 2: LÓGICA DE NEGOCIO (Service)             │
│  validateRules():                                │
│    if (date.isAfter(LocalDate.now()))           │
│      → BusinessException("fecha futura")        │
│    if (amount.signum() <= 0)                    │
│      → BusinessException("monto <= 0")          │
│                                                  │
│ CAPA 3: BASE DE DATOS (Constraints)             │
│  CREATE TABLE transactions (                     │
│    amount NUMERIC(15,2) NOT NULL,               │
│    date DATE NOT NULL,                          │
│    user_id BIGINT NOT NULL REFERENCES users,    │
│    category_id BIGINT NOT NULL REFERENCES ...   │
│  );                                              │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## 🔄 FLUJOS DE DATOS

### Flujo 1: Registro y Login

```
┌─────────────────┐
│   CLIENTE       │
│                 │
│ 1. Registrarse  │
│ 2. Login        │
│ 3. Obtener JWT  │
└────────┬────────┘
         │
         ├─▶ POST /api/auth/register
         │   └─ AuthService.register(dto)
         │      ├─ Validar email único
         │      ├─ BCrypt(password)
         │      ├─ Save User
         │      └─ Generate JWT Token
         │      └─ Return {token, email, name}
         │
         ├─▶ POST /api/auth/login
         │   └─ AuthService.login(dto)
         │      ├─ AuthenticationManager.authenticate()
         │      ├─ Find User by email
         │      ├─ Generate JWT Token
         │      └─ Return {token, email, name}
         │
         └─▶ Store JWT en cliente (localStorage, etc)
```

### Flujo 2: Petición Protegida (Transacción)

```
CLIENTE
  │
  ├─▶ GET /api/transactions
  │   Header: Authorization: Bearer <JWT>
  │
  └─▶ SecurityFilterChain
      │
      ├─ ¿Ruta pública? NO
      └─ Requiere autenticación
         │
         └─▶ JwtAuthenticationFilter
             │
             ├─ Extract Bearer token
             ├─ JwtService.extractUsername(token) → email
             ├─ UserDetailsService.loadUserByUsername(email) → User
             ├─ JwtService.isTokenValid(token, user)
             ├─ Create UsernamePasswordAuthenticationToken
             └─ SecurityContextHolder.setAuthentication()
                │
                └─▶ @AuthenticationPrincipal extracts User
                    │
                    └─▶ TransactionController.getAll(currentUser)
                        │
                        └─▶ TransactionService.getAll(currentUser)
                            │
                            └─▶ Query: WHERE user_id = currentUser.id
                                │
                                └─▶ 200 OK [transacciones del usuario]
```

### Flujo 3: Mapeo DTO en Transacción

```
REQUEST JSON
  │
  ├─▶ @JsonFormat(pattern = "yyyy-MM-dd") 
  │   Deserializa "2024-06-03" → LocalDate
  │
  ├─▶ @Valid valida anotaciones
  │   ├─ @NotNull
  │   ├─ @DecimalMin
  │   └─ etc...
  │
  ├─▶ TransactionRequestDTO object creado ✅
  │   │
  │   └─▶ TransactionService.createTransaction(user, dto)
  │       │
  │       └─▶ mapToDTO(transaction) para response
  │           │
  │           ├─ Transaction entity
  │           ├─ @JsonFormat(pattern = "yyyy-MM-dd")
  │           └─ TransactionResponseDTO
  │
  └─▶ RESPONSE JSON: {"id": 1, "date": "2024-06-03", ...}
```

---

## 📚 CLASES PRINCIPALES POR MÓDULO

### MÓDULO: AUTH (Autenticación)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **AuthController** | REST | `/api/auth/register`, `/api/auth/login` |
| **AuthService** | Service | Lógica de registro, login, JWT generation |
| **RegisterRequestDTO** | DTO | Validación de input registro |
| **LoginRequestDTO** | DTO | Validación de input login |
| **AuthResponseDTO** | DTO | Response con token |

**Endpoints:**
- `POST /api/auth/register` → 201 Created
- `POST /api/auth/login` → 200 OK

---

### MÓDULO: TRANSACTION ⭐ (Transacciones)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **Transaction** | Entity | Modelo JPA, @Table("transactions") |
| **TransactionType** | Enum | INCOME, EXPENSE |
| **TransactionController** | REST | CRUD endpoints |
| **TransactionService** | Service | Validaciones, CRUD logic, ownershipCheck |
| **TransactionRepository** | Repository | Queries: findByUserId, findByMonth, sum* |
| **TransactionRequestDTO** | DTO | Input validation con @Valid |
| **TransactionResponseDTO** | DTO | JSON response |

**Endpoints:**
- `POST /api/transactions` → 201 Created
- `GET /api/transactions` → 200 OK
- `GET /api/transactions?year=2024&month=6` → 200 OK
- `PUT /api/transactions/{id}` → 200 OK
- `DELETE /api/transactions/{id}` → 204 No Content

**Queries Importantes:**
```java
// TransactionRepository
findByUserIdOrderByDateDesc(Long userId)
findByUserAndMonth(Long userId, int year, int month)
sumByUserMonthAndType(Long userId, TransactionType type, int y, int m)
sumExpensesByCategoryAndMonth(Long userId, int y, int m)
```

---

### MÓDULO: USER (Usuarios)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **User** | Entity | Modelo JPA, Implements UserDetails |
| **UserController** | REST | `/api/users/me`, `/api/users/me/password` |
| **UserService** | Service | Perfil, cambio de contraseña |
| **UserRepository** | Repository | findByEmail, existsByEmail |
| **UserResponseDTO** | DTO | Response perfil |
| **ChangePasswordDTO** | DTO | Change password validation |

**Endpoints:**
- `GET /api/users/me` → 200 OK
- `PUT /api/users/me/password` → 204 No Content

---

### MÓDULO: CATEGORY (Categorías)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **Category** | Entity | Modelo JPA |
| **CategoryType** | Enum | INCOME, EXPENSE, OTHER |
| **CategoryController** | REST | GET categorías |
| **CategoryService** | Service | Listados |
| **CategoryRepository** | Repository | findByType |
| **CategoryResponseDTO** | DTO | Response categoría |

**Endpoints:**
- `GET /api/categories` → 200 OK
- `GET /api/categories?type=EXPENSE` → 200 OK

**Categorías Pre-cargadas (db/data.sql):**
11 categorías: Alimentos, Salario, Transporte, etc.

---

### MÓDULO: REPORT (Reportes)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **ReportController** | REST | `/api/reports/*` |
| **ReportService** | Service | Cálculos de ingresos, gastos, balance |
| **MonthlySummaryDTO** | DTO | year, month, totalIncome, totalExpense, balance |
| **CategorySummaryDTO** | DTO | categoryId, name, icon, total |

**Endpoints:**
- `GET /api/reports/monthly?year=2024&month=6` → 200 OK
- `GET /api/reports/by-category?year=2024&month=6` → 200 OK

---

### MÓDULO: SECURITY (Seguridad)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **JwtService** | Service | Generate, validate, extract claims from JWT |
| **JwtAuthenticationFilter** | Filter | Intercept requests, validate JWT, set SecurityContext |
| **UserDetailsServiceImpl** | Service | Load user from DB by email |

**Tokens:**
- Algoritmo: HS256 (HMAC-SHA256)
- Expiration: 24 horas (86400000 ms)
- Secret: Configurable en `application.yaml`

---

### MÓDULO: CONFIG (Configuración)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **ApplicationConfig** | Config | Beans: UserDetailsService, PasswordEncoder, AuthenticationProvider |
| **SecurityConfig** | Config | SecurityFilterChain, CORS, rutas públicas |
| **OpenApiConfig** | Config | Swagger/OpenAPI configuration |
| **JwtConfig** | Config | (Vacío, puede expandirse) |

---

### MÓDULO: EXCEPTION (Manejo de Errores)

| Clase | Tipo | Responsabilidad |
|-------|------|-----------------|
| **GlobalExceptionHandler** | ControllerAdvice | Centraliza manejo de excepciones |
| **ApiError** | Model | Estructura de error en respuesta |
| **BusinessException** | Exception | Errores de lógica de negocio (400) |
| **ResourceNotFoundException** | Exception | Recurso no encontrado (404) |
| **UnauthorizedException** | Exception | Sin permisos (403) |

---

## 🔌 STACK TECNOLÓGICO

### Framework & Core
- **Spring Boot 3.5.13** - Framework web
- **Spring Security 6.x** - Autenticación y autorización
- **Spring Data JPA** - Persistencia
- **Hibernate** - ORM

### Authentication & JWT
- **JJWT 0.12.6** - JSON Web Token
- **BCrypt** - Password encoding

### Database
- **PostgreSQL** - Relational DB
- **Flyway** (opcional) - DB migrations
- **HikariCP** - Connection pooling

### API & Documentation
- **Spring MVC** - REST API
- **SpringDoc OpenAPI 2.8.9** - Swagger UI
- **Jackson** - JSON serialization

### Validation & Utils
- **Jakarta Bean Validation** - Validations (@Valid, @NotNull, etc)
- **Lombok** - Reduce boilerplate

### Testing
- **JUnit 5** - Testing framework
- **Mockito** - Mocking
- **Spring Security Test** - Security testing

### Build
- **Maven 3.9+** - Build tool
- **Java 21** - Language version

---

## 📊 RELACIONES ENTRE ENTIDADES

```
User (1) ──────→ (N) Transaction
  │                    │
  │                    └──→ (M) Category
  │
  └──────────────→ Category (1:M)

Transaction (N) ──→ (1) Category
  │
  └──→ (1) User
```

**En SQL:**
```sql
-- User
CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  email VARCHAR(150) UNIQUE NOT NULL,
  password TEXT NOT NULL,
  ...
);

-- Category
CREATE TABLE categories (
  id BIGINT PRIMARY KEY,
  name VARCHAR(50) UNIQUE NOT NULL,
  ...
);

-- Transaction (Join entre User y Category)
CREATE TABLE transactions (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  category_id BIGINT NOT NULL REFERENCES categories(id),
  ...
);
```

---

## 🔐 SEGURIDAD Y AISLAMIENTO

### Flujo de Autenticación

```
1. Register/Login → JWT Token generado
2. Token contiene: email (subject), iat, exp
3. Se firma con SecretKey (HMAC-SHA256)
4. Cliente almacena token
5. En cada request, envía: Authorization: Bearer <token>
6. JwtAuthenticationFilter valida y extrae User
7. User disponible en @AuthenticationPrincipal
8. Service recibe User autenticado
9. ownershipCheck() verifica que sea propietario
```

### Aislamiento de Datos

```
// En cada endpoint protegido
@AuthenticationPrincipal User currentUser
  │
  └─▶ SELECT * FROM transactions WHERE user_id = currentUser.id
      (Solo ve sus datos)

// En actualización/eliminación
ownershipCheck(id, currentUser.id)
  └─▶ if (resource.user_id != currentUser.id) → 403 Forbidden
```

---

## 📈 FLUJO COMPLETO: USUARIO CREA TRANSACCIÓN

```
1. USUARIO SE REGISTRA
   ↓
   POST /api/auth/register
   ↓
   AuthService.register()
   ├─ Email único ✓
   ├─ Password validada ✓
   ├─ BCrypt(password) ✓
   ├─ Save User
   └─ Generate JWT ← TOKEN1

2. USUARIO OBTIENE TOKEN DE REFRESH (Login)
   ↓
   POST /api/auth/login
   ↓
   AuthService.login()
   ├─ Authenticate(email, password)
   ├─ Find User by email
   └─ Generate JWT ← TOKEN2

3. USUARIO CREA TRANSACCIÓN
   ↓
   POST /api/transactions
   Header: Authorization: Bearer TOKEN2
   Body: {amount: 150.50, date: "2024-06-03", ...}
   ↓
   JwtAuthenticationFilter
   ├─ Extract token
   ├─ Decode with SecretKey
   ├─ Load User from DB
   ├─ Set SecurityContext
   └─ currentUser = User[id=1, email="user@example.com"]
   ↓
   TransactionController.create(currentUser, dto)
   ↓
   @Valid valida anotaciones de DTO
   ├─ @NotNull ✓
   ├─ @DecimalMin ✓
   ├─ @JsonFormat("yyyy-MM-dd") ✓
   └─ etc...
   ↓
   TransactionService.createTransaction(currentUser, dto)
   ├─ validateRules(dto) ← Lógica negocio
   │  ├─ date ≤ today ✓
   │  └─ amount > 0 ✓
   │
   ├─ findCategory(categoryId)
   │  └─ Found: Alimentos
   │
   ├─ Create Transaction entity
   │  ├─ amount = 150.50
   │  ├─ date = 2024-06-03
   │  ├─ user = currentUser (user_id = 1) ✅
   │  └─ category = Alimentos
   │
   ├─ @Transactional save()
   │  ├─ @PrePersist: createdAt = NOW
   │  └─ INSERT INTO transactions...
   │
   └─ mapToDTO(transaction)
      └─ Return TransactionResponseDTO
         {id: 1, amount: 150.50, date: "2024-06-03", ...}
   ↓
   201 CREATED ← Transacción creada exitosamente

4. USUARIO LISTA SUS TRANSACCIONES
   ↓
   GET /api/transactions
   Header: Authorization: Bearer TOKEN2
   ↓
   TransactionController.getAll(currentUser)
   ↓
   TransactionService.getAllTransactions(currentUser)
   ↓
   Query: SELECT * FROM transactions WHERE user_id = 1
   ↓
   200 OK [{id: 1, ...}] ← Solo sus transacciones
```

---

## 🎯 RESUMEN EJECUTIVO

| Aspecto | Descripción |
|---------|-------------|
| **Entrada** | REST API en puerto 8080 |
| **Autenticación** | JWT con 24h expiration |
| **Base de Datos** | PostgreSQL con 3 tablas principales |
| **Transacciones** | CRUD + validaciones multicapa |
| **Aislamiento** | Por usuario (user_id en queries) |
| **Documentación** | Swagger UI en `/swagger-ui.html` |
| **Validaciones** | @Valid + reglas de negocio + BD |
| **Manejo de errores** | GlobalExceptionHandler centralizado |
| **Testing** | Unit + Integration tests |
| **Deploy** | Spring Boot embebido (Fat JAR) |

---

## 📖 REFERENCIAS RÁPIDAS

### Configuración Principal
- `application.yaml` - DB, JWT, server port
- `data.sql` - Seed de categorías

### Endpoints Principales
```
Auth:        POST   /api/auth/register, /api/auth/login
Transactions: POST/GET/PUT/DELETE /api/transactions
Users:       GET    /api/users/me
Categories:  GET    /api/categories
Reports:     GET    /api/reports/monthly, /api/reports/by-category
```

### Documentación Interactiva
```
Swagger UI: http://localhost:8080/swagger-ui.html
OpenAPI:    http://localhost:8080/v3/api-docs
```


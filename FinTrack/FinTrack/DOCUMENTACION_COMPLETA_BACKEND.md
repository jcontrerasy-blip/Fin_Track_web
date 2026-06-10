# 📚 DOCUMENTACIÓN COMPLETA - BACKEND FINTRACK

**Proyecto:** FinTrack - API REST para Gestión de Finanzas Personales  
**Versión:** 0.1.0  
**Java:** 21 | **Spring Boot:** 3.5.13 | **Base de Datos:** PostgreSQL  
**Fecha:** Junio 2024

---

## 📋 TABLA DE CONTENIDOS

1. [Resumen Ejecutivo](#resumen-ejecutivo)
2. [Stack Tecnológico](#stack-tecnológico)
3. [Arquitectura General](#arquitectura-general)
4. [Estructura del Proyecto](#estructura-del-proyecto)
5. [Módulos y Componentes](#módulos-y-componentes)
6. [Lógica de Negocio](#lógica-de-negocio)
7. [Seguridad y Autenticación](#seguridad-y-autenticación)
8. [Base de Datos](#base-de-datos)
9. [Flujos de Operación](#flujos-de-operación)
10. [Validaciones](#validaciones)
11. [Manejo de Errores](#manejo-de-errores)
12. [API Endpoints](#api-endpoints)
13. [Testing](#testing)
14. [Configuración](#configuración)
15. [Guía de Desarrollo](#guía-de-desarrollo)

---

## 1. RESUMEN EJECUTIVO

FinTrack es una **API REST moderna** desarrollada con Spring Boot 3.5.13 para la gestión integral de finanzas personales. La aplicación implementa:

✅ **Autenticación JWT** - Tokens seguros con expiración de 24 horas  
✅ **Gestión de Transacciones** - Crear, listar, actualizar y eliminar movimientos  
✅ **Sistema de Categorías** - 11 categorías predefinidas (INCOME/EXPENSE)  
✅ **Reportes Financieros** - Análisis mensual y por categoría  
✅ **Seguridad Multi-capa** - Validaciones, aislamiento de datos, control de propiedad  
✅ **Base de Datos PostgreSQL** - Persistencia robusta con índices optimizados  
✅ **Documentación OpenAPI** - Swagger UI integrado para pruebas

---

## 2. STACK TECNOLÓGICO

### Backend
| Componente | Versión | Propósito |
|-----------|---------|----------|
| **Java** | 21 | Lenguaje de programación |
| **Spring Boot** | 3.5.13 | Framework principal |
| **Spring Security** | Latest | Autenticación y autorización |
| **Spring Data JPA** | Latest | Acceso a datos |
| **Hibernate** | 6.x | ORM (Object-Relational Mapping) |
| **JJWT** | 0.12.6 | Generación y validación de JWT |
| **Lombok** | Latest | Elimina boilerplate |
| **SpringDoc OpenAPI** | 2.8.9 | Swagger UI automático |

### Base de Datos
| Componente | Versión | Propósito |
|-----------|---------|----------|
| **PostgreSQL** | 14+ | Base de datos relacional |
| **JDBC Driver** | Latest | Conectividad PostgreSQL |

### Testing
| Componente | Propósito |
|-----------|----------|
| **JUnit 5** | Framework de testing |
| **Mockito** | Mocking de dependencias |
| **Spring Boot Test** | Integración con Spring |
| **Spring Security Test** | Testing de seguridad |

---

## 3. ARQUITECTURA GENERAL

### Patrón Arquitectónico: Layered (Por Capas)

```
┌─────────────────────────────────────────────────────────┐
│                 CLIENTE (Frontend/Mobile)               │
│                   (React, Angular, etc)                 │
└────────────────────┬────────────────────────────────────┘
                     │
                HTTP REST API
        (JSON Request/Response)
                     │
┌────────────────────▼────────────────────────────────────┐
│         PRESENTATION LAYER (REST Controllers)           │
│                  (@RestController)                      │
│  • AuthController           • ReportController          │
│  • TransactionController    • UserController            │
│  • CategoryController                                   │
│                                                         │
│  Responsabilidades:                                     │
│  - Recibir requests HTTP                                │
│  - Validar entrada con @Valid                           │
│  - Delegar a Services                                   │
│  - Construir responses HTTP                             │
└────────────────────┬────────────────────────────────────┘
                     │
                    ↓
┌────────────────────────────────────────────────────────┐
│        BUSINESS LOGIC LAYER (Services)                 │
│                 (@Service)                             │
│  • AuthService               • ReportService           │
│  • TransactionService ⭐     • CategoryService         │
│  • UserService               • JwtService              │
│                                                        │
│  Responsabilidades:                                    │
│  - Lógica de negocio                                   │
│  - Validaciones de reglas                              │
│  - Orquestación de operaciones                         │
│  - @Transactional para ACID                            │
└────────────────────┬────────────────────────────────────┘
                     │
                    ↓
┌────────────────────────────────────────────────────────┐
│       DATA ACCESS LAYER (Repositories)                 │
│              (@Repository, JpaRepository)              │
│  • UserRepository                                      │
│  • TransactionRepository ⭐                            │
│  • CategoryRepository                                  │
│                                                        │
│  Responsabilidades:                                    │
│  - Queries SQL/JPQL                                    │
│  - Acceso a datos                                      │
│  - Caching implícito (JPA)                             │
└────────────────────┬────────────────────────────────────┘
                     │
                    ↓
┌────────────────────────────────────────────────────────┐
│               DATABASE LAYER                           │
│            PostgreSQL (Schema, Tables)                 │
│  • users          • transactions                       │
│  • categories                                          │
│                                                        │
│  Responsabilidades:                                    │
│  - Persistencia de datos                               │
│  - Constraints y validaciones SQL                      │
│  - Índices para optimización                           │
└────────────────────────────────────────────────────────┘
```

### Flujo de una Petición HTTP

```
1. REQUEST LLEGA
   GET /api/transactions?year=2024&month=6
   Header: Authorization: Bearer eyJhbGci...

2. SECURITY FILTER CHAIN
   ├─ ¿Es ruta pública? NO
   ├─ ¿Tiene JWT? SÍ
   └─ Valida token

3. JWT AUTHENTICATION FILTER
   ├─ Extrae token del header
   ├─ Decodifica con SecretKey
   ├─ Busca User en BD
   └─ Carga en SecurityContext

4. CONTROLLER RECIBE REQUEST
   TransactionController.getAllTransactions(currentUser, year, month)
   ├─ @AuthenticationPrincipal carga User
   ├─ Valida parámetros
   └─ Delega a Service

5. SERVICE (BUSINESS LOGIC)
   TransactionService.getAllTransactions(user)
   ├─ Valida reglas de negocio
   ├─ Consulta Repository
   └─ Mapea a DTOs

6. REPOSITORY (DATA ACCESS)
   TransactionRepository.findByUserIdOrderByDateDesc(user.id)
   ├─ Ejecuta SQL
   └─ Retorna Entities

7. RESPONSE SE CONSTRUYE
   ├─ Mapeo de Entities → DTOs
   ├─ Serialización a JSON
   ├─ Set de headers HTTP
   └─ Envío al cliente

8. CLIENTE RECIBE RESPONSE
   HTTP 200 OK
   Content-Type: application/json
   [{id: 1, amount: 150.50, ...}, ...]
```

---

## 4. ESTRUCTURA DEL PROYECTO

```
FinTrack/
│
├── 📄 pom.xml                                (Configuración Maven)
├── 📄 mvnw, mvnw.cmd                        (Maven Wrapper)
│
├── 📁 src/main/
│   │
│   ├── 📁 java/com/FinTrack/
│   │   │
│   │   ├── 🔐 FinTrackApplication.java      (Entry Point)
│   │   │   └─ @SpringBootApplication
│   │   │   └─ public static void main()
│   │   │
│   │   ├── 🔐 auth/                         (AUTENTICACIÓN)
│   │   │   ├── AuthController.java
│   │   │   │   ├─ POST /api/auth/register
│   │   │   │   └─ POST /api/auth/login
│   │   │   ├── AuthService.java
│   │   │   │   ├─ register(dto)
│   │   │   │   └─ login(dto)
│   │   │   └── dto/
│   │   │       ├── RegisterRequestDTO.java
│   │   │       ├── LoginRequestDTO.java
│   │   │       └── AuthResponseDTO.java
│   │   │
│   │   ├── 👤 user/                         (USUARIOS)
│   │   │   ├── User.java                    (Entity + UserDetails)
│   │   │   ├── UserController.java
│   │   │   │   ├─ GET /api/users/me
│   │   │   │   └─ PUT /api/users/me/password
│   │   │   ├── UserService.java
│   │   │   ├── UserRepository.java
│   │   │   └── dto/
│   │   │       ├── UserResponseDTO.java
│   │   │       └── ChangePasswordDTO.java
│   │   │
│   │   ├── 💳 transaction/                  (TRANSACCIONES - CORE ⭐)
│   │   │   ├── Transaction.java             (Entity JPA)
│   │   │   ├── TransactionType.java         (Enum: INCOME, EXPENSE)
│   │   │   ├── TransactionController.java   (REST Endpoints)
│   │   │   │   ├─ POST   /api/transactions
│   │   │   │   ├─ GET    /api/transactions?year=X&month=Y
│   │   │   │   ├─ PUT    /api/transactions/{id}
│   │   │   │   └─ DELETE /api/transactions/{id}
│   │   │   ├── TransactionService.java      (Lógica de negocio)
│   │   │   │   ├─ createTransaction()
│   │   │   │   ├─ getAllTransactions()
│   │   │   │   ├─ getTransactionsByMonth()
│   │   │   │   ├─ updateTransaction()
│   │   │   │   ├─ deleteTransaction()
│   │   │   │   └─ validateRules()
│   │   │   ├── TransactionRepository.java   (Queries especializadas)
│   │   │   │   ├─ findByUserIdOrderByDateDesc()
│   │   │   │   ├─ findByUserAndMonth()
│   │   │   │   ├─ sumByUserMonthAndType()
│   │   │   │   └─ sumExpensesByCategoryAndMonth()
│   │   │   └── dto/
│   │   │       ├── TransactionRequestDTO.java
│   │   │       └── TransactionResponseDTO.java
│   │   │
│   │   ├── 🏷️ category/                    (CATEGORÍAS)
│   │   │   ├── Category.java                (Entity)
│   │   │   ├── CategoryType.java            (Enum: INCOME, EXPENSE, OTHER)
│   │   │   ├── CategoryController.java
│   │   │   │   └─ GET /api/categories
│   │   │   ├── CategoryService.java
│   │   │   ├── CategoryRepository.java
│   │   │   └── dto/
│   │   │       └── CategoryResponseDTO.java
│   │   │
│   │   ├── 📊 report/                      (REPORTES)
│   │   │   ├── ReportController.java
│   │   │   │   ├─ GET /api/reports/monthly
│   │   │   │   └─ GET /api/reports/by-category
│   │   │   ├── ReportService.java
│   │   │   └── dto/
│   │   │       ├── MonthlySummaryDTO.java
│   │   │       └── CategorySummaryDTO.java
│   │   │
│   │   ├── 🔒 security/                    (SEGURIDAD JWT)
│   │   │   ├── JwtService.java
│   │   │   │   ├─ generateToken()
│   │   │   │   ├─ isTokenValid()
│   │   │   │   ├─ extractUsername()
│   │   │   │   └─ getSigningKey()
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └─ doFilterInternal()
│   │   │   └── UserDetailsServiceImpl.java
│   │   │       └─ loadUserByUsername()
│   │   │
│   │   ├── ⚙️ config/                      (CONFIGURACIÓN)
│   │   │   ├── SecurityConfig.java
│   │   │   │   ├─ SecurityFilterChain
│   │   │   │   ├─ CORS Configuration
│   │   │   │   └─ Authorization Rules
│   │   │   ├── ApplicationConfig.java
│   │   │   │   ├─ UserDetailsService bean
│   │   │   │   ├─ PasswordEncoder bean
│   │   │   │   ├─ AuthenticationProvider bean
│   │   │   │   └─ AuthenticationManager bean
│   │   │   ├── JwtConfig.java
│   │   │   └── OpenApiConfig.java
│   │   │       └─ Swagger UI Configuration
│   │   │
│   │   └── ⚠️ exception/                   (MANEJO DE ERRORES)
│   │       ├── GlobalExceptionHandler.java
│   │       │   └─ @ControllerAdvice
│   │       ├── ApiError.java               (Response model)
│   │       ├── BusinessException.java
│   │       ├── ResourceNotFoundException.java
│   │       └── UnauthorizedException.java
│   │
│   └── 📁 resources/
│       ├── application.yaml               (Config principal)
│       ├── application-dev.properties     (Config desarrollo)
│       ├── application-prod.properties    (Config producción)
│       └── db/
│           └── data.sql                   (Seed categorías)
│
├── 📁 src/test/
│   └── 📁 java/com/FinTrack/
│       ├── FinTrackApplicationTests.java
│       ├── auth/
│       │   └── AuthServiceTest.java
│       ├── transaction/
│       │   └── TransactionServiceTest.java
│       └── integration/
│           └── AuthenticationTransactionFlowTest.java
│
└── 📁 target/                               (Compilado - NO EDITAR)
    ├── classes/
    ├── generated-sources/
    └── test-classes/
```

---

## 5. MÓDULOS Y COMPONENTES

### 5.1 MÓDULO AUTH (Autenticación)

**Ubicación:** `com.FinTrack.auth.*`  
**Responsabilidad:** Registro de usuarios, login con JWT, generación de tokens  
**Endpoints Públicos:** ✅ NO requieren autenticación

#### AuthController
```java
POST /api/auth/register
{
  "email": "usuario@example.com",
  "password": "Password123!",
  "fullName": "Juan Pérez"
}
Response: 201 Created
{
  "token": "eyJhbGci...",
  "email": "usuario@example.com",
  "fullName": "Juan Pérez"
}
```

```java
POST /api/auth/login
{
  "email": "usuario@example.com",
  "password": "Password123!"
}
Response: 200 OK
{
  "token": "eyJhbGci...",
  "email": "usuario@example.com",
  "fullName": "Juan Pérez"
}
```

#### AuthService
- `register(RegisterRequestDTO)` - Crea nuevo usuario
  - Valida email único
  - Encripta password con BCrypt
  - Genera JWT token
  - Retorna AuthResponseDTO
  
- `login(LoginRequestDTO)` - Autentica usuario existente
  - Valida credenciales
  - Genera JWT token
  - Retorna AuthResponseDTO

---

### 5.2 MÓDULO USER (Usuarios)

**Ubicación:** `com.FinTrack.user.*`  
**Responsabilidad:** Gestión de perfiles y credenciales de usuario  
**Endpoints:** Requieren autenticación

#### User Entity
- Implementa `UserDetails` (Spring Security)
- Email único
- Password encriptado (BCrypt)
- Auditoría: createdAt, updatedAt

#### UserController
```java
GET /api/users/me
Header: Authorization: Bearer <JWT>
Response: 200 OK
{
  "id": 1,
  "email": "usuario@example.com",
  "fullName": "Juan Pérez",
  "createdAt": "2024-01-15T10:30:00"
}
```

```java
PUT /api/users/me/password
Header: Authorization: Bearer <JWT>
{
  "currentPassword": "Password123!",
  "newPassword": "NewPassword456!"
}
Response: 204 No Content
```

---

### 5.3 MÓDULO TRANSACTION (Transacciones) ⭐ CORE

**Ubicación:** `com.FinTrack.transaction.*`  
**Responsabilidad:** Gestión completa del ciclo de vida de transacciones financieras  
**Endpoints:** Requieren autenticación + verificación de propiedad

#### Transaction Entity
```java
@Entity
@Table(name = "transactions")
public class Transaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;              // 0.01 - 9999999999999.99
    
    @Column(nullable = false, length = 255)
    private String description;             // 1-255 caracteres
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;           // INCOME o EXPENSE
    
    @Column(nullable = false)
    private LocalDate date;                 // No futura
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;                      // ⭐ Propietario
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;        // Auditoria
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;        // Auditoria
}
```

#### TransactionType Enum
```java
public enum TransactionType {
    INCOME,     // Dinero que entra (Salario, Bonus)
    EXPENSE     // Dinero que sale (Compras, Servicios)
}
```

#### TransactionController Endpoints

**CREATE - Crear Transacción**
```java
POST /api/transactions
Header: Authorization: Bearer <JWT>
Content-Type: application/json

{
  "amount": 150.50,
  "description": "Compra en el supermercado",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "categoryId": 6
}

Response: 201 Created
{
  "id": 42,
  "amount": 150.50,
  "description": "Compra en el supermercado",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "createdAt": "2024-06-03T14:25:30",
  "category": {
    "id": 6,
    "name": "Alimentación",
    "type": "EXPENSE",
    "icon": "🍔",
    "description": "Comida y bebidas"
  }
}
```

**READ - Listar Transacciones**
```java
GET /api/transactions                       // Todas
GET /api/transactions?year=2024&month=6     // Filtradas por mes
Header: Authorization: Bearer <JWT>

Response: 200 OK
[
  {id: 42, amount: 150.50, ...},
  {id: 41, amount: 35.00, ...}
]
```

**UPDATE - Actualizar Transacción**
```java
PUT /api/transactions/{id}
Header: Authorization: Bearer <JWT>
{...datos actualizados...}

Response: 200 OK
{...transacción actualizada...}

Nota: Solo el propietario puede actualizar
```

**DELETE - Eliminar Transacción**
```java
DELETE /api/transactions/{id}
Header: Authorization: Bearer <JWT>

Response: 204 No Content

Nota: Solo el propietario puede eliminar
```

#### TransactionService Métodos

**createTransaction(User user, TransactionRequestDTO dto)**
- Valida reglas de negocio
- Verifica categoría existe
- Crea entity con user_id = usuario autenticado
- Persiste en BD
- Retorna DTO con response

**getAllTransactions(User user)**
- Retorna todas las transacciones del usuario
- Ordenadas por fecha descendente

**getTransactionsByMonth(User user, Integer year, Integer month)**
- Filtra transacciones por mes
- Valida que mes esté entre 1-12
- Uses nativeQuery para PostgreSQL

**updateTransaction(User user, Long id, TransactionRequestDTO dto)**
- Verifica propiedad (ownershipCheck)
- Valida reglas de negocio
- Actualiza campos
- Persiste cambios

**deleteTransaction(User user, Long id)**
- Verifica propiedad (ownershipCheck)
- Elimina de BD

#### TransactionRepository Queries Especializadas

```java
// Todas las transacciones del usuario
List<Transaction> findByUserIdOrderByDateDesc(Long userId);

// Transacciones de un mes específico
@Query(nativeQuery = true, value = """
  SELECT * FROM transactions 
  WHERE user_id = :userId
    AND EXTRACT(YEAR FROM date) = :year
    AND EXTRACT(MONTH FROM date) = :month
  ORDER BY date DESC
""")
List<Transaction> findByUserAndMonth(Long userId, int year, int month);

// Totales de ingresos/gastos por mes
@Query(nativeQuery = true, value = """
  SELECT COALESCE(SUM(amount), 0)
  FROM transactions
  WHERE user_id = :userId
    AND type = :type
    AND EXTRACT(YEAR FROM date) = :year
    AND EXTRACT(MONTH FROM date) = :month
""")
BigDecimal sumByUserMonthAndType(Long userId, String type, int year, int month);

// Breakdown de gastos por categoría
@Query(nativeQuery = true, value = """
  SELECT t.category_id, c.name, c.icon, t.type,
         COALESCE(SUM(t.amount), 0) AS total
  FROM transactions t
  INNER JOIN categories c ON t.category_id = c.id
  WHERE t.user_id = :userId
    AND EXTRACT(YEAR FROM date) = :year
    AND EXTRACT(MONTH FROM date) = :month
    AND t.type = 'EXPENSE'
  GROUP BY t.category_id, c.name, c.icon, t.type
  ORDER BY total DESC
""")
List<Object[]> sumExpensesByCategoryAndMonth(Long userId, int year, int month);
```

---

### 5.4 MÓDULO CATEGORY (Categorías)

**Ubicación:** `com.FinTrack.category.*`  
**Responsabilidad:** Gestión de categorías predefinidas para clasificar transacciones  
**Endpoints:** GET requiere autenticación

#### Category Entity
```java
@Entity
@Table(name = "categories")
public class Category {
    @Id
    private Long id;                        // ID predefinido
    
    @Column(nullable = false, unique = true)
    private String name;                    // Único
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryType type;              // INCOME, EXPENSE, OTHER
    
    @Column(nullable = false)
    private String icon;                    // Emoji (🍔, 💼, etc)
    
    @Column(length = 200)
    private String description;
}
```

#### CategoryType Enum
```java
public enum CategoryType {
    INCOME,     // Categorías para ingresos
    EXPENSE,    // Categorías para gastos
    OTHER       // Categorías misceláneas
}
```

#### 11 Categorías Predefinidas (Seed)

| ID | Nombre | Tipo | Emoji | Descripción |
|----|--------|------|-------|-------------|
| 1 | Salario | INCOME | 💼 | Ingresos por salario |
| 2 | Freelance | INCOME | 💻 | Trabajos independientes |
| 3 | Bonus | INCOME | 🎁 | Bonificaciones |
| 4 | Inversiones | INCOME | 📈 | Retorno de inversiones |
| 5 | Otros Ingresos | INCOME | ➕ | Ingresos variados |
| 6 | Alimentación | EXPENSE | 🍔 | Comida y bebidas |
| 7 | Transporte | EXPENSE | 🚗 | Gasolina, transporte |
| 8 | Servicios | EXPENSE | 🛠️ | Servicios y mantenimiento |
| 9 | Entretenimiento | EXPENSE | 🎮 | Ocio y diversión |
| 10 | Salud | EXPENSE | ⚕️ | Medicina y bienestar |
| 11 | Otros | EXPENSE | ❓ | Gastos varios |

#### CategoryController
```java
GET /api/categories
Header: Authorization: Bearer <JWT>
Response: 200 OK
[
  {id: 1, name: "Salario", type: "INCOME", icon: "💼", ...},
  {id: 6, name: "Alimentación", type: "EXPENSE", icon: "🍔", ...},
  ...
]
```

---

### 5.5 MÓDULO REPORT (Reportes)

**Ubicación:** `com.FinTrack.report.*`  
**Responsabilidad:** Generación de análisis y reportes financieros  
**Endpoints:** Requieren autenticación

#### ReportController Endpoints

**Monthly Summary**
```java
GET /api/reports/monthly?year=2024&month=6
Header: Authorization: Bearer <JWT>
Response: 200 OK
{
  "year": 2024,
  "month": 6,
  "totalIncome": 5000.00,
  "totalExpense": 2350.50,
  "balance": 2649.50
}
```

**Expenses by Category**
```java
GET /api/reports/by-category?year=2024&month=6
Header: Authorization: Bearer <JWT>
Response: 200 OK
[
  {
    "categoryName": "Alimentación",
    "categoryIcon": "🍔",
    "totalExpense": 850.00
  },
  {
    "categoryName": "Transporte",
    "categoryIcon": "🚗",
    "totalExpense": 450.00
  }
]
```

---

### 5.6 COMPONENTES DE SEGURIDAD

**Ubicación:** `com.FinTrack.security.*` y `com.FinTrack.config.*`

#### JwtService - Gestión de Tokens
```java
@Service
public class JwtService {
    
    /**
     * Genera un JWT token para un usuario
     * @return token firmado con secretKey, expira en 24 horas
     */
    public String generateToken(UserDetails userDetails)
    
    /**
     * Valida que el token es válido y corresponde al usuario
     * @return true si válido y no expirado
     */
    public boolean isTokenValid(String token, UserDetails userDetails)
    
    /**
     * Extrae el email (username) del token
     * @return email del subject
     */
    public String extractUsername(String token)
    
    /**
     * Valida expiración del token
     * @return true si está expirado
     */
    private boolean isTokenExpired(String token)
    
    /**
     * Obtiene la clave secreta para firmar
     * @return SecretKey HS256
     */
    private SecretKey getSigningKey()
}
```

**Configuración JWT:**
- Algoritmo: HS256 (HMAC-SHA256)
- Expiration: 86400000 ms (24 horas)
- Secret: Configurable en `application.yaml`

#### JwtAuthenticationFilter - Interceptor de Requests

```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    @Override
    protected void doFilterInternal(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain
    ) throws ServletException, IOException {
        
        // 1. Extrae header "Authorization"
        final String authHeader = request.getHeader("Authorization");
        
        // 2. Verifica que comience con "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // 3. Extrae token (sin "Bearer " prefix)
        final String jwt = authHeader.substring(7);
        
        // 4. Extrae email del token
        final String userEmail = jwtService.extractUsername(jwt);
        
        // 5. Busca usuario en BD
        UserDetails userDetails = userDetailsService
            .loadUserByUsername(userEmail);
        
        // 6. Valida token
        if (jwtService.isTokenValid(jwt, userDetails)) {
            // 7. Crea autenticación
            UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
            
            // 8. Establece en SecurityContext
            SecurityContextHolder.getContext()
                .setAuthentication(authToken);
        }
        
        filterChain.doFilter(request, response);
    }
}
```

#### SecurityConfig - Configuración de Seguridad

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    // Rutas públicas (sin JWT requerido)
    private static final String[] PUBLIC_URLS = {
        "/api/auth/register",
        "/api/auth/login",
        "/v3/api-docs",
        "/v3/api-docs/**",
        "/swagger-ui.html",
        "/swagger-ui/**"
    };
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())           // Stateless API
            .cors(cors -> cors.configurationSource(...))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_URLS).permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS)
            )
            .authenticationProvider(authenticationProvider)
            .addFilterBefore(jwtAuthFilter, 
                UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = 
            new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

#### ApplicationConfig - Beans de Autenticación

```java
@Configuration
public class ApplicationConfig {
    
    @Bean
    public UserDetailsService userDetailsService() {
        return email -> userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(...));
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = 
            new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService());
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }
    
    @Bean
    public AuthenticationManager authenticationManager(
        AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
```

---

### 5.7 MANEJO DE EXCEPCIONES

**Ubicación:** `com.FinTrack.exception.*`

#### Excepciones Personalizadas

**BusinessException** - Violación de reglas de negocio
```java
throw new BusinessException("La fecha no puede ser futura");
// Response: 400 Bad Request
// Body: {status: 400, message: "La fecha no puede ser futura"}
```

**ResourceNotFoundException** - Recurso no encontrado
```java
throw new ResourceNotFoundException("Transaccion", id);
// Response: 404 Not Found
// Body: {status: 404, message: "Transaccion con id 99 no encontrada"}
```

**UnauthorizedException** - Usuario no autorizado
```java
throw new UnauthorizedException();
// Response: 403 Forbidden
// Body: {status: 403, message: "No autorizado"}
```

#### GlobalExceptionHandler

```java
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    // Maneja violaciones de validación (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationException(...) {
        return ResponseEntity.badRequest()
            .body(new ApiError(400, "Validación fallida", errors));
    }
    
    // Maneja excepciones de negocio
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusinessException(...) {
        return ResponseEntity.badRequest()
            .body(new ApiError(400, ex.getMessage(), null));
    }
    
    // Maneja 404
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(...) {
        return ResponseEntity.notFound()
            .body(new ApiError(404, ex.getMessage(), null));
    }
    
    // Maneja 403
    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiError> handleUnauthorized(...) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(new ApiError(403, "No autorizado", null));
    }
}
```

---

## 6. LÓGICA DE NEGOCIO

### Validaciones en 3 Capas

```
┌─────────────────────────────────────────────────────────────┐
│ CAPA 1: BEAN VALIDATION (DTOs)                              │
├─────────────────────────────────────────────────────────────┤
│ @NotNull, @DecimalMin, @Digits, @NotBlank, @Size, etc      │
│ Se ejecuta automáticamente con @Valid                       │
│ Si falla → MethodArgumentNotValidException → 400            │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ CAPA 2: BUSINESS LOGIC (Service)                            │
├─────────────────────────────────────────────────────────────┤
│ validateRules():                                             │
│   - Fecha no puede ser futura                               │
│   - Monto debe ser > 0                                      │
│                                                             │
│ ownershipCheck():                                            │
│   - Verifica que la transacción pertenezca al usuario      │
│                                                             │
│ findCategory():                                              │
│   - Verifica que la categoría existe                        │
│                                                             │
│ Si falla → BusinessException → 400                          │
│           → ResourceNotFoundException → 404                │
│           → UnauthorizedException → 403                    │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ CAPA 3: DATABASE CONSTRAINTS                                │
├─────────────────────────────────────────────────────────────┤
│ NOT NULL constraints                                        │
│ Foreign Key constraints (user_id, category_id)             │
│ Unique constraints (email en users)                         │
│                                                             │
│ Si falla → DataIntegrityViolationException → 400            │
└─────────────────────────────────────────────────────────────┘
```

### Flujos de Operación

#### 1. CREAR TRANSACCIÓN

```
USER REQUEST
  │
  ├─ POST /api/transactions
  ├─ Header: Authorization: Bearer <JWT>
  └─ Body: {amount: 150.50, description: "...", type: "EXPENSE", date: "2024-06-03", categoryId: 6}
           │
           ▼
     VALIDATION LAYER
       ├─ @Valid (Bean Validation)
       │  ├─ @NotNull(amount) ✓
       │  ├─ @DecimalMin("0.01") ✓
       │  ├─ @Digits(13,2) ✓
       │  ├─ @NotBlank(description) ✓
       │  ├─ @Size(1,255) ✓
       │  ├─ @PastOrPresent(date) ✓
       │  └─ Si falla → 400 Bad Request
       │
       └─ Si pasa → Continúa
           │
           ▼
     AUTHENTICATION
       ├─ Extract User from JWT (currentUser)
       ├─ User está autenticado ✓
       └─ Si no → 401 Unauthorized
           │
           ▼
     SERVICE BUSINESS LOGIC
       ├─ validateRules(dto)
       │  ├─ Verifica date ≤ today ✓
       │  ├─ Verifica amount > 0 ✓
       │  └─ Si falla → BusinessException → 400
       │
       ├─ findCategory(categoryId)
       │  ├─ SELECT * FROM categories WHERE id = 6
       │  ├─ Verifica que existe ✓
       │  └─ Si no → ResourceNotFoundException → 404
       │
       └─ Procede
           │
           ▼
     ENTITY CREATION
       ├─ Transaction.builder()
       │  ├─ amount = 150.50
       │  ├─ description = "Compra en el supermercado"
       │  ├─ type = EXPENSE
       │  ├─ date = 2024-06-03
       │  ├─ user = currentUser (⭐ AISLAMIENTO)
       │  ├─ category = found category
       │  └─ @PrePersist ejecuta:
       │     ├─ createdAt = NOW()
       │     └─ updatedAt = NOW()
       │
       ▼
     PERSISTENCE
       ├─ @Transactional
       ├─ INSERT INTO transactions(...)
       ├─ Si falla → DataIntegrityViolationException → 400
       └─ Commit ✓
           │
           ▼
     RESPONSE BUILDING
       ├─ mapToDTO(transaction)
       ├─ Return TransactionResponseDTO
       └─ HTTP 201 Created
           │
           ▼
     CLIENT RECEIVES
       └─ {id: 42, amount: 150.50, description: "...", ...}
```

#### 2. ACTUALIZAR TRANSACCIÓN

```
USER REQUEST
  │
  ├─ PUT /api/transactions/{id}
  ├─ Header: Authorization: Bearer <JWT>
  └─ Body: {amount: 200.00, ...}
           │
           ▼
     SECURITY CHECK
       ├─ Verifica User autenticado ✓
       ├─ ownershipCheck(id, user.id)
       │  ├─ SELECT * FROM transactions WHERE id = 42
       │  ├─ Verifica que transactions.user_id = currentUser.id ✓
       │  └─ Si no → UnauthorizedException → 403 Forbidden
       │
       └─ Procede
           │
           ▼
     VALIDATION & UPDATE
       ├─ @Valid en DTO
       ├─ validateRules(dto)
       ├─ Actualiza campos
       ├─ @PreUpdate ejecuta:
       │  └─ updatedAt = NOW()
       ├─ transactionRepository.save(transaction)
       │
       └─ HTTP 200 OK
           │
           ▼
     CLIENT RECEIVES
       └─ {id: 42, amount: 200.00, updatedAt: "...", ...}
```

#### 3. ELIMINAR TRANSACCIÓN

```
USER REQUEST
  │
  ├─ DELETE /api/transactions/{id}
  └─ Header: Authorization: Bearer <JWT>
     │
     ▼
   SECURITY CHECK
     ├─ ownershipCheck(id, user.id) ✓
     ├─ Si no propietario → 403 Forbidden
     │
     └─ Procede
         │
         ▼
   DELETION
     ├─ transactionRepository.deleteById(id)
     ├─ DELETE FROM transactions WHERE id = 42
     │
     └─ HTTP 204 No Content
         │
         ▼
   CLIENT RECEIVES
     └─ (sin cuerpo)
```

#### 4. LISTAR TRANSACCIONES (CON AISLAMIENTO)

```
USER REQUEST
  │
  ├─ GET /api/transactions?year=2024&month=6
  └─ Header: Authorization: Bearer <JWT>
     │
     ▼
   AUTHENTICATION
     ├─ Extract User from JWT (currentUser with id=1)
     │
     └─ Procede
         │
         ▼
   REPOSITORY QUERY
     ├─ findByUserAndMonth(user.id=1, 2024, 6)
     ├─ SELECT * FROM transactions
     │  WHERE user_id = 1                ← ⭐ AISLAMIENTO
     │    AND EXTRACT(YEAR FROM date) = 2024
     │    AND EXTRACT(MONTH FROM date) = 6
     │  ORDER BY date DESC
     │
     ├─ Usuario solo ve sus datos ✓
     └─ Procede
         │
         ▼
   RESPONSE
     ├─ mapToDTO para cada transacción
     └─ HTTP 200 OK
         │
         ▼
   CLIENT RECEIVES
     └─ [{id: 42, ...}, {id: 41, ...}]
```

---

## 7. SEGURIDAD Y AUTENTICACIÓN

### Niveles de Seguridad

**Nivel 1: Autenticación (¿Quién eres?)**
- JWT Token válido
- Usuario existe en BD
- Token no expirado

**Nivel 2: Autorización (¿Puedes hacer esto?)**
- Rutas públicas vs protegidas
- Roles y permisos (en el futuro)

**Nivel 3: Propiedad (¿Te pertenece?)**
- ownershipCheck() en UPDATE/DELETE
- Solo propietario puede modificar

**Nivel 4: Encriptación**
- Password: BCrypt (no MD5)
- JWT: HS256 (HMAC-SHA256)
- SSL/TLS en producción

### Flujo de Autenticación

```
┌─────────────────────────────────────────────────────────────┐
│ STEP 1: REGISTRO                                            │
├─────────────────────────────────────────────────────────────┤
│ POST /api/auth/register                                     │
│ {email, password, fullName}                                 │
│ ├─ Valida email único (SELECT COUNT FROM users)            │
│ ├─ Valida password fuerte (8+ chars, mayús, número, símbolo│
│ ├─ Encripta password con BCrypt                             │
│ ├─ Crea User en BD                                          │
│ ├─ Genera JWT token                                         │
│ │  └─ Subject: email                                        │
│ │  └─ Issued At: NOW()                                      │
│ │  └─ Expiration: NOW() + 24h                               │
│ │  └─ Signed with SecretKey (HS256)                         │
│ └─ Response 201 Created con token                           │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ STEP 2: CLIENTE ALMACENA TOKEN                              │
├─────────────────────────────────────────────────────────────┤
│ localStorage.setItem('token', response.token)               │
│ // o sessionStorage, cookies, etc                           │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ STEP 3: CLIENTE ENVÍA TOKEN EN CADA REQUEST                │
├─────────────────────────────────────────────────────────────┤
│ GET /api/transactions                                       │
│ Header: Authorization: Bearer eyJhbGciOiJIUzI1NiI...       │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ STEP 4: JWTAUTHENTICATIONFILTER PROCESA TOKEN              │
├─────────────────────────────────────────────────────────────┤
│ ├─ Extrae "Authorization" header                           │
│ ├─ Verifica que comience con "Bearer "                     │
│ ├─ Extrae JWT (sin "Bearer " prefix)                       │
│ ├─ JwtService.extractUsername(jwt) → email                 │
│ ├─ userDetailsService.loadUserByUsername(email) → User     │
│ │  ├─ SELECT * FROM users WHERE email = ?                  │
│ │  └─ Carga todas las propiedades de User                  │
│ ├─ JwtService.isTokenValid(jwt, user)                      │
│ │  ├─ Verifica que email del token = user.email            │
│ │  ├─ Verifica que token no esté expirado                  │
│ │  └─ Return true/false                                    │
│ ├─ Si válido:                                              │
│ │  ├─ Crea UsernamePasswordAuthenticationToken              │
│ │  ├─ Establece en SecurityContextHolder                   │
│ │  └─ Request procede                                      │
│ └─ Si no válido:                                           │
│    └─ Request procede sin autenticación                    │
│       (Controller lanzará error 401)                       │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ STEP 5: CONTROLLER RECIBE USER                              │
├─────────────────────────────────────────────────────────────┤
│ @GetMapping                                                 │
│ public ResponseEntity<?> getTransactions(                   │
│     @AuthenticationPrincipal User currentUser) {            │
│   // currentUser es automáticamente inyectado               │
│   // ya contiene id, email, roles, etc                      │
│   return transactionService.getAll(currentUser);            │
│ }                                                           │
└─────────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────────┐
│ STEP 6: AISLAMIENTO DE DATOS                                │
├─────────────────────────────────────────────────────────────┤
│ transactionService.getAllTransactions(user)                 │
│ ├─ transactionRepository                                    │
│ │  .findByUserIdOrderByDateDesc(user.getId())               │
│ ├─ SELECT * FROM transactions WHERE user_id = 1             │
│ │ (Solo ve sus datos, no los de otros usuarios)             │
│ └─ Return List<Transaction>                                │
└─────────────────────────────────────────────────────────────┘
```

---

## 8. BASE DE DATOS

### Schema

```sql
-- Usuarios
CREATE TABLE users (
  id              BIGSERIAL PRIMARY KEY,
  email           VARCHAR(150) UNIQUE NOT NULL,
  password        TEXT NOT NULL,
  full_name       VARCHAR(100) NOT NULL,
  created_at      TIMESTAMP NOT NULL,
  updated_at      TIMESTAMP NOT NULL,
  
  CONSTRAINT email_lowercase CHECK (email = LOWER(email))
);

-- Categorías (Predefinidas)
CREATE TABLE categories (
  id              BIGINT PRIMARY KEY,
  name            VARCHAR(50) UNIQUE NOT NULL,
  type            VARCHAR(10) NOT NULL,
  icon            VARCHAR(10) NOT NULL,
  description     VARCHAR(200),
  
  CHECK (type IN ('INCOME', 'EXPENSE', 'OTHER'))
);

-- Transacciones
CREATE TABLE transactions (
  id              BIGSERIAL PRIMARY KEY,
  amount          NUMERIC(15,2) NOT NULL,
  description     VARCHAR(255) NOT NULL,
  type            VARCHAR(10) NOT NULL,
  date            DATE NOT NULL,
  user_id         BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  category_id     BIGINT NOT NULL REFERENCES categories(id),
  created_at      TIMESTAMP NOT NULL,
  updated_at      TIMESTAMP NOT NULL,
  
  CONSTRAINT amount_positive CHECK (amount > 0),
  CONSTRAINT type_valid CHECK (type IN ('INCOME', 'EXPENSE'))
);

-- Índices para optimización
CREATE INDEX idx_transaction_user_id ON transactions(user_id);
CREATE INDEX idx_transaction_date ON transactions(date);
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_transaction_user_date 
  ON transactions(user_id, date DESC);
```

### Relaciones

```
users (1) ────→ (N) transactions ──→ (M) categories
  │
  └─ 1 Usuario puede tener múltiples transacciones
  └─ Cada transacción pertenece a 1 usuario y 1 categoría
  └─ User.id FK en transactions.user_id
  └─ Category.id FK en transactions.category_id
```

### Características de Seguridad

- **Foreign Key Constraints:** Integridad referencial
- **CHECK Constraints:** Validación a nivel BD
- **NOT NULL:** Campos obligatorios
- **UNIQUE:** Email único por usuario
- **ON DELETE CASCADE:** Eliminar transacciones si se elimina usuario
- **Índices:** Optimización de queries

---

## 9. FLUJOS DE OPERACIÓN (Detallados)

(Ver sección 6 - Lógica de Negocio para detalles específicos)

---

## 10. VALIDACIONES

### Validaciones en Transacciones

| Campo | Validación | Capa | Tipo |
|-------|-----------|------|------|
| **amount** | @NotNull | 1 | Obligatorio |
| | @DecimalMin("0.01") | 1 | Valor mínimo |
| | @Digits(13,2) | 1 | Precisión |
| | > 0 en Service | 2 | Lógica negocio |
| **description** | @NotBlank | 1 | No vacío |
| | @Size(1,255) | 1 | Rango tamaño |
| **type** | @NotNull | 1 | Obligatorio |
| | INCOME\|EXPENSE | Enum | Valores válidos |
| **date** | @NotNull | 1 | Obligatorio |
| | @PastOrPresent | 1 | No futura |
| | ≤ today | 2 | Validación negocio |
| **categoryId** | @NotNull | 1 | Obligatorio |
| | exists in BD | 2 | Referencia válida |

### Validaciones en Registro

| Campo | Validación |
|-------|-----------|
| **email** | Único en BD, formato email |
| **password** | 8+ chars, Mayús, número, símbolo especial |
| **fullName** | 2-100 caracteres |

---

## 11. MANEJO DE ERRORES

### HTTP Status Codes

| Status | Caso | Ejemplo |
|--------|------|---------|
| **200 OK** | Éxito en GET, PUT | GET transacciones |
| **201 Created** | Recurso creado | POST nueva transacción |
| **204 No Content** | Éxito sin body | DELETE transacción |
| **400 Bad Request** | Validación falla | Amount ≤ 0, fecha futura |
| **401 Unauthorized** | Sin JWT o expirado | Authorization header falta |
| **403 Forbidden** | No es propietario | Usuario A intenta actualizar de Usuario B |
| **404 Not Found** | Recurso no existe | Transacción con id 99 |
| **409 Conflict** | Email duplicado | Registro con email existente |
| **500 Internal Error** | Error servidor | Excepción no controlada |

### Response Format

**Success (200)**
```json
{
  "id": 42,
  "amount": 150.50,
  "description": "...",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "createdAt": "2024-06-03T14:25:30",
  "category": {...}
}
```

**Error (400)**
```json
{
  "status": 400,
  "message": "El monto debe ser mayor a cero.",
  "errors": [...]
}
```

**Error (404)**
```json
{
  "status": 404,
  "message": "Transaccion con id 99 no encontrada",
  "errors": null
}
```

---

## 12. API ENDPOINTS

### Authentication

| Method | Endpoint | Auth | Descripción |
|--------|----------|------|------------|
| **POST** | `/api/auth/register` | ❌ | Registrar nuevo usuario |
| **POST** | `/api/auth/login` | ❌ | Login (obtener JWT) |

### Users

| Method | Endpoint | Auth | Descripción |
|--------|----------|------|------------|
| **GET** | `/api/users/me` | ✅ | Obtener perfil |
| **PUT** | `/api/users/me/password` | ✅ | Cambiar contraseña |

### Transactions

| Method | Endpoint | Auth | Descripción |
|--------|----------|------|------------|
| **POST** | `/api/transactions` | ✅ | Crear transacción |
| **GET** | `/api/transactions` | ✅ | Listar todas |
| **GET** | `/api/transactions?year=X&month=Y` | ✅ | Listar por mes |
| **GET** | `/api/transactions/{id}` | ✅ | Obtener por ID |
| **PUT** | `/api/transactions/{id}` | ✅ | Actualizar |
| **DELETE** | `/api/transactions/{id}` | ✅ | Eliminar |

### Categories

| Method | Endpoint | Auth | Descripción |
|--------|----------|------|------------|
| **GET** | `/api/categories` | ✅ | Listar todas |

### Reports

| Method | Endpoint | Auth | Descripción |
|--------|----------|------|------------|
| **GET** | `/api/reports/monthly?year=X&month=Y` | ✅ | Resumen mensual |
| **GET** | `/api/reports/by-category?year=X&month=Y` | ✅ | Gastos por categoría |

### Documentation

| Method | Endpoint | Auth | Descripción |
|--------|----------|------|------------|
| **GET** | `/swagger-ui.html` | ❌ | Swagger UI |
| **GET** | `/v3/api-docs` | ❌ | OpenAPI JSON |

---

## 13. TESTING

### Test Layers

#### Unit Tests
```java
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    
    @Test
    void crear_retornaDTO_cuandoDatosValidos() {
        // Arrange
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(new BigDecimal("50000"));
        dto.setDescription("Almuerzo");
        dto.setType(TransactionType.EXPENSE);
        dto.setDate(LocalDate.now());
        dto.setCategoryId(6L);
        
        // Act
        var result = transactionService.createTransaction(user, dto);
        
        // Assert
        assertThat(result.getAmount())
            .isEqualByComparingTo("50000");
    }
    
    @Test
    void crear_lanzaExcepcion_cuandoFechaEsFutura() {
        // Test que fecha futura lanza BusinessException
        TransactionRequestDTO dto = buildDto(new BigDecimal("100"),
            LocalDate.now().plusDays(1), 6L);
        
        assertThatThrownBy(() -> 
            transactionService.createTransaction(user, dto))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("futura");
    }
    
    @Test
    void eliminar_lanzaExcepcion_cuandoNoEsPropietario() {
        // Test que usuario diferente no puede eliminar
        User otro = User.builder().id(99L).build();
        
        assertThatThrownBy(() -> 
            transactionService.deleteTransaction(otro, 1L))
            .isInstanceOf(UnauthorizedException.class);
    }
}
```

#### Integration Tests
```java
@SpringBootTest
@AutoConfigureMockMvc
class AuthenticationTransactionFlowTest {
    
    @Test
    @DisplayName("Crear transacción con JWT válido")
    void testCreateTransactionWithJWT() throws Exception {
        // Arrange
        String token = obtenerTokenDeLogin();
        
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("50.00"));
        request.setDescription("Test");
        request.setType(TransactionType.INCOME);
        request.setDate(LocalDate.now());
        request.setCategoryId(1L);
        
        // Act & Assert
        mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").exists())
            .andExpect(jsonPath("$.amount").value(50.00));
    }
    
    @Test
    @DisplayName("No permite crear sin JWT")
    void testCreateTransactionWithoutJWT() throws Exception {
        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("..."))
            .andExpect(status().isForbidden());
    }
}
```

### Ejecución de Tests

```bash
# Todos los tests
mvn test

# Solo unit tests
mvn test -Dtest=**/*Test.java

# Solo integration tests
mvn test -Dtest=**/*IntegrationTest.java

# Test específico
mvn test -Dtest=TransactionServiceTest#crear_retornaDTO_cuandoDatosValidos

# Con cobertura
mvn test jacoco:report
```

---

## 14. CONFIGURACIÓN

### application.yaml

```yaml
# Application
spring:
  application:
    name: fintrack-backend
  
  # Database
  datasource:
    url: jdbc:postgresql://localhost:5432/FinTracker1
    username: Jacy1
    password: Jose123
    driver-class-name: org.postgresql.Driver
  
  # JPA/Hibernate
  jpa:
    hibernate:
      ddl-auto: update  # create, validate, update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
  
  # Jackson
  jackson:
    serialization:
      write-dates-as-timestamps: false
    deserialization:
      fail-on-unknown-properties: false
    default-property-inclusion: non_null

# JWT
jwt:
  secret: fintrack-super-secret-key-change-in-production
  expiration: 86400000  # 24 horas en ms

# Server
server:
  port: 8080

# Logging
logging:
  level:
    com.FinTrack: DEBUG
    org.springframework.security: WARN

# Swagger/OpenAPI
springdoc:
  api-docs:
    path: /v3/api-docs
  swagger-ui:
    path: /swagger-ui.html
    enabled: true
```

### Variables de Entorno

Para producción, usar variables de entorno:

```bash
# Database
DB_URL=jdbc:postgresql://prod-db:5432/fintrack_prod
DB_USERNAME=fintrack_user
DB_PASSWORD=${PROD_DB_PASSWORD}

# JWT
JWT_SECRET=${JWT_SECRET_PROD}
JWT_EXPIRATION=86400000

# Modo Hibernate
DDL_AUTO=validate
```

---

## 15. GUÍA DE DESARROLLO

### Requisitos Previos

```
✅ Java 21
✅ PostgreSQL 14+
✅ Maven 3.8+
✅ Git
✅ IDE (IntelliJ, VS Code, Eclipse)
```

### Instalación Local

```bash
# 1. Clonar repositorio
git clone https://github.com/tu-usuario/fintrack.git
cd fintrack

# 2. Crear base de datos
createdb FinTracker1
psql FinTracker1 -c "CREATE USER jacy1 WITH PASSWORD 'Jose123';"
psql FinTracker1 -c "GRANT ALL PRIVILEGES ON DATABASE FinTracker1 TO jacy1;"

# 3. Actualizar application.yaml
# Cambiar credenciales según tu setup local

# 4. Ejecutar aplicación
mvn spring-boot:run

# 5. Acceder a Swagger UI
# http://localhost:8080/swagger-ui.html
```

### Estructura de Desarrollo

```
feature/feature-name
  ├─ Controllers (cambios en endpoints)
  ├─ Services (lógica de negocio)
  ├─ Repositories (queries SQL)
  ├─ DTOs (request/response)
  ├─ Tests (unit + integration)
  └─ PR + Code Review
```

### Buenas Prácticas

✅ **Usar DTOs** - Nunca exponer entities  
✅ **Validaciones Multi-capa** - DTO + Service + BD  
✅ **@Transactional** - En operaciones que modifican datos  
✅ **Indices en BD** - Para queries frecuentes  
✅ **Logging** - INFO nivel de producción  
✅ **Manejo de excepciones** - GlobalExceptionHandler  
✅ **Tests unitarios** - Mínimo 70% cobertura  
✅ **Comentarios Javadoc** - Especialmente en Services  
✅ **CORS configurado** - Para comunicación con frontend  
✅ **JWT vencimiento** - 24 horas por defecto  

### Mejoras Futuras

🔮 **Autenticación:**
- OAuth2 / Google Sign-in
- 2FA (Two-Factor Authentication)
- Refresh Tokens

🔮 **Funcionalidades:**
- Presupuestos por categoría
- Metas de ahorro
- Exportar reportes (PDF, CSV)
- Notificaciones

🔮 **Infraestructura:**
- Dockerization
- CI/CD (GitHub Actions)
- Monitoreo (Prometheus, ELK)
- Caché (Redis)

🔮 **Performance:**
- Paginación en listados
- GraphQL
- Batch operations

---

## RESUMEN

FinTrack es una API REST **completa y segura** para gestión de finanzas personales. Implementa:

✅ Arquitectura por capas (Presentation → Business Logic → Data Access)  
✅ Autenticación JWT con validación de tokens  
✅ Validaciones en 3 capas (DTO, Service, BD)  
✅ Aislamiento de datos por usuario  
✅ Control de propiedad en operaciones sensibles  
✅ Manejo centralizado de errores  
✅ Testing unitario e integración  
✅ Documentación OpenAPI (Swagger UI)  
✅ Base de datos PostgreSQL optimizada  

El proyecto está listo para:
- 🚀 Producción (con ajustes de seguridad)
- 📱 Integración con frontend
- 🧪 Testing e integración continua
- 📈 Escalabilidad

---

**Última actualización:** Junio 2024  
**Versión:** 0.1.0  
**Mantenedor:** FinTrack Team

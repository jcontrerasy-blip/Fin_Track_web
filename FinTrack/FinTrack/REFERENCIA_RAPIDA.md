# 📦 GUÍA RÁPIDA - ÁRBOL Y REFERENCIAS

## 📂 ÁRBOL COMPLETO DE PAQUETERÍA

```
FinTrack/
│
├── ARQUITECTURA_DEL_PROYECTO.md          ← Documentación general (TÚ ESTÁS AQUÍ)
├── LOGICA_TRANSACCIONES.md               ← Detalle de transacciones
│
├── pom.xml                                ← Dependencias Maven
├── mvnw, mvnw.cmd                         ← Maven wrapper
│
├── src/
│   ├── main/
│   │   ├── java/com/FinTrack/
│   │   │   │
│   │   │   ├── FinTrackApplication.java   ⭐ Entry Point
│   │   │   │   └─ @SpringBootApplication
│   │   │   │   └─ SpringApplication.run()
│   │   │   │
│   │   │   ├── 📁 auth/                  🔐 AUTENTICACIÓN
│   │   │   │   ├── AuthController.java
│   │   │   │   │   └─ POST /api/auth/register
│   │   │   │   │   └─ POST /api/auth/login
│   │   │   │   ├── AuthService.java
│   │   │   │   │   └─ register(), login()
│   │   │   │   └── dto/
│   │   │   │       ├── RegisterRequestDTO.java
│   │   │   │       ├── LoginRequestDTO.java
│   │   │   │       └── AuthResponseDTO.java
│   │   │   │
│   │   │   ├── 📁 user/                  👤 USUARIOS
│   │   │   │   ├── User.java             (Entity + UserDetails)
│   │   │   │   ├── UserController.java
│   │   │   │   │   └─ GET /api/users/me
│   │   │   │   │   └─ PUT /api/users/me/password
│   │   │   │   ├── UserService.java
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── dto/
│   │   │   │       ├── UserResponseDTO.java
│   │   │   │       └── ChangePasswordDTO.java
│   │   │   │
│   │   │   ├── 📁 transaction/           💳 TRANSACCIONES (★ CORE)
│   │   │   │   ├── Transaction.java      (Entity)
│   │   │   │   ├── TransactionType.java  (Enum: INCOME, EXPENSE)
│   │   │   │   ├── TransactionController.java
│   │   │   │   │   └─ POST   /api/transactions
│   │   │   │   │   └─ GET    /api/transactions?year=X&month=Y
│   │   │   │   │   └─ PUT    /api/transactions/{id}
│   │   │   │   │   └─ DELETE /api/transactions/{id}
│   │   │   │   ├── TransactionService.java
│   │   │   │   │   ├─ createTransaction()
│   │   │   │   │   ├─ getAllTransactions()
│   │   │   │   │   ├─ getTransactionsByMonth()
│   │   │   │   │   ├─ updateTransaction()
│   │   │   │   │   ├─ deleteTransaction()
│   │   │   │   │   ├─ ownershipCheck()      (🔒 SEGURIDAD)
│   │   │   │   │   └─ validateRules()
│   │   │   │   ├── TransactionRepository.java
│   │   │   │   │   ├─ findByUserIdOrderByDateDesc()
│   │   │   │   │   ├─ findByUserAndMonth()
│   │   │   │   │   ├─ sumByUserMonthAndType()
│   │   │   │   │   └─ sumExpensesByCategoryAndMonth()
│   │   │   │   └── dto/
│   │   │   │       ├── TransactionRequestDTO.java  (Entrada)
│   │   │   │       └── TransactionResponseDTO.java (Salida)
│   │   │   │
│   │   │   ├── 📁 category/             🏷️ CATEGORÍAS
│   │   │   │   ├── Category.java        (Entity - 11 predefinidas)
│   │   │   │   ├── CategoryType.java    (Enum: INCOME, EXPENSE, OTHER)
│   │   │   │   ├── CategoryController.java
│   │   │   │   │   └─ GET /api/categories
│   │   │   │   ├── CategoryService.java
│   │   │   │   ├── CategoryRepository.java
│   │   │   │   └── dto/
│   │   │   │       └── CategoryResponseDTO.java
│   │   │   │
│   │   │   ├── 📁 report/              📊 REPORTES
│   │   │   │   ├── ReportController.java
│   │   │   │   │   └─ GET /api/reports/monthly
│   │   │   │   │   └─ GET /api/reports/by-category
│   │   │   │   ├── ReportService.java
│   │   │   │   └── dto/
│   │   │   │       ├── MonthlySummaryDTO.java
│   │   │   │       └── CategorySummaryDTO.java
│   │   │   │
│   │   │   ├── 📁 security/            🔐 JWT & TOKENS
│   │   │   │   ├── JwtService.java
│   │   │   │   │   ├─ generateToken()
│   │   │   │   │   ├─ isTokenValid()
│   │   │   │   │   ├─ extractUsername()
│   │   │   │   │   └─ getSigningKey()
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   │   └─ Intercepts requests, validates JWT
│   │   │   │   └── UserDetailsServiceImpl.java
│   │   │   │       └─ loadUserByUsername()
│   │   │   │
│   │   │   ├── 📁 config/              ⚙️ CONFIGURACIÓN
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   └─ SecurityFilterChain, CORS, PUBLIC_URLS
│   │   │   │   ├── ApplicationConfig.java
│   │   │   │   │   └─ Beans: UserDetailsService, PasswordEncoder
│   │   │   │   ├── OpenApiConfig.java
│   │   │   │   │   └─ Swagger UI
│   │   │   │   └── JwtConfig.java
│   │   │   │
│   │   │   └── 📁 exception/           ⚠️ MANEJO DE ERRORES
│   │   │       ├── GlobalExceptionHandler.java
│   │   │       ├── ApiError.java
│   │   │       ├── BusinessException.java
│   │   │       ├── ResourceNotFoundException.java
│   │   │       └── UnauthorizedException.java
│   │   │
│   │   └── resources/
│   │       ├── application.yaml         ⚙️ Config principal
│   │       ├── application-dev.properties
│   │       ├── application-prod.properties
│   │       └── db/
│   │           └── data.sql             📦 Seed de categorías
│   │
│   └── test/
│       └── java/com/FinTrack/
│           ├── FinTrackApplicationTests.java
│           ├── auth/AuthServiceTest.java
│           ├── transaction/TransactionServiceTest.java
│           └── integration/AuthenticationTransactionFlowTest.java
│
└── target/                               (Compilado - no editar)
    ├── classes/
    ├── generated-sources/
    └── test-classes/
```

---

## 🎯 CONSULTAS RÁPIDAS

### ❓ ¿Dónde está...?

| Pregunta | Respuesta |
|----------|-----------|
| **Entry point del app** | `FinTrackApplication.java` |
| **Configuración JWT** | `config/JwtService.java` + `application.yaml` |
| **Filtro de autenticación** | `security/JwtAuthenticationFilter.java` |
| **Lógica de transacciones** | `transaction/TransactionService.java` ⭐ |
| **Validación de reglas** | `transaction/TransactionService.validateRules()` |
| **Verificación de propiedad** | `transaction/TransactionService.ownershipCheck()` |
| **Queries de BD** | `transaction/TransactionRepository.java` |
| **Endpoints de API** | `*Controller.java` |
| **Manejo de errores** | `exception/GlobalExceptionHandler.java` |
| **Configuración de seguridad** | `config/SecurityConfig.java` |
| **Rutas públicas** | `config/SecurityConfig.PUBLIC_URLS` |
| **Seed de categorías** | `resources/db/data.sql` |
| **Swagger UI** | http://localhost:8080/swagger-ui.html |

---

## 🔐 FLUJOS CLAVE

### Flujo 1: Usuario → Transacción

```
1. REGISTRO: POST /api/auth/register
   ↓
   AuthService.register()
   ├─ Email único ✓
   ├─ Password validada ✓
   ├─ User guardado en BD
   └─ JWT generado ← Token de acceso

2. LOGIN: POST /api/auth/login
   ↓
   AuthService.login()
   ├─ AuthenticationManager valida credenciales
   ├─ User encontrado
   └─ JWT generado ← Token fresco

3. CREAR TRANSACCIÓN: POST /api/transactions
   Header: Authorization: Bearer <JWT>
   ↓
   JwtAuthenticationFilter
   ├─ Extrae token
   ├─ Valida firma
   ├─ Carga User desde BD
   └─ SecurityContext ← User autenticado

   TransactionController.create(User currentUser, DTO)
   ↓
   @Valid valida DTO
   ↓
   TransactionService.createTransaction(User, DTO)
   ├─ validateRules() ← Lógica negocio
   ├─ findCategory() ← Existe categoría
   ├─ Create Transaction(user = currentUser)
   └─ Save en BD ← user_id guardado

4. LISTAR: GET /api/transactions?year=2024&month=6
   ↓
   SELECT * FROM transactions
   WHERE user_id = currentUser.id
   AND YEAR(date) = 2024
   AND MONTH(date) = 6
   ↓
   Solo ve sus datos ✓ (Aislamiento)
```

### Flujo 2: Seguridad

```
CLIENT REQUEST
  │
  ├─ Sin JWT → 401 Unauthorized
  │
  ├─ JWT inválido → 401 Unauthorized
  │
  ├─ JWT vencido → 401 Unauthorized
  │
  ├─ JWT válido ✓
  │  └─ User cargado desde BD
  │  └─ Disponible en @AuthenticationPrincipal
  │
  ├─ UPDATE/DELETE sin ser propietario
  │  └─ ownershipCheck() → 403 Forbidden
  │
  └─ Todo ✓ → Procesa request
```

---

## 📊 ENTIDADES Y RELACIONES

```
┌──────────────┐
│ USER         │
├──────────────┤
│ id (PK)      │
│ email (UQ)   │
│ password     │
│ fullName     │
│ createdAt    │
│ updatedAt    │
└──────────────┘
        │
        │ (1:N)
        │
        ▼
┌──────────────────────┐      ┌─────────────┐
│ TRANSACTION          │      │ CATEGORY    │
├──────────────────────┤      ├─────────────┤
│ id (PK)              │      │ id (PK)     │
│ amount               │      │ name (UQ)   │
│ description          │◄─────│ type        │
│ type                 │      │ icon        │
│ date                 │      │ description │
│ user_id (FK) ───────┐      └─────────────┘
│ category_id (FK)────┘
│ createdAt (audit)    │
│ updatedAt (audit)    │
└──────────────────────┘
```

---

## 🔧 COMANDOS RÁPIDOS

### Build
```bash
mvn clean package              # Compilar y crear JAR
mvn clean compile              # Solo compilar
mvn clean                       # Limpiar target/
```

### Run
```bash
mvn spring-boot:run            # Ejecutar servidor
./mvnw spring-boot:run         # En Linux/Mac
.\mvnw.cmd spring-boot:run     # En Windows
```

### Test
```bash
mvn test                        # Ejecutar tests
mvn test -DskipTests           # Sin tests (rápido)
```

---

## 🌐 ENDPOINTS PRINCIPALES

| Método | Endpoint | Auth | Respuesta |
|--------|----------|------|-----------|
| POST | `/api/auth/register` | ✗ | 201, token |
| POST | `/api/auth/login` | ✗ | 200, token |
| GET | `/api/users/me` | ✓ | 200, usuario |
| PUT | `/api/users/me/password` | ✓ | 204 |
| GET | `/api/categories` | ✗ | 200, lista |
| POST | `/api/transactions` | ✓ | 201, transacción |
| GET | `/api/transactions` | ✓ | 200, lista |
| GET | `/api/transactions?year=X&month=Y` | ✓ | 200, lista |
| PUT | `/api/transactions/{id}` | ✓ | 200, actualizado |
| DELETE | `/api/transactions/{id}` | ✓ | 204 |
| GET | `/api/reports/monthly?year=X&month=Y` | ✓ | 200, resumen |
| GET | `/api/reports/by-category?year=X&month=Y` | ✓ | 200, breakdown |
| GET | `/swagger-ui.html` | ✗ | HTML |

---

## ⚙️ CONFIGURACIÓN IMPORTANTE

### application.yaml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/FinTracker1
    username: postgres
    password: ${DB_PASSWORD}
    
  jackson:
    serialization:
      write-dates-as-timestamps: false  # ← CRÍTICO
    deserialization:
      fail-on-unknown-properties: false

jwt:
  secret: ${JWT_SECRET}            # ← Desde env
  expiration: 86400000             # 24 horas
  
server:
  port: 8080
```

---

## 🛡️ VALIDACIONES EN TRANSACCIONES

```
INPUT (DTO)
  ├─ @NotNull
  ├─ @DecimalMin("0.01")
  ├─ @Digits(13,2)
  ├─ @NotBlank
  ├─ @Size(1,255)
  ├─ @PastOrPresent
  └─ @JsonFormat(pattern = "yyyy-MM-dd")
        │
        ├─ Falla → 400 Bad Request
        │
        └─ Pasa ✓
           │
           ▼
SERVICE (Business Logic)
  ├─ validateRules()
  │  ├─ date ≤ today ✓
  │  └─ amount > 0 ✓
  │        │
  │        ├─ Falla → 400 Bad Request
  │        │
  │        └─ Pasa ✓
  │
  └─ findCategory()
       │
       ├─ Existe ✓ → Continuar
       └─ No existe → 404 Not Found

AUTHORIZATION
  └─ ownershipCheck()
     ├─ Es propietario ✓ → OK
     └─ No es propietario → 403 Forbidden
```

---

## 📈 FLUJO DE ERROR

```
REQUEST → CONTROLLER → SERVICE → REPOSITORY → DATABASE
                         │
                         └─ Excepción ↓
                    
EXCEPTION → GlobalExceptionHandler
             │
             ├─ BusinessException → 400
             ├─ ResourceNotFoundException → 404
             ├─ UnauthorizedException → 403
             ├─ MethodArgumentNotValidException → 400
             └─ Generic Exception → 500

RESPONSE → Client
{
  "status": 400,
  "error": "Bad Request",
  "message": "Descripción del error",
  "timestamp": "2024-06-03T10:40:00"
}
```

---

## 🎓 PATRONES USADOS

| Patrón | Ubicación | Propósito |
|--------|-----------|----------|
| **MVC** | `*Controller`, `*Service`, `*Repository` | Separación de capas |
| **DTO** | `*DTO.java` | Transferencia de datos |
| **Repository** | `*Repository.java` | Acceso a datos |
| **Service** | `*Service.java` | Lógica de negocio |
| **Filter** | `JwtAuthenticationFilter` | Interceptar requests |
| **ControllerAdvice** | `GlobalExceptionHandler` | Manejo centralizado |
| **Strategy** | `TransactionType` (enum) | Tipos de transacciones |
| **Transactional** | `@Transactional` | ACID compliance |
| **Builder** | Lombok `@Builder` | Crear objetos |
| **Lazy/Eager** | JPA fetch strategies | Optimización |

---

## 💡 TIPS

✅ **Para crear transacción:**
- Debes estar autenticado (JWT válido)
- Fecha NO puede ser futura
- Monto debe ser > 0
- Categoría debe existir
- El user_id se asigna automáticamente

✅ **Para actualizar:**
- Debes ser propietario
- Mismas validaciones que create

✅ **Para eliminar:**
- Debes ser propietario
- No hay cascada (solo la transacción se borra)

✅ **Para reportes:**
- Filtra automáticamente por usuario autenticado
- Mes/año son parámetros opcionales


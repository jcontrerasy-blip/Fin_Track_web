# 🏗️ ANÁLISIS TÉCNICO - FLUJO DE AUTENTICACIÓN Y TRANSACCIONES

## TABLA DE CONTENIDOS
1. [Arquitectura General](#arquitectura-general)
2. [Flujo de Autenticación](#flujo-de-autenticación)
3. [Flujo de Creación de Transacción](#flujo-de-creación-de-transacción)
4. [Seguridad y Aislamiento](#seguridad-y-aislamiento)
5. [Validaciones](#validaciones)
6. [Manejo de Errores](#manejo-de-errores)
7. [Base de Datos](#base-de-datos)

---

## ARQUITECTURA GENERAL

```
┌────────────────────────────────────────────────────────────────────────────┐
│                        CLIENTE (Frontend/Mobile)                           │
└───────────────────────────┬────────────────────────────────────────────────┘
                            │
                    HTTP/REST API
                            │
┌───────────────────────────▼────────────────────────────────────────────────┐
│                   SPRING BOOT APPLICATION (8080)                           │
├────────────────────────────────────────────────────────────────────────────┤
│                                                                            │
│  ┌─────────────────────────────────────────────────────────────────────┐  │
│  │ HTTP Request                                                         │  │
│  └──────────────────────────┬──────────────────────────────────────────┘  │
│                             │                                              │
│  ┌──────────────────────────▼──────────────────────────────────────────┐  │
│  │ SecurityFilterChain                                                 │  │
│  │ • CSRF Disabled (Stateless API)                                     │  │
│  │ • CORS Configuration                                                │  │
│  │ • Authorization Rules                                               │  │
│  └──────────────────────────┬──────────────────────────────────────────┘  │
│                             │                                              │
│  ┌──────────────────────────▼──────────────────────────────────────────┐  │
│  │ JwtAuthenticationFilter                                             │  │
│  │ • Extrae "Authorization: Bearer <token>"                            │  │
│  │ • Decodifica JWT                                                    │  │
│  │ • Carga User del SecurityContext                                    │  │
│  └──────────────────────────┬──────────────────────────────────────────┘  │
│                             │                                              │
│  ┌──────────────────────────▼──────────────────────────────────────────┐  │
│  │ Controllers (REST Endpoints)                                        │  │
│  │ • AuthController     → /api/auth/*                                  │  │
│  │ • TransactionController → /api/transactions/*                       │  │
│  │ • UserController     → /api/users/*                                 │  │
│  │ • CategoryController → /api/categories                              │  │
│  │ • ReportController   → /api/reports/*                               │  │
│  └──────────────────────────┬──────────────────────────────────────────┘  │
│                             │                                              │
│  ┌──────────────────────────▼──────────────────────────────────────────┐  │
│  │ Services (Business Logic)                                           │  │
│  │ • AuthService        → Registro, Login, JWT                         │  │
│  │ • TransactionService → CRUD de transacciones                        │  │
│  │ • UserService        → Perfil, Cambio de contraseña                 │  │
│  │ • CategoryService    → Operaciones con categorías                   │  │
│  │ • ReportService      → Generación de reportes                       │  │
│  └──────────────────────────┬──────────────────────────────────────────┘  │
│                             │                                              │
│  ┌──────────────────────────▼──────────────────────────────────────────┐  │
│  │ Repositories (JPA/SQL)                                              │  │
│  │ • UserRepository                                                    │  │
│  │ • TransactionRepository                                             │  │
│  │ • CategoryRepository                                                │  │
│  └──────────────────────────┬──────────────────────────────────────────┘  │
│                             │                                              │
└─────────────────────────────┼──────────────────────────────────────────────┘
                              │
┌─────────────────────────────▼──────────────────────────────────────────────┐
│                    PostgreSQL Database                                      │
│  • users              (email unique, password encrypted)                    │
│  • transactions       (FK user_id, FK category_id)                          │
│  • categories         (predefinidas, seed al iniciar)                       │
└────────────────────────────────────────────────────────────────────────────┘
```

---

## FLUJO DE AUTENTICACIÓN

### 1. REGISTRO (Register)

```
CLIENT                          BACKEND                         DATABASE
  │                               │                               │
  ├─ POST /api/auth/register      │                               │
  │   {email, password, name}  ──▶│                               │
  │                               │ AuthService.register()        │
  │                               ├─ Validar email único          │
  │                               ├─ Validar password strength    │
  │                               │                               │
  │                               ├─ Encriptar password (BCrypt) │
  │                               │   MD5: ❌                      │
  │                               │   BCrypt: ✅                  │
  │                               │                               │
  │                               ├─ Crear User entity           │
  │                               ├─ Guardar en BD            ──▶│
  │                               │  INSERT INTO users(...)   ◀──│
  │                               │                               │
  │                               ├─ Generar JWT Token           │
  │                               │  JwtService.generateToken()   │
  │                               │  - Subject: email              │
  │                               │  - Issued At: NOW              │
  │                               │  - Expiration: +86400000ms    │
  │                               │  - Signed with: SecretKey     │
  │                               │                               │
  │◀─ 201 Created                 │                               │
  │   {token, email, fullName}    │                               │
  │                               │                               │
```

#### Validaciones en Registro:
```java
✅ Email es único
   SQL: SELECT COUNT(*) FROM users WHERE email = ?
   
✅ Password fuerte (8+ caracteres, Mayús, número, carácter especial)
   Regex: ^(?=.*[A-Z])(?=.*[0-9])(?=.*[!@#$%^&*()_+\-=\[\]{};':\"\\|,.<>/?]).{8,}$
   
✅ Nombre 2-100 caracteres
   
❌ Email duplicado
   Error: "Ya existe una cuenta registrada con el email: ..."
   
❌ Password débil
   Error: "La contrasena debe tener minimo 8 caracteres, ..."
```

---

### 2. LOGIN (Authenticate)

```
CLIENT                          BACKEND                         DATABASE
  │                               │                               │
  ├─ POST /api/auth/login         │                               │
  │   {email, password}        ──▶│                               │
  │                               │ AuthService.login()           │
  │                               ├─ AuthenticationManager        │
  │                               │  authenticate(email, pwd)     │
  │                               │                               │
  │                               ├─ Buscar user por email    ──▶│
  │                               │  SELECT * FROM users     ◀──│
  │                               │  WHERE email = ?              │
  │                               │                               │
  │                               ├─ PasswordEncoder.matches()   │
  │                               │  Comparar password con hash   │
  │                               │  plaintext ❌                 │
  │                               │  BCrypt match ✅              │
  │                               │                               │
  │                               ├─ Si OK: Generar JWT          │
  │                               │  JwtService.generateToken()   │
  │                               │                               │
  │◀─ 200 OK                      │                               │
  │   {token, email, fullName}    │                               │
  │                               │                               │
```

#### JWT Token Estructura:
```
Header.Payload.Signature

Header:
{
  "alg": "HS256",
  "typ": "JWT"
}

Payload (Claims):
{
  "sub": "juan.perez@example.com",        ← username (email)
  "iat": 1717418022,                      ← issued at
  "exp": 1717504422                       ← expiration (24h después)
}

Signature:
HmacSHA256(
  header + "." + payload,
  "fintrack-super-secret-key-change-in-production-2024"
)
```

---

## FLUJO DE CREACIÓN DE TRANSACCIÓN

### Fase 1: Validación de Token

```
CLIENT                          BACKEND                         SECURITY
  │                               │                               │
  ├─ POST /api/transactions       │                               │
  │   Header: Authorization:  ──▶│                               │
  │   Bearer eyJh...              │ SecurityFilterChain           │
  │   Body: {amount, ...}         ├─ ¿Es ruta pública?           │
  │                               │  /api/transactions → NO       │
  │                               │  → Requiere autenticación     │
  │                               │                               │
  │                               ├─▶ JwtAuthenticationFilter    │
  │                               │   doFilterInternal()          │
  │                               │   ├─ Buscar header           │
  │                               │   │  "Authorization"         │
  │                               │   ├─ Validar formato         │
  │                               │   │  "Bearer <token>"        │
  │                               │   ├─ Extraer token           │
  │                               │   │  token = substring(7)    │
  │                               │   │                          │
  │                               │   ├─ JwtService.             │
  │                               │   │  extractUsername(token)  │
  │                               │   │  └─ Decodificar JWT      │
  │                               │   │     Verificar firma      │
  │                               │   │     → email              │
  │                               │   │                          │
  │                               │   ├─ UserDetailsService.     │
  │                               │   │  loadUserByUsername(email)
  │                               │   │  └─ Buscar User en BD    │
  │                               │   │                          │
  │                               │   ├─ JwtService.             │
  │                               │   │  isTokenValid(token,     │
  │                               │   │                user)      │
  │                               │   │  ├─ email coincide ✅    │
  │                               │   │  └─ no expirado ✅       │
  │                               │   │                          │
  │                               │   └─ SecurityContextHolder   │
  │                               │      .setAuthentication(     │
  │                               │        UsernamePassword      │
  │                               │        AuthenticationToken)  │
  │                               │                              │
  │                            Continúa...                       │
```

### Fase 2: Procesamiento en Controller

```
                               BACKEND
                                 │
                         TransactionController
                                 │
                    ┌────────────▼─────────────┐
                    │ @PostMapping              │
                    │ @AuthenticationPrincipal  │
                    │ User currentUser          │
                    └────────────┬──────────────┘
                                 │
                    Spring extrae User del
                    SecurityContextHolder
                                 │
                    ┌────────────▼─────────────┐
                    │ currentUser != null ✅    │
                    │ user.getId() = 1         │
                    └────────────┬──────────────┘
                                 │
           Pasa a: TransactionService.
           createTransaction(user, dto)
```

### Fase 3: Lógica de Negocio y Persistencia

```
TransactionService.createTransaction(currentUser, dto)
│
├─ Step 1: Validación de Reglas
│  ├─ validateRules(dto)
│  │  ├─ dto.date.isAfter(LocalDate.now())
│  │  │  ├─ YES → BusinessException("fecha futura")
│  │  │  └─ NO → continue ✅
│  │  │
│  │  └─ dto.amount.signum() <= 0
│  │     ├─ YES → BusinessException("monto <= 0")
│  │     └─ NO → continue ✅
│  │
│  └─ @Valid en @RequestBody
│     (validaciones de anotaciones)
│     ├─ @NotNull(amount, type, date, categoryId)
│     ├─ @DecimalMin(0.01)
│     ├─ @Digits(13,2)
│     ├─ @NotBlank(description)
│     ├─ @Size(1,255)
│     └─ @PastOrPresent(date)
│
├─ Step 2: Obtener Categoría
│  ├─ findCategory(dto.getCategoryId())
│  │  ├─ SELECT FROM categories WHERE id = 1
│  │  ├─ NOT FOUND → ResourceNotFoundException
│  │  └─ FOUND → return category ✅
│  │
│  └─ categoryRepository.findById(1)
│
├─ Step 3: Crear Entidad Transaction
│  ├─ Transaction.builder()
│  │  .amount(150.50)
│  │  .description("Compra alimentos")
│  │  .type(EXPENSE)
│  │  .date(2024-06-03)
│  │  .user(currentUser)           ← FK user_id = 1 ✅
│  │  .category(category)           ← FK category_id = 1
│  │  .build()
│  │
│  └─ @PrePersist se ejecuta:
│     createdAt = LocalDateTime.now()
│     updatedAt = LocalDateTime.now()
│
├─ Step 4: Persistir en BD
│  ├─ @Transactional
│  │  Abre transacción SQL
│  │
│  ├─ transactionRepository.save(t)
│  │  INSERT INTO transactions(
│  │    amount, description, type, date,
│  │    user_id, category_id,
│  │    created_at, updated_at
│  │  ) VALUES (...)
│  │
│  └─ commit
│
├─ Step 5: Mapear a DTO
│  ├─ mapToDTO(transaction)
│  │  ├─ id = 1
│  │  ├─ amount = 150.50
│  │  ├─ description = "Compra alimentos"
│  │  ├─ type = EXPENSE
│  │  ├─ date = 2024-06-03
│  │  ├─ createdAt = 2024-06-03 10:35:22
│  │  └─ category = CategoryResponseDTO {...}
│  │
│  └─ return TransactionResponseDTO
│
└─ Step 6: Retornar al Cliente
   201 Created
   Location: /api/transactions/1
   Body: TransactionResponseDTO {...}
```

---

## SEGURIDAD Y AISLAMIENTO

### 1. AUTENTICACIÓN vs AUTORIZACIÓN

```
┌─────────────────────────────────────────────────────────────────┐
│ AUTENTICACIÓN (¿Quién eres tú?)                                 │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│ JWT Token → Valida que el usuario es quién dice ser             │
│                                                                  │
│ Flujo:                                                           │
│  1. Cliente envía token en Authorization header                 │
│  2. JwtAuthenticationFilter decodifica y valida                 │
│  3. Extrae email del token                                      │
│  4. Busca User en BD                                            │
│  5. Valida que el token no está expirado                        │
│  6. Carga User en SecurityContextHolder                         │
│                                                                  │
│ ✅ Autenticado: Tienes un token válido                          │
│ ❌ No autenticado: No tienes token o es inválido                │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│ AUTORIZACIÓN (¿Qué puedes hacer?)                               │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│ Ownership Check → Valida que el recurso es tuyo                 │
│                                                                  │
│ Flujo:                                                           │
│  1. Usuario autenticado solicita actualizar transacción #5      │
│  2. TransactionService.updateTransaction(currentUser, 5, dto)  │
│  3. ownershipCheck(5, currentUser.id)                           │
│     a. SELECT * FROM transactions WHERE id = 5                 │
│     b. if (transaction.user_id != currentUser.id)              │
│        throw UnauthorizedException()                            │
│     c. return transaction ✅                                     │
│  4. Proceder con actualización                                  │
│                                                                  │
│ ✅ Autorizado: La transacción te pertenece                      │
│ ❌ No autorizado: La transacción no es tuya (403 Forbidden)    │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

### 2. AISLAMIENTO DE DATOS POR USUARIO

```
ESCENARIO: Usuario A y Usuario B

Creación:
┌─────────────────┐          ┌─────────────────┐
│   Usuario A     │          │   Usuario B     │
│   ID: 1         │          │   ID: 2         │
│   Token: A_JWT  │          │   Token: B_JWT  │
└────────┬────────┘          └────────┬────────┘
         │                            │
    Crea TX #1:                   Crea TX #2:
    amount: 100                   amount: 200
    user_id: 1                    user_id: 2
    date: 2024-06-03              date: 2024-06-03
         │                            │
         └────────┬───────────────────┘
                  │
          PostgreSQL (transactions table)
          ┌───────────────────────────────┐
          │ id │ amount │ user_id │ date  │
          ├────┼────────┼─────────┼───────┤
          │ 1  │ 100    │ 1       │ 06/03 │
          │ 2  │ 200    │ 2       │ 06/03 │
          └───────────────────────────────┘

Lectura:
┌─────────────────┐          ┌─────────────────┐
│   Usuario A     │          │   Usuario B     │
│   GET /api/     │          │   GET /api/     │
│   transactions  │          │   transactions  │
│   (Token A_JWT) │          │   (Token B_JWT) │
└────────┬────────┘          └────────┬────────┘
         │                            │
    [Query generada]             [Query generada]
    SELECT * FROM TX             SELECT * FROM TX
    WHERE user_id = 1            WHERE user_id = 2
         │                            │
         ├────────┬───────────────────┤
                  │
          PostgreSQL
          
         ├─────────────────┤
         │ ID │ amount │   │
         ├─────────────────┤
         │ 1  │ 100    │ ✅│
         └─────────────────┘
                            │
                     ┌─────────────────┤
                     │ ID │ amount │   │
                     ├─────────────────┤
                     │ 2  │ 200    │ ✅│
                     └─────────────────┘

    A VE: [TX#1]           B VE: [TX#2]
    B NO PUEDE VER         A NO PUEDE VER
    TRANSACCIONES DE A     TRANSACCIONES DE B

Actualización:
┌─────────────────────────────────────┐
│ Usuario B intenta actualizar TX#1   │
│ (que pertenece a Usuario A)         │
└──────────────┬──────────────────────┘
               │
        ownershipCheck():
        if (TX#1.user_id != B.id)
           throw UnauthorizedException()
               │
        ✅ RECHAZADO (403 Forbidden)
```

---

## VALIDACIONES

### Campo: Amount

```
Validaciones aplicadas:
  @NotNull              → null ❌
  @DecimalMin("0.01")   → < 0.01 ❌
  @Digits(13,2)         → > 9999999999999.99 ❌
  
Reglas de negocio:
  validateRules():
    if (amount.signum() <= 0) → BusinessException ❌
    
Ejemplos:
  ✅ 0.01          → VÁLIDO
  ✅ 150.50        → VÁLIDO
  ✅ 99999999999.99 → VÁLIDO
  
  ❌ null          → "El monto es obligatorio."
  ❌ 0.00          → "El monto debe ser mayor a cero."
  ❌ -50.00        → "El monto debe ser un numero positivo mayor a cero."
  ❌ 100.999       → "El monto no puede tener mas de 2 decimales."
  ❌ 99999999999999.99 → "El monto no puede tener mas de 2 decimales."
```

### Campo: Date

```
Validaciones aplicadas:
  @NotNull              → null ❌
  @PastOrPresent        → fecha futura ❌
  
Reglas de negocio:
  validateRules():
    if (date.isAfter(LocalDate.now())) → BusinessException ❌
    
Ejemplos:
  ✅ 2024-06-01   → VÁLIDO (pasado)
  ✅ 2024-06-03   → VÁLIDO (hoy)
  
  ❌ null         → "La fecha es obligatoria."
  ❌ 2024-06-04   → "La fecha de la transaccion no puede ser futura."
  ❌ 2024-12-31   → "La fecha de la transaccion no puede ser futura."
```

### Campo: Description

```
Validaciones aplicadas:
  @NotBlank             → null o "" ❌
  @Size(1,255)          → < 1 o > 255 caracteres ❌
  
Reglas de negocio:
  createTransaction():
    description.trim() → Elimina espacios
    
Ejemplos:
  ✅ "Compra"                          → VÁLIDO
  ✅ "Compra de alimentos en supermercado" → VÁLIDO
  
  ❌ null                              → "La descripcion es obligatoria."
  ❌ ""                                → "La descripcion es obligatoria."
  ❌ "   " (solo espacios)             → "La descripcion es obligatoria."
  ❌ (256 caracteres)                  → "La descripcion debe tener entre 1 y 255 caracteres."
```

### Campo: Category

```
Validaciones aplicadas:
  @NotNull              → null ❌
  
Reglas de negocio:
  findCategory(id):
    categoryRepository.findById(id)
      .orElseThrow(() -> ResourceNotFoundException)
    
Ejemplos:
  ✅ 1  → VÁLIDO (existe categoría Alimentos)
  ✅ 2  → VÁLIDO (existe categoría Salario)
  
  ❌ null     → "La categoria es obligatoria."
  ❌ 99999    → "Categoria con id 99999 no encontrada."
```

---

## MANEJO DE ERRORES

### GlobalExceptionHandler

```java
Excepción                          HTTP  Error                  Mensaje
─────────────────────────────────────────────────────────────────────────────
ResourceNotFoundException()         404   Not Found             "Categoria con id X no encontrada."

UnauthorizedException()             403   Forbidden            "No tienes permiso para acceder a este recurso."

BusinessException("...")            400   Bad Request          "La fecha de la transaccion no puede ser futura."

MethodArgumentNotValidException     400   Validation Error     "Errores de validacion en los campos enviados."
                                                               + ["El monto es obligatorio.", ...]

BadCredentialsException             401   Unauthorized         "Email o contrasena incorrectos."

Exception (genérica)                500   Internal Server Error "Ocurrio un error interno. Por favor intenta mas tarde."
```

### Estructura de Respuesta de Error

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "La fecha de la transaccion no puede ser futura.",
  "details": null,
  "timestamp": "2024-06-03T10:40:00"
}
```

---

## BASE DE DATOS

### Schema

```sql
-- Usuarios
CREATE TABLE users (
  id              BIGSERIAL PRIMARY KEY,
  email           VARCHAR(150) UNIQUE NOT NULL,
  password        TEXT NOT NULL,
  full_name       VARCHAR(100) NOT NULL,
  created_at      TIMESTAMP NOT NULL,
  updated_at      TIMESTAMP NOT NULL
);

-- Categorías (precargadas)
CREATE TABLE categories (
  id              BIGINT PRIMARY KEY,
  name            VARCHAR(50) UNIQUE NOT NULL,
  type            VARCHAR(10) NOT NULL,  -- INCOME, EXPENSE, OTHER
  icon            VARCHAR(10) NOT NULL,
  description     VARCHAR(200)
);

-- Transacciones
CREATE TABLE transactions (
  id              BIGSERIAL PRIMARY KEY,
  amount          NUMERIC(15,2) NOT NULL,
  description     VARCHAR(255) NOT NULL,
  type            VARCHAR(10) NOT NULL,  -- INCOME, EXPENSE
  date            DATE NOT NULL,
  user_id         BIGINT NOT NULL REFERENCES users(id),
  category_id     BIGINT NOT NULL REFERENCES categories(id),
  created_at      TIMESTAMP NOT NULL,
  updated_at      TIMESTAMP NOT NULL
);

-- Índices
CREATE INDEX idx_transaction_user_id ON transactions(user_id);
CREATE INDEX idx_transaction_date    ON transactions(date);
```

### Consultas Típicas

```sql
-- Obtener todas las transacciones de un usuario ordenadas por fecha descendente
SELECT * FROM transactions
WHERE user_id = 1
ORDER BY date DESC;

-- Obtener transacciones de un mes específico
SELECT * FROM transactions
WHERE user_id = 1
  AND YEAR(date) = 2024
  AND MONTH(date) = 6
ORDER BY date DESC;

-- Suma de ingresos vs gastos en un mes
SELECT 
  type,
  COALESCE(SUM(amount), 0) as total
FROM transactions
WHERE user_id = 1
  AND YEAR(date) = 2024
  AND MONTH(date) = 6
GROUP BY type;

-- Gastos por categoría en un mes
SELECT 
  c.id,
  c.name,
  c.icon,
  COALESCE(SUM(t.amount), 0) as total
FROM transactions t
INNER JOIN categories c ON t.category_id = c.id
WHERE t.user_id = 1
  AND t.type = 'EXPENSE'
  AND YEAR(t.date) = 2024
  AND MONTH(t.date) = 6
GROUP BY c.id, c.name, c.icon
ORDER BY total DESC;
```

---

## CHECKLIST DE VERIFICACIÓN

```
✅ Autenticación
  [✓] Login genera JWT token
  [✓] Token contiene email del usuario
  [✓] Token se valida correctamente
  [✓] Token expira después de 24h
  [✓] Token se rechaza si está expirado
  [✓] Token se rechaza si está corrompido

✅ Transacciones
  [✓] Solo usuarios autenticados pueden crear transacciones
  [✓] Cada transacción se asocia al usuario autenticado
  [✓] No se pueden crear transacciones con fecha futura
  [✓] No se pueden crear transacciones con monto negativo/cero
  [✓] Se requiere una categoría válida
  [✓] Descripción es obligatoria (1-255 caracteres)

✅ Seguridad
  [✓] Usuario A no puede ver transacciones de Usuario B
  [✓] Usuario A no puede modificar transacciones de Usuario B
  [✓] Usuario A no puede eliminar transacciones de Usuario B
  [✓] Password se encripta con BCrypt (no reversible)
  [✓] Email se valida para ser único
  [✓] JWT se firma con SecretKey

✅ Validaciones
  [✓] Amount: @NotNull, @DecimalMin, @Digits
  [✓] Date: @NotNull, @PastOrPresent
  [✓] Description: @NotBlank, @Size
  [✓] CategoryId: @NotNull, existe en BD
  [✓] Todas las anotaciones de validación funcionan

✅ Manejo de Errores
  [✓] 400 Bad Request para validaciones fallidas
  [✓] 401 Unauthorized para credenciales inválidas
  [✓] 403 Forbidden para acceso no autorizado
  [✓] 404 Not Found para recursos inexistentes
  [✓] 500 Internal Server Error para errores inesperados

✅ Base de Datos
  [✓] Tablas creadas correctamente
  [✓] Índices creados en user_id y date
  [✓] Categorías precargadas al iniciar (seed)
  [✓] FK constraints configuradas
  [✓] Timestamps (created_at, updated_at) funcionan
```

---

## CONCLUSIÓN

Tu backend **está completamente configurado y funcional** para:
- ✅ Registrar usuarios con validaciones robustas
- ✅ Autenticar usuarios y generar JWT tokens
- ✅ Crear, leer, actualizar y eliminar transacciones
- ✅ Aislar datos por usuario (seguridad)
- ✅ Validar datos de entrada (tipos y reglas de negocio)
- ✅ Manejar errores consistentemente
- ✅ Generar reportes y análisis

El flujo está **completamente protegido** con:
- 🔒 Autenticación JWT
- 🔐 Encriptación BCrypt de passwords
- 🛡️ Verificación de ownership (ownershipCheck)
- ✅ Validaciones de datos en múltiples capas
- 📊 Transaccionalidad en operaciones CRUD


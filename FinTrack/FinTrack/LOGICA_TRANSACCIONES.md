# 💳 GUÍA DETALLADA - LÓGICA DE TRANSACCIONES

**Módulo:** `com.FinTrack.transaction`  
**Responsabilidad:** Gestión completa del ciclo de vida de transacciones  
**Patrón:** Repository Pattern + Service Pattern + DTO Pattern

---

## 📑 TABLA DE CONTENIDOS

1. [Estructura del Módulo](#estructura-del-módulo)
2. [Clases Principales](#clases-principales)
3. [Flujos de Operación](#flujos-de-operación)
4. [Validaciones](#validaciones)
5. [Queries Especializadas](#queries-especializadas)
6. [Manejo de Errores](#manejo-de-errores)
7. [Ejemplos de Uso](#ejemplos-de-uso)

---

## 📁 ESTRUCTURA DEL MÓDULO

```
transaction/
├── Transaction.java              (JPA Entity)
├── TransactionType.java          (Enum: INCOME, EXPENSE)
├── TransactionController.java    (REST Endpoints)
├── TransactionService.java       (Business Logic)
├── TransactionRepository.java    (Data Access)
└── dto/
    ├── TransactionRequestDTO.java    (Input Validation)
    └── TransactionResponseDTO.java   (JSON Response)
```

---

## 🏛️ CLASES PRINCIPALES

### 1. Transaction (Entity JPA)

```java
@Entity
@Table(name = "transactions", indexes = {
    @Index(name = "idx_transaction_user_id", columnList = "user_id"),
    @Index(name = "idx_transaction_date", columnList = "date")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;                      // Validado: 0.01 - 9999999999999.99

    @Column(nullable = false, length = 255)
    private String description;                     // Validado: 1-255 caracteres

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;                   // INCOME o EXPENSE

    @Column(nullable = false)
    private LocalDate date;                         // Validado: no futura

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;                              // FK hacia propietario ✅

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;                      // FK hacia categoría

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;                // Auditoria: fecha creación

    @Column(nullable = false)
    private LocalDateTime updatedAt;                // Auditoria: fecha actualización

    // Hooks JPA
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

**Características Clave:**
- ✅ **Índices en user_id y date** → Queries rápidas
- ✅ **Precision(15,2)** → BigDecimal para dinero
- ✅ **Lazy Loading para User** → Optimización
- ✅ **Eager Loading para Category** → Siempre incluida en respuesta
- ✅ **Auditoría temporal** → createdAt, updatedAt inmutables

---

### 2. TransactionType (Enum)

```java
public enum TransactionType {
    INCOME,      // Dinero que entra (ej: Salario)
    EXPENSE      // Dinero que sale (ej: Compras)
}
```

---

### 3. TransactionController (REST Endpoints)

```java
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * POST /api/transactions
     * Crear nueva transacción
     * 
     * @param currentUser Usuario autenticado (del JWT)
     * @param dto Datos de la transacción (validados)
     * @return 201 Created con transacción creada
     */
    @PostMapping
    public ResponseEntity<TransactionResponseDTO> create(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody TransactionRequestDTO dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.createTransaction(currentUser, dto));
    }

    /**
     * GET /api/transactions
     * Listar transacciones del usuario
     * 
     * Parámetros opcionales: year, month
     * 
     * @param currentUser Usuario autenticado
     * @param year Año para filtrar (default: año actual)
     * @param month Mes para filtrar (default: mes actual)
     * @return 200 OK con lista de transacciones
     */
    @GetMapping
    public ResponseEntity<List<TransactionResponseDTO>> getAll(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        return ResponseEntity.ok(
                transactionService.getTransactionsByMonth(currentUser, year, month));
    }

    /**
     * PUT /api/transactions/{id}
     * Actualizar transacción existente
     * 
     * @param currentUser Usuario autenticado
     * @param id ID de la transacción
     * @param dto Nuevos datos
     * @return 200 OK con transacción actualizada
     * @throws UnauthorizedException si no es propietario
     * @throws ResourceNotFoundException si no existe
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> update(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id,
            @Valid @RequestBody TransactionRequestDTO dto) {

        return ResponseEntity.ok(
                transactionService.updateTransaction(currentUser, id, dto));
    }

    /**
     * DELETE /api/transactions/{id}
     * Eliminar transacción
     * 
     * @param currentUser Usuario autenticado
     * @param id ID de la transacción
     * @return 204 No Content
     * @throws UnauthorizedException si no es propietario
     * @throws ResourceNotFoundException si no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id) {

        transactionService.deleteTransaction(currentUser, id);
        return ResponseEntity.noContent().build();
    }
}
```

**Características:**
- ✅ `@AuthenticationPrincipal` extrae User del JWT
- ✅ `@Valid` activa validaciones de DTO
- ✅ Parámetros opcionales para filtrar por mes
- ✅ Códigos HTTP correctos: 201, 200, 204

---

### 4. TransactionService (Business Logic) ⭐ CORE

```java
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;

    // ─────────────────────────────────────────────────────────────────
    // READ - Operaciones de lectura
    // ─────────────────────────────────────────────────────────────────

    /**
     * Obtener todas las transacciones del usuario
     */
    public List<TransactionResponseDTO> getAllTransactions(User user) {
        return transactionRepository
                .findByUserIdOrderByDateDesc(user.getId())
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Obtener transacciones filtradas por mes
     * 
     * Query optimizada con índices
     * Orden: más recientes primero
     */
    public List<TransactionResponseDTO> getTransactionsByMonth(
            User user, Integer year, Integer month) {

        // Si no especifica mes/año, devuelve todas
        if (year == null || month == null) 
            return getAllTransactions(user);

        // Validar rango de mes
        if (month < 1 || month > 12)
            throw new BusinessException("El mes debe estar entre 1 y 12.");

        return transactionRepository
                .findByUserAndMonth(user.getId(), year, month)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ─────────────────────────────────────────────────────────────────
    // CREATE - Crear transacción
    // ─────────────────────────────────────────────────────────────────

    /**
     * Crear nueva transacción
     * 
     * Pasos:
     * 1. Validar reglas de negocio (fecha, monto)
     * 2. Verificar que categoría existe
     * 3. Crear entidad con user_id = usuario autenticado
     * 4. Persistir en BD (dentro de @Transactional)
     * 5. Mapear a DTO para respuesta
     */
    @Transactional
    public TransactionResponseDTO createTransaction(
            User user,                          // Usuario autenticado desde JWT
            TransactionRequestDTO dto) {        // Datos validados con @Valid

        // Step 1: Validaciones de lógica de negocio
        validateRules(dto);

        // Step 2: Verificar categoría existe
        Category category = findCategory(dto.getCategoryId());

        // Step 3: Crear entidad
        Transaction t = Transaction.builder()
                .amount(dto.getAmount())
                .description(dto.getDescription().trim())
                .type(dto.getType())
                .date(dto.getDate())
                .user(user)                     // 👈 USUARIO AUTENTICADO
                .category(category)
                .build();

        // Step 4: Persistir con @Transactional
        // @PrePersist: createdAt = NOW, updatedAt = NOW
        Transaction saved = transactionRepository.save(t);

        // Step 5: Mapear a respuesta
        return mapToDTO(saved);
    }

    // ─────────────────────────────────────────────────────────────────
    // UPDATE - Actualizar transacción
    // ─────────────────────────────────────────────────────────────────

    /**
     * Actualizar transacción existente
     * 
     * Seguridad: ownershipCheck() verifica que sea propietario
     */
    @Transactional
    public TransactionResponseDTO updateTransaction(
            User user,
            Long id,
            TransactionRequestDTO dto) {

        // SEGURIDAD: Verificar que transacción pertenece al usuario
        Transaction t = ownershipCheck(id, user.getId());

        // Validar nuevos datos
        validateRules(dto);
        Category category = findCategory(dto.getCategoryId());

        // Actualizar campos
        t.setAmount(dto.getAmount());
        t.setDescription(dto.getDescription().trim());
        t.setType(dto.getType());
        t.setDate(dto.getDate());
        t.setCategory(category);
        // @PreUpdate: updatedAt = NOW

        return mapToDTO(transactionRepository.save(t));
    }

    // ─────────────────────────────────────────────────────────────────
    // DELETE - Eliminar transacción
    // ─────────────────────────────────────────────────────────────────

    /**
     * Eliminar transacción
     * 
     * Seguridad: ownershipCheck() verifica que sea propietario
     */
    @Transactional
    public void deleteTransaction(User user, Long id) {
        // SEGURIDAD: Verificar que transacción pertenece al usuario
        transactionRepository.delete(ownershipCheck(id, user.getId()));
    }

    // ─────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────

    /**
     * SEGURIDAD: Verificar que la transacción pertenece al usuario
     * 
     * Retorna la transacción si es válida, sino lanza excepción
     * 
     * @throws ResourceNotFoundException si no existe
     * @throws UnauthorizedException si no es propietario
     */
    private Transaction ownershipCheck(Long transactionId, Long userId) {
        Transaction t = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaccion", transactionId));

        // SEGURIDAD: Verificar que el user_id coincida
        if (!t.getUser().getId().equals(userId)) {
            throw new UnauthorizedException();
        }

        return t;
    }

    /**
     * Validar reglas de negocio
     * 
     * @throws BusinessException si alguna regla se viola
     */
    private void validateRules(TransactionRequestDTO dto) {
        // Regla 1: Fecha no puede ser futura
        if (dto.getDate().isAfter(LocalDate.now())) {
            throw new BusinessException(
                    "La fecha de la transaccion no puede ser futura.");
        }

        // Regla 2: Monto debe ser positivo
        if (dto.getAmount().signum() <= 0) {
            throw new BusinessException(
                    "El monto debe ser un numero positivo mayor a cero.");
        }
    }

    /**
     * Buscar categoría por ID
     * 
     * @throws ResourceNotFoundException si no existe
     */
    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Categoria", categoryId));
    }

    /**
     * Mapear Transaction entity a TransactionResponseDTO
     * 
     * Incluye mapeo de Category anidada
     */
    private TransactionResponseDTO mapToDTO(Transaction t) {
        return TransactionResponseDTO.builder()
                .id(t.getId())
                .amount(t.getAmount())
                .description(t.getDescription())
                .type(t.getType())
                .date(t.getDate())
                .createdAt(t.getCreatedAt())
                .category(CategoryResponseDTO.builder()
                        .id(t.getCategory().getId())
                        .name(t.getCategory().getName())
                        .type(t.getCategory().getType())
                        .icon(t.getCategory().getIcon())
                        .description(t.getCategory().getDescription())
                        .build())
                .build();
    }
}
```

**Características Clave:**
- ✅ `@Transactional` en CREATE/UPDATE/DELETE → ACID
- ✅ `ownershipCheck()` en UPDATE/DELETE → Seguridad
- ✅ `validateRules()` → Lógica de negocio centralizada
- ✅ Mapeo DTO → Separación de capas
- ✅ Queries optimizadas con índices

---

### 5. TransactionRepository (Data Access)

```java
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Obtener todas las transacciones de un usuario
     * Ordenadas por fecha descendente (más recientes primero)
     * 
     * Complejidad: O(n)
     * Índice: idx_transaction_user_id
     */
    List<Transaction> findByUserIdOrderByDateDesc(Long userId);

    /**
     * Obtener transacciones de un usuario en un mes específico
     * 
     * Usa: FUNCTION('YEAR', date) = :year
     *      FUNCTION('MONTH', date) = :month
     * 
     * Índices: user_id, date
     * Optimización: Se ejecuta en BD, no en memoria
     */
    @Query("""
        SELECT t FROM Transaction t
        WHERE t.user.id = :userId
          AND FUNCTION('YEAR',  t.date) = :year
          AND FUNCTION('MONTH', t.date) = :month
        ORDER BY t.date DESC
    """)
    List<Transaction> findByUserAndMonth(
            @Param("userId") Long userId,
            @Param("year")   int year,
            @Param("month")  int month);

    /**
     * Suma de transacciones por tipo en un mes
     * 
     * Retorna: COALESCE(SUM(amount), 0)
     * Nota: Devuelve 0 si no hay transacciones
     * 
     * Usada en: ReportService para calcular ingresos/gastos
     */
    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = :type
          AND FUNCTION('YEAR',  t.date) = :year
          AND FUNCTION('MONTH', t.date) = :month
    """)
    BigDecimal sumByUserMonthAndType(
            @Param("userId") Long userId,
            @Param("type")   TransactionType type,
            @Param("year")   int year,
            @Param("month")  int month);

    /**
     * Gastos agrupados por categoría
     * 
     * Retorna: [categoryId, categoryName, categoryIcon, total]
     * Solo EXPENSE (type = 'EXPENSE')
     * Ordenado por total descendente
     * 
     * Usada en: ReportService para breakdown por categoría
     */
    @Query("""
        SELECT t.category.id,
               t.category.name,
               t.category.icon,
               COALESCE(SUM(t.amount), 0)
        FROM Transaction t
        WHERE t.user.id = :userId
          AND t.type = 'EXPENSE'
          AND FUNCTION('YEAR',  t.date) = :year
          AND FUNCTION('MONTH', t.date) = :month
        GROUP BY t.category.id, t.category.name, t.category.icon
        ORDER BY SUM(t.amount) DESC
    """)
    List<Object[]> sumExpensesByCategoryAndMonth(
            @Param("userId") Long userId,
            @Param("year")   int year,
            @Param("month")  int month);
}
```

**Queries Especializadas:**
1. **findByUserIdOrderByDateDesc** → Listar todas
2. **findByUserAndMonth** → Filtrar por mes
3. **sumByUserMonthAndType** → Totales ingresos/gastos
4. **sumExpensesByCategoryAndMonth** → Breakdown por categoría

---

### 6. DTOs (Data Transfer Objects)

#### TransactionRequestDTO (Validación de Input)

```java
@Getter @Setter
public class TransactionRequestDTO {

    @NotNull(message = "El monto es obligatorio.")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero.")
    @Digits(integer = 13, fraction = 2,
            message = "El monto no puede tener mas de 2 decimales.")
    private BigDecimal amount;
    // ✅ Valida: 0.01 - 9999999999999.99

    @NotBlank(message = "La descripcion es obligatoria.")
    @Size(min = 1, max = 255,
          message = "La descripcion debe tener entre 1 y 255 caracteres.")
    private String description;

    @NotNull(message = "El tipo de transaccion es obligatorio.")
    private TransactionType type;
    // ✅ Debe ser: INCOME o EXPENSE

    @NotNull(message = "La fecha es obligatoria.")
    @PastOrPresent(message = "La fecha no puede ser futura.")
    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate date;
    // ✅ Valida: no futura
    // ✅ Formato: yyyy-MM-dd (ej: 2024-06-03)

    @NotNull(message = "La categoria es obligatoria.")
    private Long categoryId;
    // ✅ Debe existir en BD
}
```

#### TransactionResponseDTO (JSON Response)

```java
@Getter @Builder
public class TransactionResponseDTO {

    private Long id;

    private BigDecimal amount;

    private String description;

    private TransactionType type;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    private CategoryResponseDTO category;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
```

---

## 🔄 FLUJOS DE OPERACIÓN

### Flujo 1: Crear Transacción (CREATE)

```
CLIENT                          SERVER                          DATABASE
  │                               │                               │
  ├─ POST /api/transactions       │                               │
  │  Header: Bearer <JWT>         │                               │
  │  {amount, desc, type,         │                               │
  │   date, categoryId}           │                               │
  │                               │                               │
  ├──────────────────────────────▶│ JwtAuthenticationFilter       │
  │                               ├─ Verify JWT                   │
  │                               ├─ Load User from DB        ──▶│
  │                               ├─ SecurityContext.set()   ◀───│
  │                               │                               │
  │                               ├─▶ TransactionController      │
  │                               │   ├─ @AuthenticationPrincipal │
  │                               │   │  currentUser = User(id=1) │
  │                               │   ├─ @Valid validates DTO     │
  │                               │   └─▶ TransactionService      │
  │                               │                               │
  │                               │       validateRules():        │
  │                               │       ├─ date ≤ today ✓      │
  │                               │       └─ amount > 0 ✓        │
  │                               │                               │
  │                               │       findCategory(id):       │
  │                               │       └─ SELECT * FROM    ──▶│
  │                               │          categories       ◀───│
  │                               │                               │
  │                               │       Create Transaction      │
  │                               │       ├─ user = User(1)       │
  │                               │       ├─ category = found     │
  │                               │       └─ @Transactional       │
  │                               │          save()           ──▶│
  │                               │                          INSERT
  │                               │                            ◀───│
  │                               │       mapToDTO()             │
  │                               │                               │
  │◀─────────────────────────────│201 CREATED                    │
  │{id: 1, amount: 150.50, ...}  │
```

### Flujo 2: Listar Transacciones (READ)

```
CLIENT                          SERVER                          DATABASE
  │                               │                               │
  ├─ GET /api/transactions        │                               │
  │  ?year=2024&month=6           │                               │
  │  Header: Bearer <JWT>         │                               │
  │                               │                               │
  ├──────────────────────────────▶│ JwtAuthenticationFilter       │
  │                               ├─ Verify JWT                   │
  │                               ├─ Set SecurityContext          │
  │                               │                               │
  │                               ├─▶ TransactionController      │
  │                               │   └─▶ TransactionService      │
  │                               │                               │
  │                               │    getTransactionsByMonth()   │
  │                               │    └─ Query:                  │
  │                               │       WHERE user_id = 1       │
  │                               │       AND YEAR(date)=2024     │
  │                               │       AND MONTH(date)=6   ──▶│
  │                               │       ORDER BY date DESC  SELECT
  │                               │                            ◀───│
  │                               │    mapToDTO() for each       │
  │                               │                               │
  │◀─────────────────────────────│200 OK                         │
  │[{id: 1, ...}, {id: 2, ...}]  │
```

### Flujo 3: Actualizar Transacción (UPDATE)

```
CLIENT                          SERVER                          DATABASE
  │                               │                               │
  ├─ PUT /api/transactions/1      │                               │
  │  {amount: 200.00, ...}        │                               │
  │  Header: Bearer <JWT>         │                               │
  │                               │                               │
  ├──────────────────────────────▶│ JwtAuthenticationFilter       │
  │                               ├─ Set SecurityContext          │
  │                               │                               │
  │                               ├─▶ TransactionController      │
  │                               │   └─▶ TransactionService      │
  │                               │                               │
  │                               │    ownershipCheck(1, 1):      │
  │                               │    ├─ SELECT * WHERE id=1 ──▶│
  │                               │    ├─ if user_id != 1    ◀───│
  │                               │    │  ❌ 403 Forbidden       │
  │                               │    └─ else continue ✅        │
  │                               │                               │
  │                               │    validateRules()           │
  │                               │    findCategory()            │
  │                               │                               │
  │                               │    @Transactional            │
  │                               │    ├─ t.setAmount(200)       │
  │                               │    ├─ save()             ──▶│
  │                               │    │  @PreUpdate:        UPDATE
  │                               │    │  updatedAt = NOW    ◀───│
  │                               │                               │
  │◀─────────────────────────────│200 OK                         │
  │{id: 1, amount: 200.00, ...}  │
```

### Flujo 4: Eliminar Transacción (DELETE)

```
CLIENT                          SERVER                          DATABASE
  │                               │                               │
  ├─ DELETE /api/transactions/1   │                               │
  │  Header: Bearer <JWT>         │                               │
  │                               │                               │
  ├──────────────────────────────▶│ ownershipCheck(1, 1) ✓        │
  │                               │                               │
  │                               ├─▶ transactionRepository      │
  │                               │   .delete()             ──▶  │
  │                               │                          DELETE
  │                               │                            ◀──│
  │                               │                               │
  │◀─────────────────────────────│204 NO CONTENT                 │
  │(sin body)                      │
```

---

## ✅ VALIDACIONES

### Validaciones en 3 Capas

```
┌─────────────────────────────────────────────┐
│ CAPA 1: Anotaciones en DTO                   │
├─────────────────────────────────────────────┤
│ @NotNull          → Campo obligatorio        │
│ @NotBlank         → No null, no espacios     │
│ @DecimalMin       → Monto ≥ 0.01             │
│ @Digits(13,2)     → Máximo 13 dígitos, 2 decimales
│ @Size(1, 255)     → Longitud string          │
│ @PastOrPresent    → Fecha no futura          │
│ @JsonFormat       → Formato de deserialización
│                                              │
│ 🔍 Se ejecuta: Cuando Spring valida DTO    │
│ ❌ Falla: MethodArgumentNotValidException   │
│    → 400 Bad Request                        │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│ CAPA 2: Lógica de Negocio (Service)         │
├─────────────────────────────────────────────┤
│ validateRules():                             │
│   if (date.isAfter(today))                   │
│     → BusinessException("fecha futura")     │
│   if (amount.signum() ≤ 0)                   │
│     → BusinessException("monto ≤ 0")        │
│                                              │
│ findCategory():                              │
│   if (category not found)                    │
│     → ResourceNotFoundException              │
│                                              │
│ ownershipCheck():                            │
│   if (transaction.user_id != user.id)        │
│     → UnauthorizedException                 │
│                                              │
│ 🔍 Se ejecuta: En el service                │
│ ❌ Falla: Excepción → 400/403/404            │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│ CAPA 3: Base de Datos (Constraints)         │
├─────────────────────────────────────────────┤
│ CREATE TABLE transactions (                  │
│   id BIGSERIAL PRIMARY KEY,                 │
│   amount NUMERIC(15,2) NOT NULL,            │
│   date DATE NOT NULL,                       │
│   user_id BIGINT NOT NULL                   │
│     REFERENCES users(id),                   │
│   category_id BIGINT NOT NULL               │
│     REFERENCES categories(id),              │
│   created_at TIMESTAMP NOT NULL,            │
│   updated_at TIMESTAMP NOT NULL             │
│ );                                           │
│                                              │
│ 🔍 Se ejecuta: Cuando se hace INSERT/UPDATE │
│ ❌ Falla: SQLException → 500 (no debería)   │
└─────────────────────────────────────────────┘
```

---

## 🗂️ QUERIES ESPECIALIZADAS

### Query 1: findByUserIdOrderByDateDesc

```sql
SELECT * FROM transactions
WHERE user_id = ?
ORDER BY date DESC
LIMIT 1000;
```

**Uso:** Listar todas las transacciones del usuario  
**Índice:** `idx_transaction_user_id`  
**Complejidad:** O(n)  
**Ventaja:** Rápida búsqueda por usuario

---

### Query 2: findByUserAndMonth

```sql
SELECT * FROM transactions
WHERE user_id = ?
  AND EXTRACT(YEAR FROM date) = ?
  AND EXTRACT(MONTH FROM date) = ?
ORDER BY date DESC;
```

**Uso:** Filtrar transacciones por mes específico  
**Índices:** `idx_transaction_user_id`, `idx_transaction_date`  
**Complejidad:** O(n) pero limitado por rango de fechas  
**Ventaja:** Datos mensuales para reportes

---

### Query 3: sumByUserMonthAndType

```sql
SELECT COALESCE(SUM(amount), 0) as total
FROM transactions
WHERE user_id = ?
  AND type = ?
  AND EXTRACT(YEAR FROM date) = ?
  AND EXTRACT(MONTH FROM date) = ?;
```

**Uso:** Calcular ingresos/gastos totales del mes  
**Índices:** `idx_transaction_user_id`, `idx_transaction_date`  
**Complejidad:** O(n) pero con aggregation en BD  
**Ventaja:** Suma directa en BD, no en memoria

---

### Query 4: sumExpensesByCategoryAndMonth

```sql
SELECT category_id, name, icon, COALESCE(SUM(amount), 0) as total
FROM transactions t
INNER JOIN categories c ON t.category_id = c.id
WHERE user_id = ?
  AND type = 'EXPENSE'
  AND EXTRACT(YEAR FROM date) = ?
  AND EXTRACT(MONTH FROM date) = ?
GROUP BY category_id, name, icon
ORDER BY SUM(amount) DESC;
```

**Uso:** Breakdown de gastos por categoría  
**Índices:** `idx_transaction_user_id`, `idx_transaction_date`  
**Complejidad:** O(n log n) con GROUP BY  
**Ventaja:** Agregación en BD optimizada

---

## 🚨 MANEJO DE ERRORES

### Excepciones Personalizadas

| Excepción | HTTP | Causa |
|-----------|------|-------|
| **BusinessException** | 400 | Regla de negocio violada (fecha futura, monto ≤ 0) |
| **ResourceNotFoundException** | 404 | Transacción o categoría no existe |
| **UnauthorizedException** | 403 | No es propietario (ownershipCheck falló) |
| **MethodArgumentNotValidException** | 400 | Validaciones de DTO fallaron |

### Ejemplo de Manejo

```java
// GlobalExceptionHandler.java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<ApiError> handleBusiness(BusinessException ex) {
    return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), null);
}
// Response:
// {
//   "status": 400,
//   "error": "Bad Request",
//   "message": "La fecha de la transaccion no puede ser futura.",
//   "timestamp": "2024-06-03T10:40:00"
// }
```

---

## 💡 EJEMPLOS DE USO

### Ejemplo 1: Crear Transacción

```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer eyJh..." \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 150.50,
    "description": "Compra de alimentos",
    "type": "EXPENSE",
    "date": "2024-06-03",
    "categoryId": 1
  }'

# Response: 201 Created
# {
#   "id": 1,
#   "amount": 150.50,
#   "description": "Compra de alimentos",
#   "type": "EXPENSE",
#   "date": "2024-06-03",
#   "category": {
#     "id": 1,
#     "name": "Alimentos",
#     "type": "EXPENSE",
#     "icon": "🛒",
#     "description": "..."
#   },
#   "createdAt": "2024-06-03 10:35:22"
# }
```

### Ejemplo 2: Listar del Mes Actual

```bash
curl -X GET "http://localhost:8080/api/transactions" \
  -H "Authorization: Bearer eyJh..."

# Response: 200 OK
# [
#   {"id": 1, "amount": 150.50, ...},
#   {"id": 2, "amount": 3000.00, ...}
# ]
```

### Ejemplo 3: Error - Fecha Futura

```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer eyJh..." \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00,
    "description": "Compra futura",
    "type": "EXPENSE",
    "date": "2024-12-31",
    "categoryId": 1
  }'

# Response: 400 Bad Request
# {
#   "status": 400,
#   "error": "Bad Request",
#   "message": "La fecha de la transaccion no puede ser futura.",
#   "timestamp": "2024-06-03T10:40:00"
# }
```

---

## 🎯 RESUMEN

| Aspecto | Detalles |
|---------|----------|
| **Entity** | Transaction con User y Category |
| **Controller** | CRUD endpoints protegidos con JWT |
| **Service** | Lógica con @Transactional, ownershipCheck |
| **Repository** | Queries optimizadas con índices |
| **DTOs** | Validaciones con @Valid, @JsonFormat |
| **Seguridad** | User ID de JWT, verificación de propiedad |
| **Validaciones** | 3 capas: DTO, Service, BD |
| **Errores** | Manejo centralizado con códigos HTTP |
| **Auditoría** | createdAt, updatedAt automáticos |


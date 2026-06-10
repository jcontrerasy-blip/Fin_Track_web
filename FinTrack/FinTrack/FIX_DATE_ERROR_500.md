# 🔧 CORRECCIÓN: Error 500 al enviar Transacción con Fecha en Swagger

## Problema Encontrado
**Error 500 Internal Server Error** al enviar una transacción con fecha desde Swagger.

### Causa Raíz
Jackson (librería de serialización JSON de Spring) no sabía cómo deserializar el campo `date` (tipo `LocalDate`) cuando viene desde el JSON del cliente.

---

## Soluciones Aplicadas

### 1️⃣ AÑADIDA ANOTACIÓN @JsonFormat EN DTO

**Archivo:** `TransactionRequestDTO.java`

```java
@NotNull(message = "La fecha es obligatoria.")
@PastOrPresent(message = "La fecha no puede ser futura.")
@JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
private LocalDate date;
```

✅ **Qué hace:**
- Especifica a Jackson el formato exacto de fecha esperado: `yyyy-MM-dd`
- Deserializa correctamente strings como `"2024-06-03"` a `LocalDate`
- También serializa `LocalDate` de vuelta a string en las respuestas

---

### 2️⃣ CONFIGURACIÓN JACKSON EN application.yaml

**Archivo:** `application.yaml`

```yaml
spring:
  jackson:
    serialization:
      write-dates-as-timestamps: false    # ← Importante
    deserialization:
      fail-on-unknown-properties: false
    default-property-inclusion: non_null
```

✅ **Qué hace:**
- `write-dates-as-timestamps: false` → Fechas como strings, no como timestamps numéricos
- Swagger ahora sabe mostrar un date-picker en lugar de número
- Las respuestas JSON devuelven `"2024-06-03"` en lugar de `[2024, 6, 3]`

---

## Flujo Arreglado

### Antes (Error 500) ❌
```
Cliente Swagger
    │
    ├─ Escribe fecha en calendar picker
    │
    ├─ Envía: {"date": "2024-06-03", ...}
    │
    ├─ Spring recibe el JSON
    │
    ├─ Jackson intenta deserializar
    │   └─ No sabe cómo convertir string a LocalDate
    │
    └─ Exception → 500 Internal Server Error
```

### Ahora (Funciona) ✅
```
Cliente Swagger
    │
    ├─ Escribe fecha en calendar picker
    │
    ├─ Envía: {"date": "2024-06-03", ...}
    │
    ├─ Spring recibe el JSON
    │
    ├─ Jackson deserializa
    │   └─ @JsonFormat(pattern = "yyyy-MM-dd") 
    │      Convierte "2024-06-03" → LocalDate
    │
    ├─ TransactionService.createTransaction(user, dto)
    │   └─ Validaciones funcionan correctamente
    │
    └─ 201 Created ✅
```

---

## Validaciones de Fecha Ahora Funcionan

### Ejemplo 1: Fecha Hoy (Válida)
```json
POST /api/transactions
Authorization: Bearer <token>
{
  "amount": 150.50,
  "description": "Compra",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "categoryId": 1
}

Response: 201 Created ✅
```

### Ejemplo 2: Fecha Futura (Rechazada)
```json
POST /api/transactions
Authorization: Bearer <token>
{
  "amount": 150.50,
  "description": "Compra futura",
  "type": "EXPENSE",
  "date": "2024-12-31",
  "categoryId": 1
}

Response: 400 Bad Request
{
  "status": 400,
  "error": "Bad Request",
  "message": "La fecha de la transaccion no puede ser futura.",
  "timestamp": "2024-06-03T16:00:00"
}
```

### Ejemplo 3: Fecha Pasada (Válida)
```json
POST /api/transactions
Authorization: Bearer <token>
{
  "amount": 100.00,
  "description": "Compra hace unos días",
  "type": "EXPENSE",
  "date": "2024-05-25",
  "categoryId": 1
}

Response: 201 Created ✅
```

---

## Archivos Modificados

```
📄 src/main/java/com/FinTrack/transaction/dto/TransactionRequestDTO.java
   └─ Agregada: @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)

📄 src/main/resources/application.yaml
   └─ Añadida sección spring.jackson con configuración de serialización
```

---

## Instrucciones para Probar

### Opción 1: Swagger UI (Recomendado)
```
1. Accede a: http://localhost:8080/swagger-ui.html
2. POST /api/auth/register → Registra un usuario
3. POST /api/auth/login → Obtiene el JWT token
4. POST /api/transactions → Crea una transacción
   - Haz clic en el campo "date"
   - Aparecerá un calendar picker
   - Selecciona una fecha (hoy o anterior)
   - Haz clic en "Execute"
   
   ✅ Verás: 201 Created
   ❌ No verás: 500 Internal Server Error
```

### Opción 2: cURL
```bash
TOKEN="tu-token-jwt-aqui"

curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 150.50,
    "description": "Compra de alimentos",
    "type": "EXPENSE",
    "date": "2024-06-03",
    "categoryId": 1
  }'
```

---

## Resultado Final

✅ **Problemas Resueltos:**
- Error 500 al enviar fecha eliminado
- Jackson ahora deserializa fechas correctamente
- Swagger muestra date-picker (mejor UX)
- Validaciones de fecha funcionan perfectamente
- Respuestas JSON con fechas en formato legible

✅ **Compilación:** SUCCESS
✅ **Servidor:** Corriendo en puerto 8080
✅ **Swagger UI:** Accesible en http://localhost:8080/swagger-ui.html


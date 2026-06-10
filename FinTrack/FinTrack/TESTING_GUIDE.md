# 🔐 GUÍA DE PRUEBAS - FLUJO DE AUTENTICACIÓN Y TRANSACCIONES

## Requisitos Previos
- Backend corriendo en `http://localhost:8080`
- Base de datos PostgreSQL accesible
- Herramienta: Postman, Thunder Client, o cURL

---

## 📋 PASO 1: REGISTRAR NUEVO USUARIO

### Request
```
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "fullName": "Juan Pérez",
  "email": "juan.perez@example.com",
  "password": "ValidPass123!"
}
```

### Response (201 Created)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "juan.perez@example.com",
  "fullName": "Juan Pérez"
}
```

✅ **Guarda el `token` para los siguientes requests**

---

## 📋 PASO 2: OBTENER PERFIL DEL USUARIO

### Request
```
GET http://localhost:8080/api/users/me
Authorization: Bearer <TOKEN_AQUI>
```

### Response (200 OK)
```json
{
  "id": 1,
  "email": "juan.perez@example.com",
  "fullName": "Juan Pérez",
  "createdAt": "2024-06-03 10:30:45"
}
```

---

## 📋 PASO 3: OBTENER CATEGORÍAS DISPONIBLES

### Request
```
GET http://localhost:8080/api/categories
Authorization: Bearer <TOKEN_AQUI>
```

### Response (200 OK)
```json
[
  {
    "id": 1,
    "name": "Alimentos",
    "type": "EXPENSE",
    "icon": "🛒",
    "description": "Compras de alimentos y supermercado"
  },
  {
    "id": 2,
    "name": "Salario",
    "type": "INCOME",
    "icon": "💰",
    "description": "Ingresos por salario"
  },
  ...
]
```

✅ **Guarda al menos un `categoryId` (ej: 1 para Alimentos)**

---

## 📋 PASO 4: CREAR TRANSACCIÓN (GASTO)

### Request
```
POST http://localhost:8080/api/transactions
Authorization: Bearer <TOKEN_AQUI>
Content-Type: application/json

{
  "amount": 150.50,
  "description": "Compra de alimentos en supermercado",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "categoryId": 1
}
```

### Response (201 Created)
```json
{
  "id": 1,
  "amount": 150.50,
  "description": "Compra de alimentos en supermercado",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "category": {
    "id": 1,
    "name": "Alimentos",
    "type": "EXPENSE",
    "icon": "🛒",
    "description": "Compras de alimentos y supermercado"
  },
  "createdAt": "2024-06-03 10:35:22"
}
```

---

## 📋 PASO 5: CREAR TRANSACCIÓN (INGRESO)

### Request
```
POST http://localhost:8080/api/transactions
Authorization: Bearer <TOKEN_AQUI>
Content-Type: application/json

{
  "amount": 3000.00,
  "description": "Salario mensual",
  "type": "INCOME",
  "date": "2024-06-01",
  "categoryId": 2
}
```

### Response (201 Created)
```json
{
  "id": 2,
  "amount": 3000.00,
  "description": "Salario mensual",
  "type": "INCOME",
  "date": "2024-06-01",
  "category": {
    "id": 2,
    "name": "Salario",
    "type": "INCOME",
    "icon": "💰",
    "description": "Ingresos por salario"
  },
  "createdAt": "2024-06-03 10:35:22"
}
```

---

## 📋 PASO 6: LISTAR TRANSACCIONES

### Request - Todas las transacciones
```
GET http://localhost:8080/api/transactions
Authorization: Bearer <TOKEN_AQUI>
```

### Request - Transacciones de un mes específico
```
GET http://localhost:8080/api/transactions?year=2024&month=6
Authorization: Bearer <TOKEN_AQUI>
```

### Response (200 OK)
```json
[
  {
    "id": 2,
    "amount": 3000.00,
    "description": "Salario mensual",
    "type": "INCOME",
    "date": "2024-06-01",
    "category": {...},
    "createdAt": "2024-06-03 10:35:22"
  },
  {
    "id": 1,
    "amount": 150.50,
    "description": "Compra de alimentos en supermercado",
    "type": "EXPENSE",
    "date": "2024-06-03",
    "category": {...},
    "createdAt": "2024-06-03 10:35:22"
  }
]
```

---

## 📋 PASO 7: ACTUALIZAR TRANSACCIÓN

### Request
```
PUT http://localhost:8080/api/transactions/1
Authorization: Bearer <TOKEN_AQUI>
Content-Type: application/json

{
  "amount": 200.00,
  "description": "Compra de alimentos actualizada",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "categoryId": 1
}
```

### Response (200 OK)
```json
{
  "id": 1,
  "amount": 200.00,
  "description": "Compra de alimentos actualizada",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "category": {...},
  "createdAt": "2024-06-03 10:35:22"
}
```

---

## 📋 PASO 8: ELIMINAR TRANSACCIÓN

### Request
```
DELETE http://localhost:8080/api/transactions/1
Authorization: Bearer <TOKEN_AQUI>
```

### Response (204 No Content)
```
(sin body)
```

---

## 📋 PASO 9: OBTENER REPORTE MENSUAL

### Request
```
GET http://localhost:8080/api/reports/monthly?year=2024&month=6
Authorization: Bearer <TOKEN_AQUI>
```

### Response (200 OK)
```json
{
  "year": 2024,
  "month": 6,
  "totalIncome": 3000.00,
  "totalExpense": 200.00,
  "balance": 2800.00
}
```

---

## 📋 PASO 10: OBTENER GASTOS POR CATEGORÍA

### Request
```
GET http://localhost:8080/api/reports/by-category?year=2024&month=6
Authorization: Bearer <TOKEN_AQUI>
```

### Response (200 OK)
```json
[
  {
    "categoryId": 1,
    "categoryName": "Alimentos",
    "categoryIcon": "🛒",
    "total": 200.00
  }
]
```

---

## 🔴 PRUEBAS DE ERROR

### ❌ Crear transacción sin token
```
POST http://localhost:8080/api/transactions
Content-Type: application/json

{ ... }

Response: 403 Forbidden
```

### ❌ Crear transacción con fecha futura
```
POST http://localhost:8080/api/transactions
Authorization: Bearer <TOKEN_AQUI>
Content-Type: application/json

{
  "amount": 100.00,
  "description": "Compra futura",
  "type": "EXPENSE",
  "date": "2024-12-31",  ❌ Fecha futura
  "categoryId": 1
}

Response: 400 Bad Request
{
  "status": 400,
  "error": "Bad Request",
  "message": "La fecha de la transaccion no puede ser futura.",
  "timestamp": "2024-06-03T10:40:00"
}
```

### ❌ Crear transacción con monto negativo
```
POST http://localhost:8080/api/transactions
Authorization: Bearer <TOKEN_AQUI>
Content-Type: application/json

{
  "amount": -100.00,  ❌ Monto negativo
  "description": "Compra inválida",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "categoryId": 1
}

Response: 400 Bad Request
```

### ❌ Crear transacción con categoría inexistente
```
POST http://localhost:8080/api/transactions
Authorization: Bearer <TOKEN_AQUI>
Content-Type: application/json

{
  "amount": 100.00,
  "description": "Compra",
  "type": "EXPENSE",
  "date": "2024-06-03",
  "categoryId": 99999  ❌ No existe
}

Response: 404 Not Found
{
  "status": 404,
  "error": "Not Found",
  "message": "Categoria con id 99999 no encontrada.",
  "timestamp": "2024-06-03T10:40:00"
}
```

---

## 🔐 SEGURIDAD - AISLAMIENTO POR USUARIO

### Escenario: Usuario A intenta ver transacciones de Usuario B

#### 1️⃣ Usuario A se registra y crea transacción
```
POST /api/auth/register
{ "email": "userA@test.com", ... }
→ Token: tokenA

POST /api/transactions (con tokenA)
{ "amount": 100.00, ... }
→ Transaction ID: 1
```

#### 2️⃣ Usuario B se registra
```
POST /api/auth/register
{ "email": "userB@test.com", ... }
→ Token: tokenB
```

#### 3️⃣ Usuario B intenta ver transacción de Usuario A
```
GET http://localhost:8080/api/transactions
Authorization: Bearer tokenB

Response: 200 OK
[ ]  ← VACÍO (no puede ver las de User A) ✅
```

#### 4️⃣ Usuario B intenta actualizar transacción de Usuario A
```
PUT http://localhost:8080/api/transactions/1
Authorization: Bearer tokenB
Content-Type: application/json
{ ... }

Response: 403 Forbidden ✅
{
  "status": 403,
  "error": "Forbidden",
  "message": "No tienes permiso para acceder a este recurso."
}
```

---

## 🧪 COMANDO CURL RÁPIDO

```bash
# 1. Registrar
TOKEN=$(curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName":"Test User",
    "email":"test@example.com",
    "password":"ValidPass123!"
  }' | jq -r '.token')

echo "Token: $TOKEN"

# 2. Crear transacción
curl -X POST http://localhost:8080/api/transactions \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "amount":150.50,
    "description":"Test transaction",
    "type":"EXPENSE",
    "date":"2024-06-03",
    "categoryId":1
  }' | jq

# 3. Listar transacciones
curl -X GET http://localhost:8080/api/transactions \
  -H "Authorization: Bearer $TOKEN" | jq
```

---

## 📊 SWAGGER UI

Accede a la documentación interactiva en:
```
http://localhost:8080/swagger-ui.html
```

Allí puedes probar todos los endpoints desde la interfaz web.


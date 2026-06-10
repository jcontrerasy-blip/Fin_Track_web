# 📚 ÍNDICE DE DOCUMENTACIÓN - FinTrack Backend

Bienvenido a la documentación completa del backend de **FinTrack**. Esta documentación cubre la arquitectura, estructura, lógica de negocio y referencias técnicas del proyecto.

---

## 📖 DOCUMENTOS DISPONIBLES

### 1. 🏗️ **ARQUITECTURA_DEL_PROYECTO.md** (COMPLETO)
**Descripción:** Visión general completa de la arquitectura  
**Secciones principales:**
- Árbol de paquetería completo
- Descripción general del proyecto
- Arquitectura de capas (Layered Pattern)
- Componentes principales (Auth, Security, Entities)
- Lógica de transacciones explicada
- Flujos de datos (Registro → Login → Creación transacción)
- Stack tecnológico detallado
- Relaciones entre entidades
- Seguridad y aislamiento de datos
- Flujo completo de usuario creando transacción

**Cuándo consultar:**
- Quieres entender cómo funciona todo el proyecto
- Necesitas ver cómo se conectan los módulos
- Buscas información de stack tecnológico
- Quieres un flujo completo desde registro hasta transacción

---

### 2. 💳 **LOGICA_TRANSACCIONES.md** (ESPECIALIZADO)
**Descripción:** Guía detallada de la lógica de transacciones  
**Secciones principales:**
- Estructura del módulo transaction
- Clases principales con código fuente comentado
- Transactionable.java (Entity JPA)
- TransactionController.java (REST endpoints)
- TransactionService.java (Business logic) ⭐ CORE
- TransactionRepository.java (Data access)
- DTOs con validaciones
- Flujos de operación (CREATE, READ, UPDATE, DELETE)
- Validaciones en 3 capas
- Queries especializadas
- Manejo de errores
- Ejemplos de uso con cURL

**Cuándo consultar:**
- Necesitas entender cómo funcionan las transacciones
- Quieres ver código fuente real de la lógica
- Necesitas información sobre validaciones
- Buscas ejemplos de queries o API calls
- Quieres entender ownershipCheck() y seguridad

---

### 3. 🚀 **REFERENCIA_RAPIDA.md** (CHEAT SHEET)
**Descripción:** Guía de consulta rápida y referencia visual  
**Secciones principales:**
- Árbol de paquetería con emojis
- Tabla "¿Dónde está...?" para búsquedas
- Flujos clave visualizados
- Entidades y relaciones
- Comandos Maven rápidos
- Tabla de endpoints
- Configuración importante
- Validaciones resumidas
- Patrones usados
- Tips prácticos

**Cuándo consultar:**
- Necesitas una referencia rápida
- Olvidas dónde está algo
- Quieres recordar un endpoint
- Necesitas comandos Maven
- Buscas una validación específica

---

## 🎯 RECOMENDACIÓN DE USO POR PERFIL

### 👨‍💼 **Nuevo en el Proyecto (Onboarding)**
```
1. Lee: REFERENCIA_RAPIDA.md
   └─ Para familiarizarte con la estructura
2. Lee: ARQUITECTURA_DEL_PROYECTO.md
   └─ Para entender cómo funciona todo
3. Consulta: LOGICA_TRANSACCIONES.md (si necesitas detalles)
   └─ Para código específico
```

### 👨‍💻 **Desarrollador Trabajando en Transacciones**
```
1. Referencia: LOGICA_TRANSACCIONES.md
   └─ Código, flujos, validaciones
2. Consulta: REFERENCIA_RAPIDA.md (si necesitas recordar algo)
3. Referencia: ARQUITECTURA_DEL_PROYECTO.md (contexto general)
```

### 🔍 **Revisor de Código / Code Reviewer**
```
1. Consulta: LOGICA_TRANSACCIONES.md
   └─ Validaciones, seguridad, patrones
2. Referencia: ARQUITECTURA_DEL_PROYECTO.md
   └─ Patrones arquitectónicos
3. Cheat Sheet: REFERENCIA_RAPIDA.md
   └─ Endpoints y flujos
```

### 🏗️ **Arquitecto / Tech Lead**
```
1. Lee: ARQUITECTURA_DEL_PROYECTO.md (completo)
   └─ Visión general
2. Lee: LOGICA_TRANSACCIONES.md (patrones y diseño)
3. Referencia: REFERENCIA_RAPIDA.md (para presentaciones)
```

---

## 📊 MAPEO DE CONTENIDO

### Por Módulo

#### 🔐 **AUTH (Autenticación)**
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Componentes > AUTENTICACIÓN | JWT Service, Filter, Config |
| LOGICA_TRANSACCIONES | N/A | No aplica |
| REFERENCIA | ¿Dónde está? | AuthController, AuthService, JwtService |

#### 👤 **USER (Usuarios)**
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Componentes > USER | Entity, Endpoints |
| LOGICA_TRANSACCIONES | N/A | No aplica |
| REFERENCIA | Endpoints | GET /api/users/me |

#### 💳 **TRANSACTION (Transacciones)** ⭐
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Lógica de Transacciones | Flujo completo |
| LOGICA_TRANSACCIONES | TODO (completo) | Código, validaciones, queries |
| REFERENCIA | Endpoints, flujos | POST/GET/PUT/DELETE |

#### 🏷️ **CATEGORY (Categorías)**
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Componentes > CATEGORY | Entity, endpoints, seed |
| LOGICA_TRANSACCIONES | N/A | No aplica |
| REFERENCIA | Endpoints | GET /api/categories |

#### 📊 **REPORT (Reportes)**
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Lógica de Transacciones > Queries | sumByUserMonthAndType |
| LOGICA_TRANSACCIONES | Queries Especializadas | Queries 3 y 4 |
| REFERENCIA | Endpoints | GET /api/reports/* |

#### ⚙️ **CONFIG (Configuración)**
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Componentes > CONFIG | SecurityConfig, ApplicationConfig |
| LOGICA_TRANSACCIONES | N/A | No aplica |
| REFERENCIA | Configuración Importante | application.yaml |

#### ⚠️ **EXCEPTION (Manejo de errores)**
| Doc | Sección | Detalles |
|-----|---------|----------|
| ARQUITECTURA | Componentes > EXCEPTION | GlobalExceptionHandler |
| LOGICA_TRANSACCIONES | Manejo de Errores | Excepciones personalizadas |
| REFERENCIA | Flujo de Error | Visualización de manejo |

---

## 🔍 BÚSQUEDA POR TEMA

### Si quieres saber...

| Tema | Documento | Sección |
|------|-----------|---------|
| **Cómo registrarse** | ARQUITECTURA | Flujo 1: Registro y Login |
| **Cómo funciona JWT** | ARQUITECTURA | Componentes > AUTENTICACIÓN |
| **Cómo crear transacción** | LOGICA_TRANSACCIONES | Flujo 1: Crear Transacción |
| **Qué validaciones hay** | LOGICA_TRANSACCIONES | Validaciones |
| **Cómo se aislan datos** | ARQUITECTURA | Seguridad y Aislamiento |
| **Qué es ownershipCheck()** | LOGICA_TRANSACCIONES | Clases Principales > TransactionService |
| **Qué queries hay** | LOGICA_TRANSACCIONES | Queries Especializadas |
| **Cómo funcionan reportes** | LOGICA_TRANSACCIONES | Queries 3 y 4 |
| **Dónde está AuthService** | REFERENCIA | ¿Dónde está...? |
| **Qué endpoints existen** | REFERENCIA | Endpoints Principales |
| **Cómo compilar** | REFERENCIA | Comandos Rápidos |
| **Cómo ejecutar servidor** | REFERENCIA | Comandos Rápidos |
| **Qué es @JsonFormat** | LOGICA_TRANSACCIONES | DTOs |
| **Cómo funcionan índices** | LOGICA_TRANSACCIONES | Transaction Entity |
| **Qué es @Transactional** | LOGICA_TRANSACCIONES | Flujos de Operación |

---

## 🗂️ ESTRUCTURA DE DIRECTORIOS

```
FinTrack/
├── 📖 ARQUITECTURA_DEL_PROYECTO.md  ← Lee aquí primero
├── 💳 LOGICA_TRANSACCIONES.md       ← Detalle de código
├── 🚀 REFERENCIA_RAPIDA.md          ← Consulta rápida
├── 📚 INDEX.md                      ← Tú estás aquí
│
├── src/main/java/com/FinTrack/
│   ├── auth/                ← Autenticación
│   ├── user/                ← Usuarios
│   ├── transaction/         ← Transacciones (★ CORE)
│   ├── category/            ← Categorías
│   ├── report/              ← Reportes
│   ├── security/            ← JWT & Security
│   ├── config/              ← Configuración
│   └── exception/           ← Manejo de errores
│
└── src/main/resources/
    ├── application.yaml     ← Configuración
    └── db/data.sql         ← Seed de categorías
```

---

## ⚡ CONCEPTOS CLAVE

### 1. **Aislamiento de Datos**
Cada usuario **solo puede ver y modificar sus propias transacciones**.

```
SELECT * FROM transactions WHERE user_id = currentUser.id
```

**Documentado en:** ARQUITECTURA (Seguridad) + LOGICA_TRANSACCIONES (ownershipCheck)

---

### 2. **Validaciones en 3 Capas**
- **DTO Annotations** (`@Valid`, `@NotNull`, etc)
- **Business Logic** (`validateRules()`)
- **Database Constraints** (NOT NULL, NUMERIC precision)

**Documentado en:** LOGICA_TRANSACCIONES (Validaciones)

---

### 3. **JWT Authentication**
- Token generado en login/register
- Validado en cada request
- Contiene email del usuario
- Expira en 24 horas

**Documentado en:** ARQUITECTURA (Autenticación) + REFERENCIA (Flujo 2: Seguridad)

---

### 4. **Transacciones ACID**
```java
@Transactional
public void save() {
    // Atomic: Todo o nada
    // Consistent: BD consistente
    // Isolated: Transacciones concurrentes aisladas
    // Durable: Persiste en disco
}
```

**Documentado en:** LOGICA_TRANSACCIONES (TransactionService)

---

### 5. **DTO Pattern**
Separa la representación interna (Entity) de la externa (DTO).

```
JSON Request → TransactionRequestDTO → Validado
Entity → Mapeo → TransactionResponseDTO → JSON Response
```

**Documentado en:** LOGICA_TRANSACCIONES (DTOs)

---

## 🎓 FLUJOS APRENDER ORDEN

### Orden Recomendado para Aprender

```
1. REFERENCIA_RAPIDA.md
   └─ Familiaridad con estructura

2. ARQUITECTURA_DEL_PROYECTO.md
   ├─ Stack tecnológico
   ├─ Componentes principales
   └─ Flujo completo de usuario

3. LOGICA_TRANSACCIONES.md
   ├─ Código real de transacciones
   ├─ Validaciones
   ├─ Seguridad (ownershipCheck)
   └─ Queries y ejemplos

4. Revisar código fuente
   └─ src/main/java/com/FinTrack/transaction/
```

---

## 🔗 REFERENCIAS CRUZADAS

### ARQUITECTURA → LOGICA_TRANSACCIONES
- "Lógica de Transacciones" → Todo el documento LOGICA_TRANSACCIONES
- "Flujo de Creación" → LOGICA_TRANSACCIONES (Flujo 1)

### LOGICA_TRANSACCIONES → REFERENCIA
- "TransactionService.ownershipCheck()" → REFERENCIA (¿Dónde está?)
- "Endpoints" → REFERENCIA (Endpoints Principales)

### REFERENCIA → ARQUITECTURA
- "User isolation" → ARQUITECTURA (Seguridad)
- "Patrones" → ARQUITECTURA (Stack Tecnológico)

---

## 📞 CÓMO USAR ESTA DOCUMENTACIÓN

### Escenario 1: "Necesito arreglar un bug en transacciones"
```
1. Lee: LOGICA_TRANSACCIONES.md
2. Busca: ¿En qué método está el bug?
3. Encuentra: Código fuente comentado
4. Referencia: Ejemplos de uso
```

### Escenario 2: "Quiero agregar una nueva validación"
```
1. Lee: LOGICA_TRANSACCIONES (Validaciones)
2. Entiende: Capa donde agregar
3. Referencia: Patrones existentes
4. Implementa en: TransactionService o TransactionRequestDTO
```

### Escenario 3: "No recuerdo cómo funcionaba X"
```
1. Consulta: REFERENCIA_RAPIDA.md
2. Busca en tabla "¿Dónde está...?"
3. Salta a documento completo si necesitas detalles
```

### Escenario 4: "Quiero crear un nuevo módulo similar a transacciones"
```
1. Lee: ARQUITECTURA_DEL_PROYECTO.md (Patrones)
2. Lee: LOGICA_TRANSACCIONES.md (Ejemplo real)
3. Usa como template: Estructura transaction/
```

---

## 📈 EVOLUCIÓN DE LA DOCUMENTACIÓN

**Versión 1.0** (Actual)
- ✅ Arquitectura completa
- ✅ Lógica de transacciones detallada
- ✅ Referencia rápida
- ✅ Índice

**Futuras versiones podrían incluir:**
- [ ] Diagramas UML
- [ ] Secuencias de interacción
- [ ] Guía de testing
- [ ] Performance tuning guide
- [ ] Troubleshooting guide
- [ ] Migration guide (si cambia BD)

---

## ✅ CHECKLIST: HAS ENTENDIDO SI...

Después de leer la documentación, deberías poder responder:

- [ ] ¿Cuál es el entry point de la aplicación?
- [ ] ¿Cómo se autentica un usuario?
- [ ] ¿Cómo se crea una transacción?
- [ ] ¿Cómo se valida una transacción?
- [ ] ¿Cómo se aislan datos por usuario?
- [ ] ¿Qué es ownershipCheck() y por qué?
- [ ] ¿Cuáles son los endpoints principales?
- [ ] ¿Cómo se manejan los errores?
- [ ] ¿Qué validaciones existen en 3 capas?
- [ ] ¿Cómo se consultan reportes?

**Si respondiste SÍ a todas → ¡Dominas la arquitectura! 🎉**

---

## 🆘 TROUBLESHOOTING

### "No encontré información sobre X"
1. Busca en REFERENCIA_RAPIDA.md (tabla de búsqueda)
2. Usa Ctrl+F en los documentos
3. Revisa el índice de secciones en cada doc

### "Necesito entender un método específico"
1. Localiza en REFERENCIA (¿Dónde está?)
2. Lee la documentación en LOGICA_TRANSACCIONES.md
3. Consulta el código fuente real

### "No entiendo cómo funciona la seguridad"
1. Lee ARQUITECTURA (Seguridad y aislamiento)
2. Lee LOGICA_TRANSACCIONES (ownershipCheck)
3. Revisa REFERENCIA (Flujo 2: Seguridad)

---

## 📝 NOTAS IMPORTANTES

> ⚠️ **Validación de Fecha:** Recuerda que con @JsonFormat es CRÍTICO para que Swagger funcione. Sin él, da 500 error.

> 🔒 **Security Check:** `ownershipCheck()` es fundamental. Sin él, un usuario podría ver/modificar transacciones ajenas.

> 💾 **ACID Compliance:** `@Transactional` asegura que la operación sea completa o no se guarde nada.

> 📊 **Queries Optimizadas:** Los índices en user_id y date hacen que las queries sean O(log n).

---

## 📚 RECURSOS ADICIONALES

Dentro del proyecto encontrarás:
- `HELP.md` - Guía de desarrollo general
- `pom.xml` - Dependencias del proyecto
- `application.yaml` - Configuración
- `data.sql` - Seed inicial de categorías

En línea:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI: `http://localhost:8080/v3/api-docs`

---

**Última actualización:** 2024-06-03  
**Versión:** 1.0  
**Status:** ✅ Completa


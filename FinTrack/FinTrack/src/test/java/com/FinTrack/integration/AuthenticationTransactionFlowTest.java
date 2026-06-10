package com.FinTrack.integration;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.FinTrack.auth.dto.AuthResponseDTO;
import com.FinTrack.auth.dto.LoginRequestDTO;
import com.FinTrack.auth.dto.RegisterRequestDTO;
import com.FinTrack.transaction.TransactionType;
import com.FinTrack.transaction.dto.TransactionRequestDTO;
import com.FinTrack.transaction.dto.TransactionResponseDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("🔐 FLUJO DE AUTENTICACIÓN Y TRANSACCIONES")
public class AuthenticationTransactionFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String jwtToken;
    private Long categoryId = 1L; // Categoría de prueba

    @BeforeEach
    void setup() {
        jwtToken = null;
    }

    // ─────────────────────────────────────────────────────────────────────
    // ✅ PASO 1: REGISTRO
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("✅ Paso 1: Registrar nuevo usuario con validaciones correctas")
    void testRegisterNewUser() throws Exception {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setFullName("Juan Pérez");
        request.setEmail("juan@test.com");
        request.setPassword("ValidPass123!");

        MvcResult result = mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("juan@test.com"))
                .andExpect(jsonPath("$.fullName").value("Juan Pérez"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        AuthResponseDTO response = objectMapper.readValue(responseBody, AuthResponseDTO.class);
        jwtToken = response.getToken();

        assertNotNull(jwtToken, "El token JWT no debe ser nulo");
    }

    @Test
    @DisplayName("❌ Registro fallido: email duplicado")
    void testRegisterDuplicateEmail() throws Exception {
        // Registrar primer usuario
        RegisterRequestDTO request1 = new RegisterRequestDTO();
        request1.setFullName("Usuario Uno");
        request1.setEmail("duplicado@test.com");
        request1.setPassword("ValidPass123!");

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        // Intentar registrar con mismo email
        RegisterRequestDTO request2 = new RegisterRequestDTO();
        request2.setFullName("Usuario Dos");
        request2.setEmail("duplicado@test.com");
        request2.setPassword("ValidPass456!");

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Ya existe una cuenta")));
    }

    @Test
    @DisplayName("❌ Registro fallido: contraseña débil")
    void testRegisterWeakPassword() throws Exception {
        RegisterRequestDTO request = new RegisterRequestDTO();
        request.setFullName("Usuario Test");
        request.setEmail("test@test.com");
        request.setPassword("weak"); // No cumple requisitos

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Error"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // ✅ PASO 2: LOGIN
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("✅ Paso 2: Login exitoso obtiene JWT token")
    void testLoginSuccess() throws Exception {
        // Primero registramos
        RegisterRequestDTO registerReq = new RegisterRequestDTO();
        registerReq.setFullName("Test User");
        registerReq.setEmail("logintest@test.com");
        registerReq.setPassword("ValidPass123!");

        mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated());

        // Ahora hacemos login
        LoginRequestDTO loginReq = new LoginRequestDTO();
        loginReq.setEmail("logintest@test.com");
        loginReq.setPassword("ValidPass123!");

        MvcResult result = mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value("logintest@test.com"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        AuthResponseDTO response = objectMapper.readValue(responseBody, AuthResponseDTO.class);
        jwtToken = response.getToken();

        assertNotNull(jwtToken, "El token JWT debe obtenerse en login");
    }

    @Test
    @DisplayName("❌ Login fallido: credenciales inválidas")
    void testLoginInvalidCredentials() throws Exception {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setEmail("noexiste@test.com");
        request.setPassword("WrongPass123!");

        mockMvc.perform(
                post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    // ─────────────────────────────────────────────────────────────────────
    // ✅ PASO 3: CREAR TRANSACCIÓN (CON JWT TOKEN)
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("✅ Paso 3: Crear transacción con autenticación JWT")
    void testCreateTransactionWithJWT() throws Exception {
        // 1. Registrar y obtener token
        String token = registerAndLogin("transtest@test.com", "ValidPass123!");

        // 2. Crear transacción
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("150.50"));
        request.setDescription("Compra de alimentos");
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.now());
        request.setCategoryId(categoryId);

        MvcResult result = mockMvc.perform(
                post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.amount").value(150.50))
                .andExpect(jsonPath("$.description").value("Compra de alimentos"))
                .andExpect(jsonPath("$.type").value("EXPENSE"))
                .andExpect(jsonPath("$.category.id").value(categoryId))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        TransactionResponseDTO response = objectMapper.readValue(responseBody, TransactionResponseDTO.class);

        assertNotNull(response.getId(), "La transacción debe tener ID");
        assertEquals(request.getAmount(), response.getAmount());
        assertEquals(request.getDescription(), response.getDescription());
    }

    @Test
    @DisplayName("❌ Crear transacción sin JWT token")
    void testCreateTransactionWithoutJWT() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("50.00"));
        request.setDescription("Test");
        request.setType(TransactionType.INCOME);
        request.setDate(LocalDate.now());
        request.setCategoryId(categoryId);

        mockMvc.perform(
                post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("❌ Crear transacción con JWT inválido")
    void testCreateTransactionWithInvalidJWT() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("50.00"));
        request.setDescription("Test");
        request.setType(TransactionType.INCOME);
        request.setDate(LocalDate.now());
        request.setCategoryId(categoryId);

        mockMvc.perform(
                post("/api/transactions")
                        .header("Authorization", "Bearer invalid.token.here")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    // ─────────────────────────────────────────────────────────────────────
    // ✅ PASO 4: VALIDACIONES DE TRANSACCIÓN
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("❌ Crear transacción con fecha futura (inválida)")
    void testCreateTransactionFutureDate() throws Exception {
        String token = registerAndLogin("futuredate@test.com", "ValidPass123!");

        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("100.00"));
        request.setDescription("Compra futura");
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.now().plusDays(1)); // Fecha futura ❌
        request.setCategoryId(categoryId);

        mockMvc.perform(
                post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    @DisplayName("❌ Crear transacción con monto negativo (inválida)")
    void testCreateTransactionNegativeAmount() throws Exception {
        String token = registerAndLogin("negative@test.com", "ValidPass123!");

        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("-50.00")); // Monto negativo ❌
        request.setDescription("Compra negativa");
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.now());
        request.setCategoryId(categoryId);

        mockMvc.perform(
                post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("❌ Crear transacción con categoría no existente")
    void testCreateTransactionInvalidCategory() throws Exception {
        String token = registerAndLogin("invalidcat@test.com", "ValidPass123!");

        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal("100.00"));
        request.setDescription("Test");
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.now());
        request.setCategoryId(99999L); // Categoría no existe ❌

        mockMvc.perform(
                post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // ─────────────────────────────────────────────────────────────────────
    // ✅ PASO 5: LISTAR TRANSACCIONES (AISLAMIENTO POR USUARIO)
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("✅ Listar transacciones solo del usuario autenticado")
    void testListTransactionsIsolationByUser() throws Exception {
        // Usuario 1: crea transacción
        String token1 = registerAndLogin("user1@test.com", "ValidPass123!");
        createTransaction(token1, "100.00", "Gasto User 1");

        // Usuario 2: crea transacción
        String token2 = registerAndLogin("user2@test.com", "ValidPass456!");
        createTransaction(token2, "200.00", "Gasto User 2");

        // Usuario 1: lista sus transacciones
        mockMvc.perform(
                get("/api/transactions")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].description").value("Gasto User 1"))
                // NO debe ver transacciones de User 2 ✅
                .andExpect(jsonPath("$.length()").value(1));
    }

    // ─────────────────────────────────────────────────────────────────────
    // MÉTODOS AUXILIARES
    // ─────────────────────────────────────────────────────────────────────

    private String registerAndLogin(String email, String password) throws Exception {
        // Registrar
        RegisterRequestDTO registerReq = new RegisterRequestDTO();
        registerReq.setFullName("Test User " + email);
        registerReq.setEmail(email);
        registerReq.setPassword(password);

        MvcResult registerResult = mockMvc.perform(
                post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String registerBody = registerResult.getResponse().getContentAsString();
        AuthResponseDTO registerResponse = objectMapper.readValue(registerBody, AuthResponseDTO.class);

        return registerResponse.getToken();
    }

    private void createTransaction(String token, String amount, String description) throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO();
        request.setAmount(new BigDecimal(amount));
        request.setDescription(description);
        request.setType(TransactionType.EXPENSE);
        request.setDate(LocalDate.now());
        request.setCategoryId(categoryId);

        mockMvc.perform(
                post("/api/transactions")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

}


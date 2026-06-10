package com.FinTrack.transaction;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.FinTrack.category.Category;
import com.FinTrack.category.CategoryRepository;
import com.FinTrack.category.dto.CategoryResponseDTO;
import com.FinTrack.exception.BusinessException;
import com.FinTrack.exception.ResourceNotFoundException;
import com.FinTrack.exception.UnauthorizedException;
import com.FinTrack.transaction.dto.TransactionRequestDTO;
import com.FinTrack.transaction.dto.TransactionResponseDTO;
import com.FinTrack.user.User;

import lombok.RequiredArgsConstructor;

/**
 * Servicio de negocio para el módulo de transacciones.
 *
 * Responsabilidades:
 *  1. Validar reglas de negocio (fecha no futura, monto positivo)
 *  2. Verificar propiedad antes de modificar o eliminar (ownershipCheck)
 *  3. Orquestar persistencia con @Transactional
 *  4. Mapear entidades a DTOs de respuesta (incluye amount y description)
 *
 * ⚠️ IMPORTANTE — FetchType.LAZY en Transaction.user:
 *  ownershipCheck() accede a t.getUser().getId().
 *  Esto es seguro SOLO dentro de métodos @Transactional.
 *  NUNCA llamar ownershipCheck() fuera de un contexto transaccional.
 */
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository    categoryRepository;

    // ── READ ──────────────────────────────────────────────────────────────────

    /**
     * Devuelve todas las transacciones del usuario autenticado.
     * Ordenadas de más reciente a más antigua.
     */
    public List<TransactionResponseDTO> getAllTransactions(User user) {
        return transactionRepository
                .findByUserIdOrderByDateDesc(user.getId())
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    /**
     * Devuelve transacciones filtradas por año y mes.
     * Si no se pasan year/month, devuelve todas las del usuario.
     *
     * @param user  Usuario autenticado extraído del JWT
     * @param year  Año a filtrar (nullable)
     * @param month Mes a filtrar 1–12 (nullable)
     * @throws BusinessException si month está fuera del rango 1–12
     */
    public List<TransactionResponseDTO> getTransactionsByMonth(
            User user, Integer year, Integer month) {

        if (year == null || month == null) {
            return getAllTransactions(user);
        }

        if (month < 1 || month > 12) {
            throw new BusinessException("El mes debe estar entre 1 y 12.");
        }

        return transactionRepository
                .findByUserAndMonth(user.getId(), year, month)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    // ── CREATE ────────────────────────────────────────────────────────────────

    /**
     * Crea una nueva transacción para el usuario autenticado.
     *
     * Flujo:
     *  1. validateRules → verifica fecha no futura y monto positivo
     *  2. findCategory  → verifica que la categoría exista en BD
     *  3. Transaction.builder con amount y description incluidos
     *  4. save → @PrePersist asigna createdAt y updatedAt automáticamente
     *  5. mapToDTO → respuesta 201 con todos los campos
     *
     * @param user Usuario autenticado desde @AuthenticationPrincipal
     * @param dto  Datos de entrada ya validados por @Valid
     * @return TransactionResponseDTO con id, amount, description, type, date, category, createdAt
     */
    @Transactional
    public TransactionResponseDTO createTransaction(User user, TransactionRequestDTO dto) {
        validateRules(dto);
        Category category = findCategory(dto.getCategoryId());

        Transaction t = Transaction.builder()
                .amount(dto.getAmount())                  // ✅ monto registrado
                .description(dto.getDescription().trim()) // ✅ descripción sin espacios extra
                .type(dto.getType())
                .date(dto.getDate())
                .user(user)
                .category(category)
                .build();

        return mapToDTO(transactionRepository.save(t));
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    /**
     * Actualiza una transacción existente del usuario.
     *
     * Seguridad: ownershipCheck verifica que la transacción pertenezca
     * al usuario antes de permitir la modificación.
     *
     * @param user Usuario autenticado
     * @param id   ID de la transacción a actualizar
     * @param dto  Nuevos datos validados por @Valid
     * @return TransactionResponseDTO actualizado
     * @throws ResourceNotFoundException si la transacción no existe
     * @throws UnauthorizedException     si no pertenece al usuario
     */
    @Transactional
    public TransactionResponseDTO updateTransaction(
            User user, Long id, TransactionRequestDTO dto) {

        Transaction t = ownershipCheck(id, user.getId());
        validateRules(dto);
        Category category = findCategory(dto.getCategoryId());

        t.setAmount(dto.getAmount());                  // ✅ monto actualizado
        t.setDescription(dto.getDescription().trim()); // ✅ descripción actualizada
        t.setType(dto.getType());
        t.setDate(dto.getDate());
        t.setCategory(category);
        // @PreUpdate asigna updatedAt = LocalDateTime.now() automáticamente

        return mapToDTO(transactionRepository.save(t));
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    /**
     * Elimina una transacción del usuario.
     *
     * Seguridad: ownershipCheck verifica propiedad antes de eliminar.
     *
     * @param user Usuario autenticado
     * @param id   ID de la transacción a eliminar
     * @throws ResourceNotFoundException si la transacción no existe
     * @throws UnauthorizedException     si no pertenece al usuario
     */
    @Transactional
    public void deleteTransaction(User user, Long id) {
        transactionRepository.delete(ownershipCheck(id, user.getId()));
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    /**
     * Verifica que la transacción exista y pertenezca al usuario indicado.
     *
     * ⚠️ Debe ejecutarse SIEMPRE dentro de un método @Transactional.
     *    Transaction.user es LAZY — fuera de sesión JPA lanza
     *    LazyInitializationException → 500.
     *
     * @param transactionId ID de la transacción buscada
     * @param userId        ID del usuario autenticado
     * @return Transaction si existe y pertenece al usuario
     * @throws ResourceNotFoundException si no existe
     * @throws UnauthorizedException     si no pertenece al usuario
     */
    private Transaction ownershipCheck(Long transactionId, Long userId) {
        Transaction t = transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transaccion", transactionId));

        if (!t.getUser().getId().equals(userId)) {
            throw new UnauthorizedException();
        }
        return t;
    }

    /**
     * Valida reglas de negocio sobre el DTO.
     * Se ejecuta después de Bean Validation (@Valid) como segunda capa.
     *
     * Reglas:
     *  - La fecha no puede ser posterior a hoy
     *  - El monto debe ser un número positivo (signum > 0)
     *
     * @throws BusinessException si alguna regla se viola
     */
    private void validateRules(TransactionRequestDTO dto) {
        if (dto.getDate().isAfter(LocalDate.now())) {
            throw new BusinessException("La fecha de la transaccion no puede ser futura.");
        }
        if (dto.getAmount().signum() <= 0) {
            throw new BusinessException("El monto debe ser un numero positivo mayor a cero.");
        }
    }

    /**
     * Busca una categoría por su ID en la base de datos.
     *
     * @param categoryId ID de la categoría
     * @return Category si existe
     * @throws ResourceNotFoundException si no existe en BD
     */
    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Categoria", categoryId));
    }

    /**
     * Mapea una entidad Transaction al DTO de respuesta.
     *
     * Incluye: id, amount, description, type, date, createdAt, category (completo).
     *
     * ✅ Solo accede a t.getCategory() (EAGER) → seguro sin @Transactional.
     * ❌ NO accede a t.getUser() (LAZY) → evita LazyInitializationException.
     */
    private TransactionResponseDTO mapToDTO(Transaction t) {
        return TransactionResponseDTO.builder()
                .id(t.getId())
                .amount(t.getAmount())           // ✅ monto en respuesta
                .description(t.getDescription()) // ✅ descripción en respuesta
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
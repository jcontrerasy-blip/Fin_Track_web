package com.FinTrack.transaction;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.FinTrack.transaction.dto.TransactionRequestDTO;
import com.FinTrack.transaction.dto.TransactionResponseDTO;
import com.FinTrack.user.User;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controller REST para el módulo de transacciones.
 * Endpoint base: /api/transactions
 *
 * Todos los endpoints requieren JWT válido en el header:
 *   Authorization: Bearer <token>
 *
 * El usuario autenticado se inyecta automáticamente con @AuthenticationPrincipal.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * POST /api/transactions
     * Registra una nueva transacción con monto, descripción, tipo, fecha y categoría.
     *
     * Body JSON requerido:
     * {
     *   "amount":      150.50,
     *   "description": "Compra de alimentos",
     *   "type":        "EXPENSE",
     *   "date":        "2024-06-03",
     *   "categoryId":  1
     * }
     *
     * @return 201 Created + TransactionResponseDTO (incluye amount y description)
     */
    @PostMapping
    public ResponseEntity<TransactionResponseDTO> create(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody TransactionRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(transactionService.createTransaction(currentUser, dto));
    }

    /**
     * GET /api/transactions
     * Lista todas las transacciones del usuario.
     *
     * Filtro opcional por mes:
     *   ?year=2024&month=6  → solo ese mes
     *   (sin params)        → todas las transacciones
     *
     * @return 200 OK + lista de TransactionResponseDTO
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
     * Actualiza monto, descripción, tipo, fecha y categoría de una transacción.
     *
     * @return 200 OK + TransactionResponseDTO actualizado
     *         403 si no es propietario | 404 si no existe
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
     * Elimina una transacción del usuario.
     *
     * @return 204 No Content (sin body)
     *         403 si no es propietario | 404 si no existe
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long id) {

        transactionService.deleteTransaction(currentUser, id);
        return ResponseEntity.noContent().build();
    }
}
package com.FinTrack.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.FinTrack.category.dto.CategoryResponseDTO;
import com.FinTrack.transaction.TransactionType;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Builder;
import lombok.Getter;

/**
 * DTO de salida que representa una transacción en las respuestas JSON.
 *
 * Ejemplo de respuesta:
 * {
 *   "id":          1,
 *   "amount":      150.50,
 *   "description": "Compra de alimentos",
 *   "type":        "EXPENSE",
 *   "date":        "2024-06-03",
 *   "category":    { "id": 1, "name": "Alimentos", "type": "EXPENSE", ... },
 *   "createdAt":   "2024-06-03 10:35:22"
 * }
 */
@Getter
@Builder
public class TransactionResponseDTO {

    private Long            id;

    /** Monto de la transacción. */
    private BigDecimal      amount;

    /** Descripción legible de la transacción. */
    private String          description;

    /** Tipo: INCOME o EXPENSE. */
    private TransactionType type;

    /** Fecha en formato yyyy-MM-dd. */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    /** Categoría completa asociada (id, name, type, icon, description). */
    private CategoryResponseDTO category;

    /** Fecha y hora de creación en formato yyyy-MM-dd HH:mm:ss. */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
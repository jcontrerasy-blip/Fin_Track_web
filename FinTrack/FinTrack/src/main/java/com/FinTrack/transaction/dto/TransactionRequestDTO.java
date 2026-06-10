package com.FinTrack.transaction.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.FinTrack.transaction.TransactionType;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO de entrada para crear o actualizar una transacción.
 *
 * Todos los campos son obligatorios. Las validaciones se ejecutan
 * automáticamente gracias a @Valid en el Controller.
 *
 * Ejemplo de JSON de entrada:
 * {
 *   "amount":      150.50,
 *   "description": "Compra de alimentos",
 *   "type":        "EXPENSE",
 *   "date":        "2024-06-03",
 *   "categoryId":  1
 * }
 */
@Getter
@Setter
public class TransactionRequestDTO {

    /**
     * Monto de la transacción.
     * - Obligatorio
     * - Mayor a 0.01
     * - Máximo 13 dígitos enteros y 2 decimales
     */
    @NotNull(message = "El monto es obligatorio.")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero.")
    @Digits(
        integer  = 13,
        fraction = 2,
        message  = "El monto no puede tener mas de 2 decimales ni superar 13 digitos enteros."
    )
    private BigDecimal amount;

    /**
     * Descripción de la transacción.
     * - Obligatoria, no puede ser vacía ni solo espacios
     * - Entre 1 y 255 caracteres
     */
    @NotBlank(message = "La descripcion es obligatoria.")
    @Size(
        min     = 1,
        max     = 255,
        message = "La descripcion debe tener entre 1 y 255 caracteres."
    )
    private String description;

    /**
     * Tipo de transacción.
     * Valores válidos: INCOME, EXPENSE
     */
    @NotNull(message = "El tipo de transaccion es obligatorio.")
    private TransactionType type;

    /**
     * Fecha de la transacción.
     * - No puede ser futura
     * - Formato: yyyy-MM-dd (ej. "2024-06-03")
     */
    @NotNull(message = "La fecha es obligatoria.")
    @PastOrPresent(message = "La fecha no puede ser futura.")
    @JsonFormat(pattern = "yyyy-MM-dd", shape = JsonFormat.Shape.STRING)
    private LocalDate date;

    /**
     * ID de la categoría a asociar.
     * Debe existir en la base de datos.
     */
    @NotNull(message = "La categoria es obligatoria.")
    private Long categoryId;
}
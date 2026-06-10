package com.FinTrack.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.FinTrack.category.Category;
import com.FinTrack.user.User;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidad JPA que representa una transacción financiera.
 *
 * Campos principales:
 *  - amount:      monto de la transacción (BigDecimal, precisión 15,2)
 *  - description: descripción legible (máx 255 caracteres)
 *  - type:        INCOME o EXPENSE
 *  - date:        fecha de la transacción (no futura)
 *
 * Relaciones:
 *  - user     → FetchType.LAZY  (propietario, no se carga en cada query)
 *  - category → FetchType.EAGER (siempre incluida en la respuesta)
 *
 * Auditoría automática: createdAt y updatedAt vía @PrePersist / @PreUpdate.
 */
@Entity
@Table(
    name = "transactions",
    indexes = {
        @Index(name = "idx_transaction_user_id", columnList = "user_id"),
        @Index(name = "idx_transaction_date",    columnList = "date")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Monto de la transacción. Máx 13 enteros + 2 decimales. Ej: 150.50 */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /** Descripción de la transacción. Ej: "Compra de alimentos" */
    @Column(nullable = false, length = 255)
    private String description;

    /** Tipo de transacción: INCOME (ingreso) o EXPENSE (gasto). */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TransactionType type;

    /** Fecha de la transacción. No puede ser futura. */
    @Column(nullable = false)
    private LocalDate date;

    /**
     * Usuario propietario.
     * LAZY: acceder a getUser() solo dentro de un contexto @Transactional.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Categoría de la transacción.
     * EAGER: siempre cargada, necesaria para construir TransactionResponseDTO.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** Fecha-hora de creación. No se modifica tras el INSERT. */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Fecha-hora de última actualización. */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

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
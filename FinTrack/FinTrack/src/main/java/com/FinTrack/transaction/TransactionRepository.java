
package com.FinTrack.transaction;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repositorio de acceso a datos para Transaction.
 *
 * ⚠️ IMPORTANTE — Compatibilidad con PostgreSQL:
 *  Hibernate 6 + PostgreSQL NO soporta FUNCTION('YEAR', ...) en JPQL.
 *  Todas las queries de filtro por fecha usan nativeQuery = true
 *  con EXTRACT(YEAR FROM date) / EXTRACT(MONTH FROM date).
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Lista todas las transacciones de un usuario.
     * Ordena de más reciente a más antigua.
     * Usa índice idx_transaction_user_id.
     */
    List<Transaction> findByUserIdOrderByDateDesc(Long userId);

    /**
     * Filtra transacciones de un usuario por año y mes.
     *
     * Usa EXTRACT nativo de PostgreSQL para evitar error:
     * "function year(date) does not exist"
     */
    @Query(value = """
            SELECT * FROM transactions
            WHERE user_id                  = :userId
              AND EXTRACT(YEAR  FROM date) = :year
              AND EXTRACT(MONTH FROM date) = :month
            ORDER BY date DESC
            """, nativeQuery = true)
    List<Transaction> findByUserAndMonth(
            @Param("userId") Long userId,
            @Param("year")   int  year,
            @Param("month")  int  month
    );

    /**
     * Suma montos por tipo de transacción en un mes dado.
     * Retorna 0 si no hay registros (COALESCE).
     *
     * Usada por ReportService para calcular ingresos/gastos totales del mes.
     *
     * NOTA: :type debe pasarse como String ("INCOME" o "EXPENSE") al usar nativeQuery.
     */
    @Query(value = """
            SELECT COALESCE(SUM(amount), 0)
            FROM transactions
            WHERE user_id                  = :userId
              AND type                     = :type
              AND EXTRACT(YEAR  FROM date) = :year
              AND EXTRACT(MONTH FROM date) = :month
            """, nativeQuery = true)
    BigDecimal sumByUserMonthAndType(
            @Param("userId") Long   userId,
            @Param("type")   String type,
            @Param("year")   int    year,
            @Param("month")  int    month
    );

    /**
     * Reporte de transacciones agrupadas por categoría y tipo.
     *
     * Reemplaza a sumExpensesByCategoryAndMonth y sumExpensesByCategoryAndMonthFiltered.
     *
     * Filtros opcionales (null = sin filtro):
     *  - :type       → INCOME | EXPENSE | OTHER  (null = todos los tipos)
     *  - :categoryId → id de categoría           (null = todas las categorías)
     *
     * Retorna Object[] con:
     *  [0] category_id  (Long)
     *  [1] name         (String)
     *  [2] icon         (String)
     *  [3] type         (String)
     *  [4] total        (BigDecimal)
     */
    @Query(value = """
            SELECT t.category_id,
                   c.name,
                   c.icon,
                   t.type,
                   COALESCE(SUM(t.amount), 0) AS total
            FROM transactions t
            INNER JOIN categories c ON t.category_id = c.id
            WHERE t.user_id                  = :userId
              AND EXTRACT(YEAR  FROM t.date) = :year
              AND EXTRACT(MONTH FROM t.date) = :month
              AND (:type       IS NULL OR t.type        = :type)
              AND (:categoryId IS NULL OR t.category_id = :categoryId)
            GROUP BY t.category_id, c.name, c.icon, t.type
            ORDER BY SUM(t.amount) DESC
            """, nativeQuery = true)
    List<Object[]> sumByCategoryFiltered(
            @Param("userId")     Long   userId,
            @Param("year")       int    year,
            @Param("month")      int    month,
            @Param("type")       String type,
            @Param("categoryId") Long   categoryId
    );
}
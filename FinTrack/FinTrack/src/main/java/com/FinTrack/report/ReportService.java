package com.FinTrack.report;

import com.FinTrack.exception.BusinessException;
import com.FinTrack.exception.ResourceNotFoundException;
import com.FinTrack.report.dto.CategorySummaryDTO;
import com.FinTrack.report.dto.MonthlySummaryDTO;
import com.FinTrack.transaction.TransactionRepository;
import com.FinTrack.transaction.TransactionType;
import com.FinTrack.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionRepository transactionRepository;

    // ──────────────────────────────────────────────
    // Resumen mensual (sin cambios)
    // ──────────────────────────────────────────────
    public MonthlySummaryDTO getMonthlySummary(User user, Integer year, Integer month) {
        int y = (year  != null) ? year  : LocalDate.now().getYear();
        int m = (month != null) ? month : LocalDate.now().getMonthValue();

        if (m < 1 || m > 12)
            throw new BusinessException("El mes debe estar entre 1 y 12.");

        BigDecimal totalIncome  = transactionRepository
                .sumByUserMonthAndType(user.getId(), TransactionType.INCOME.name(),  y, m);
        BigDecimal totalExpense = transactionRepository
                .sumByUserMonthAndType(user.getId(), TransactionType.EXPENSE.name(), y, m);

        return MonthlySummaryDTO.builder()
                .year(y)
                .month(m)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .balance(totalIncome.subtract(totalExpense))
                .build();
    }

    // ──────────────────────────────────────────────
    // Reporte por categoría con filtros opcionales
    // ──────────────────────────────────────────────
    public List<CategorySummaryDTO> getByCategory(
            User user, Integer year, Integer month, String type, Long categoryId) {

        int y = (year  != null) ? year  : LocalDate.now().getYear();
        int m = (month != null) ? month : LocalDate.now().getMonthValue();

        if (m < 1 || m > 12)
            throw new BusinessException("El mes debe estar entre 1 y 12.");

        // Validar type si fue enviado
        String resolvedType = null;
        if (type != null) {
            String upper = type.toUpperCase();
            boolean valid = Arrays.stream(TransactionType.values())
                    .anyMatch(t -> t.name().equals(upper));
            if (!valid)
                throw new BusinessException(
                        "Tipo inválido: '" + type + "'. Use INCOME, EXPENSE u OTHER.");
            resolvedType = upper;
        }

        List<Object[]> rows = transactionRepository
                .sumByCategoryFiltered(user.getId(), y, m, resolvedType, categoryId);

        if (rows.isEmpty() && categoryId != null)
            throw new ResourceNotFoundException(
                    "No se encontraron transacciones para la categoría con id: " + categoryId);

        return rows.stream()
                .map(row -> CategorySummaryDTO.builder()
                        .categoryId((Long)       row[0])
                        .categoryName((String)   row[1])
                        .categoryIcon((String)   row[2])
                        .transactionType((String) row[3])
                        .total((BigDecimal)       row[4])
                        .build())
                .toList();
    }
}
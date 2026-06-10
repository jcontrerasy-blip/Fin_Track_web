package com.FinTrack.report;

import com.FinTrack.report.dto.CategorySummaryDTO;
import com.FinTrack.report.dto.MonthlySummaryDTO;
import com.FinTrack.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/monthly")
    public ResponseEntity<MonthlySummaryDTO> monthly(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {

        return ResponseEntity.ok(
                reportService.getMonthlySummary(currentUser, year, month));
    }

    /**
     * Parámetros opcionales:
     *  - year       : año (default: año actual)
     *  - month      : mes 1-12 (default: mes actual)
     *  - type       : INCOME | EXPENSE | OTHER (default: todos)
     *  - categoryId : filtra por una categoría específica
     */
    @GetMapping("/by-category")
    public ResponseEntity<List<CategorySummaryDTO>> byCategory(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) String  type,
            @RequestParam(required = false) Long    categoryId) {

        return ResponseEntity.ok(
                reportService.getByCategory(currentUser, year, month, type, categoryId));
    }
}
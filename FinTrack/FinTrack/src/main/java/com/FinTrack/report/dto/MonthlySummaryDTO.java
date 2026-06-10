package com.FinTrack.report.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MonthlySummaryDTO {

    private int        year;
    private int        month;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal balance;   // totalIncome - totalExpense
}
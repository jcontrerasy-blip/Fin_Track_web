package com.FinTrack.report.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CategorySummaryDTO {

    private Long       categoryId;
    private String     categoryName;
    private String     categoryIcon;
    private String     transactionType; // INCOME, EXPENSE u OTHER
    private BigDecimal total;
}
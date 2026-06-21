package com.viraj.expensetracker.budget.dto;

import java.math.BigDecimal;

public record BudgetUsageResponse(
        Integer budgetId,
        Integer categoryId,
        String categoryName,
        String categoryColor,
        BigDecimal monthlyLimit,
        BigDecimal spent,
        BigDecimal remaining,
        BigDecimal percentageUsed,
        Integer month,
        Integer year
) {
}

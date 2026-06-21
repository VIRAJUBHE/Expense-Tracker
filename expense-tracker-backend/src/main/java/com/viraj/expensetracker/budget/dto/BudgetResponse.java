package com.viraj.expensetracker.budget.dto;

import java.math.BigDecimal;

public record BudgetResponse(
        Integer id,
        Integer categoryId,
        String categoryName,
        String categoryColor,
        BigDecimal monthlyLimit,
        Integer month,
        Integer year
) {
}

package com.viraj.expensetracker.analytics.dto;

import java.math.BigDecimal;

public record SpendByCategoryResponse(
        Integer categoryId,
        String categoryName,
        String categoryColor,
        BigDecimal total
) {
}

package com.viraj.expensetracker.analytics.dto;

import java.math.BigDecimal;

public record MonthlyTrendResponse(
        Integer year,
        Integer month,
        BigDecimal income,
        BigDecimal expense
) {
}

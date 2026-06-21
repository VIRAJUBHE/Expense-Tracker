package com.viraj.expensetracker.analytics.dto;

import com.viraj.expensetracker.common.model.TransactionType;

import java.math.BigDecimal;

public record MonthlyTypeTotal(
        Integer year,
        Integer month,
        TransactionType type,
        BigDecimal total
) {
}

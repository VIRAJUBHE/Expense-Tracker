package com.viraj.expensetracker.recurring.dto;

import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.recurring.RecurringFrequency;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringTransactionResponse(
        Integer id,
        Integer categoryId,
        String categoryName,
        String categoryColor,
        BigDecimal amount,
        TransactionType type,
        RecurringFrequency frequency,
        LocalDate nextRunDate,
        boolean active,
        String description
) {
}

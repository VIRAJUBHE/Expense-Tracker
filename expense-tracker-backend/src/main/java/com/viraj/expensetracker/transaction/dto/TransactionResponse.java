package com.viraj.expensetracker.transaction.dto;

import com.viraj.expensetracker.common.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Integer id,
        Integer categoryId,
        String categoryName,
        String categoryColor,
        Integer recurringId,
        BigDecimal amount,
        TransactionType type,
        String description,
        LocalDate transactionDate
) {
}

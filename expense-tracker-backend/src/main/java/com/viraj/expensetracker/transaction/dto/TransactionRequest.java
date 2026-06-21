package com.viraj.expensetracker.transaction.dto;

import com.viraj.expensetracker.common.model.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull Integer categoryId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull TransactionType type,
        @Size(max = 255) String description,
        @NotNull LocalDate transactionDate
) {
}

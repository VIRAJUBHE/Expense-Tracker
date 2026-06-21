package com.viraj.expensetracker.recurring.dto;

import com.viraj.expensetracker.common.model.TransactionType;
import com.viraj.expensetracker.recurring.RecurringFrequency;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecurringTransactionRequest(
        @NotNull Integer categoryId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotNull TransactionType type,
        @NotNull RecurringFrequency frequency,
        @NotNull LocalDate nextRunDate,
        boolean active,
        @Size(max = 255) String description
) {
}

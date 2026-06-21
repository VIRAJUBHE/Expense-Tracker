package com.viraj.expensetracker.category.dto;

import com.viraj.expensetracker.common.model.TransactionType;

public record CategoryResponse(
        Integer id,
        Integer userId,
        String name,
        TransactionType type,
        String color,
        boolean global
) {
}

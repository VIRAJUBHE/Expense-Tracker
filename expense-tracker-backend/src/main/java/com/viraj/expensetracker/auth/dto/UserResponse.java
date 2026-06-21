package com.viraj.expensetracker.auth.dto;

import java.time.Instant;

public record UserResponse(
        Integer id,
        String name,
        String email,
        Instant createdAt
) {
}

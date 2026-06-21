package com.viraj.expensetracker.auth.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}

package com.econstruction.dto.user;

import com.econstruction.enums.UserRole;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        UserRole role,
        LocalDateTime createdAt
) {
}

package com.ranjan.fms.dto;

import com.ranjan.fms.model.Role;
import com.ranjan.fms.model.UserStatus;

import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        UserStatus status,
        Instant createdAt
) {
}

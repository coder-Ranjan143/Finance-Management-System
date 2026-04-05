package com.ranjan.fms.security;

import com.ranjan.fms.model.Role;
import com.ranjan.fms.model.UserStatus;

public record AuthenticatedUser(
        Long id,
        String email,
        Role role,
        UserStatus status
) {
}

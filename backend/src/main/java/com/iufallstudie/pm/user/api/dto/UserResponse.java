package com.iufallstudie.pm.user.api.dto;

import com.iufallstudie.pm.user.domain.UserRole;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        UserRole role,
        boolean active,
        Instant createdAt
) {
}

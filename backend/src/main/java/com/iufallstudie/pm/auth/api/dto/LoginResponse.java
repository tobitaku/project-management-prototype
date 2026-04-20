package com.iufallstudie.pm.auth.api.dto;

import com.iufallstudie.pm.user.api.dto.UserResponse;

import java.time.Instant;

public record LoginResponse(
        String token,
        String tokenType,
        Instant expiresAt,
        UserResponse user
) {
}

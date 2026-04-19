package com.iufallstudie.pm.user.api.dto;

import java.util.UUID;

public record UserSummary(
        UUID id,
        String email,
        String firstName,
        String lastName
) {
}

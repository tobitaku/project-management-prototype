package com.iufallstudie.pm.project.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateProjectRequest(
        @NotBlank @Size(max = 200) String name,
        @Size(max = 10000) String description,
        @NotNull UUID createdByUserId
) {
}

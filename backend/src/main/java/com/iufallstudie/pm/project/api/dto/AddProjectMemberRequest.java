package com.iufallstudie.pm.project.api.dto;

import com.iufallstudie.pm.project.domain.ProjectRole;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AddProjectMemberRequest(
        @NotNull UUID userId,
        @NotNull ProjectRole projectRole
) {
}

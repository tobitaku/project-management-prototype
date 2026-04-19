package com.iufallstudie.pm.project.api.dto;

import com.iufallstudie.pm.project.domain.ProjectStatus;
import com.iufallstudie.pm.user.api.dto.UserSummary;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(
        UUID id,
        String name,
        String description,
        ProjectStatus status,
        Instant createdAt,
        UserSummary createdBy,
        int taskCount,
        int doneTaskCount
) {
}

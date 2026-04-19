package com.iufallstudie.pm.task.api.dto;

import com.iufallstudie.pm.task.domain.TaskStatus;
import com.iufallstudie.pm.user.api.dto.UserSummary;

import java.time.Instant;
import java.util.UUID;

public record TaskResponse(
        UUID id,
        UUID projectId,
        String title,
        String description,
        TaskStatus status,
        UserSummary assignee,
        Instant createdAt,
        Instant updatedAt
) {
}

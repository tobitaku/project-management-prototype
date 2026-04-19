package com.iufallstudie.pm.task.api.dto;

import com.iufallstudie.pm.task.domain.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTaskStatusRequest(
        @NotNull TaskStatus status
) {
}

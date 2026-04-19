package com.iufallstudie.pm.project.api.dto;

import com.iufallstudie.pm.project.domain.ProjectRole;
import com.iufallstudie.pm.user.api.dto.UserSummary;

import java.util.UUID;

public record ProjectMemberResponse(
        UUID id,
        UserSummary user,
        ProjectRole projectRole
) {
}

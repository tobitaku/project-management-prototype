package com.iufallstudie.pm.common.security;

import com.iufallstudie.pm.project.domain.ProjectMemberRepository;
import com.iufallstudie.pm.project.domain.ProjectRole;
import com.iufallstudie.pm.user.domain.UserRole;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component("projectSecurity")
public class ProjectSecurity {

    private final ProjectMemberRepository memberRepository;

    public ProjectSecurity(ProjectMemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional(readOnly = true)
    public boolean isMember(UUID projectId) {
        return CurrentUser.principal()
                .map(user -> user.getRole() == UserRole.ADMIN
                        || memberRepository.existsByProjectIdAndUserId(projectId, user.getId()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean isLead(UUID projectId) {
        return CurrentUser.principal()
                .map(user -> user.getRole() == UserRole.ADMIN
                        || memberRepository.existsByProjectIdAndUserIdAndProjectRole(
                                projectId, user.getId(), ProjectRole.LEAD))
                .orElse(false);
    }
}

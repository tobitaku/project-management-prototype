package com.iufallstudie.pm.common.security;

import com.iufallstudie.pm.project.domain.ProjectMemberRepository;
import com.iufallstudie.pm.project.domain.ProjectRole;
import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.domain.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectSecurityTest {

    @Mock private ProjectMemberRepository memberRepository;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticate(UserRole role, UUID userId) {
        User user = new User();
        user.setId(userId);
        user.setEmail("user@example.com");
        user.setFirstName("Test");
        user.setLastName("User");
        user.setPasswordHash("hash");
        user.setRole(role);
        user.setActive(true);
        user.setCreatedAt(Instant.now());
        PmUserDetails principal = new PmUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }

    @Test
    void isMember_returnsTrueForAdminWithoutRepositoryLookup() {
        ProjectSecurity projectSecurity = new ProjectSecurity(memberRepository);
        authenticate(UserRole.ADMIN, UUID.randomUUID());

        assertThat(projectSecurity.isMember(UUID.randomUUID())).isTrue();
        verify(memberRepository, never()).existsByProjectIdAndUserId(any(), any());
    }

    @Test
    void isMember_returnsTrueWhenEmployeeHasMembership() {
        ProjectSecurity projectSecurity = new ProjectSecurity(memberRepository);
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        authenticate(UserRole.EMPLOYEE, userId);
        when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(true);

        assertThat(projectSecurity.isMember(projectId)).isTrue();
    }

    @Test
    void isMember_returnsFalseWhenEmployeeNotInProject() {
        ProjectSecurity projectSecurity = new ProjectSecurity(memberRepository);
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        authenticate(UserRole.EMPLOYEE, userId);
        when(memberRepository.existsByProjectIdAndUserId(projectId, userId)).thenReturn(false);

        assertThat(projectSecurity.isMember(projectId)).isFalse();
    }

    @Test
    void isMember_returnsFalseWhenNoAuthentication() {
        ProjectSecurity projectSecurity = new ProjectSecurity(memberRepository);
        assertThat(projectSecurity.isMember(UUID.randomUUID())).isFalse();
    }

    @Test
    void isLead_returnsTrueOnlyWhenLeadRoleRecorded() {
        ProjectSecurity projectSecurity = new ProjectSecurity(memberRepository);
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        authenticate(UserRole.PROJECT_LEAD, userId);
        when(memberRepository.existsByProjectIdAndUserIdAndProjectRole(projectId, userId, ProjectRole.LEAD))
                .thenReturn(true);

        assertThat(projectSecurity.isLead(projectId)).isTrue();
    }

    @Test
    void isLead_returnsFalseWhenOnlyPlainMember() {
        ProjectSecurity projectSecurity = new ProjectSecurity(memberRepository);
        UUID userId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        authenticate(UserRole.PROJECT_LEAD, userId);
        when(memberRepository.existsByProjectIdAndUserIdAndProjectRole(projectId, userId, ProjectRole.LEAD))
                .thenReturn(false);

        assertThat(projectSecurity.isLead(projectId)).isFalse();
    }

    private static <T> T any() {
        return org.mockito.ArgumentMatchers.any();
    }
}

package com.iufallstudie.pm.project.service;

import com.iufallstudie.pm.common.exception.ConflictException;
import com.iufallstudie.pm.common.exception.NotFoundException;
import com.iufallstudie.pm.project.api.dto.CreateProjectRequest;
import com.iufallstudie.pm.project.api.dto.ProjectResponse;
import com.iufallstudie.pm.project.api.dto.UpdateProjectRequest;
import com.iufallstudie.pm.project.domain.Project;
import com.iufallstudie.pm.project.domain.ProjectMember;
import com.iufallstudie.pm.project.domain.ProjectMemberRepository;
import com.iufallstudie.pm.project.domain.ProjectRepository;
import com.iufallstudie.pm.project.domain.ProjectRole;
import com.iufallstudie.pm.project.domain.ProjectStatus;
import com.iufallstudie.pm.user.api.dto.UserSummary;
import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.domain.UserRole;
import com.iufallstudie.pm.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private ProjectMemberRepository memberRepository;
    @Mock private UserService userService;
    @Mock private ProjectMapper projectMapper;

    @InjectMocks private ProjectService projectService;

    private User creator;

    @BeforeEach
    void setUp() {
        creator = new User();
        creator.setId(UUID.randomUUID());
        creator.setEmail("lead@example.com");
        creator.setFirstName("Lara");
        creator.setLastName("Lead");
        creator.setRole(UserRole.PROJECT_LEAD);
        creator.setActive(true);
        creator.setCreatedAt(Instant.now());
    }

    @Test
    void createProject_persistsProjectAndAddsCreatorAsLead() {
        CreateProjectRequest request = new CreateProjectRequest("Portal", "Beschreibung");
        when(userService.loadUser(creator.getId())).thenReturn(creator);
        when(projectMapper.toResponse(any(Project.class))).thenAnswer(inv -> {
            Project p = inv.getArgument(0);
            return new ProjectResponse(
                    p.getId(), p.getName(), p.getDescription(), p.getStatus(),
                    p.getCreatedAt(),
                    new UserSummary(creator.getId(), creator.getEmail(),
                            creator.getFirstName(), creator.getLastName()),
                    0, 0);
        });

        ProjectResponse response = projectService.createProject(request, creator.getId());

        ArgumentCaptor<Project> projectCaptor = ArgumentCaptor.forClass(Project.class);
        verify(projectRepository).save(projectCaptor.capture());
        Project saved = projectCaptor.getValue();
        assertThat(saved.getName()).isEqualTo("Portal");
        assertThat(saved.getStatus()).isEqualTo(ProjectStatus.ACTIVE);
        assertThat(saved.getCreatedBy()).isEqualTo(creator);

        ArgumentCaptor<ProjectMember> memberCaptor = ArgumentCaptor.forClass(ProjectMember.class);
        verify(memberRepository).save(memberCaptor.capture());
        assertThat(memberCaptor.getValue().getProjectRole()).isEqualTo(ProjectRole.LEAD);
        assertThat(memberCaptor.getValue().getUser()).isEqualTo(creator);

        assertThat(response.name()).isEqualTo("Portal");
    }

    @Test
    void createProject_propagatesWhenUserMissing() {
        CreateProjectRequest request = new CreateProjectRequest("Portal", null);
        UUID missingId = UUID.randomUUID();
        when(userService.loadUser(missingId)).thenThrow(new NotFoundException("nicht gefunden"));

        assertThatThrownBy(() -> projectService.createProject(request, missingId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void archiveProject_setsStatusArchived() {
        Project project = activeProject();
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));
        when(projectMapper.toResponse(project)).thenAnswer(inv -> new ProjectResponse(
                project.getId(), project.getName(), project.getDescription(),
                project.getStatus(), project.getCreatedAt(),
                new UserSummary(creator.getId(), creator.getEmail(),
                        creator.getFirstName(), creator.getLastName()),
                0, 0));

        ProjectResponse response = projectService.archiveProject(project.getId());

        assertThat(project.getStatus()).isEqualTo(ProjectStatus.ARCHIVED);
        assertThat(response.status()).isEqualTo(ProjectStatus.ARCHIVED);
    }

    @Test
    void archiveProject_failsWhenProjectMissing() {
        UUID missing = UUID.randomUUID();
        when(projectRepository.findById(missing)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.archiveProject(missing))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateProject_rejectsArchivedProject() {
        Project project = activeProject();
        project.setStatus(ProjectStatus.ARCHIVED);
        when(projectRepository.findById(project.getId())).thenReturn(Optional.of(project));

        assertThatThrownBy(() ->
                projectService.updateProject(project.getId(),
                        new UpdateProjectRequest("neu", null)))
                .isInstanceOf(ConflictException.class);
    }

    private Project activeProject() {
        Project project = new Project();
        project.setId(UUID.randomUUID());
        project.setName("Portal");
        project.setDescription("desc");
        project.setStatus(ProjectStatus.ACTIVE);
        project.setCreatedAt(Instant.now());
        project.setCreatedBy(creator);
        return project;
    }
}

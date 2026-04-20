package com.iufallstudie.pm.project.service;

import com.iufallstudie.pm.common.exception.ConflictException;
import com.iufallstudie.pm.common.exception.NotFoundException;
import com.iufallstudie.pm.project.api.dto.AddProjectMemberRequest;
import com.iufallstudie.pm.project.api.dto.CreateProjectRequest;
import com.iufallstudie.pm.project.api.dto.ProjectMemberResponse;
import com.iufallstudie.pm.project.api.dto.ProjectResponse;
import com.iufallstudie.pm.project.api.dto.UpdateProjectRequest;
import com.iufallstudie.pm.project.domain.Project;
import com.iufallstudie.pm.project.domain.ProjectMember;
import com.iufallstudie.pm.project.domain.ProjectMemberRepository;
import com.iufallstudie.pm.project.domain.ProjectRepository;
import com.iufallstudie.pm.project.domain.ProjectRole;
import com.iufallstudie.pm.project.domain.ProjectStatus;
import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.domain.UserRole;
import com.iufallstudie.pm.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserService userService;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository,
                          ProjectMemberRepository memberRepository,
                          UserService userService,
                          ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.userService = userService;
        this.projectMapper = projectMapper;
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> listVisibleProjects(UUID userId, UserRole role) {
        if (role == UserRole.ADMIN) {
            return projectRepository.findAll().stream()
                    .map(projectMapper::toResponse)
                    .toList();
        }
        return memberRepository.findByUserId(userId).stream()
                .map(ProjectMember::getProject)
                .distinct()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID id) {
        return projectMapper.toResponse(loadProject(id));
    }

    public ProjectResponse createProject(CreateProjectRequest request, UUID creatorUserId) {
        User creator = userService.loadUser(creatorUserId);

        Project project = new Project();
        project.setId(UUID.randomUUID());
        project.setName(request.name());
        project.setDescription(request.description());
        project.setStatus(ProjectStatus.ACTIVE);
        project.setCreatedAt(Instant.now());
        project.setCreatedBy(creator);
        projectRepository.save(project);

        ProjectMember leadMembership = new ProjectMember();
        leadMembership.setId(UUID.randomUUID());
        leadMembership.setProject(project);
        leadMembership.setUser(creator);
        leadMembership.setProjectRole(ProjectRole.LEAD);
        memberRepository.save(leadMembership);
        project.getMembers().add(leadMembership);

        return projectMapper.toResponse(project);
    }

    public ProjectResponse updateProject(UUID id, UpdateProjectRequest request) {
        Project project = loadProject(id);
        if (project.getStatus() == ProjectStatus.ARCHIVED) {
            throw new ConflictException("Archiviertes Projekt kann nicht bearbeitet werden");
        }
        project.setName(request.name());
        project.setDescription(request.description());
        return projectMapper.toResponse(project);
    }

    public ProjectResponse archiveProject(UUID id) {
        Project project = loadProject(id);
        project.setStatus(ProjectStatus.ARCHIVED);
        return projectMapper.toResponse(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> listMembers(UUID projectId) {
        ensureProjectExists(projectId);
        return memberRepository.findByProjectId(projectId).stream()
                .map(projectMapper::toMemberResponse)
                .toList();
    }

    public ProjectMemberResponse addMember(UUID projectId, AddProjectMemberRequest request) {
        Project project = loadProject(projectId);
        if (memberRepository.existsByProjectIdAndUserId(projectId, request.userId())) {
            throw new ConflictException("Nutzer ist bereits Mitglied des Projekts");
        }
        User user = userService.loadUser(request.userId());

        ProjectMember membership = new ProjectMember();
        membership.setId(UUID.randomUUID());
        membership.setProject(project);
        membership.setUser(user);
        membership.setProjectRole(request.projectRole());
        memberRepository.save(membership);

        return projectMapper.toMemberResponse(membership);
    }

    public void removeMember(UUID projectId, UUID userId) {
        ensureProjectExists(projectId);
        ProjectMember membership = memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new NotFoundException("Mitgliedschaft nicht gefunden"));
        memberRepository.delete(membership);
    }

    public Project loadProject(UUID id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Projekt nicht gefunden: " + id));
    }

    public boolean isMember(UUID projectId, UUID userId) {
        return memberRepository.existsByProjectIdAndUserId(projectId, userId);
    }

    public boolean isLead(UUID projectId, UUID userId) {
        return memberRepository.existsByProjectIdAndUserIdAndProjectRole(projectId, userId, ProjectRole.LEAD);
    }

    private void ensureProjectExists(UUID projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new NotFoundException("Projekt nicht gefunden: " + projectId);
        }
    }
}

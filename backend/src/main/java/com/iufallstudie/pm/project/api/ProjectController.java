package com.iufallstudie.pm.project.api;

import com.iufallstudie.pm.common.security.PmUserDetails;
import com.iufallstudie.pm.project.api.dto.AddProjectMemberRequest;
import com.iufallstudie.pm.project.api.dto.CreateProjectRequest;
import com.iufallstudie.pm.project.api.dto.ProjectMemberResponse;
import com.iufallstudie.pm.project.api.dto.ProjectResponse;
import com.iufallstudie.pm.project.api.dto.UpdateProjectRequest;
import com.iufallstudie.pm.project.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<ProjectResponse> list(@AuthenticationPrincipal PmUserDetails principal) {
        return projectService.listVisibleProjects(principal.getId(), principal.getRole());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PROJECT_LEAD')")
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody CreateProjectRequest request,
                                                  @AuthenticationPrincipal PmUserDetails principal,
                                                  UriComponentsBuilder uriBuilder) {
        ProjectResponse created = projectService.createProject(request, principal.getId());
        URI location = uriBuilder.path("/api/v1/projects/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@projectSecurity.isMember(#id)")
    public ProjectResponse get(@PathVariable UUID id) {
        return projectService.getProject(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@projectSecurity.isLead(#id)")
    public ProjectResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateProjectRequest request) {
        return projectService.updateProject(id, request);
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("@projectSecurity.isLead(#id)")
    public ProjectResponse archive(@PathVariable UUID id) {
        return projectService.archiveProject(id);
    }

    @GetMapping("/{id}/members")
    @PreAuthorize("@projectSecurity.isMember(#projectId)")
    public List<ProjectMemberResponse> listMembers(@PathVariable("id") UUID projectId) {
        return projectService.listMembers(projectId);
    }

    @PostMapping("/{id}/members")
    @PreAuthorize("@projectSecurity.isLead(#projectId)")
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectMemberResponse addMember(@PathVariable("id") UUID projectId,
                                           @Valid @RequestBody AddProjectMemberRequest request) {
        return projectService.addMember(projectId, request);
    }

    @DeleteMapping("/{id}/members/{userId}")
    @PreAuthorize("@projectSecurity.isLead(#projectId)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable("id") UUID projectId, @PathVariable UUID userId) {
        projectService.removeMember(projectId, userId);
    }
}

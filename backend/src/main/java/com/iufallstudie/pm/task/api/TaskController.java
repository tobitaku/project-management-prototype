package com.iufallstudie.pm.task.api;

import com.iufallstudie.pm.task.api.dto.CreateTaskRequest;
import com.iufallstudie.pm.task.api.dto.TaskResponse;
import com.iufallstudie.pm.task.api.dto.UpdateTaskRequest;
import com.iufallstudie.pm.task.api.dto.UpdateTaskStatusRequest;
import com.iufallstudie.pm.task.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/v1/projects/{projectId}/tasks")
@PreAuthorize("@projectSecurity.isMember(#projectId)")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskResponse> list(@PathVariable UUID projectId) {
        return taskService.listTasks(projectId);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@PathVariable UUID projectId,
                                               @Valid @RequestBody CreateTaskRequest request,
                                               UriComponentsBuilder uriBuilder) {
        TaskResponse created = taskService.createTask(projectId, request);
        URI location = uriBuilder.path("/api/v1/projects/{projectId}/tasks/{id}")
                .buildAndExpand(projectId, created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable UUID projectId, @PathVariable UUID id) {
        return taskService.getTask(projectId, id);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable UUID projectId,
                               @PathVariable UUID id,
                               @Valid @RequestBody UpdateTaskRequest request) {
        return taskService.updateTask(projectId, id, request);
    }

    @PatchMapping("/{id}/status")
    public TaskResponse updateStatus(@PathVariable UUID projectId,
                                     @PathVariable UUID id,
                                     @Valid @RequestBody UpdateTaskStatusRequest request) {
        return taskService.changeStatus(projectId, id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@projectSecurity.isLead(#projectId)")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID projectId, @PathVariable UUID id) {
        taskService.deleteTask(projectId, id);
    }
}

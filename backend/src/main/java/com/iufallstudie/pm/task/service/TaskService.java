package com.iufallstudie.pm.task.service;

import com.iufallstudie.pm.common.exception.NotFoundException;
import com.iufallstudie.pm.project.domain.Project;
import com.iufallstudie.pm.project.service.ProjectService;
import com.iufallstudie.pm.task.api.dto.CreateTaskRequest;
import com.iufallstudie.pm.task.api.dto.TaskResponse;
import com.iufallstudie.pm.task.api.dto.UpdateTaskRequest;
import com.iufallstudie.pm.task.api.dto.UpdateTaskStatusRequest;
import com.iufallstudie.pm.task.domain.Task;
import com.iufallstudie.pm.task.domain.TaskRepository;
import com.iufallstudie.pm.task.domain.TaskStatus;
import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectService projectService;
    private final UserService userService;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository,
                       ProjectService projectService,
                       UserService userService,
                       TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.projectService = projectService;
        this.userService = userService;
        this.taskMapper = taskMapper;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listTasks(UUID projectId) {
        projectService.loadProject(projectId);
        return taskRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(UUID projectId, UUID taskId) {
        return taskMapper.toResponse(loadTask(projectId, taskId));
    }

    public TaskResponse createTask(UUID projectId, CreateTaskRequest request) {
        Project project = projectService.loadProject(projectId);
        User assignee = request.assigneeId() == null ? null : userService.loadUser(request.assigneeId());

        Instant now = Instant.now();
        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setProject(project);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(TaskStatus.OPEN);
        task.setAssignee(assignee);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    public TaskResponse updateTask(UUID projectId, UUID taskId, UpdateTaskRequest request) {
        Task task = loadTask(projectId, taskId);
        User assignee = request.assigneeId() == null ? null : userService.loadUser(request.assigneeId());

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setAssignee(assignee);
        task.setUpdatedAt(Instant.now());
        return taskMapper.toResponse(task);
    }

    public TaskResponse changeStatus(UUID projectId, UUID taskId, UpdateTaskStatusRequest request) {
        Task task = loadTask(projectId, taskId);
        task.setStatus(request.status());
        task.setUpdatedAt(Instant.now());
        return taskMapper.toResponse(task);
    }

    public void deleteTask(UUID projectId, UUID taskId) {
        Task task = loadTask(projectId, taskId);
        taskRepository.delete(task);
    }

    private Task loadTask(UUID projectId, UUID taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Aufgabe nicht gefunden: " + taskId));
        if (!task.getProject().getId().equals(projectId)) {
            throw new NotFoundException("Aufgabe gehört nicht zu Projekt: " + projectId);
        }
        return task;
    }
}

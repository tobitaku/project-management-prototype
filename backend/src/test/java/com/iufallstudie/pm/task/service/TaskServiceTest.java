package com.iufallstudie.pm.task.service;

import com.iufallstudie.pm.common.exception.NotFoundException;
import com.iufallstudie.pm.project.domain.Project;
import com.iufallstudie.pm.project.service.ProjectService;
import com.iufallstudie.pm.task.api.dto.TaskResponse;
import com.iufallstudie.pm.task.api.dto.UpdateTaskStatusRequest;
import com.iufallstudie.pm.task.domain.Task;
import com.iufallstudie.pm.task.domain.TaskRepository;
import com.iufallstudie.pm.task.domain.TaskStatus;
import com.iufallstudie.pm.user.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private ProjectService projectService;
    @Mock private UserService userService;
    @Mock private TaskMapper taskMapper;

    @InjectMocks private TaskService taskService;

    @Test
    void changeStatus_updatesStatusAndTimestamp() {
        UUID projectId = UUID.randomUUID();
        Project project = new Project();
        project.setId(projectId);

        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setProject(project);
        task.setStatus(TaskStatus.OPEN);
        task.setCreatedAt(Instant.now());
        task.setUpdatedAt(Instant.now().minusSeconds(60));

        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));
        when(taskMapper.toResponse(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            return new TaskResponse(t.getId(), projectId, t.getTitle(), t.getDescription(),
                    t.getStatus(), null, t.getCreatedAt(), t.getUpdatedAt());
        });

        Instant before = Instant.now().minusSeconds(1);
        TaskResponse response = taskService.changeStatus(projectId, task.getId(),
                new UpdateTaskStatusRequest(TaskStatus.DONE));

        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
        assertThat(task.getUpdatedAt()).isAfter(before);
        assertThat(response.status()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void changeStatus_failsWhenTaskMissing() {
        UUID projectId = UUID.randomUUID();
        UUID taskId = UUID.randomUUID();
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.changeStatus(projectId, taskId,
                new UpdateTaskStatusRequest(TaskStatus.DONE)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void changeStatus_failsWhenTaskBelongsToDifferentProject() {
        UUID projectId = UUID.randomUUID();
        UUID foreignProjectId = UUID.randomUUID();

        Project foreign = new Project();
        foreign.setId(foreignProjectId);

        Task task = new Task();
        task.setId(UUID.randomUUID());
        task.setProject(foreign);

        when(taskRepository.findById(task.getId())).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.changeStatus(projectId, task.getId(),
                new UpdateTaskStatusRequest(TaskStatus.IN_PROGRESS)))
                .isInstanceOf(NotFoundException.class);
    }
}

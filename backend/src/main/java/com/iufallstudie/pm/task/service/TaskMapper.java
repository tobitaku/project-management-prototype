package com.iufallstudie.pm.task.service;

import com.iufallstudie.pm.task.api.dto.TaskResponse;
import com.iufallstudie.pm.task.domain.Task;
import com.iufallstudie.pm.user.service.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface TaskMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "assignee", source = "assignee")
    TaskResponse toResponse(Task task);
}

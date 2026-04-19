package com.iufallstudie.pm.project.service;

import com.iufallstudie.pm.project.api.dto.ProjectMemberResponse;
import com.iufallstudie.pm.project.api.dto.ProjectResponse;
import com.iufallstudie.pm.project.domain.Project;
import com.iufallstudie.pm.project.domain.ProjectMember;
import com.iufallstudie.pm.task.domain.TaskStatus;
import com.iufallstudie.pm.user.service.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface ProjectMapper {

    @Mapping(target = "createdBy", source = "createdBy")
    @Mapping(target = "taskCount", expression = "java(project.getTasks() == null ? 0 : project.getTasks().size())")
    @Mapping(target = "doneTaskCount", source = "project", qualifiedByName = "countDoneTasks")
    ProjectResponse toResponse(Project project);

    @Mapping(target = "user", source = "user")
    @Mapping(target = "projectRole", source = "projectRole")
    ProjectMemberResponse toMemberResponse(ProjectMember member);

    @Named("countDoneTasks")
    default int countDoneTasks(Project project) {
        if (project.getTasks() == null) {
            return 0;
        }
        return (int) project.getTasks().stream()
                .filter(t -> t.getStatus() == TaskStatus.DONE)
                .count();
    }
}

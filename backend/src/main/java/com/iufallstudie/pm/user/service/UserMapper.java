package com.iufallstudie.pm.user.service;

import com.iufallstudie.pm.user.api.dto.UserResponse;
import com.iufallstudie.pm.user.api.dto.UserSummary;
import com.iufallstudie.pm.user.domain.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponse toResponse(User user);

    UserSummary toSummary(User user);
}

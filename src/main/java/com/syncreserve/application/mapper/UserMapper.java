package com.syncreserve.application.mapper;

import com.syncreserve.application.dto.UserResponse;
import com.syncreserve.domain.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponse toResponse(User user);
}
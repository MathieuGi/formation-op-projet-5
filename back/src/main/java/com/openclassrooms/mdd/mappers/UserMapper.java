package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.responses.UserResponse;
import com.openclassrooms.mdd.models.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public abstract class UserMapper {
    public abstract UserResponse toDto(User user);
}

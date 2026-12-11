package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.CommentResponse;
import com.openclassrooms.mdd.models.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class CommentMapper implements EntityMapper<CommentResponse, Comment> {

    @Override
    @Mapping(source = "user.username", target = "username")
    public abstract CommentResponse toDto(Comment comment);

    @Override
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "post", ignore = true)
    public abstract Comment toEntity(CommentResponse commentResponse);
}

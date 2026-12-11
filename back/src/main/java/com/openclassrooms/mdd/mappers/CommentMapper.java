package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.requests.CommentRequest;
import com.openclassrooms.mdd.dto.responses.CommentResponse;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.User;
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

    public Comment toEntity(CommentRequest commentRequest, Post post, User author) {
        Comment comment = new Comment(commentRequest.getContent());
        comment.setPost(post);
        comment.setUser(author);
        return comment;
    }
}

package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.PostResponse;
import com.openclassrooms.mdd.models.Post;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class PostMapper implements EntityMapper<PostResponse, Post> {
    @Override
    public PostResponse toDto(Post post) {
        PostResponse postResponse = new PostResponse();
        postResponse.setId(post.getId());
        postResponse.setTitle(post.getTitle());
        postResponse.setContent(post.getContent());
        postResponse.setAuthor(post.getAuthor().getUsername());
        postResponse.setTopic_id(post.getTopic().getId());
        postResponse.setCreated_at(post.getCreatedAt());

        return postResponse;
    }

    @Mapping(target = "author", ignore = true)
    public abstract Post toEntity(PostResponse postResponse);
}

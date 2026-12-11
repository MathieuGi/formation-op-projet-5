package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.requests.PostRequest;
import com.openclassrooms.mdd.dto.responses.PostResponse;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public abstract class PostMapper implements EntityMapper<PostResponse, Post> {

    @Override
    @Mapping(source = "createdAt", target = "created_at")
    @Mapping(source = "topic.title", target = "topic_title")
    @Mapping(source = "author.username", target = "author_name")
    public abstract PostResponse toDto(Post post);


    @Override
    @Mapping(target = "author", ignore = true)
    public abstract Post toEntity(PostResponse postResponse);

    @Mapping(target = "author", ignore = true)
    public Post toEntity(PostRequest postRequest, Topic topic, User author) {
        Post post = new Post(postRequest.getTitle(), postRequest.getContent());
        post.setTopic(topic);
        post.setAuthor(author);
        return post;
    }
}

package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.requests.PostRequest;
import com.openclassrooms.mdd.dto.responses.PostResponse;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("PostMapperTest")
@DisplayName("Post mapper")
class PostMapperTest {
    private final PostMapper postMapper = Mappers.getMapper(PostMapper.class);


    @Test
    @DisplayName("Mapping should copy post fields, topic title, and author name")
    void toDto_shouldMapPostFields() {
        LocalDateTime createdAt = LocalDateTime.of(2025, 1, 15, 10, 30);
        Topic topic = new Topic("Java topic", "Java description");
        topic.setId(7);
        User author = new User("post-author", "author@example.com", "encoded-password");
        Post post = new Post("Post title", "Post content");
        post.setId(3);
        post.setAuthor(author);
        post.setTopic(topic);
        post.setCreatedAt(createdAt);

        PostResponse result = postMapper.toDto(post);

        assertThat(result.getId()).isEqualTo(3);
        assertThat(result.getTitle()).isEqualTo("Post title");
        assertThat(result.getContent()).isEqualTo("Post content");
        assertThat(result.getAuthor_name()).isEqualTo("post-author");
        assertThat(result.getTopic_title()).isEqualTo("Java topic");
        assertThat(result.getCreated_at()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Mapping a list should preserve its order")
    void toDto_shouldMapPostList() {
        Topic topic = new Topic("Java topic", "Java description");
        topic.setId(7);
        User author = new User("post-author", "author@example.com", "encoded-password");
        Post firstPost = new Post("First post", "First content");
        firstPost.setAuthor(author);
        firstPost.setTopic(topic);
        Post secondPost = new Post("Second post", "Second content");
        secondPost.setAuthor(author);
        secondPost.setTopic(topic);

        List<PostResponse> result = postMapper.toDto(List.of(firstPost, secondPost));

        assertThat(result).extracting(PostResponse::getTitle)
                .containsExactly("First post", "Second post");
        assertThat(result).extracting(PostResponse::getTopic_title)
                .containsOnly("Java topic");
        assertThat(result).extracting(PostResponse::getAuthor_name)
                .containsOnly("post-author");
    }


    @Test
    @DisplayName("Mapping should create a post with its topic and author")
    void toEntity_shouldMapPostRequest() {
        PostRequest request = new PostRequest("Post title", "Post content", 7);
        Topic topic = new Topic("Java topic", "Java description");
        User author = new User("post-author", "author@example.com", "encoded-password");

        Post result = postMapper.toEntity(request, topic, author);

        assertThat(result.getTitle()).isEqualTo("Post title");
        assertThat(result.getContent()).isEqualTo("Post content");
        assertThat(result.getTopic()).isSameAs(topic);
        assertThat(result.getAuthor()).isSameAs(author);
    }

}

package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.requests.PostRequest;
import com.openclassrooms.mdd.dto.responses.PostResponse;
import com.openclassrooms.mdd.mappers.PostMapper;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("PostServiceTest")
@DisplayName("Post service")
@ExtendWith(MockitoExtension.class)
class PostServiceTest {
    @Mock
    private PostRepository postRepository;

    @Mock
    private PostMapper postMapper;

    @Mock
    private UserService userService;

    @Mock
    private TopicService topicService;

    @InjectMocks
    private PostService postService;

    @Nested
    @Tag("PostFind")
    @DisplayName("Find posts")
    class PostFind {
        @Test
        @DisplayName("FindAll should return mapped posts")
        void findAll_shouldReturnMappedPosts() {
            List<Post> posts = List.of(new Post("Post title", "Post content"));
            List<PostResponse> expected = List.of(new PostResponse());
            when(postRepository.findAll()).thenReturn(posts);
            when(postMapper.toDto(posts)).thenReturn(expected);

            assertThat(postService.findAll()).isSameAs(expected);
        }

        @Test
        @DisplayName("FindAll should return an empty list when there are no posts")
        void findAll_shouldReturnEmptyList_whenThereAreNoPosts() {
            when(postRepository.findAll()).thenReturn(List.of());
            when(postMapper.toDto(List.of())).thenReturn(List.of());

            assertThat(postService.findAll()).isEmpty();
        }

        @Test
        @DisplayName("FindFeed should return mapped posts for the current user's topics")
        void findFeed_shouldReturnMappedPosts() {
            User currentUser = new User();
            currentUser.setId(17);
            List<Post> posts = List.of(new Post("Post title", "Post content"));
            List<PostResponse> expected = List.of(new PostResponse());
            when(userService.me()).thenReturn(currentUser);
            when(postRepository.findAllByTopic_subscribers_IdOrderByCreatedAtDesc(17)).thenReturn(posts);
            when(postMapper.toDto(posts)).thenReturn(expected);

            assertThat(postService.findFeed()).isSameAs(expected);
        }

        @Test
        @DisplayName("FindFeed should return an empty list when no subscribed topics have posts")
        void findFeed_shouldReturnEmptyList_whenNoSubscribedTopicPosts() {
            User currentUser = new User();
            currentUser.setId(17);
            when(userService.me()).thenReturn(currentUser);
            when(postRepository.findAllByTopic_subscribers_IdOrderByCreatedAtDesc(17)).thenReturn(List.of());
            when(postMapper.toDto(List.of())).thenReturn(List.of());

            assertThat(postService.findFeed()).isEmpty();
        }

        @Test
        @DisplayName("FindPostById should return the mapped post")
        void findPostById_shouldReturnMappedPost() {
            Post post = new Post("Post title", "Post content");
            PostResponse expected = new PostResponse();
            when(postRepository.findById(12)).thenReturn(Optional.of(post));
            when(postMapper.toDto(post)).thenReturn(expected);

            assertThat(postService.findPostById(12)).isSameAs(expected);
        }

        @Test
        @DisplayName("FindPostById should throw when the post does not exist")
        void findPostById_shouldThrow_whenPostDoesNotExist() {
            when(postRepository.findById(12)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> postService.findPostById(12))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("This post does not exist");
        }
    }

    @Nested
    @Tag("PostCreation")
    @DisplayName("Create posts")
    class PostCreation {
        @Test
        @DisplayName("SavePost should map and persist a post for the current user")
        void savePost_shouldPersistMappedPost() {
            PostRequest request = new PostRequest("Post title", "Post content", 7);
            Topic topic = new Topic("Java topic", "Java description");
            User author = new User("post-author", "author@example.com", "encoded-password");
            Post post = new Post("Post title", "Post content");
            when(topicService.getTopicReference(7)).thenReturn(topic);
            when(userService.me()).thenReturn(author);
            when(postMapper.toEntity(request, topic, author)).thenReturn(post);

            postService.savePost(request);

            verify(postRepository).save(post);
        }
    }
}

package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.dto.PostRequest;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.PostRepository;
import com.openclassrooms.mdd.repository.TopicRepository;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("PostControllerTest")
@DisplayName("Post controller (integration)")
@WithMockUser(username = "username")
class PostControllerIT extends AbstractIntegrationTest {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User author;

    @BeforeEach
    void saveAuthenticatedUser() {
        author = userRepository.save(new User("username", "username@example.com", "encoded-password"));
    }

    @Nested
    @Tag("PostFind")
    @DisplayName("Find posts")
    class PostFind {
        @Test
        @DisplayName("Find all should return posts with their topic and author names")
        void findAll_shouldReturnPosts() throws Exception {
            Topic topic = saveTopic();
            Post post = new Post("Post title", "Post content");
            post.setTopic(topic);
            post.setAuthor(author);
            postRepository.save(post);
            entityManager.flush();

            getJson("/api/posts")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].title").value("Post title"))
                    .andExpect(jsonPath("$[0].content").value("Post content"))
                    .andExpect(jsonPath("$[0].author_name").value("username"))
                    .andExpect(jsonPath("$[0].topic_title").value("Java topic"));
        }

        @Test
        @DisplayName("Find all should return an empty list when there are no posts")
        void findAll_shouldReturnEmptyList_whenThereAreNoPosts() throws Exception {
            getJson("/api/posts")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Find feed should return posts only from the current user's subscribed topics")
        void findFeed_shouldReturnPostsFromSubscribedTopics() throws Exception {
            Topic subscribedTopic = saveTopic();
            Topic otherTopic = topicRepository.save(new Topic("Other topic", "Other description"));
            author.setTopics(new ArrayList<>(List.of(subscribedTopic)));
            postRepository.save(post("Subscribed post", subscribedTopic));
            postRepository.save(post("Other post", otherTopic));
            entityManager.flush();

            getJson("/api/posts/feed")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].title").value("Subscribed post"))
                    .andExpect(jsonPath("$[0].author_name").value("username"))
                    .andExpect(jsonPath("$[0].topic_title").value("Java topic"));
        }

        @Test
        @DisplayName("Find feed should return an empty list when the user has no subscribed topics")
        void findFeed_shouldReturnEmptyList_whenNoSubscribedTopics() throws Exception {
            Topic topic = saveTopic();
            postRepository.save(post("Unsubscribed post", topic));
            entityManager.flush();

            getJson("/api/posts/feed")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Find by ID should return the requested post")
        void findPostById_shouldReturnPost() throws Exception {
            Topic topic = saveTopic();
            Post post = postRepository.save(post("Requested post", topic));
            entityManager.flush();

            getJson("/api/posts/" + post.getId())
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Requested post"))
                    .andExpect(jsonPath("$.author_name").value("username"))
                    .andExpect(jsonPath("$.topic_title").value("Java topic"));
        }

        @Test
        @DisplayName("Find by ID should return not found for an unknown post")
        void findPostById_shouldReturnNotFound_whenPostDoesNotExist() throws Exception {
            getJson("/api/posts/999")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("This post does not exist"));
        }
    }

    @Nested
    @Tag("PostCreation")
    @DisplayName("Create posts")
    class PostCreation {
        @Test
        @DisplayName("Create should return not found when the topic does not exist")
        void createPost_shouldReturnNotFound_whenTopicDoesNotExist() throws Exception {
            PostRequest request = new PostRequest("Post title", "Post content", 999);

            postJson("/api/posts", request)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("This topic does not exist"));
        }

        @Test
        @DisplayName("Create should reject a missing topic ID")
        void createPost_shouldRejectMissingTopicId() throws Exception {
            PostRequest request = new PostRequest("Post title", "Post content", null);

            postJson("/api/posts", request)
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Create should return a structured error when topic ID has the wrong type")
        void createPost_shouldRejectNonNumericTopicId() throws Exception {
            postJson("/api/posts", Map.of(
                    "title", "Post title",
                    "content", "Post content",
                    "topic_id", "not-a-number"
            ))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("INVALID_REQUEST_BODY"))
                    .andExpect(jsonPath("$.message").value("Request body invalid"));
        }

        @Test
        @DisplayName("Create should persist a post with the current user as author")
        void createPost_shouldPersistPost() throws Exception {
            Topic topic = saveTopic();
            PostRequest request = new PostRequest("Post title", "Post content", topic.getId());

            postJson("/api/posts", request)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Post created"));

            entityManager.flush();
            entityManager.clear();

            List<Post> posts = postRepository.findAll();
            assertThat(posts).hasSize(1);
            assertThat(posts.getFirst().getTitle()).isEqualTo("Post title");
            assertThat(posts.getFirst().getAuthor().getUsername()).isEqualTo("username");
            assertThat(posts.getFirst().getTopic().getId()).isEqualTo(topic.getId());
        }
    }

    private Topic saveTopic() {
        Topic topic = new Topic("Java topic", "Java description");
        return topicRepository.save(topic);
    }

    private Post post(String title, Topic topic) {
        Post post = new Post(title, "Post content");
        post.setTopic(topic);
        post.setAuthor(author);
        return post;
    }
}

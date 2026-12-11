package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.PostRepository;
import com.openclassrooms.mdd.repository.TopicRepository;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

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

    @Test
    @DisplayName("Find all should return posts with their topic IDs")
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
                .andExpect(jsonPath("$[0].author").value("username"))
                .andExpect(jsonPath("$[0].topic_id").value(topic.getId()));
    }

    @Test
    @DisplayName("Find all should return an empty list when there are no posts")
    void findAll_shouldReturnEmptyList_whenThereAreNoPosts() throws Exception {
        getJson("/api/posts")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private Topic saveTopic() {
        Topic topic = new Topic("Java topic", "Java description");
        return topicRepository.save(topic);
    }
}

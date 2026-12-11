package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.CommentRepository;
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

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("CommentControllerTest")
@DisplayName("Comment controller (integration)")
@WithMockUser(username = "username")
class CommentControllerIT extends AbstractIntegrationTest {
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    private User authenticatedUser;
    private User commentAuthor;

    @BeforeEach
    void saveAuthenticatedUser() {
        authenticatedUser = userRepository.save(new User("username", "email@test.fr", "encoded-password"));
        commentAuthor = userRepository.save(new User("comment-author", "author@test.fr", "encoded-password"));
    }

    @Nested
    @Tag("CommentFind")
    @DisplayName("Find comments by post")
    class CommentFind {
        @Test
        @DisplayName("Find should return comments for the requested post")
        void findAllByPostId_shouldReturnComments() throws Exception {
            Post post = savePost();
            Post otherPost = savePost();
            saveComment(post, "comment");
            saveComment(otherPost, "other comment");
            entityManager.flush();

            getJson("/api/posts/" + post.getId() + "/comments")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].content").value("comment"))
                    .andExpect(jsonPath("$[0].username").value("comment-author"));
        }

        @Test
        @DisplayName("Find should return an empty list when the post has no comments")
        void findAllByPostId_shouldReturnEmptyList_whenPostHasNoComments() throws Exception {
            Post post = savePost();

            getJson("/api/posts/" + post.getId() + "/comments")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        @DisplayName("Find should return not found when the post does not exist")
        void findAllByPostId_shouldReturnNotFound_whenPostDoesNotExist() throws Exception {
            getJson("/api/posts/999/comments")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("No post found with id: 999"));
        }
    }

    private Post savePost() {
        Topic topic = topicRepository.save(new Topic("topic", "description"));
        Post post = new Post("post", "content");
        post.setTopic(topic);
        post.setAuthor(authenticatedUser);
        return postRepository.save(post);
    }

    private void saveComment(Post post, String content) {
        Comment comment = new Comment(content);
        comment.setPost(post);
        comment.setUser(commentAuthor);
        commentRepository.save(comment);
    }
}

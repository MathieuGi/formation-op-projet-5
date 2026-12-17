package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.dto.requests.CommentRequest;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.CommentRepository;
import com.openclassrooms.mdd.repository.PostRepository;
import com.openclassrooms.mdd.repository.TopicRepository;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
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

    @Nested
    @Tag("CommentFind")
    @DisplayName("Find comments by post")
    class CommentFind {
        @Test
        @DisplayName("Find should return comments for the requested post")
        void findAllByPostId_shouldReturnComments() throws Exception {
            saveUser("username", "email@test.fr");
            User postAuthor = saveUser("post-author", "post-author@test.fr");
            Post post = savePost(postAuthor);
            Post otherPost = savePost(postAuthor);

            postJson("/api/posts/" + post.getId() + "/comments", commentRequest("comment"))
                    .andExpect(status().isOk());
            postJson("/api/posts/" + otherPost.getId() + "/comments", commentRequest("other comment"))
                    .andExpect(status().isOk());
            entityManager.flush();

            getJson("/api/posts/" + post.getId() + "/comments")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].content").value("comment"))
                    .andExpect(jsonPath("$[0].username").value("username"));
        }

        @Test
        @DisplayName("Find should return an empty list when the post has no comments")
        void findAllByPostId_shouldReturnEmptyList_whenPostHasNoComments() throws Exception {
            Post post = savePost(saveUser("post-author", "post-author@test.fr"));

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

    @Nested
    @Tag("CommentCreation")
    @DisplayName("Create comments")
    class CommentCreation {
        @Test
        @DisplayName("Create should persist the comment with the authenticated user as author")
        void createComment_shouldPersistWithAuthenticatedUserAsAuthor() throws Exception {
            saveUser("username", "email@test.fr");
            Post post = savePost(saveUser("post-author", "post-author@test.fr"));
            CommentRequest request = commentRequest("comment");

            postJson("/api/posts/" + post.getId() + "/comments", request)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.username").value("username"))
                    .andExpect(jsonPath("$.content").value("comment"));

            entityManager.flush();
            entityManager.clear();

            Comment comment = commentRepository.findAllByPost_Id(post.getId()).getFirst();
            assertThat(comment.getContent()).isEqualTo("comment");
            assertThat(comment.getUser().getUsername()).isEqualTo("username");
        }

        @Test
        @DisplayName("Create should return not found when the post does not exist")
        void createComment_shouldReturnNotFound_whenPostDoesNotExist() throws Exception {
            CommentRequest request = commentRequest("comment");

            postJson("/api/posts/999/comments", request)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("No post found with id: 999"));
        }

        @Test
        @DisplayName("Create should reject blank comment content")
        void createComment_shouldRejectBlankContent() throws Exception {
            CommentRequest request = commentRequest("  ");

            postJson("/api/posts/1/comments", request)
                    .andExpect(status().isBadRequest());
        }
    }

    private User saveUser(String username, String email) {
        return userRepository.save(new User(username, email, "encoded-password"));
    }

    private Post savePost(User postAuthor) {
        Topic topic = topicRepository.save(new Topic("topic", "description"));
        Post post = new Post("post", "content");
        post.setTopic(topic);
        post.setAuthor(postAuthor);
        return postRepository.save(post);
    }

    private CommentRequest commentRequest(String content) {
        CommentRequest request = new CommentRequest();
        request.setContent(content);
        return request;
    }
}

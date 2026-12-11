package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.AbstractIntegrationTest;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.TopicRepository;
import com.openclassrooms.mdd.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("TopicControllerTest")
@DisplayName("Topic controller (integration)")
@WithMockUser(username = "username")
public class TopicControllerIT extends AbstractIntegrationTest {
    @Autowired
    private TopicRepository topicRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void saveAuthenticatedUser() {
        User user = new User("username", "username@example.com", "encoded-password");
        user.setTopics(new ArrayList<>());
        userRepository.save(user);
    }

    @Nested
    @Tag("TopicFind")
    @DisplayName("Topic find")
    class TopicFind {
        @Test
        @DisplayName("Find all should return all topics")
        void findAll_shouldReturnAllTopics() throws Exception {
            saveTopic("Title 1");
            saveTopic("Title 2");

            getJson("/api/topics")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].title").value("Title 1"))
                    .andExpect(jsonPath("$[1].title").value("Title 2"));

        }

        @Test
        @DisplayName("Find all should return unauthorized when unauthenticated")
        @WithAnonymousUser
        void findAll_shouldReturnUnauthorized_whenUnauthenticated() throws Exception {
            getJson("/api/topics")
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("Find subscribed should return only the current user's topics")
        void findAllSubscribed_shouldReturnCurrentUserTopics() throws Exception {
            Topic subscribedTopic = saveTopic("Subscribed topic");
            saveTopic("Other topic");
            userRepository.findByUsername("username").orElseThrow().getTopics().add(subscribedTopic);
            entityManager.flush();

            getJson("/api/topics/subscribed")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].title").value("Subscribed topic"))
                    .andExpect(jsonPath("$[0].subscribed").value(true));
        }

        @Test
        @DisplayName("Find subscribed should return an empty list when the user has no subscriptions")
        void findAllSubscribed_shouldReturnEmptyList_whenNoSubscriptions() throws Exception {
            getJson("/api/topics/subscribed")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

    }

    @Nested
    @Tag("TopicSubscription")
    @DisplayName("Topic subscription")
    class TopicSubscription {
        @Test
        @DisplayName("Subscribe should persist the current user's subscription")
        void subscribe_shouldPersistSubscription() throws Exception {
            Topic topic = saveTopic("Subscription topic");

            postJson("/api/topics/" + topic.getId() + "/subscribe", null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Successfully subscribe to this topic"));

            entityManager.flush();
            entityManager.clear();

            User me = userRepository.findByUsername("username").orElseThrow();
            assertThat(me.getTopics())
                    .extracting(Topic::getId)
                    .contains(topic.getId());
        }

        @Test
        @DisplayName("Subscribe should reject an existing subscription")
        void subscribe_shouldRejectDuplicateSubscription() throws Exception {
            Topic topic = saveTopic("Already subscribed topic");
            userRepository.findByUsername("username").orElseThrow().getTopics().add(topic);
            entityManager.flush();

            postJson("/api/topics/" + topic.getId() + "/subscribe", null)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("You already subscribed to this topic"));
        }

        @Test
        @DisplayName("Subscribe should return not found for an unknown topic")
        void subscribe_shouldReturnNotFound_whenTopicDoesNotExist() throws Exception {
            postJson("/api/topics/999/subscribe", null)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("This topic does not exist"));
        }
    }

    @Nested
    @Tag("TopicUnsubscription")
    @DisplayName("Topic unsubscription")
    class TopicUnsubscription {
        @Test
        @DisplayName("Unsubscribe should remove the current user's subscription")
        void unsubscribe_shouldRemoveSubscription() throws Exception {
            Topic topic = saveTopic("Unsubscription topic");
            userRepository.findByUsername("username").orElseThrow().getTopics().add(topic);
            entityManager.flush();

            deleteJson("/api/topics/" + topic.getId() + "/subscribe")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Successfully unsubscribe to this topic"));

            entityManager.flush();
            entityManager.clear();

            User me = userRepository.findByUsername("username").orElseThrow();
            assertThat(me.getTopics())
                    .extracting(Topic::getId)
                    .doesNotContain(topic.getId());
        }

        @Test
        @DisplayName("Unsubscribe should reject a missing subscription")
        void unsubscribe_shouldRejectMissingSubscription() throws Exception {
            Topic topic = saveTopic("Not subscribed topic");

            deleteJson("/api/topics/" + topic.getId() + "/subscribe")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("You are not subscribed to this topic"));
        }

        @Test
        @DisplayName("Unsubscribe should return not found for an unknown topic")
        void unsubscribe_shouldReturnNotFound_whenTopicDoesNotExist() throws Exception {
            deleteJson("/api/topics/999/subscribe")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("This topic does not exist"));
        }
    }

    private Topic saveTopic(String title) {
        Topic topic = new Topic();

        topic.setTitle(title);
        topic.setDescription("Description");

        return topicRepository.save(topic);
    }
}

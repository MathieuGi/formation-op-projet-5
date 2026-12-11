package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.responses.TopicResponse;
import com.openclassrooms.mdd.exceptions.BadRequestException;
import com.openclassrooms.mdd.mappers.TopicMapper;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@Tag("TopicServiceTest")
@DisplayName("Topic service")
@ExtendWith(MockitoExtension.class)
public class TopicServiceTest {
    @Mock
    private TopicRepository topicRepository;

    @Mock
    private TopicMapper topicMapper;

    @Mock
    private UserService userService;

    @InjectMocks
    private TopicService topicService;

    @Nested
    @Tag("TopicFind")
    @DisplayName("Test Topic find")
    class TopicFind {
        @Test
        @DisplayName("FindAll should return mapped Topics")
        void findAll_shouldReturnMappedTopics() {
            List<Topic> topics = List.of(topic(1));
            List<TopicResponse> expected = List.of(new TopicResponse());
            User currentUser = new User();
            currentUser.setId(3);

            when(topicRepository.findAll()).thenReturn(topics);
            when(userService.me()).thenReturn(currentUser);
            when(topicRepository.findSubscribedTopicIdsByUserId(3)).thenReturn(List.of(1));
            when(topicMapper.toDto(topics, Set.of(1))).thenReturn(expected);

            assertThat(topicService.findAll()).isSameAs(expected);
        }

        @Test
        @DisplayName("FindAllSubscribed should return subscribed topics marked as subscribed")
        void findAllSubscribed_shouldReturnSubscribedTopicsMarkedAsSubscribed() {
            User currentUser = new User();
            currentUser.setId(3);
            List<Topic> topics = List.of(topic(1));
            TopicResponse response = new TopicResponse();

            when(userService.me()).thenReturn(currentUser);
            when(topicRepository.findAllBySubscribers_Id(3)).thenReturn(topics);
            when(topicMapper.toDto(topics)).thenReturn(List.of(response));

            List<TopicResponse> result = topicService.findAllSubscribed();

            assertThat(result).containsExactly(response);
            assertThat(response.isSubscribed()).isTrue();
        }

        @Test
        @DisplayName("FindAllSubscribed should return an empty list when there are no subscriptions")
        void findAllSubscribed_shouldReturnEmptyList_whenNoSubscriptions() {
            User currentUser = new User();
            currentUser.setId(3);

            when(userService.me()).thenReturn(currentUser);
            when(topicRepository.findAllBySubscribers_Id(3)).thenReturn(List.of());
            when(topicMapper.toDto(List.of())).thenReturn(List.of());

            assertThat(topicService.findAllSubscribed()).isEmpty();
        }
    }

    @Nested
    @Tag("TopicSubscription")
    @DisplayName("Test topic subscription")
    class TopicSubscription {
        @Test
        @DisplayName("Subscribe should add topic to the current user")
        void subscribe_shouldAddTopicToCurrentUser() {
            User user = userWithTopics();
            Topic topic = topic(1);

            when(userService.me()).thenReturn(user);
            when(topicRepository.existsById(1)).thenReturn(true);
            when(topicRepository.getReferenceById(1)).thenReturn(topic);

            topicService.subscribe(1);

            assertThat(user.getTopics()).containsExactly(topic);
            verify(topicRepository).getReferenceById(1);
        }

        @Test
        @DisplayName("Subscribe should throw when the user is already subscribed")
        void subscribe_shouldThrow_whenAlreadySubscribed() {
            Topic topic = topic(1);
            User user = userWithTopics(topic);

            when(userService.me()).thenReturn(user);
            when(topicRepository.existsById(1)).thenReturn(true);
            when(topicRepository.getReferenceById(1)).thenReturn(topic);

            assertThatThrownBy(() -> topicService.subscribe(1))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("You already subscribed to this topic");
        }

        @Test
        @DisplayName("Subscribe should throw when topic does not exist")
        void subscribe_shouldThrow_whenTopicDoesNotExist() {
            when(userService.me()).thenReturn(userWithTopics());
            when(topicRepository.existsById(1)).thenReturn(false);

            assertThatThrownBy(() -> topicService.subscribe(1))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("This topic does not exist");
        }
    }

    @Nested
    @Tag("TopicUnsubscription")
    @DisplayName("Test topic unsubscription")
    class TopicUnsubscription {
        @Test
        @DisplayName("Unsubscribe should remove topic from the current user")
        void unsubscribe_shouldRemoveTopicFromCurrentUser() {
            Topic topic = topic(1);
            User user = userWithTopics(topic);
            when(userService.me()).thenReturn(user);
            when(topicRepository.existsById(1)).thenReturn(true);

            topicService.unsubscribe(1);

            assertThat(user.getTopics()).isEmpty();
        }

        @Test
        @DisplayName("Unsubscribe should throw when the user is not subscribed")
        void unsubscribe_shouldThrow_whenUserIsNotSubscribed() {
            when(userService.me()).thenReturn(userWithTopics());
            when(topicRepository.existsById(1)).thenReturn(true);

            assertThatThrownBy(() -> topicService.unsubscribe(1))
                    .isInstanceOf(BadRequestException.class)
                    .hasMessage("You are not subscribed to this topic");
        }

        @Test
        @DisplayName("Unsubscribe should throw when topic does not exist")
        void unsubscribe_shouldThrow_whenTopicDoesNotExist() {
            when(userService.me()).thenReturn(userWithTopics());
            when(topicRepository.existsById(1)).thenReturn(false);

            assertThatThrownBy(() -> topicService.unsubscribe(1))
                    .isInstanceOf(EntityNotFoundException.class)
                    .hasMessage("This topic does not exist");
        }
    }

    private User userWithTopics(Topic... topics) {
        User user = new User("test-user", "test@example.com", "encoded-password");
        user.setTopics(new ArrayList<>(List.of(topics)));
        return user;
    }

    private Topic topic(int id) {
        Topic topic = new Topic("test-topic", "test-description");
        topic.setId(id);
        return topic;
    }
}

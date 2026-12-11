package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.responses.TopicResponse;
import com.openclassrooms.mdd.models.Topic;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("TopicMapperTest")
@DisplayName("Topic mapper")
class TopicMapperTest {

    private final TopicMapper topicMapper = Mappers.getMapper(TopicMapper.class);

    @Test
    @DisplayName("Mapping should copy topic fields and mark it subscribed")
    void toDto_shouldMapTopicAsSubscribed() {
        Topic topic = new Topic("Java", "Java topic");
        topic.setId(1);

        TopicResponse result = topicMapper.toDto(topic, Set.of(1));

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getTitle()).isEqualTo("Java");
        assertThat(result.getDescription()).isEqualTo("Java topic");
        assertThat(result.isSubscribed()).isTrue();
    }

    @Test
    @DisplayName("Mapping should mark topic as not subscribed when its ID is absent")
    void toDto_shouldMapTopicAsNotSubscribed() {
        Topic topic = new Topic("Spring", "Spring topic");
        topic.setId(2);

        TopicResponse result = topicMapper.toDto(topic, Set.of(1));

        assertThat(result.isSubscribed()).isFalse();
    }

    @Test
    @DisplayName("Mapping a list should preserve order and subscription states")
    void toDto_shouldMapTopicList() {
        Topic firstTopic = new Topic("Java", "Java topic");
        firstTopic.setId(1);
        Topic secondTopic = new Topic("Spring", "Spring topic");
        secondTopic.setId(2);

        List<TopicResponse> result = topicMapper.toDto(
                List.of(firstTopic, secondTopic),
                Set.of(2)
        );

        assertThat(result).extracting(TopicResponse::getTitle)
                .containsExactly("Java", "Spring");
        assertThat(result).extracting(TopicResponse::isSubscribed)
                .containsExactly(false, true);
    }
}

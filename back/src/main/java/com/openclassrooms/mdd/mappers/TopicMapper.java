package com.openclassrooms.mdd.mappers;

import com.openclassrooms.mdd.dto.responses.TopicResponse;
import com.openclassrooms.mdd.models.Topic;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public abstract class TopicMapper implements EntityMapper<TopicResponse, Topic> {

    public TopicResponse toDto(Topic topic, Set<Integer> subscribedTopicIds) {

        boolean isSubscribed = subscribedTopicIds.contains(topic.getId());

        return new TopicResponse(
                topic.getId(),
                topic.getTitle(),
                topic.getDescription(),
                isSubscribed
        );
    }

    public List<TopicResponse> toDto(List<Topic> topics, Set<Integer> subscribedTopicIds) {
        return topics.stream().map(topic -> toDto(topic, subscribedTopicIds)).toList();
    }

}

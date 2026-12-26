package com.openclassrooms.mdd.services;


import com.openclassrooms.mdd.dto.responses.TopicResponse;
import com.openclassrooms.mdd.exceptions.BadRequestException;
import com.openclassrooms.mdd.mappers.TopicMapper;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.TopicRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class TopicService {
    private final TopicRepository topicRepository;
    private final TopicMapper topicMapper;
    private final UserService userService;

    @Transactional
    public List<TopicResponse> findAll() {
        log.debug("Fetching topics and subscriptions for current user");
        List<Topic> topics = this.topicRepository.findAll();
        int userId = userService.me().getId();
        Set<Integer> subscribedTopicIds = new HashSet<>(topicRepository.findSubscribedTopicIdsByUserId(userId));

        List<TopicResponse> response = topicMapper.toDto(topics, subscribedTopicIds);
        log.debug("Fetched {} topics for current user", response.size());
        return response;
    }

    public List<TopicResponse> findAllSubscribed() {
        log.debug("Fetching subscribed topics for current user");
        User me = userService.me();
        List<Topic> subscribedTopics = topicRepository.findAllBySubscribers_Id(me.getId());

        List<TopicResponse> response = topicMapper.toDto(subscribedTopics);

        response.forEach(topic -> topic.setSubscribed(true));
        log.debug("Fetched {} subscribed topics", response.size());
        return response;
    }

    public Topic getTopicReference(int id) {
        if (!this.topicRepository.existsById(id)) {
            throw new EntityNotFoundException("This topic does not exist");
        }

        return this.topicRepository.getReferenceById(id);
    }

    /**
     * Adds the topic to the subscriptions of the currently authenticated user.
     *
     * @param id topic identifier
     * @throws jakarta.persistence.EntityNotFoundException if the topic does not exist
     * @throws com.openclassrooms.mdd.exceptions.BadRequestException
     * if the user is already subscribed
     */
    @Transactional
    public void subscribe(int id) {
        log.info("Starting subscription to topic {}", id);
        User me = userService.me();

        if (!topicRepository.existsById(id)) {
            throw new EntityNotFoundException("This topic does not exist");
        }

        Topic topicReference = topicRepository.getReferenceById(id);

        boolean alreadySubscribed = me.getTopics().stream().anyMatch(userTopic -> userTopic.getId() == id);
        if (alreadySubscribed) {
            throw new BadRequestException("ALREADY_SUBSCRIBED", "You already subscribed to this topic");
        }

        me.getTopics().add(topicReference);
        log.info("Subscription to topic {} completed", id);
    }

    @Transactional
    public void unsubscribe(int id) {
        log.info("Starting unsubscription from topic {}", id);
        User me = userService.me();

        if (!topicRepository.existsById(id)) {
            throw new EntityNotFoundException("This topic does not exist");
        }

        boolean wasSubscribed = me.getTopics().removeIf(topic -> topic.getId() == id);
        if (!wasSubscribed) {
            throw new BadRequestException("NOT_SUBSCRIBED", "You are not subscribed to this topic");
        }
        log.info("Unsubscription from topic {} completed", id);
    }

}

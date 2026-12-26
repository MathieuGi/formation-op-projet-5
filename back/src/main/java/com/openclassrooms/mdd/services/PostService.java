package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.requests.PostRequest;
import com.openclassrooms.mdd.dto.responses.PostResponse;
import com.openclassrooms.mdd.mappers.PostMapper;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.Topic;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.PostRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final UserService userService;
    private final TopicService topicService;

    public List<PostResponse> findAll() {
        log.debug("Fetching all posts");
        List<Post> posts = this.postRepository.findAll();

        List<PostResponse> response = this.postMapper.toDto(posts);
        log.debug("Fetched {} posts", response.size());
        return response;
    }

    /**
     * Returns posts from topics to which the currently authenticated user is subscribed,
     * ordered by descending creation date.
     *
     * @return the user's subscribed posts
     */
    public List<PostResponse> findFeed() {
        log.debug("Fetching post feed for current user");
        User me = this.userService.me();
        List<Post> posts = this.postRepository.findAllByTopic_subscribers_IdOrderByCreatedAtDesc(me.getId());

        List<PostResponse> response = this.postMapper.toDto(posts);
        log.debug("Fetched {} posts in current user feed", response.size());
        return response;
    }

    public PostResponse findPostById(int id) {
        log.debug("Fetching post {}", id);
        Post post = this.postRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("This post does not exist"));
        return this.postMapper.toDto(post);
    }

    @Transactional
    public void savePost(PostRequest postRequest) {
        log.info("Starting post creation for topic {}", postRequest.getTopic_id());
        Topic topicReference = this.topicService.getTopicReference(postRequest.getTopic_id());
        User author = this.userService.me();

        Post post = this.postMapper.toEntity(postRequest, topicReference, author);
        this.postRepository.save(post);
        log.info("Post creation completed for topic {}", postRequest.getTopic_id());
    }

    public boolean existById(int id) {
        return this.postRepository.existsById(id);
    }

    public Post getPostReference(int id) {
        if (!this.postRepository.existsById(id)) {
            throw new EntityNotFoundException("No post found with id: " + id);
        }

        return this.postRepository.getReferenceById(id);
    }
}

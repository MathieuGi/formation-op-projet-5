package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.PostResponse;
import com.openclassrooms.mdd.mappers.PostMapper;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final UserService userService;

    public List<PostResponse> findAll() {
        List<Post> posts = this.postRepository.findAll();
        
        return postMapper.toDto(posts);
    }

    public List<PostResponse> findFeed() {
        User me = userService.me();
        List<Post> posts = this.postRepository.findAllByTopic_subscribers_IdOrderByCreatedAtDesc(me.getId());

        return postMapper.toDto(posts);
    }
}

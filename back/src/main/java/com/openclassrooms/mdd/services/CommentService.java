package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.requests.CommentRequest;
import com.openclassrooms.mdd.dto.responses.CommentResponse;
import com.openclassrooms.mdd.mappers.CommentMapper;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.models.Post;
import com.openclassrooms.mdd.models.User;
import com.openclassrooms.mdd.repository.CommentRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.cfg.MapperBuilder;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final PostService postService;
    private final UserService userService;
    private final MapperBuilder mapperBuilder;

    public List<CommentResponse> findAllByPostId(int id) {
        log.debug("Fetching comments for post {}", id);
        if (!this.postService.existById(id)) {
            throw new EntityNotFoundException("No post found with id: " + id);
        }
        List<Comment> comments = this.commentRepository.findAllByPost_Id(id);

        List<CommentResponse> response = this.commentMapper.toDto(comments);
        log.debug("Fetched {} comments for post {}", response.size(), id);
        return response;
    }

    @Transactional
    public CommentResponse createComment(int postId, CommentRequest commentRequest) {
        log.info("Starting comment creation for post {}", postId);
        Post post = this.postService.getPostReference(postId);
        User author = this.userService.me();
        Comment comment = this.commentMapper.toEntity(commentRequest, post, author);

        Comment savedComment = this.commentRepository.save(comment);
        log.info("Comment creation completed for post {}", postId);
        return commentMapper.toDto(savedComment);
    }
}

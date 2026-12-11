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
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final PostService postService;
    private final UserService userService;

    public List<CommentResponse> findAllByPostId(int id) {
        if (!this.postService.existById(id)) {
            throw new EntityNotFoundException("No post found with id: " + id);
        }
        List<Comment> comments = this.commentRepository.findAllByPost_Id(id);

        List<CommentResponse> response = this.commentMapper.toDto(comments);
        return response;
    }

    @Transactional
    public void createComment(int postId, CommentRequest commentRequest) {
        Post post = this.postService.getPostReference(postId);
        User author = this.userService.me();
        Comment comment = this.commentMapper.toEntity(commentRequest, post, author);

        this.commentRepository.save(comment);
    }
}

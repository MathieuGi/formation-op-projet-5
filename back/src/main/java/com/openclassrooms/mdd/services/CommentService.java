package com.openclassrooms.mdd.services;

import com.openclassrooms.mdd.dto.CommentResponse;
import com.openclassrooms.mdd.mappers.CommentMapper;
import com.openclassrooms.mdd.models.Comment;
import com.openclassrooms.mdd.repository.CommentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final PostService postService;

    public List<CommentResponse> findAllByPostId(int id) {
        if (!this.postService.existById(id)) {
            throw new EntityNotFoundException("No post found with id: " + id);
        }
        List<Comment> comments = this.commentRepository.findAllByPost_Id(id);

        List<CommentResponse> response = this.commentMapper.toDto(comments);
        return response;
    }

}

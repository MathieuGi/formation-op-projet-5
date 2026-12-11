package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.requests.CommentRequest;
import com.openclassrooms.mdd.dto.responses.CommentResponse;
import com.openclassrooms.mdd.dto.responses.MessageResponse;
import com.openclassrooms.mdd.services.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/posts/{id}/comments")
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @GetMapping("")
    public ResponseEntity<List<CommentResponse>> findAllByPostId(@PathVariable("id") Integer postId) {
        return ResponseEntity.ok(this.commentService.findAllByPostId(postId));
    }

    @PostMapping("")
    public ResponseEntity<MessageResponse> createComment(
            @PathVariable("id") Integer postId,
            @Valid @RequestBody CommentRequest commentRequest
    ) {
        this.commentService.createComment(postId, commentRequest);
        return ResponseEntity.ok(new MessageResponse("Comment created"));
    }
}

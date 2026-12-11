package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.CommentResponse;
import com.openclassrooms.mdd.services.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}

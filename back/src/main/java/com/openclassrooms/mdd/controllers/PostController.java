package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.requests.PostRequest;
import com.openclassrooms.mdd.dto.responses.MessageResponse;
import com.openclassrooms.mdd.dto.responses.PostResponse;
import com.openclassrooms.mdd.services.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping("")
    public ResponseEntity<List<PostResponse>> findAll() {
        return ResponseEntity.ok(postService.findAll());
    }


    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> findFeed() {
        return ResponseEntity.ok(postService.findFeed());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> findPostById(@PathVariable Integer id) {
        return ResponseEntity.ok(postService.findPostById(id));
    }

    @PostMapping("")
    public ResponseEntity<MessageResponse> createPost(@Valid @RequestBody PostRequest postRequest) {
        this.postService.savePost(postRequest);
        return ResponseEntity.ok(new MessageResponse("Post created"));
    }
}

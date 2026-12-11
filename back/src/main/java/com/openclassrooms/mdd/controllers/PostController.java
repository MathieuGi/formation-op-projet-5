package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.PostResponse;
import com.openclassrooms.mdd.services.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping("")
    ResponseEntity<List<PostResponse>> findAll() {
        return ResponseEntity.ok(postService.findAll());
    }


    @GetMapping("/feed")
    ResponseEntity<List<PostResponse>> findFeed() {
        return ResponseEntity.ok(postService.findFeed());
    }
}

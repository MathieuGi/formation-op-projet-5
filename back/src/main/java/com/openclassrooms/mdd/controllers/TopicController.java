package com.openclassrooms.mdd.controllers;

import com.openclassrooms.mdd.dto.MessageResponse;
import com.openclassrooms.mdd.dto.TopicResponse;
import com.openclassrooms.mdd.services.TopicService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;

    @GetMapping("")
    ResponseEntity<List<TopicResponse>> findAll() {
        return ResponseEntity.ok(this.topicService.findAll());
    }

    @GetMapping("/subscribed")
    ResponseEntity<List<TopicResponse>> findAllSubscribed() {
        return ResponseEntity.ok(this.topicService.findAllSubscribed());
    }

    @PostMapping("{id}/subscribe")
    ResponseEntity<?> subscribe(@PathVariable("id") String id) {
        int topicId = Integer.parseInt(id);

        topicService.subscribe(topicId);

        return ResponseEntity.ok(new MessageResponse("Successfully subscribe to this topic"));
    }

    @DeleteMapping("{id}/subscribe")
    ResponseEntity<?> unsubscribe(@PathVariable("id") String id) {
        int topicId = Integer.parseInt(id);

        topicService.unsubscribe(topicId);

        return ResponseEntity.ok(new MessageResponse("Successfully unsubscribe to this topic"));
    }
    // TODO: Get all topics on which the user had subscribed
}

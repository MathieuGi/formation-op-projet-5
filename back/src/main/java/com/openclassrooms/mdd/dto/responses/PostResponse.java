package com.openclassrooms.mdd.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostResponse {
    private int id;
    private String title;
    private String content;
    private String author_name;
    private String topic_title;
    private LocalDateTime created_at;
}

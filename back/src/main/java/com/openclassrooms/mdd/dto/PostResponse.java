package com.openclassrooms.mdd.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PostResponse {
    private int id;
    private String title;
    private String content;
    private String author;
    private int topic_id;
    private LocalDateTime created_at;
}

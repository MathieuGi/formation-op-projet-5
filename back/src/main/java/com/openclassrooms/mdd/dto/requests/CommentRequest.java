package com.openclassrooms.mdd.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentRequest {
    @NotBlank(message = "Content is required")
    @Size(min = 4, max = 2500, message = "Content must be between 4 and 2500 characters")
    private String content;
}

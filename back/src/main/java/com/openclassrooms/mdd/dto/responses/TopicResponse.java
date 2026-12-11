package com.openclassrooms.mdd.dto.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopicResponse {
    private int id;
    private String title;
    private String description;
    private boolean isSubscribed;
}

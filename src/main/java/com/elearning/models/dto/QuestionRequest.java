package com.elearning.models.dto;

import lombok.Data;

@Data
public class QuestionRequest {
    private String title;
    private String content;
    private Long courseId;
}

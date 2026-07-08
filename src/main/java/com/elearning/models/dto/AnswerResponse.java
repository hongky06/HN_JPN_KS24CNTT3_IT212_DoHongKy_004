package com.elearning.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerResponse {
    private Long id;
    private String content;
    private Integer upvoteCount;
    private Integer downvoteCount;
    private LocalDateTime createdAt;
    private Long authorId;
    private String authorName;
    private Long questionId;
}

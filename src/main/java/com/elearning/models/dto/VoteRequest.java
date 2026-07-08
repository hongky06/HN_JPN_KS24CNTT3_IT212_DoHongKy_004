package com.elearning.models.dto;

import com.elearning.models.entities.VoteType;
import lombok.Data;

@Data
public class VoteRequest {
    private Long answerId;
    private VoteType voteType;
}

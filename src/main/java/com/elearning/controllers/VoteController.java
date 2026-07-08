package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.VoteRequest;
import com.elearning.models.services.VoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/votes")
@RequiredArgsConstructor
public class VoteController {
    private final VoteService voteService;

    @PostMapping
    public ResponseEntity<ApiResponse<Void>> vote(@RequestBody VoteRequest request) {
        voteService.vote(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Vote registered successfully"));
    }
}

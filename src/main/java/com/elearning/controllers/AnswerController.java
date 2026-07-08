package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.AnswerRequest;
import com.elearning.models.dto.AnswerResponse;
import com.elearning.models.services.AnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/answers")
@RequiredArgsConstructor
public class AnswerController {
    private final AnswerService answerService;

    @PostMapping
    public ResponseEntity<ApiResponse<AnswerResponse>> createAnswer(@RequestBody AnswerRequest request) {
        AnswerResponse response = answerService.createAnswer(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Answer created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<AnswerResponse>>> getAnswersByQuestion(@RequestParam Long questionId) {
        List<AnswerResponse> answers = answerService.getAnswersByQuestion(questionId);
        return ResponseEntity.ok(ApiResponse.success(answers, "Fetched answers successfully"));
    }
}

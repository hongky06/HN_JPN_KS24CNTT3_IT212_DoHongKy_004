package com.elearning.controllers;

import com.elearning.advice.ApiResponse;
import com.elearning.models.dto.QuestionRequest;
import com.elearning.models.dto.QuestionResponse;
import com.elearning.models.services.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/questions")
@RequiredArgsConstructor
public class QuestionController {
    private final QuestionService questionService;

    @PostMapping
    public ResponseEntity<ApiResponse<QuestionResponse>> createQuestion(@RequestBody QuestionRequest request) {
        QuestionResponse response = questionService.createQuestion(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Question created successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getQuestionsByCourse(@RequestParam Long courseId) {
        List<QuestionResponse> questions = questionService.getQuestionsByCourse(courseId);
        return ResponseEntity.ok(ApiResponse.success(questions, "Fetched questions successfully"));
    }
}

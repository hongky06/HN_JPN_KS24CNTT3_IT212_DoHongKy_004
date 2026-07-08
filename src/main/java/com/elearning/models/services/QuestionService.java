package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.QuestionRequest;
import com.elearning.models.dto.QuestionResponse;
import com.elearning.models.entities.Course;
import com.elearning.models.entities.Question;
import com.elearning.models.entities.User;
import com.elearning.models.repositories.CourseRepository;
import com.elearning.models.repositories.QuestionRepository;
import com.elearning.models.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not found"));
    }

    @Transactional
    public QuestionResponse createQuestion(QuestionRequest request) {
        User author = getCurrentUser();
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new BusinessException(404, "Course not found"));

        Question question = new Question();
        question.setTitle(request.getTitle());
        question.setContent(request.getContent());
        question.setCreatedAt(LocalDateTime.now());
        question.setAuthor(author);
        question.setCourse(course);

        Question saved = questionRepository.save(question);
        return mapToResponse(saved);
    }

    public List<QuestionResponse> getQuestionsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new BusinessException(404, "Course not found");
        }
        return questionRepository.findByCourseId(courseId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private QuestionResponse mapToResponse(Question question) {
        return QuestionResponse.builder()
                .id(question.getId())
                .title(question.getTitle())
                .content(question.getContent())
                .createdAt(question.getCreatedAt())
                .authorId(question.getAuthor().getId())
                .authorName(question.getAuthor().getFullName())
                .courseId(question.getCourse().getId())
                .build();
    }
}

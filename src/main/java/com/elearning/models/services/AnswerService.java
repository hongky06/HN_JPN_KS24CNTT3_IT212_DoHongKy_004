package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.AnswerRequest;
import com.elearning.models.dto.AnswerResponse;
import com.elearning.models.entities.Answer;
import com.elearning.models.entities.Question;
import com.elearning.models.entities.User;
import com.elearning.models.repositories.AnswerRepository;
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
public class AnswerService {
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not found"));
    }

    @Transactional
    public AnswerResponse createAnswer(AnswerRequest request) {
        User author = getCurrentUser();

        // Rule: Nếu Reputation nhỏ hơn 0 thì người dùng bị khóa quyền trả lời. Không được tạo Answer mới. Trả về thông báo lỗi khi gửi Answer.
        if (author.getReputation() < 0 || Boolean.FALSE.equals(author.getCanAnswer())) {
            throw new BusinessException(403, "Your reputation is below 0, answer privilege is locked.");
        }

        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new BusinessException(404, "Question not found"));

        Answer answer = new Answer();
        answer.setContent(request.getContent());
        answer.setUpvoteCount(0);
        answer.setDownvoteCount(0);
        answer.setCreatedAt(LocalDateTime.now());
        answer.setAuthor(author);
        answer.setQuestion(question);

        Answer saved = answerRepository.save(answer);
        return mapToResponse(saved);
    }

    public List<AnswerResponse> getAnswersByQuestion(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new BusinessException(404, "Question not found");
        }
        return answerRepository.findByQuestionId(questionId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private AnswerResponse mapToResponse(Answer answer) {
        return AnswerResponse.builder()
                .id(answer.getId())
                .content(answer.getContent())
                .upvoteCount(answer.getUpvoteCount())
                .downvoteCount(answer.getDownvoteCount())
                .createdAt(answer.getCreatedAt())
                .authorId(answer.getAuthor().getId())
                .authorName(answer.getAuthor().getFullName())
                .questionId(answer.getQuestion().getId())
                .build();
    }
}

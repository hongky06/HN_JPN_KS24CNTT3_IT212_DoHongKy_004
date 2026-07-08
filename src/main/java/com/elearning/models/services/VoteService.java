package com.elearning.models.services;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.VoteRequest;
import com.elearning.models.entities.Answer;
import com.elearning.models.entities.User;
import com.elearning.models.entities.VoteHistory;
import com.elearning.models.entities.VoteType;
import com.elearning.models.repositories.AnswerRepository;
import com.elearning.models.repositories.UserRepository;
import com.elearning.models.repositories.VoteHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VoteService {
    private final VoteHistoryRepository voteHistoryRepository;
    private final AnswerRepository answerRepository;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(401, "User not found"));
    }

    @Transactional
    public void vote(VoteRequest request) {
        User user = getCurrentUser();
        Answer answer = answerRepository.findById(request.getAnswerId())
                .orElseThrow(() -> new BusinessException(404, "Answer not found"));

        // Check if User already voted on this Answer
        if (voteHistoryRepository.existsByUserAndAnswer(user, answer)) {
            throw new BusinessException(400, "You have already voted on this answer");
        }

        // Create and save VoteHistory
        VoteHistory voteHistory = new VoteHistory();
        voteHistory.setVoteType(request.getVoteType());
        voteHistory.setCreatedAt(LocalDateTime.now());
        voteHistory.setUser(user);
        voteHistory.setAnswer(answer);
        voteHistoryRepository.save(voteHistory);

        // Update Answer upvote/downvote counts
        if (request.getVoteType() == VoteType.UPVOTE) {
            answer.setUpvoteCount(answer.getUpvoteCount() + 1);
        } else if (request.getVoteType() == VoteType.DOWNVOTE) {
            answer.setDownvoteCount(answer.getDownvoteCount() + 1);
        }
        answerRepository.save(answer);

        // Update Answer author's Reputation
        User author = answer.getAuthor();
        if (request.getVoteType() == VoteType.UPVOTE) {
            author.setReputation(author.getReputation() + 5);
        } else if (request.getVoteType() == VoteType.DOWNVOTE) {
            author.setReputation(author.getReputation() - 2);
        }

        // After voting: if Reputation < 0 -> canAnswer = false, else canAnswer = true
        if (author.getReputation() < 0) {
            author.setCanAnswer(false);
        } else {
            author.setCanAnswer(true);
        }
        userRepository.save(author);
    }
}

package com.elearning.models.repositories;

import com.elearning.models.entities.VoteHistory;
import com.elearning.models.entities.User;
import com.elearning.models.entities.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VoteHistoryRepository extends JpaRepository<VoteHistory, Long> {
    boolean existsByUserAndAnswer(User user, Answer answer);
}

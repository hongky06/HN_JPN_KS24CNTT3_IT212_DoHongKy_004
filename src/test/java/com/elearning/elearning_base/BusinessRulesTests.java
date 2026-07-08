package com.elearning.elearning_base;

import com.elearning.exceptions.BusinessException;
import com.elearning.models.dto.AnswerRequest;
import com.elearning.models.dto.AnswerResponse;
import com.elearning.models.dto.VoteRequest;
import com.elearning.models.entities.*;
import com.elearning.models.repositories.AnswerRepository;
import com.elearning.models.repositories.QuestionRepository;
import com.elearning.models.repositories.UserRepository;
import com.elearning.models.repositories.VoteHistoryRepository;
import com.elearning.models.services.AnswerService;
import com.elearning.models.services.VoteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.elearning.advice.GlobalExceptionHandler;
import com.elearning.advice.ApiResponse;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BusinessRulesTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AnswerRepository answerRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private VoteHistoryRepository voteHistoryRepository;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AnswerService answerService;

    @InjectMocks
    private VoteService voteService;

    private User currentUser;
    private User author;
    private Question question;
    private Answer answer;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.setContext(securityContext);
        
        currentUser = new User(1L, "Current User", "current@test.com", "pass", "STUDENT", 0, true);
        author = new User(2L, "Author User", "author@test.com", "pass", "STUDENT", 0, true);
        
        question = new Question(1L, "Question Title", "Question Content", LocalDateTime.now(), author, null);
        answer = new Answer(1L, "Answer Content", 0, 0, LocalDateTime.now(), author, question);
    }

    private void mockCurrentUser(User user) {
        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn(user.getEmail());
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
    }

    @Test
    void testCreateAnswer_Success() {
        mockCurrentUser(currentUser);
        when(questionRepository.findById(1L)).thenReturn(Optional.of(question));
        when(answerRepository.save(any(Answer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AnswerRequest request = new AnswerRequest();
        request.setQuestionId(1L);
        request.setContent("This is an answer");

        AnswerResponse response = answerService.createAnswer(request);

        assertNotNull(response);
        assertEquals("This is an answer", response.getContent());
        verify(answerRepository, times(1)).save(any(Answer.class));
    }

    @Test
    void testCreateAnswer_LockedPrivilege_ThrowsException() {
        currentUser.setCanAnswer(false);
        mockCurrentUser(currentUser);

        AnswerRequest request = new AnswerRequest();
        request.setQuestionId(1L);
        request.setContent("This is an answer");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            answerService.createAnswer(request);
        });

        assertEquals(403, exception.getCode());
        assertEquals("Your reputation is below 0, answer privilege is locked.", exception.getMessage());
        verify(answerRepository, never()).save(any(Answer.class));
    }

    @Test
    void testCreateAnswer_ReputationBelowZero_ThrowsException() {
        currentUser.setReputation(-1);
        mockCurrentUser(currentUser);

        AnswerRequest request = new AnswerRequest();
        request.setQuestionId(1L);
        request.setContent("This is an answer");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            answerService.createAnswer(request);
        });

        assertEquals(403, exception.getCode());
        verify(answerRepository, never()).save(any(Answer.class));
    }

    @Test
    void testUpvote_Success() {
        mockCurrentUser(currentUser);
        when(answerRepository.findById(1L)).thenReturn(Optional.of(answer));
        when(voteHistoryRepository.existsByUserAndAnswer(currentUser, answer)).thenReturn(false);

        VoteRequest request = new VoteRequest();
        request.setAnswerId(1L);
        request.setVoteType(VoteType.UPVOTE);

        voteService.vote(request);

        assertEquals(1, answer.getUpvoteCount());
        assertEquals(5, author.getReputation());
        assertTrue(author.getCanAnswer());
        verify(voteHistoryRepository, times(1)).save(any(VoteHistory.class));
        verify(answerRepository, times(1)).save(answer);
        verify(userRepository, times(1)).save(author);
    }

    @Test
    void testDownvote_Success() {
        mockCurrentUser(currentUser);
        when(answerRepository.findById(1L)).thenReturn(Optional.of(answer));
        when(voteHistoryRepository.existsByUserAndAnswer(currentUser, answer)).thenReturn(false);

        VoteRequest request = new VoteRequest();
        request.setAnswerId(1L);
        request.setVoteType(VoteType.DOWNVOTE);

        voteService.vote(request);

        assertEquals(1, answer.getDownvoteCount());
        assertEquals(-2, author.getReputation());
        assertFalse(author.getCanAnswer()); // negative reputation -> canAnswer becomes false
        verify(voteHistoryRepository, times(1)).save(any(VoteHistory.class));
        verify(answerRepository, times(1)).save(answer);
        verify(userRepository, times(1)).save(author);
    }

    @Test
    void testVote_AlreadyVoted_ThrowsException() {
        mockCurrentUser(currentUser);
        when(answerRepository.findById(1L)).thenReturn(Optional.of(answer));
        when(voteHistoryRepository.existsByUserAndAnswer(currentUser, answer)).thenReturn(true);

        VoteRequest request = new VoteRequest();
        request.setAnswerId(1L);
        request.setVoteType(VoteType.UPVOTE);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            voteService.vote(request);
        });

        assertEquals(400, exception.getCode());
        assertEquals("You have already voted on this answer", exception.getMessage());
        verify(voteHistoryRepository, never()).save(any(VoteHistory.class));
    }

    @Test
    void testGlobalExceptionHandler_BusinessException() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        BusinessException ex = new BusinessException(403, "Forbidden content");
        org.springframework.http.ResponseEntity<ApiResponse<Void>> response = handler.handleBusinessException(ex);
        
        assertNotNull(response);
        assertEquals(403, response.getStatusCode().value());
        assertEquals("Forbidden content", response.getBody().getMessage());
        assertEquals(403, response.getBody().getCode());
    }
}


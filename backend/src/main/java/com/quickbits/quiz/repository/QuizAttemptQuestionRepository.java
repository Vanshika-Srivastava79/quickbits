package com.quickbits.quiz.repository;

import com.quickbits.quiz.entity.QuizAttemptQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptQuestionRepository extends JpaRepository<QuizAttemptQuestion, Long> {

    List<QuizAttemptQuestion> findByAttempt_IdOrderBySortOrderAsc(Long attemptId);
}

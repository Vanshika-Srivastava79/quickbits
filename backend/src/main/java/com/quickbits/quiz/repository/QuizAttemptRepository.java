package com.quickbits.quiz.repository;

import com.quickbits.quiz.entity.AttemptStatus;
import com.quickbits.quiz.entity.QuizAttempt;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    Page<QuizAttempt> findByStatusOrderByCompletedAtDesc(AttemptStatus status, Pageable pageable);

    @Query("""
            select a from QuizAttempt a
            where a.status = :status
            and (:category is null or lower(a.category) = lower(:category))
            and (:difficulty is null or lower(a.difficulty) = lower(:difficulty))
            order by a.score desc, coalesce(a.timeTakenSeconds, 999999) asc, a.completedAt asc
            """)
    List<QuizAttempt> findLeaderboard(
            @Param("status") AttemptStatus status,
            @Param("category") String category,
            @Param("difficulty") String difficulty,
            Pageable pageable);
}

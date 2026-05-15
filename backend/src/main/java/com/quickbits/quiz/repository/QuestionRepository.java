package com.quickbits.quiz.repository;

import com.quickbits.quiz.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    // used when both category AND difficulty are provided
    List<Question> findByCategoryIgnoreCaseAndDifficultyIgnoreCase(String category, String difficulty);

    // used when only category is provided (difficulty not selected)
    List<Question> findByCategoryIgnoreCase(String category);

    @Query("SELECT DISTINCT q.category FROM Question q ORDER BY q.category")
    List<String> findDistinctCategories();

    @Query("SELECT DISTINCT q.difficulty FROM Question q ORDER BY q.difficulty")
    List<String> findDistinctDifficulties();
}

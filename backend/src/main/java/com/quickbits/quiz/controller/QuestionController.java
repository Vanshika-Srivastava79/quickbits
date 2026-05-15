package com.quickbits.quiz.controller;

import com.quickbits.quiz.dto.QuestionPlayDto;
import com.quickbits.quiz.service.QuestionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }

    /** Read-only question bank for UI browsing; correct answers are never exposed. */
    @GetMapping
    public List<QuestionPlayDto> getAllQuestions() {
        return questionService.getAllQuestionsForPlayers();
    }

    @GetMapping("/filter")
    public List<QuestionPlayDto> getByCategoryAndDifficulty(@RequestParam String category,
                                                            @RequestParam String difficulty) {
        return questionService.getQuestionsByCategoryAndDifficultyForPlayers(category, difficulty);
    }
}

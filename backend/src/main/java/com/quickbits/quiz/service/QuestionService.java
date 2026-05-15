package com.quickbits.quiz.service;

import com.quickbits.quiz.dto.QuestionPlayDto;
import com.quickbits.quiz.dto.QuestionPlayMapper;
import com.quickbits.quiz.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<QuestionPlayDto> getAllQuestionsForPlayers() {
        return questionRepository.findAll().stream().map(QuestionPlayMapper::fromEntity).toList();
    }

    public List<QuestionPlayDto> getQuestionsByCategoryAndDifficultyForPlayers(String category,
                                                                               String difficulty) {
        return questionRepository
                .findByCategoryIgnoreCaseAndDifficultyIgnoreCase(category, difficulty).stream()
                .map(QuestionPlayMapper::fromEntity)
                .toList();
    }
}

package com.quickbits.quiz.dto;

import com.quickbits.quiz.entity.Question;

/** Converts persisted questions into player-safe payloads (never exposes the correct letter). */
public final class QuestionPlayMapper {

    private QuestionPlayMapper() {
    }

    public static QuestionPlayDto fromEntity(Question question) {
        return new QuestionPlayDto(
                question.getId(),
                question.getQuestionText(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD());
    }
}

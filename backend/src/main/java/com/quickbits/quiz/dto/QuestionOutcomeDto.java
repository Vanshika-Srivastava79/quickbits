package com.quickbits.quiz.dto;

public class QuestionOutcomeDto {

    private Long questionId;
    private String questionText;
    private String submittedOption;
    private String correctOption;
    private boolean correct;

    public QuestionOutcomeDto() {
    }

    public QuestionOutcomeDto(Long questionId, String questionText, String submittedOption, String correctOption,
                              boolean correct) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.submittedOption = submittedOption;
        this.correctOption = correctOption;
        this.correct = correct;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getSubmittedOption() {
        return submittedOption;
    }

    public void setSubmittedOption(String submittedOption) {
        this.submittedOption = submittedOption;
    }

    public String getCorrectOption() {
        return correctOption;
    }

    public void setCorrectOption(String correctOption) {
        this.correctOption = correctOption;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}

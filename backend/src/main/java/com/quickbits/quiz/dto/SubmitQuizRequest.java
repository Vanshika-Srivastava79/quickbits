package com.quickbits.quiz.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class SubmitQuizRequest {

    @NotNull(message = "attemptId is required")
    private Long attemptId;

    @NotEmpty(message = "answers cannot be empty")
    @Valid
    private List<AnswerSubmission> answers;

    /** Optional time taken (seconds) reported by the client for leaderboard tie-breaks. */
    private Integer timeTakenSeconds;

    public SubmitQuizRequest() {
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public List<AnswerSubmission> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AnswerSubmission> answers) {
        this.answers = answers;
    }

    public Integer getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(Integer timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }
}

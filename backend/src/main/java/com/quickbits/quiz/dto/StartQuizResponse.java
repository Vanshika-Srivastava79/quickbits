package com.quickbits.quiz.dto;

import java.time.Instant;
import java.util.List;

public class StartQuizResponse {

    private Long attemptId;
    private String playerName;
    private String category;
    private String difficulty;
    private Integer timeLimitSeconds;
    private Instant startedAt;
    private int totalQuestions;
    private List<QuestionPlayDto> questions;

    public StartQuizResponse() {
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(Long attemptId) {
        this.attemptId = attemptId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public Integer getTimeLimitSeconds() {
        return timeLimitSeconds;
    }

    public void setTimeLimitSeconds(Integer timeLimitSeconds) {
        this.timeLimitSeconds = timeLimitSeconds;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public List<QuestionPlayDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuestionPlayDto> questions) {
        this.questions = questions;
    }
}

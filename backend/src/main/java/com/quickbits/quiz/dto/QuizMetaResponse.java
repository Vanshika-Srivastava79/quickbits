package com.quickbits.quiz.dto;

import java.util.List;

/** Distinct categories and difficulties derived from stored questions for UI selectors. */
public class QuizMetaResponse {

    private List<String> categories;
    private List<String> difficulties;

    public QuizMetaResponse() {
    }

    public QuizMetaResponse(List<String> categories, List<String> difficulties) {
        this.categories = categories;
        this.difficulties = difficulties;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }

    public List<String> getDifficulties() {
        return difficulties;
    }

    public void setDifficulties(List<String> difficulties) {
        this.difficulties = difficulties;
    }
}

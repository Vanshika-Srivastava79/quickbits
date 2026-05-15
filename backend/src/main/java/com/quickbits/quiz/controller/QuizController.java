package com.quickbits.quiz.controller;

import com.quickbits.quiz.dto.AttemptDetailDto;
import com.quickbits.quiz.dto.AttemptSummaryDto;
import com.quickbits.quiz.dto.LeaderboardRowDto;
import com.quickbits.quiz.dto.QuizMetaResponse;
import com.quickbits.quiz.dto.StartQuizRequest;
import com.quickbits.quiz.dto.StartQuizResponse;
import com.quickbits.quiz.dto.SubmitQuizRequest;
import com.quickbits.quiz.dto.SubmitQuizResponse;
import com.quickbits.quiz.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
@Validated
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/meta")
    public QuizMetaResponse meta() {
        return quizService.getMeta();
    }

    @PostMapping("/start")
    public StartQuizResponse start(@Valid @RequestBody StartQuizRequest request) {
        return quizService.startQuiz(request);
    }

    @PostMapping("/submit")
    public SubmitQuizResponse submit(@Valid @RequestBody SubmitQuizRequest request) {
        return quizService.submitQuiz(request);
    }

    @PostMapping("/abandon/{attemptId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void abandon(@PathVariable Long attemptId) {
        quizService.abandonAttempt(attemptId);
    }

    @GetMapping("/attempts/{attemptId}")
    public AttemptDetailDto attemptDetails(@PathVariable Long attemptId) {
        return quizService.getAttemptDetail(attemptId);
    }

    @GetMapping("/history")
    public Page<AttemptSummaryDto> history(@RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        int capped = Math.min(Math.max(size, 1), 50);
        return quizService.history(PageRequest.of(page, capped));
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardRowDto> leaderboard(@RequestParam(required = false) String category,
                                                 @RequestParam(required = false) String difficulty,
                                                 @RequestParam(defaultValue = "20") int limit) {
        return quizService.leaderboard(category, difficulty, limit);
    }
}

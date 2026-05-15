package com.quickbits.quiz.service;

import com.quickbits.quiz.dto.AnswerSubmission;
import com.quickbits.quiz.dto.AttemptDetailDto;
import com.quickbits.quiz.dto.AttemptSummaryDto;
import com.quickbits.quiz.dto.LeaderboardRowDto;
import com.quickbits.quiz.dto.QuestionOutcomeDto;
import com.quickbits.quiz.dto.QuestionPlayDto;
import com.quickbits.quiz.dto.QuestionPlayMapper;
import com.quickbits.quiz.dto.QuizMetaResponse;
import com.quickbits.quiz.dto.StartQuizRequest;
import com.quickbits.quiz.dto.StartQuizResponse;
import com.quickbits.quiz.dto.SubmitQuizRequest;
import com.quickbits.quiz.dto.SubmitQuizResponse;
import com.quickbits.quiz.entity.AttemptStatus;
import com.quickbits.quiz.entity.Question;
import com.quickbits.quiz.entity.QuizAttempt;
import com.quickbits.quiz.entity.QuizAttemptQuestion;
import com.quickbits.quiz.repository.QuestionRepository;
import com.quickbits.quiz.repository.QuizAttemptQuestionRepository;
import com.quickbits.quiz.repository.QuizAttemptRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class QuizService {

    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizAttemptQuestionRepository quizAttemptQuestionRepository;

    public QuizService(QuestionRepository questionRepository,
                       QuizAttemptRepository quizAttemptRepository,
                       QuizAttemptQuestionRepository quizAttemptQuestionRepository) {
        this.questionRepository = questionRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.quizAttemptQuestionRepository = quizAttemptQuestionRepository;
    }

    @Transactional(readOnly = true)
    public QuizMetaResponse getMeta() {
        return new QuizMetaResponse(
                questionRepository.findDistinctCategories(),
                questionRepository.findDistinctDifficulties()
        );
    }

    @Transactional
    public StartQuizResponse startQuiz(StartQuizRequest request) {
        String category = requireText(request.getCategory(), "category");
        int desiredCount = request.getQuestionCount();

        // difficulty is now optional — if not provided, fetch from any difficulty
        List<Question> pool;
        String difficulty = blankToNull(request.getDifficulty());

        if (difficulty != null) {
            pool = new ArrayList<>(
                    questionRepository.findByCategoryIgnoreCaseAndDifficultyIgnoreCase(category, difficulty)
            );
        } else {
            pool = new ArrayList<>(
                    questionRepository.findByCategoryIgnoreCase(category)
            );
        }

        if (pool.size() < desiredCount) {
            throw new IllegalArgumentException(
                    "Not enough questions in this category. Available: %d, requested: %d"
                            .formatted(pool.size(), desiredCount)
            );
        }

        Collections.shuffle(pool, ThreadLocalRandom.current());
        List<Question> picked = pool.subList(0, desiredCount);

        QuizAttempt attempt = new QuizAttempt();
        attempt.setPlayerName(requireText(request.getPlayerName(), "playerName"));
        attempt.setCategory(category);
        attempt.setDifficulty(difficulty != null ? difficulty : "mixed");
        attempt.setStatus(AttemptStatus.IN_PROGRESS);
        attempt.setTotalQuestions(picked.size());
        attempt.setTimeLimitSeconds(picked.size() * 15); // 15 seconds per question, fixed

        int order = 0;
        for (Question question : picked) {
            attempt.registerQuestion(question, order++);
        }

        QuizAttempt saved = quizAttemptRepository.save(attempt);

        List<QuizAttemptQuestion> rows =
                quizAttemptQuestionRepository.findByAttempt_IdOrderBySortOrderAsc(saved.getId());

        List<QuestionPlayDto> questions = rows.stream()
                .map(r -> QuestionPlayMapper.fromEntity(r.getQuestion()))
                .toList();

        StartQuizResponse response = new StartQuizResponse();
        response.setAttemptId(saved.getId());
        response.setPlayerName(saved.getPlayerName());
        response.setCategory(saved.getCategory());
        response.setDifficulty(saved.getDifficulty());
        response.setTimeLimitSeconds(saved.getTimeLimitSeconds());
        response.setStartedAt(saved.getStartedAt());
        response.setTotalQuestions(saved.getTotalQuestions());
        response.setQuestions(questions);
        return response;
    }

    @Transactional
    public SubmitQuizResponse submitQuiz(SubmitQuizRequest request) {
        QuizAttempt attempt = quizAttemptRepository.findById(request.getAttemptId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This attempt is already finished (status: %s)".formatted(attempt.getStatus()));
        }

        List<QuizAttemptQuestion> rows =
                quizAttemptQuestionRepository.findByAttempt_IdOrderBySortOrderAsc(attempt.getId());

        Map<Long, AnswerSubmission> answerMap = new HashMap<>();
        for (AnswerSubmission ans : request.getAnswers()) {
            AnswerSubmission existing = answerMap.putIfAbsent(ans.getQuestionId(), ans);
            if (existing != null) {
                throw new IllegalArgumentException("Duplicate answer for question: " + ans.getQuestionId());
            }
        }

        if (request.getAnswers().size() != rows.size()) {
            throw new IllegalArgumentException(
                    "Answer count mismatch. Expected: %d, got: %d"
                            .formatted(rows.size(), request.getAnswers().size())
            );
        }

        int correctCount = 0;
        List<QuestionOutcomeDto> outcomes = new ArrayList<>();

        for (QuizAttemptQuestion row : rows) {
            Question question = row.getQuestion();
            AnswerSubmission submitted = answerMap.get(question.getId());

            if (submitted == null) {
                throw new IllegalArgumentException("Missing answer for question: " + question.getId());
            }

            String selected = normalizeMcqOption(submitted.getSelectedOption(), question.getId());
            String correct = normalizeMcqOption(question.getCorrectOption(), question.getId());
            boolean isCorrect = selected.equalsIgnoreCase(correct);

            if (isCorrect) correctCount++;

            row.setSubmittedOption(selected);
            row.setCorrect(isCorrect);

            outcomes.add(new QuestionOutcomeDto(
                    question.getId(), question.getQuestionText(),
                    selected, correct, isCorrect
            ));
        }

        quizAttemptQuestionRepository.saveAll(rows);

        attempt.setTimeTakenSeconds(normalizePositiveIntOrNull(request.getTimeTakenSeconds()));
        attempt.setScore(correctCount);
        attempt.setStatus(AttemptStatus.COMPLETED);
        attempt.setCompletedAt(Instant.now());
        QuizAttempt saved = quizAttemptRepository.save(attempt);

        double percentage = rows.isEmpty()
                ? 0.0
                : Math.round(((double) correctCount / rows.size()) * 1000.0) / 10.0;

        SubmitQuizResponse resp = new SubmitQuizResponse();
        resp.setAttemptId(saved.getId());
        resp.setPlayerName(saved.getPlayerName());
        resp.setCategory(saved.getCategory());
        resp.setDifficulty(saved.getDifficulty());
        resp.setScore(correctCount);
        resp.setTotalQuestions(rows.size());
        resp.setCorrectCount(correctCount);
        resp.setPercentage(percentage);
        resp.setTimeTakenSeconds(saved.getTimeTakenSeconds());
        resp.setCompletedAt(saved.getCompletedAt());
        resp.setOutcomes(outcomes);
        return resp;
    }

    @Transactional
    public void abandonAttempt(Long attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Attempt is already finished (status: %s)".formatted(attempt.getStatus()));
        }

        attempt.setStatus(AttemptStatus.ABANDONED);
        attempt.setCompletedAt(Instant.now());
        quizAttemptRepository.save(attempt);
    }

    @Transactional(readOnly = true)
    public Page<AttemptSummaryDto> history(Pageable pageable) {
        return quizAttemptRepository
                .findByStatusOrderByCompletedAtDesc(AttemptStatus.COMPLETED, pageable)
                .map(QuizService::toSummaryDto);
    }

    @Transactional(readOnly = true)
    public AttemptDetailDto getAttemptDetail(Long attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Attempt not found"));

        List<QuizAttemptQuestion> rows =
                quizAttemptQuestionRepository.findByAttempt_IdOrderBySortOrderAsc(attempt.getId());

        AttemptDetailDto dto = new AttemptDetailDto();
        dto.setAttemptId(attempt.getId());
        dto.setPlayerName(attempt.getPlayerName());
        dto.setCategory(attempt.getCategory());
        dto.setDifficulty(attempt.getDifficulty());
        dto.setStatus(attempt.getStatus().name());
        dto.setScore(attempt.getScore());
        dto.setTotalQuestions(attempt.getTotalQuestions());
        dto.setTimeLimitSeconds(attempt.getTimeLimitSeconds());
        dto.setTimeTakenSeconds(attempt.getTimeTakenSeconds());
        dto.setStartedAt(attempt.getStartedAt());
        dto.setCompletedAt(attempt.getCompletedAt());

        if (attempt.getStatus() == AttemptStatus.COMPLETED) {
            List<QuestionOutcomeDto> outcomes = rows.stream().map(r -> new QuestionOutcomeDto(
                    r.getQuestion().getId(),
                    r.getQuestion().getQuestionText(),
                    r.getSubmittedOption(),
                    r.getQuestion().getCorrectOption(),
                    Boolean.TRUE.equals(r.getCorrect())
            )).toList();
            dto.setOutcomes(outcomes);
        } else {
            dto.setOutcomes(List.of());
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public List<LeaderboardRowDto> leaderboard(String category, String difficulty, int limit) {
        int capped = Math.min(Math.max(limit, 1), 50);
        String cat = blankToNull(category);
        String diff = blankToNull(difficulty);

        List<QuizAttempt> rows = quizAttemptRepository.findLeaderboard(
                AttemptStatus.COMPLETED, cat, diff, PageRequest.of(0, capped)
        );

        List<LeaderboardRowDto> result = new ArrayList<>();
        int rank = 1;
        for (QuizAttempt a : rows) {
            LeaderboardRowDto row = new LeaderboardRowDto();
            row.setRank(rank++);
            row.setAttemptId(a.getId());
            row.setPlayerName(a.getPlayerName());
            row.setCategory(a.getCategory());
            row.setDifficulty(a.getDifficulty());
            row.setScore(a.getScore() == null ? 0 : a.getScore());
            row.setTotalQuestions(a.getTotalQuestions() == null ? 0 : a.getTotalQuestions());
            row.setTimeTakenSeconds(a.getTimeTakenSeconds());
            row.setCompletedAt(a.getCompletedAt());
            result.add(row);
        }
        return result;
    }

    // ---- helpers ----

    private static AttemptSummaryDto toSummaryDto(QuizAttempt a) {
        return new AttemptSummaryDto(
                a.getId(), a.getPlayerName(), a.getCategory(), a.getDifficulty(),
                a.getScore(), a.getTotalQuestions(), a.getTimeTakenSeconds(),
                a.getStartedAt(), a.getCompletedAt()
        );
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " cannot be blank");
        }
        return value.trim();
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private static Integer normalizePositiveIntOrNull(Integer value) {
        return (value == null || value <= 0) ? null : value;
    }

    private static String normalizeMcqOption(String raw, Long questionId) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Answer missing for question " + questionId);
        }
        String trimmed = raw.trim().toUpperCase(Locale.ROOT);
        if (trimmed.length() == 1 && trimmed.charAt(0) >= 'A' && trimmed.charAt(0) <= 'D') {
            return trimmed;
        }
        if (raw.trim().matches("[1-4]")) {
            return String.valueOf((char) ('A' + Integer.parseInt(raw.trim()) - 1));
        }
        throw new IllegalArgumentException("Answer must be A-D for question " + questionId);
    }
}

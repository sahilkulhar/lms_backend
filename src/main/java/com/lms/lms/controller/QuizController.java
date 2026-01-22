package com.lms.lms.controller;

import com.lms.lms.dto.AnswerRequest;
import com.lms.lms.dto.QuestionRequest;
import com.lms.lms.dto.QuizAttemptRequest;
import com.lms.lms.dto.QuizRequest;
import com.lms.lms.entity.Answer;
import com.lms.lms.entity.Question;
import com.lms.lms.entity.Quiz;
import com.lms.lms.entity.QuizAttempt;
import com.lms.lms.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    // Quiz Management
    @PostMapping
    public ResponseEntity<Quiz> createQuiz(@Valid @RequestBody QuizRequest request) {
        return new ResponseEntity<>(quizService.createQuiz(request), HttpStatus.CREATED);
    }

    @GetMapping("/module/{moduleId}")
    public ResponseEntity<List<Quiz>> getQuizzesByModule(@PathVariable Long moduleId) {
        return ResponseEntity.ok(quizService.getQuizzesByModule(moduleId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<Quiz>> getQuizzesByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(quizService.getQuizzesByCourse(courseId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuizById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Quiz> updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(quizService.updateQuiz(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    // Question Management
    @PostMapping("/questions")
    public ResponseEntity<Question> addQuestion(@Valid @RequestBody QuestionRequest request) {
        return new ResponseEntity<>(quizService.addQuestion(request), HttpStatus.CREATED);
    }

    @GetMapping("/{quizId}/questions")
    public ResponseEntity<List<Question>> getQuestionsByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(quizService.getQuestionsByQuiz(quizId));
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<Question> updateQuestion(
            @PathVariable Long id,
            @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(quizService.updateQuestion(id, request));
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        quizService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    // Quiz Attempt Management
    @PostMapping("/attempts/start")
    public ResponseEntity<QuizAttempt> startQuizAttempt(@Valid @RequestBody QuizAttemptRequest request) {
        return new ResponseEntity<>(quizService.startQuizAttempt(request), HttpStatus.CREATED);
    }

    @PostMapping("/attempts/answer")
    public ResponseEntity<Answer> submitAnswer(@Valid @RequestBody AnswerRequest request) {
        return ResponseEntity.ok(quizService.submitAnswer(request));
    }

    @PostMapping("/attempts/{attemptId}/submit")
    public ResponseEntity<QuizAttempt> submitQuiz(@PathVariable Long attemptId) {
        return ResponseEntity.ok(quizService.submitQuiz(attemptId));
    }

    @GetMapping("/attempts/student/{studentId}")
    public ResponseEntity<List<QuizAttempt>> getStudentAttempts(@PathVariable Long studentId) {
        return ResponseEntity.ok(quizService.getStudentAttempts(studentId));
    }

    @GetMapping("/{quizId}/attempts")
    public ResponseEntity<List<QuizAttempt>> getQuizAttempts(@PathVariable Long quizId) {
        return ResponseEntity.ok(quizService.getQuizAttempts(quizId));
    }

    @GetMapping("/attempts/{id}")
    public ResponseEntity<QuizAttempt> getAttemptById(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getAttemptById(id));
    }
}
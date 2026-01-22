package com.lms.lms.service;

import com.lms.lms.dto.AnswerRequest;
import com.lms.lms.dto.QuestionRequest;
import com.lms.lms.dto.QuizAttemptRequest;
import com.lms.lms.dto.QuizRequest;
import com.lms.lms.entity.*;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final AnswerRepository answerRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;

    @Transactional
    public Quiz createQuiz(QuizRequest request) {
        com.lms.lms.entity.Module module = moduleRepository.findById(request.getModuleId())
                .orElseThrow(() -> new ResourceNotFoundException("Module not found"));

        Quiz quiz = Quiz.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .module(module)
                .timeLimit(request.getTimeLimit())
                .totalMarks(request.getTotalMarks())
                .passingMarks(request.getPassingMarks())
                .randomizeQuestions(request.getRandomizeQuestions() != null ? request.getRandomizeQuestions() : false)
                .maxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 1)
                .availableFrom(request.getAvailableFrom())
                .availableUntil(request.getAvailableUntil())
                .build();

        return quizRepository.save(quiz);
    }

    public List<Quiz> getQuizzesByModule(Long moduleId) {
        return quizRepository.findByModuleId(moduleId);
    }

    public List<Quiz> getQuizzesByCourse(Long courseId) {
        return quizRepository.findByModuleCourseId(courseId);
    }

    public Quiz getQuizById(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found"));
    }

    @Transactional
    public Quiz updateQuiz(Long id, QuizRequest request) {
        Quiz quiz = getQuizById(id);

        quiz.setTitle(request.getTitle());
        quiz.setDescription(request.getDescription());
        quiz.setTimeLimit(request.getTimeLimit());
        quiz.setTotalMarks(request.getTotalMarks());
        quiz.setPassingMarks(request.getPassingMarks());
        quiz.setRandomizeQuestions(request.getRandomizeQuestions());
        quiz.setMaxAttempts(request.getMaxAttempts());
        quiz.setAvailableFrom(request.getAvailableFrom());
        quiz.setAvailableUntil(request.getAvailableUntil());

        return quizRepository.save(quiz);
    }

    @Transactional
    public void deleteQuiz(Long id) {
        Quiz quiz = getQuizById(id);
        quizRepository.delete(quiz);
    }

    // Question Management
    @Transactional
    public Question addQuestion(QuestionRequest request) {
        Quiz quiz = getQuizById(request.getQuizId());

        Question question = Question.builder()
                .quiz(quiz)
                .questionText(request.getQuestionText())
                .type(request.getType())
                .marks(request.getMarks())
                .options(request.getOptions())
                .correctAnswer(request.getCorrectAnswer())
                .explanation(request.getExplanation())
                .build();

        return questionRepository.save(question);
    }

    public List<Question> getQuestionsByQuiz(Long quizId) {
        return questionRepository.findByQuizId(quizId);
    }

    @Transactional
    public Question updateQuestion(Long id, QuestionRequest request) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        question.setQuestionText(request.getQuestionText());
        question.setType(request.getType());
        question.setMarks(request.getMarks());
        question.setOptions(request.getOptions());
        question.setCorrectAnswer(request.getCorrectAnswer());
        question.setExplanation(request.getExplanation());

        return questionRepository.save(question);
    }

    @Transactional
    public void deleteQuestion(Long id) {
        Question question = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        questionRepository.delete(question);
    }

    // Quiz Attempt Management
    @Transactional
    public QuizAttempt startQuizAttempt(QuizAttemptRequest request) {
        Quiz quiz = getQuizById(request.getQuizId());
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        // Check if quiz is available
        LocalDateTime now = LocalDateTime.now();
        if (quiz.getAvailableFrom() != null && now.isBefore(quiz.getAvailableFrom())) {
            throw new RuntimeException("Quiz is not yet available");
        }
        if (quiz.getAvailableUntil() != null && now.isAfter(quiz.getAvailableUntil())) {
            throw new RuntimeException("Quiz is no longer available");
        }

        // Check max attempts
        Integer attemptCount = quizAttemptRepository.countByQuizIdAndStudent(request.getQuizId(), student);
        if (attemptCount >= quiz.getMaxAttempts()) {
            throw new RuntimeException("Maximum attempts reached for this quiz");
        }

        // Check for existing in-progress attempt
        if (quizAttemptRepository.findByQuizIdAndStudentAndStatus(
                request.getQuizId(), student, QuizAttempt.AttemptStatus.IN_PROGRESS).isPresent()) {
            throw new RuntimeException("You already have an in-progress attempt for this quiz");
        }

        QuizAttempt attempt = QuizAttempt.builder()
                .quiz(quiz)
                .student(student)
                .attemptNumber(attemptCount + 1)
                .status(QuizAttempt.AttemptStatus.IN_PROGRESS)
                .build();

        return quizAttemptRepository.save(attempt);
    }

    @Transactional
    public Answer submitAnswer(AnswerRequest request) {
        QuizAttempt attempt = quizAttemptRepository.findById(request.getQuizAttemptId())
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found"));

        if (attempt.getStatus() != QuizAttempt.AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException("This quiz attempt is not in progress");
        }

        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        // Auto-grade for MCQ and True/False
        Boolean isCorrect = null;
        Integer marksAwarded = 0;

        if (question.getType() == Question.QuestionType.MULTIPLE_CHOICE ||
                question.getType() == Question.QuestionType.TRUE_FALSE) {
            isCorrect = request.getAnswerText().trim().equalsIgnoreCase(question.getCorrectAnswer().trim());
            marksAwarded = isCorrect ? question.getMarks() : 0;
        }

        Answer answer = Answer.builder()
                .quizAttempt(attempt)
                .question(question)
                .answerText(request.getAnswerText())
                .isCorrect(isCorrect)
                .marksAwarded(marksAwarded)
                .build();

        return answerRepository.save(answer);
    }

    @Transactional
    public QuizAttempt submitQuiz(Long attemptId) {
        QuizAttempt attempt = quizAttemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found"));

        if (attempt.getStatus() != QuizAttempt.AttemptStatus.IN_PROGRESS) {
            throw new RuntimeException("This quiz attempt is not in progress");
        }

        // Calculate total score
        List<Answer> answers = answerRepository.findByQuizAttemptId(attemptId);
        Integer totalScore = answers.stream()
                .mapToInt(a -> a.getMarksAwarded() != null ? a.getMarksAwarded() : 0)
                .sum();

        Double percentage = (totalScore.doubleValue() / attempt.getQuiz().getTotalMarks()) * 100;

        attempt.setScore(totalScore);
        attempt.setPercentage(percentage);
        attempt.setStatus(QuizAttempt.AttemptStatus.SUBMITTED);
        attempt.setCompletedAt(LocalDateTime.now());

        return quizAttemptRepository.save(attempt);
    }

    public List<QuizAttempt> getStudentAttempts(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return quizAttemptRepository.findByStudent(student);
    }

    public List<QuizAttempt> getQuizAttempts(Long quizId) {
        return quizAttemptRepository.findByQuizId(quizId);
    }

    public QuizAttempt getAttemptById(Long id) {
        return quizAttemptRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz attempt not found"));
    }
}
package com.lms.lms.repository;

import com.lms.lms.entity.QuizAttempt;
import com.lms.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByQuizId(Long quizId);
    List<QuizAttempt> findByStudent(User student);
    List<QuizAttempt> findByQuizIdAndStudent(Long quizId, User student);
    Optional<QuizAttempt> findByQuizIdAndStudentAndStatus(Long quizId, User student, QuizAttempt.AttemptStatus status);
    Integer countByQuizIdAndStudent(Long quizId, User student);
}
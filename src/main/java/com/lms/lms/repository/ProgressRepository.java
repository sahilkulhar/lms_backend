package com.lms.lms.repository;

import com.lms.lms.entity.Progress;
import com.lms.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {
    Optional<Progress> findByStudentAndLessonId(User student, Long lessonId);
    List<Progress> findByStudent(User student);
    List<Progress> findByLessonModuleCourseIdAndStudent(Long courseId, User student);

    @Query("SELECT COUNT(p) FROM Progress p WHERE p.lesson.module.course.id = :courseId AND p.student = :student AND p.completed = true")
    Long countCompletedLessonsByCourse(@Param("courseId") Long courseId, @Param("student") User student);

    @Query("SELECT COUNT(l) FROM Lesson l WHERE l.module.course.id = :courseId")
    Long countTotalLessonsByCourse(@Param("courseId") Long courseId);
}
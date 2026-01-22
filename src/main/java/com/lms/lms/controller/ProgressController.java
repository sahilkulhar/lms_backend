package com.lms.lms.controller;

import com.lms.lms.dto.ProgressResponse;
import com.lms.lms.entity.Progress;
import com.lms.lms.service.ProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
@RequiredArgsConstructor
public class ProgressController {

    private final ProgressService progressService;

    @PostMapping("/lesson/start")
    public ResponseEntity<Progress> markLessonStarted(
            @RequestParam Long studentId,
            @RequestParam Long lessonId) {
        return ResponseEntity.ok(progressService.markLessonStarted(studentId, lessonId));
    }

    @PatchMapping("/lesson/update")
    public ResponseEntity<Progress> updateLessonProgress(
            @RequestParam Long studentId,
            @RequestParam Long lessonId,
            @RequestParam Double completionPercentage) {
        return ResponseEntity.ok(progressService.updateLessonProgress(studentId, lessonId, completionPercentage));
    }

    @PostMapping("/lesson/complete")
    public ResponseEntity<Progress> markLessonCompleted(
            @RequestParam Long studentId,
            @RequestParam Long lessonId) {
        return ResponseEntity.ok(progressService.markLessonCompleted(studentId, lessonId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Progress>> getStudentProgress(@PathVariable Long studentId) {
        return ResponseEntity.ok(progressService.getStudentProgress(studentId));
    }

    @GetMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<ProgressResponse> getCourseProgress(
            @PathVariable Long studentId,
            @PathVariable Long courseId) {
        return ResponseEntity.ok(progressService.getCourseProgress(studentId, courseId));
    }
}
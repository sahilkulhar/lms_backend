package com.lms.lms.controller;

import com.lms.lms.dto.GradeRequest;
import com.lms.lms.entity.Grade;
import com.lms.lms.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    public ResponseEntity<Grade> createGrade(@Valid @RequestBody GradeRequest request) {
        return new ResponseEntity<>(gradeService.createGrade(request), HttpStatus.CREATED);
    }

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<Grade> getGradeBySubmission(@PathVariable Long submissionId) {
        return ResponseEntity.ok(gradeService.getGradeBySubmission(submissionId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Grade> getGradeById(@PathVariable Long id) {
        return ResponseEntity.ok(gradeService.getGradeById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Grade> updateGrade(
            @PathVariable Long id,
            @Valid @RequestBody GradeRequest request) {
        return ResponseEntity.ok(gradeService.updateGrade(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrade(@PathVariable Long id) {
        gradeService.deleteGrade(id);
        return ResponseEntity.noContent().build();
    }
}
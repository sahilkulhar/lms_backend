package com.lms.lms.controller;

import com.lms.lms.entity.Course;
import com.lms.lms.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> globalSearch(@RequestParam String query) {
        return ResponseEntity.ok(searchService.globalSearch(query));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> searchCourses(@RequestParam String query) {
        return ResponseEntity.ok(searchService.searchCourses(query));
    }
}
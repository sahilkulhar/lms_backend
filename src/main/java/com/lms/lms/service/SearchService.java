package com.lms.lms.service;

import com.lms.lms.entity.*;
import com.lms.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;

    public Map<String, Object> globalSearch(String query) {
        Map<String, Object> results = new HashMap<>();

        String lowerQuery = query.toLowerCase();

        // Search courses
        List<Course> courses = courseRepository.findAll().stream()
                .filter(c -> c.getTitle().toLowerCase().contains(lowerQuery) ||
                        (c.getDescription() != null && c.getDescription().toLowerCase().contains(lowerQuery)) ||
                        c.getCourseCode().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
        results.put("courses", courses);

        // Search users
        List<User> users = userRepository.findAll().stream()
                .filter(u -> u.getFirstName().toLowerCase().contains(lowerQuery) ||
                        u.getLastName().toLowerCase().contains(lowerQuery) ||
                        u.getEmail().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
        results.put("users", users);

        // Search assignments
        List<Assignment> assignments = assignmentRepository.findAll().stream()
                .filter(a -> a.getTitle().toLowerCase().contains(lowerQuery) ||
                        (a.getDescription() != null && a.getDescription().toLowerCase().contains(lowerQuery)))
                .collect(Collectors.toList());
        results.put("assignments", assignments);

        // Search lessons
        List<Lesson> lessons = lessonRepository.findAll().stream()
                .filter(l -> l.getTitle().toLowerCase().contains(lowerQuery) ||
                        (l.getContent() != null && l.getContent().toLowerCase().contains(lowerQuery)))
                .collect(Collectors.toList());
        results.put("lessons", lessons);

        return results;
    }

    public List<Course> searchCourses(String query) {
        String lowerQuery = query.toLowerCase();
        return courseRepository.findAll().stream()
                .filter(c -> c.getTitle().toLowerCase().contains(lowerQuery) ||
                        (c.getDescription() != null && c.getDescription().toLowerCase().contains(lowerQuery)) ||
                        c.getCourseCode().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
}
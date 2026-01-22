package com.lms.lms.service;

import com.lms.lms.dto.CourseRequest;
import com.lms.lms.dto.CourseResponse;
import com.lms.lms.dto.PageResponse;
import com.lms.lms.entity.Course;
import com.lms.lms.entity.User;
import com.lms.lms.exception.ConflictException;
import com.lms.lms.exception.ResourceNotFoundException;
import com.lms.lms.repository.CourseRepository;
import com.lms.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @PreAuthorize("hasAnyRole('INSTRUCTOR', 'ADMIN')")
    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        if (courseRepository.existsByCourseCode(request.getCourseCode())) {
            throw new ConflictException("Course code already exists");
        }

        User instructor = userRepository.findById(request.getInstructorId())
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .courseCode(request.getCourseCode())
                .instructor(instructor)
                .credits(request.getCredits())
                .capacity(request.getCapacity())
                .active(true)
                .build();

        Course savedCourse = courseRepository.save(course);
        return mapToResponse(savedCourse);
    }

    // NEW: Paginated method
    public PageResponse<CourseResponse> getAllCourses(Pageable pageable) {
        Page<Course> coursePage = courseRepository.findAll(pageable);
        return mapToPageResponse(coursePage);
    }

    // DEPRECATED: Keep for backward compatibility but mark as deprecated
    @Deprecated
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // NEW: Paginated active courses
    public PageResponse<CourseResponse> getActiveCourses(Pageable pageable) {
        Page<Course> coursePage = courseRepository.findByActiveTrue(pageable);
        return mapToPageResponse(coursePage);
    }

    @Deprecated
    public List<CourseResponse> getActiveCourses() {
        return courseRepository.findByActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        return mapToResponse(course);
    }

    // NEW: Paginated courses by instructor
    public PageResponse<CourseResponse> getCoursesByInstructor(Long instructorId, Pageable pageable) {
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));
        Page<Course> coursePage = courseRepository.findByInstructor(instructor, pageable);
        return mapToPageResponse(coursePage);
    }

    @Deprecated
    public List<CourseResponse> getCoursesByInstructor(Long instructorId) {
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));
        return courseRepository.findByInstructor(instructor).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setCredits(request.getCredits());
        course.setCapacity(request.getCapacity());

        Course updatedCourse = courseRepository.save(course);
        return mapToResponse(updatedCourse);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteCourse(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        courseRepository.delete(course);
    }

    @Transactional
    public CourseResponse toggleCourseStatus(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        course.setActive(!course.getActive());
        Course updatedCourse = courseRepository.save(course);
        return mapToResponse(updatedCourse);
    }

    private CourseResponse mapToResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .courseCode(course.getCourseCode())
                .instructorName(course.getInstructor().getFirstName() + " " + course.getInstructor().getLastName())
                .instructorId(course.getInstructor().getId())
                .credits(course.getCredits())
                .capacity(course.getCapacity())
                .enrolledStudents(course.getEnrollments()!= null ? course.getEnrollments().size() : 0)
                .active(course.getActive())
                .createdAt(course.getCreatedAt())
                .build();
    }

    // Helper method to map Page to PageResponse
    private PageResponse<CourseResponse> mapToPageResponse(Page<Course> coursePage) {
        List<CourseResponse> content = coursePage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<CourseResponse>builder()
                .content(content)
                .pageNumber(coursePage.getNumber())
                .pageSize(coursePage.getSize())
                .totalElements(coursePage.getTotalElements())
                .totalPages(coursePage.getTotalPages())
                .last(coursePage.isLast())
                .first(coursePage.isFirst())
                .build();
    }
}
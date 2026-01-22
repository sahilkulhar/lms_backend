package com.lms.lms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.lms.BaseTest;
import com.lms.lms.dto.CourseRequest;
import com.lms.lms.entity.Course;
import com.lms.lms.entity.Role;
import com.lms.lms.entity.User;
import com.lms.lms.repository.CourseRepository;
import com.lms.lms.repository.UserRepository;
import com.lms.lms.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@AutoConfigureMockMvc
class CourseControllerIntegrationTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String instructorToken;
    private String studentToken;
    private User instructor;
    private User student;

    @BeforeEach
    void setUp() {
        courseRepository.deleteAll();
        userRepository.deleteAll();

        // Create instructor
        instructor = User.builder()
                .firstName("Jane")
                .lastName("Instructor")
                .email("instructor@test.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.INSTRUCTOR)
                .active(true)
                .build();
        instructor = userRepository.save(instructor);

        instructorToken = jwtService.generateToken(
                new org.springframework.security.core.userdetails.User(
                        instructor.getEmail(),
                        instructor.getPassword(),
                        java.util.Collections.emptyList()
                )
        );

        // Create student
        student = User.builder()
                .firstName("John")
                .lastName("Student")
                .email("student@test.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.STUDENT)
                .active(true)
                .build();
        student = userRepository.save(student);

        studentToken = jwtService.generateToken(
                new org.springframework.security.core.userdetails.User(
                        student.getEmail(),
                        student.getPassword(),
                        java.util.Collections.emptyList()
                )
        );
    }

    @Test
    void shouldCreateCourseAsInstructor() throws Exception {
        CourseRequest request = new CourseRequest();
        request.setTitle("Spring Boot Course");
        request.setDescription("Learn Spring Boot");
        request.setCourseCode("SPR-101");
        request.setInstructorId(instructor.getId());
        request.setCredits(3);
        request.setCapacity(30);

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", "Bearer " + instructorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Spring Boot Course"))
                .andExpect(jsonPath("$.courseCode").value("SPR-101"));
    }

    @Test
    void shouldNotCreateCourseAsStudent() throws Exception {
        CourseRequest request = new CourseRequest();
        request.setTitle("Spring Boot Course");
        request.setDescription("Learn Spring Boot");
        request.setCourseCode("SPR-101");
        request.setInstructorId(instructor.getId());
        request.setCredits(3);
        request.setCapacity(30);

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldGetAllCoursesWithPagination() throws Exception {
        // Create test courses
        for (int i = 1; i <= 15; i++) {
            Course course = Course.builder()
                    .title("Course " + i)
                    .description("Description " + i)
                    .courseCode("CRS-" + i)
                    .instructor(instructor)
                    .credits(3)
                    .active(true)
                    .build();
            courseRepository.save(course);
        }

        mockMvc.perform(get("/api/courses?page=0&size=10")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.totalElements").value(15))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    void shouldGetCourseById() throws Exception {
        Course course = Course.builder()
                .title("Test Course")
                .description("Test Description")
                .courseCode("TST-101")
                .instructor(instructor)
                .credits(3)
                .active(true)
                .build();
        course = courseRepository.save(course);

        mockMvc.perform(get("/api/courses/" + course.getId())
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Course"))
                .andExpect(jsonPath("$.courseCode").value("TST-101"));
    }

    @Test
    void shouldReturn404ForNonExistentCourse() throws Exception {
        mockMvc.perform(get("/api/courses/999999")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course not found"));
    }
}
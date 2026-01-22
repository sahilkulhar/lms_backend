-- V1__Initial_Schema.sql
-- Initial database schema for LMS

-- Users table
CREATE TABLE IF NOT EXISTS users (
                                     id BIGSERIAL PRIMARY KEY,
                                     first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

-- Courses table
CREATE TABLE IF NOT EXISTS courses (
                                       id BIGSERIAL PRIMARY KEY,
                                       title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    course_code VARCHAR(255) UNIQUE NOT NULL,
    instructor_id BIGINT NOT NULL,
    credits INTEGER,
    capacity INTEGER,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_course_instructor FOREIGN KEY (instructor_id) REFERENCES users(id)
    );

-- Enrollments table
CREATE TABLE IF NOT EXISTS enrollments (
                                           id BIGSERIAL PRIMARY KEY,
                                           student_id BIGINT NOT NULL,
                                           course_id BIGINT NOT NULL,
                                           status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    progress DOUBLE PRECISION DEFAULT 0.0,
    enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES courses(id),
    CONSTRAINT uk_student_course UNIQUE (student_id, course_id)
    );

-- Modules table
CREATE TABLE IF NOT EXISTS modules (
                                       id BIGSERIAL PRIMARY KEY,
                                       title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    course_id BIGINT NOT NULL,
    order_index INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_module_course FOREIGN KEY (course_id) REFERENCES courses(id)
    );

-- Lessons table
CREATE TABLE IF NOT EXISTS lessons (
                                       id BIGSERIAL PRIMARY KEY,
                                       title VARCHAR(255) NOT NULL,
    content TEXT,
    module_id BIGINT NOT NULL,
    order_index INTEGER NOT NULL,
    type VARCHAR(50),
    video_url VARCHAR(500),
    resource_url VARCHAR(500),
    duration_minutes INTEGER,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_lesson_module FOREIGN KEY (module_id) REFERENCES modules(id)
    );

-- Assignments table
CREATE TABLE IF NOT EXISTS assignments (
                                           id BIGSERIAL PRIMARY KEY,
                                           title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    module_id BIGINT NOT NULL,
    due_date TIMESTAMP,
    max_score INTEGER DEFAULT 100,
    type VARCHAR(50),
    attachment_url VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assignment_module FOREIGN KEY (module_id) REFERENCES modules(id)
    );

-- Submissions table
CREATE TABLE IF NOT EXISTS submissions (
                                           id BIGSERIAL PRIMARY KEY,
                                           assignment_id BIGINT NOT NULL,
                                           student_id BIGINT NOT NULL,
                                           content TEXT,
                                           attachment_url VARCHAR(500),
    status VARCHAR(50) NOT NULL DEFAULT 'SUBMITTED',
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_submission_assignment FOREIGN KEY (assignment_id) REFERENCES assignments(id),
    CONSTRAINT fk_submission_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT uk_student_assignment UNIQUE (student_id, assignment_id)
    );

-- Grades table
CREATE TABLE IF NOT EXISTS grades (
                                      id BIGSERIAL PRIMARY KEY,
                                      submission_id BIGINT NOT NULL,
                                      graded_by BIGINT NOT NULL,
                                      score DOUBLE PRECISION NOT NULL,
                                      feedback VARCHAR(1000),
    graded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_grade_submission FOREIGN KEY (submission_id) REFERENCES submissions(id),
    CONSTRAINT fk_grade_grader FOREIGN KEY (graded_by) REFERENCES users(id)
    );

-- Quizzes table
CREATE TABLE IF NOT EXISTS quizzes (
                                       id BIGSERIAL PRIMARY KEY,
                                       title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    module_id BIGINT NOT NULL,
    time_limit INTEGER,
    total_marks INTEGER,
    passing_marks INTEGER,
    randomize_questions BOOLEAN DEFAULT FALSE,
    max_attempts INTEGER DEFAULT 1,
    available_from TIMESTAMP,
    available_until TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_quiz_module FOREIGN KEY (module_id) REFERENCES modules(id)
    );

-- Questions table
CREATE TABLE IF NOT EXISTS questions (
                                         id BIGSERIAL PRIMARY KEY,
                                         quiz_id BIGINT NOT NULL,
                                         question_text VARCHAR(2000) NOT NULL,
    type VARCHAR(50) NOT NULL,
    marks INTEGER,
    options VARCHAR(5000),
    correct_answer VARCHAR(2000),
    explanation VARCHAR(1000),
    CONSTRAINT fk_question_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(id)
    );

-- Quiz Attempts table
CREATE TABLE IF NOT EXISTS quiz_attempts (
                                             id BIGSERIAL PRIMARY KEY,
                                             quiz_id BIGINT NOT NULL,
                                             student_id BIGINT NOT NULL,
                                             attempt_number INTEGER,
                                             status VARCHAR(50) NOT NULL DEFAULT 'IN_PROGRESS',
    score INTEGER,
    percentage DOUBLE PRECISION,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP,
    CONSTRAINT fk_attempt_quiz FOREIGN KEY (quiz_id) REFERENCES quizzes(id),
    CONSTRAINT fk_attempt_student FOREIGN KEY (student_id) REFERENCES users(id)
    );

-- Answers table
CREATE TABLE IF NOT EXISTS answers (
                                       id BIGSERIAL PRIMARY KEY,
                                       quiz_attempt_id BIGINT NOT NULL,
                                       question_id BIGINT NOT NULL,
                                       answer_text VARCHAR(5000),
    is_correct BOOLEAN,
    marks_awarded INTEGER,
    answered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_answer_attempt FOREIGN KEY (quiz_attempt_id) REFERENCES quiz_attempts(id),
    CONSTRAINT fk_answer_question FOREIGN KEY (question_id) REFERENCES questions(id)
    );

-- Notifications table
CREATE TABLE IF NOT EXISTS notifications (
                                             id BIGSERIAL PRIMARY KEY,
                                             user_id BIGINT NOT NULL,
                                             title VARCHAR(255) NOT NULL,
    message VARCHAR(1000),
    type VARCHAR(50) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    related_entity_type VARCHAR(50),
    related_entity_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id)
    );

-- Progress table
CREATE TABLE IF NOT EXISTS progress (
                                        id BIGSERIAL PRIMARY KEY,
                                        student_id BIGINT NOT NULL,
                                        lesson_id BIGINT NOT NULL,
                                        completed BOOLEAN NOT NULL DEFAULT FALSE,
                                        watch_time_seconds INTEGER,
                                        completion_percentage DOUBLE PRECISION DEFAULT 0.0,
                                        started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        completed_at TIMESTAMP,
                                        last_accessed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                        CONSTRAINT fk_progress_student FOREIGN KEY (student_id) REFERENCES users(id),
    CONSTRAINT fk_progress_lesson FOREIGN KEY (lesson_id) REFERENCES lessons(id),
    CONSTRAINT uk_student_lesson UNIQUE (student_id, lesson_id)
    );

-- File Uploads table
CREATE TABLE IF NOT EXISTS file_uploads (
                                            id BIGSERIAL PRIMARY KEY,
                                            file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100) NOT NULL,
    file_size BIGINT,
    file_path VARCHAR(500) NOT NULL,
    uploaded_by BIGINT NOT NULL,
    category VARCHAR(50) NOT NULL,
    related_entity_id BIGINT,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_file_uploader FOREIGN KEY (uploaded_by) REFERENCES users(id)
    );

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_courses_instructor ON courses(instructor_id);
CREATE INDEX IF NOT EXISTS idx_enrollments_student ON enrollments(student_id);
CREATE INDEX IF NOT EXISTS idx_enrollments_course ON enrollments(course_id);
CREATE INDEX IF NOT EXISTS idx_modules_course ON modules(course_id);
CREATE INDEX IF NOT EXISTS idx_lessons_module ON lessons(module_id);
CREATE INDEX IF NOT EXISTS idx_assignments_module ON assignments(module_id);
CREATE INDEX IF NOT EXISTS idx_submissions_assignment ON submissions(assignment_id);
CREATE INDEX IF NOT EXISTS idx_submissions_student ON submissions(student_id);
CREATE INDEX IF NOT EXISTS idx_grades_submission ON grades(submission_id);
CREATE INDEX IF NOT EXISTS idx_quizzes_module ON quizzes(module_id);
CREATE INDEX IF NOT EXISTS idx_questions_quiz ON questions(quiz_id);
CREATE INDEX IF NOT EXISTS idx_quiz_attempts_quiz ON quiz_attempts(quiz_id);
CREATE INDEX IF NOT EXISTS idx_quiz_attempts_student ON quiz_attempts(student_id);
CREATE INDEX IF NOT EXISTS idx_answers_attempt ON answers(quiz_attempt_id);
CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_progress_student ON progress(student_id);
CREATE INDEX IF NOT EXISTS idx_progress_lesson ON progress(lesson_id);
CREATE INDEX IF NOT EXISTS idx_files_uploader ON file_uploads(uploaded_by);
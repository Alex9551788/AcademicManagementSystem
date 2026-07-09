CREATE DATABASE IF NOT EXISTS academic_management
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;
USE academic_management;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS course_teachers;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS teachers;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS classes;
DROP TABLE IF EXISTS departments;
DROP TABLE IF EXISTS majors;
DROP TABLE IF EXISTS colleges;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE colleges (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL UNIQUE,
    dean VARCHAR(50),
    phone VARCHAR(30)
) ENGINE=InnoDB;

CREATE TABLE majors (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id BIGINT NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    duration_years INT NOT NULL DEFAULT 4,
    CONSTRAINT fk_major_college FOREIGN KEY (college_id) REFERENCES colleges(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY uk_major_college_name (college_id, name)
) ENGINE=InnoDB;

CREATE TABLE departments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    college_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    office VARCHAR(50),
    CONSTRAINT fk_department_college FOREIGN KEY (college_id) REFERENCES colleges(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY uk_department_college_name (college_id, name)
) ENGINE=InnoDB;

CREATE TABLE classes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    major_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL UNIQUE,
    entry_year INT NOT NULL,
    CONSTRAINT fk_class_major FOREIGN KEY (major_id) REFERENCES majors(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE teachers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    teacher_no VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    department_id BIGINT NOT NULL,
    title VARCHAR(30),
    phone VARCHAR(30),
    CONSTRAINT fk_teacher_department FOREIGN KEY (department_id) REFERENCES departments(id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_no VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    major_id BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    advisor_id BIGINT,
    phone VARCHAR(30),
    CONSTRAINT fk_student_major FOREIGN KEY (major_id) REFERENCES majors(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_student_class FOREIGN KEY (class_id) REFERENCES classes(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_student_advisor FOREIGN KEY (advisor_id) REFERENCES teachers(id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_no VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    credits DECIMAL(4,1) NOT NULL,
    hours INT NOT NULL,
    course_type VARCHAR(30)
) ENGINE=InnoDB;

CREATE TABLE course_teachers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    teacher_id BIGINT NOT NULL,
    semester VARCHAR(30) NOT NULL,
    schedule_time VARCHAR(100) NOT NULL,
    classroom VARCHAR(50),
    CONSTRAINT fk_ct_course FOREIGN KEY (course_id) REFERENCES courses(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_ct_teacher FOREIGN KEY (teacher_id) REFERENCES teachers(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY uk_course_teacher_semester (course_id, teacher_id, semester)
) ENGINE=InnoDB;

CREATE TABLE enrollments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    semester VARCHAR(30) NOT NULL,
    score DECIMAL(5,2),
    CONSTRAINT chk_score CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES students(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES courses(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    UNIQUE KEY uk_student_course_semester (student_id, course_id, semester)
) ENGINE=InnoDB;

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    role ENUM('ADMIN','ACADEMIC','TEACHER','VIEWER') NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

-- 初始用户：admin / admin123
INSERT INTO users(username, password_hash, display_name, role, enabled)
VALUES ('admin', SHA2('admin123', 256), '系统管理员', 'ADMIN', 1),
       ('academic', SHA2('academic123', 256), '教务员', 'ACADEMIC', 1),
       ('teacher', SHA2('teacher123', 256), '教师用户', 'TEACHER', 1),
       ('viewer', SHA2('viewer123', 256), '访客', 'VIEWER', 1);

INSERT INTO colleges(code, name, dean, phone) VALUES
('CS', '计算机学院', '王明', '010-80000001'),
('EE', '电子信息学院', '李华', '010-80000002');

INSERT INTO majors(college_id, code, name, duration_years) VALUES
(1, 'SE', '软件工程', 4),
(1, 'CS', '计算机科学与技术', 4),
(2, 'CE', '通信工程', 4);

INSERT INTO departments(college_id, name, office) VALUES
(1, '软件工程教研室', '信息楼301'),
(1, '计算机基础教研室', '信息楼305'),
(2, '通信工程教研室', '电子楼208');

INSERT INTO classes(major_id, name, entry_year) VALUES
(1, '软件工程2025-1班', 2025),
(1, '软件工程2025-2班', 2025),
(2, '计算机科学2025-1班', 2025);

INSERT INTO teachers(teacher_no, name, gender, department_id, title, phone) VALUES
('T001', '张老师', '男', 1, '副教授', '13800000001'),
('T002', '刘老师', '女', 2, '讲师', '13800000002'),
('T003', '陈老师', '男', 1, '教授', '13800000003');

INSERT INTO students(student_no, name, gender, major_id, class_id, advisor_id, phone) VALUES
('20250001', '王瑞宁', '男', 1, 1, 1, '13900000001'),
('20250002', '赵晓雨', '女', 1, 1, 1, '13900000002'),
('20250003', '周一凡', '男', 1, 2, 3, '13900000003'),
('20250004', '孙小琪', '女', 2, 3, 2, '13900000004');

INSERT INTO courses(course_no, name, credits, hours, course_type) VALUES
('JAV101', 'Java程序设计', 4.0, 64, '专业必修'),
('DBS201', '数据库原理', 3.5, 56, '专业必修'),
('SWE301', '软件工程', 3.0, 48, '专业必修'),
('WEB210', 'Web应用开发', 3.0, 48, '专业选修');

INSERT INTO course_teachers(course_id, teacher_id, semester, schedule_time, classroom) VALUES
(1, 1, '2025-2026-2', '周一 1-2节、周三 3-4节', '信息楼402'),
(1, 3, '2025-2026-2', '周二 5-6节', '信息楼405'),
(2, 2, '2025-2026-2', '周四 1-2节', '信息楼302'),
(3, 3, '2025-2026-2', '周五 3-4节', '信息楼406');

INSERT INTO enrollments(student_id, course_id, semester, score) VALUES
(1, 1, '2025-2026-2', 92),
(1, 2, '2025-2026-2', 86),
(1, 3, '2025-2026-2', 89),
(2, 1, '2025-2026-2', 78),
(2, 2, '2025-2026-2', 84),
(3, 1, '2025-2026-2', 95),
(3, 3, '2025-2026-2', 88),
(4, 2, '2025-2026-2', 59);

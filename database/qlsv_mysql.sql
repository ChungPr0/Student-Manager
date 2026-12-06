-- ============================================================================
-- CSDL MẪU MYSQL (7 BẢNG): ỨNG DỤNG TRA CỨU & QUẢN LÝ SINH VIÊN (ANDROID JDBC)
-- Tương thích hoàn toàn với cả XAMPP (phpMyAdmin / MariaDB) và MySQL 8.0
-- Cách dùng: Mở phpMyAdmin hoặc MySQL Workbench -> Import file này và chạy!
-- ============================================================================

DROP DATABASE IF EXISTS qlsv_db;
CREATE DATABASE qlsv_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE qlsv_db;

-- ============================================================================
-- 1. BẢNG ADMINS (Tài khoản đăng nhập Admin trên App)
-- ============================================================================
CREATE TABLE admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 2. BẢNG FACULTIES (Khoa đào tạo)
-- ============================================================================
CREATE TABLE faculties (
    id INT AUTO_INCREMENT PRIMARY KEY,
    faculty_code VARCHAR(20) NOT NULL UNIQUE,
    faculty_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 3. BẢNG SCHOOL_CLASSES (Lớp hành chính)
-- ============================================================================
CREATE TABLE school_classes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    class_code VARCHAR(30) NOT NULL UNIQUE,
    class_name VARCHAR(120) NOT NULL,
    course_year VARCHAR(20) NOT NULL,
    homeroom_teacher VARCHAR(100) NULL,
    faculty_id INT NOT NULL,
    CONSTRAINT fk_class_faculty FOREIGN KEY (faculty_id)
        REFERENCES faculties (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 4. BẢNG STUDENTS (Thông tin Sinh viên)
-- ============================================================================
CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    gender VARCHAR(10) NOT NULL DEFAULT 'Nam',
    dob DATE NOT NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(100) NULL,
    address VARCHAR(200) NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Đang học',
    class_id INT NOT NULL,
    CONSTRAINT fk_student_class FOREIGN KEY (class_id)
        REFERENCES school_classes (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_student_name ON students(full_name);

-- ============================================================================
-- 5. BẢNG SEMESTERS (Học kỳ)
-- ============================================================================
CREATE TABLE semesters (
    id INT AUTO_INCREMENT PRIMARY KEY,
    semester_code VARCHAR(20) NOT NULL UNIQUE,
    semester_name VARCHAR(50) NOT NULL,
    academic_year VARCHAR(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 6. BẢNG SUBJECTS (Môn học / Học phần)
-- ============================================================================
CREATE TABLE subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    subject_code VARCHAR(20) NOT NULL UNIQUE,
    subject_name VARCHAR(150) NOT NULL,
    credits INT NOT NULL,
    faculty_id INT NOT NULL,
    CONSTRAINT fk_subject_faculty FOREIGN KEY (faculty_id)
        REFERENCES faculties (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- 7. BẢNG GRADES (Điểm thi sinh viên)
-- Công thức: total_score = ROUND(attendance_score*0.1 + midterm_score*0.3 + final_score*0.6, 1)
-- ============================================================================
CREATE TABLE grades (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    semester_id INT NOT NULL,
    attendance_score FLOAT NOT NULL DEFAULT 0,
    midterm_score FLOAT NOT NULL DEFAULT 0,
    final_score FLOAT NOT NULL DEFAULT 0,
    total_score FLOAT NOT NULL DEFAULT 0,
    letter_grade VARCHAR(5) NOT NULL,
    pass_status VARCHAR(20) NOT NULL,
    CONSTRAINT uk_student_subject_semester UNIQUE (student_id, subject_id, semester_id),
    CONSTRAINT fk_grade_student FOREIGN KEY (student_id)
        REFERENCES students (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_grade_subject FOREIGN KEY (subject_id)
        REFERENCES subjects (id) ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_grade_semester FOREIGN KEY (semester_id)
        REFERENCES semesters (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- DỮ LIỆU MẪU (SEED DATA) ĐỂ TEST APP & DEMO BÁO CÁO
-- ============================================================================

-- 1. Tài khoản Admin (Đăng nhập trên App: admin / 123456)
INSERT INTO admins (username, password, full_name, role) VALUES
('admin', '123456', 'Quản trị viên Hệ thống', 'ADMIN'),
('giaovu', '123456', 'Nguyễn Thị Minh Thư', 'STAFF');

-- 2. Khoa đào tạo (3 Khoa)
INSERT INTO faculties (id, faculty_code, faculty_name, phone) VALUES
(1, 'CNTT', 'Khoa Công nghệ Thông tin', '02438691111'),
(2, 'ATTT', 'Khoa An toàn Thông tin', '02438692222'),
(3, 'KT',   'Khoa Kinh tế & Quản trị', '02438693333');

-- 3. Lớp hành chính (4 Lớp)
INSERT INTO school_classes (id, class_code, class_name, course_year, homeroom_teacher, faculty_id) VALUES
(1, 'CNTT01-K23', 'Công nghệ thông tin 01 - K23', '2023-2027', 'TS. Trần Quốc Tuấn', 1),
(2, 'CNTT02-K23', 'Công nghệ thông tin 02 - K23', '2023-2027', 'ThS. Lê Hoàng Nam', 1),
(3, 'ATTT01-K23', 'An toàn thông tin 01 - K23', '2023-2027', 'TS. Phạm Văn Hùng', 2),
(4, 'QTKD01-K24', 'Quản trị kinh doanh 01 - K24', '2024-2028', 'ThS. Đỗ Thu Hà', 3);

-- 4. Sinh viên mẫu (8 Sinh viên)
INSERT INTO students (id, student_code, full_name, gender, dob, phone, email, address, status, class_id) VALUES
(1, 'SV23001', 'Nguyễn Văn An',      'Nam', '2005-03-15', '0912345001', 'annv@sv.edu.vn',   'Cầu Giấy, Hà Nội',    'Đang học', 1),
(2, 'SV23002', 'Trần Thị Bích Ngọc', 'Nữ',  '2005-07-22', '0912345002', 'ngocttb@sv.edu.vn','TP. Nam Định',        'Đang học', 1),
(3, 'SV23003', 'Lê Minh Khôi',       'Nam', '2005-11-08', '0912345003', 'khoilm@sv.edu.vn', 'Đông Hưng, Thái Bình','Đang học', 1),
(4, 'SV23004', 'Phạm Hoàng Yến',     'Nữ',  '2005-01-30', '0912345004', 'yenph@sv.edu.vn',  'TP. Vinh, Nghệ An',   'Đang học', 2),
(5, 'SV23005', 'Vũ Đức Trọng',       'Nam', '2005-05-19', '0912345005', 'trongvd@sv.edu.vn','Hồng Bàng, Hải Phòng','Bảo lưu',  2),
(6, 'SV23006', 'Đặng Thảo Vy',       'Nữ',  '2005-09-12', '0912345006', 'vydt@sv.edu.vn',   'Thanh Khê, Đà Nẵng',  'Đang học', 3),
(7, 'SV24001', 'Hoàng Gia Bảo',      'Nam', '2006-04-04', '0912345007', 'baohg@sv.edu.vn',  'Hạ Long, Quảng Ninh', 'Đang học', 4),
(8, 'SV24002', 'Bùi Khánh Linh',     'Nữ',  '2006-12-25', '0912345008', 'linhbk@sv.edu.vn', 'TP. Bắc Ninh',        'Đang học', 4);

-- 5. Học kỳ (3 Học kỳ)
INSERT INTO semesters (id, semester_code, semester_name, academic_year) VALUES
(1, '2025_HK1', 'Học kỳ 1', '2025-2026'),
(2, '2025_HK2', 'Học kỳ 2', '2025-2026'),
(3, '2026_HK1', 'Học kỳ 1', '2026-2027');

-- 6. Môn học (6 Môn)
INSERT INTO subjects (id, subject_code, subject_name, credits, faculty_id) VALUES
(1, 'IT1010', 'Nhập môn Lập trình', 3, 1),
(2, 'IT2020', 'Cấu trúc dữ liệu và Giải thuật', 4, 1),
(3, 'IT2050', 'Cơ sở dữ liệu', 3, 1),
(4, 'IT4060', 'Lập trình Ứng dụng Di động', 3, 1),
(5, 'SEC301', 'Nhập môn An toàn thông tin', 3, 2),
(6, 'ECO101', 'Kinh tế vi mô', 3, 3);

-- 7. Điểm thi mẫu (Đa dạng điểm A, B, C, D, F để test giao diện tra cứu)
INSERT INTO grades (student_id, subject_id, semester_id, attendance_score, midterm_score, final_score, total_score, letter_grade, pass_status) VALUES
-- SV23001 (Nguyễn Văn An - Học lực Giỏi)
(1, 1, 1, 10.0, 8.5, 9.0, 9.0, 'A', 'Đạt'),
(1, 2, 1,  9.0, 8.0, 8.5, 8.4, 'B', 'Đạt'),
(1, 3, 2,  9.5, 8.5, 8.0, 8.3, 'B', 'Đạt'),
(1, 4, 3, 10.0, 9.0, 9.5, 9.4, 'A', 'Đạt'),

-- SV23002 (Trần Thị Bích Ngọc - Học lực Khá)
(2, 1, 1, 9.0, 7.5, 7.0, 7.4, 'B', 'Đạt'),
(2, 3, 2, 8.5, 7.0, 6.5, 6.9, 'C', 'Đạt'),
(2, 4, 3, 9.0, 8.0, 8.0, 8.1, 'B', 'Đạt'),

-- SV23003 (Lê Minh Khôi - Có môn F Học lại để test cảnh báo đỏ)
(3, 1, 1, 8.0, 6.0, 5.5, 5.9, 'C', 'Đạt'),
(3, 2, 1, 6.0, 4.0, 3.0, 3.6, 'F', 'Học lại'),
(3, 3, 2, 7.0, 5.0, 4.5, 4.9, 'D', 'Đạt'),

-- SV23006 (Đặng Thảo Vy - Khoa ATTT)
(6, 5, 2, 9.5, 8.5, 9.0, 8.9, 'A', 'Đạt'),

-- SV24001 (Hoàng Gia Bảo - Khoa Kinh tế)
(7, 6, 3, 9.0, 7.5, 8.0, 8.0, 'B', 'Đạt');

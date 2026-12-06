# THIẾT KẾ CSDL MYSQL (7 BẢNG CHUẨN ĐỒ ÁN)
**Tên Database:** `qlsv_db`  
**Bảng mã:** `utf8mb4_unicode_ci` (Hiển thị và tìm kiếm tiếng Việt có dấu)  
**File Script thực thi:** [qlsv_mysql.sql](file:///d:/Workspace/Other/didong/database/qlsv_mysql.sql)

---

## 1. Sơ đồ Quan hệ Thực thể (ERD - 7 Bảng)

Thiết kế gồm **7 bảng** có đầy đủ khóa chính (`PK`), khóa ngoại (`FK`) và ràng buộc duy nhất (`UK`), vừa đủ điểm thiết kế CSDL cho Bài tập lớn Đại học, vừa rất dễ viết câu lệnh `SELECT ... JOIN` trong Java DAO:

```mermaid
erDiagram
    FACULTIES ||--o{ SCHOOL_CLASSES : "có nhiều lớp"
    FACULTIES ||--o{ SUBJECTS : "quản lý môn"
    SCHOOL_CLASSES ||--o{ STUDENTS : "gồm các SV"
    STUDENTS ||--o{ GRADES : "có bảng điểm"
    SUBJECTS ||--o{ GRADES : "thuộc môn học"
    SEMESTERS ||--o{ GRADES : "trong học kỳ"

    ADMINS {
        int id PK
        varchar username UK "Tên đăng nhập"
        varchar password "Mật khẩu"
        varchar full_name "Họ tên Admin"
        varchar role "ADMIN / STAFF"
    }

    FACULTIES {
        int id PK
        varchar faculty_code UK "Mã khoa (CNTT, KT...)"
        varchar faculty_name "Tên khoa"
        varchar phone "Điện thoại văn phòng"
    }

    SCHOOL_CLASSES {
        int id PK
        varchar class_code UK "Mã lớp (CNTT01-K23)"
        varchar class_name "Tên lớp"
        varchar course_year "Niên khóa (2023-2027)"
        varchar homeroom_teacher "Cố vấn học tập"
        int faculty_id FK
    }

    STUDENTS {
        int id PK
        varchar student_code UK "Mã SV tra cứu (SV23001)"
        varchar full_name "Họ và tên"
        varchar gender "Nam / Nữ"
        date dob "Ngày sinh"
        varchar phone "Số điện thoại"
        varchar email "Email"
        varchar address "Quê quán"
        varchar status "Đang học / Bảo lưu / Tốt nghiệp"
        int class_id FK
    }

    SEMESTERS {
        int id PK
        varchar semester_code UK "Mã HK (2025_HK1)"
        varchar semester_name "Học kỳ 1"
        varchar academic_year "2025-2026"
    }

    SUBJECTS {
        int id PK
        varchar subject_code UK "Mã môn (IT4060)"
        varchar subject_name "Tên môn học"
        int credits "Số tín chỉ"
        int faculty_id FK
    }

    GRADES {
        int id PK
        int student_id FK
        int subject_id FK
        int semester_id FK
        float attendance_score "Chuyên cần (10%)"
        float midterm_score "Giữa kỳ (30%)"
        float final_score "Cuối kỳ (60%)"
        float total_score "Tổng kết hệ 10"
        varchar letter_grade "A, B, C, D, F"
        varchar pass_status "Đạt / Học lại"
    }
```

---

## 2. Mô tả Chi tiết 7 Bảng

1. **`admins` (Tài khoản Quản trị):** Lưu tài khoản đăng nhập vào phân hệ Admin trên App (`admin / 123456`).
2. **`faculties` (Khoa đào tạo):** Lưu danh mục các Khoa trong trường (VD: Công nghệ thông tin, An toàn thông tin, Kinh tế).
3. **`school_classes` (Lớp hành chính):** Mỗi lớp thuộc 1 Khoa (`faculty_id`), lưu niên khóa và tên giảng viên cố vấn. *(Đặt tên `school_classes` để không trùng từ khóa `class` trong Java).*
4. **`students` (Sinh viên):** Bảng trung tâm lưu hồ sơ sinh viên, thuộc 1 Lớp (`class_id`), có cột `student_code` (`UNIQUE`) dùng để tìm kiếm và tra cứu điểm.
5. **`semesters` (Học kỳ):** Lưu danh mục các học kỳ theo năm học để lọc bảng điểm.
6. **`subjects` (Môn học / Học phần):** Lưu mã môn, tên môn, số tín chỉ và Khoa phụ trách (`faculty_id`).
7. **`grades` (Điểm thi):** Bảng trung tâm nối 3 khóa ngoại (`student_id`, `subject_id`, `semester_id`), có ràng buộc `UNIQUE(student_id, subject_id, semester_id)` để không nhập trùng môn trong cùng 1 học kỳ.

---

## 3. Các câu SQL mẫu dùng trực tiếp trong Java DAO

### 3.1. Tìm kiếm Sinh viên kèm Tên Lớp & Tên Khoa (`StudentDao.java`)
```sql
SELECT s.*, c.class_code, c.class_name, c.homeroom_teacher, f.faculty_name
FROM students s
JOIN school_classes c ON s.class_id = c.id
JOIN faculties f ON c.faculty_id = f.id
WHERE (s.student_code LIKE ? OR s.full_name LIKE ?)
  AND (? = 0 OR c.faculty_id = ?)
  AND (? = 0 OR s.class_id = ?)
ORDER BY s.student_code ASC;
```

### 3.2. Tra cứu Điểm thi theo Mã SV (`GradeDao.java`)
```sql
SELECT g.*, st.student_code, st.full_name, sub.subject_code, sub.subject_name, sub.credits,
       sem.semester_name, sem.academic_year
FROM grades g
JOIN students st ON g.student_id = st.id
JOIN subjects sub ON g.subject_id = sub.id
JOIN semesters sem ON g.semester_id = sem.id
WHERE st.student_code = ?
  AND (? = 0 OR g.semester_id = ?)
ORDER BY sem.id DESC, sub.subject_code ASC;
```

---

## 4. Cấu hình User MySQL để Máy ảo Android kết nối không bị chặn

Mặc định tài khoản `root` của MySQL có thể chặn kết nối từ bên ngoài hoặc dùng chuẩn mã hóa mới trên MySQL 8.0 khiến JDBC `5.1.49` báo lỗi. Để cả 3 thành viên kết nối mượt ngay lần đầu, mở tab **SQL** trong phpMyAdmin (XAMPP) hoặc MySQL Workbench chạy 3 dòng sau:

- **Nếu dùng XAMPP (MariaDB):**
  ```sql
  CREATE USER IF NOT EXISTS 'app_qlsv'@'%' IDENTIFIED BY '123456';
  GRANT ALL PRIVILEGES ON qlsv_db.* TO 'app_qlsv'@'%';
  FLUSH PRIVILEGES;
  ```
- **Nếu dùng MySQL Server 8.0 độc lập:**
  ```sql
  CREATE USER IF NOT EXISTS 'app_qlsv'@'%' IDENTIFIED WITH mysql_native_password BY '123456';
  GRANT ALL PRIVILEGES ON qlsv_db.* TO 'app_qlsv'@'%';
  FLUSH PRIVILEGES;
  ```
Sau đó trong `MySqlHelper.java` dùng thống nhất `USER = "app_qlsv"` và `PASS = "123456"`.

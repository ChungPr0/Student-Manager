# THIẾT KẾ CSDL MYSQL (7 BẢNG CHUẨN ĐỒ ÁN)
**Tên Database:** `qlsv_db`  
**Bảng mã:** `utf8mb4_unicode_ci` (Hiển thị và tìm kiếm tiếng Việt có dấu)  
**File Script thực thi:** [qlsv_mysql.sql](../database/qlsv_mysql.sql)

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

## 4. Hướng dẫn Import CSDL & Cấu hình User MySQL (Bắt buộc cho cả 3 thành viên)

> **Lưu ý:** File [qlsv_mysql.sql](../database/qlsv_mysql.sql) viết theo cú pháp **MySQL** (chạy bằng **MySQL Workbench** hoặc **XAMPP / phpMyAdmin**, **không** chạy trên SQL Server / SSMS).

### 4.1. Import file `qlsv_mysql.sql` (MySQL Workbench)
1. Mở **MySQL Workbench** → kết nối vào Local instance (`127.0.0.1`, cổng `3306`, user `root`).
2. Chọn **File → Open SQL Script...** → chọn `database/qlsv_mysql.sql`.
3. Nhấn **`Ctrl + Shift + Enter`** (hoặc bấm biểu tượng tia sét ⚡ **không có chữ I**) để chạy toàn bộ script.
4. Sang tab **Schemas** bên trái → bấm **Refresh** kiểm tra đã có `qlsv_db` với đủ **7 bảng**.

### 4.2. Tạo User `app_qlsv` để Máy ảo Android kết nối không bị chặn

Mặc định tài khoản `root` chỉ cho phép kết nối từ `localhost` và dùng chuẩn mã hóa mới trên MySQL 8.x khiến JDBC `5.1.49` báo lỗi. Mở tab SQL mới (`Ctrl + T`), bôi đen toàn bộ 3 dòng tương ứng và nhấn **`Ctrl + Shift + Enter`**:

- **Nếu dùng XAMPP (MariaDB):**
  ```sql
  CREATE USER IF NOT EXISTS 'app_qlsv'@'%' IDENTIFIED BY '123456';
  GRANT ALL PRIVILEGES ON qlsv_db.* TO 'app_qlsv'@'%';
  FLUSH PRIVILEGES;
  ```
- **Nếu dùng MySQL Server 8.0:**
  ```sql
  CREATE USER IF NOT EXISTS 'app_qlsv'@'%' IDENTIFIED WITH mysql_native_password BY '123456';
  GRANT ALL PRIVILEGES ON qlsv_db.* TO 'app_qlsv'@'%';
  FLUSH PRIVILEGES;
  ```
- **Nếu dùng MySQL Server 8.4** *(bắt buộc bật `mysql_native_password` trước vì mặc định bị tắt)*:
  1. Mở **PowerShell (Run as Administrator)** và chạy 2 lệnh sau để bật plugin và khởi động lại MySQL:
     ```powershell
     Set-Content -Path "C:\Program Files\MySQL\MySQL Server 8.4\my.ini" -Value "[mysqld]`r`nmysql_native_password=ON" -Encoding Ascii
     Restart-Service MySQL
     ```
  2. Quay lại **MySQL Workbench** (mở lại kết nối nếu bị ngắt) rồi chạy 3 dòng tạo user giống bản MySQL 8.0 ở trên.

Sau đó cả nhóm dùng thống nhất cấu hình sẵn trong `MySqlHelper.java` (`10.0.2.2:3306`, `USER = "app_qlsv"`, `PASS = "123456"`). Nếu chạy trên điện thoại thật thì tạm đổi `10.0.2.2` sang IP Wi-Fi của máy tính.

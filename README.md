# BÀI TẬP LỚN ANDROID: TRA CỨU & QUẢN LÝ SINH VIÊN (JAVA + MYSQL JDBC)

> **Thời gian thực hiện:** 2 tuần | **Nhóm:** 3 sinh viên  
> **Công nghệ:** 100% code trong **Android Studio (Java)** kết nối thẳng tới **MySQL (7 bảng)** qua thư viện **`mysql-connector-java:5.1.49`** — Không cần viết Web/Backend API riêng.

---

## 1. Tóm tắt Chức năng (Trong 1 App Android duy nhất)

- **Phần Client (Không cần đăng nhập):**
  - Tìm kiếm sinh viên theo Mã SV hoặc Họ tên, lọc theo Khoa & Lớp, xem chi tiết hồ sơ.
  - Tra cứu bảng điểm theo **Mã sinh viên** (`VD: SV23001`), lọc theo Học kỳ, tự động tính **Tổng tín chỉ đạt, GPA hệ 10, Điểm chữ (`A-F`)** và báo **Đạt / Học lại**.
- **Phần Admin (Đăng nhập `admin` / `123456`):**
  - Xem thống kê tổng quan (Số Khoa, Lớp, Sinh viên, Môn học).
  - Thêm, Sửa, Xóa thông tin Sinh viên.
  - Thêm, Sửa, Xóa Điểm thi của sinh viên + Thêm nhanh Lớp / Môn học.

---

## 2. Danh mục Tài liệu Đặc tả & CSDL Mẫu

1. [01-phan-tich-yeu-cau-va-kien-truc.md](docs/01-phan-tich-yeu-cau-va-kien-truc.md) — Yêu cầu chức năng, công thức tính điểm, hướng dẫn cấu hình JDBC `5.1.49` (`10.0.2.2:3306`) và `ExecutorService` trên Android Studio.
2. [02-thiet-ke-csdl-mysql.md](docs/02-thiet-ke-csdl-mysql.md) — Sơ đồ ERD **7 bảng MySQL** (`admins`, `faculties`, `school_classes`, `students`, `semesters`, `subjects`, `grades`), câu lệnh `JOIN` mẫu và lệnh cấp quyền User MySQL cho máy ảo Android.
3. [qlsv_mysql.sql](database/qlsv_mysql.sql) — File SQL mẫu tạo Database `qlsv_db` (`utf8mb4`) kèm dữ liệu tiếng Việt đầy đủ (3 Khoa, 4 Lớp, 8 Sinh viên, 3 Học kỳ, 6 Môn học, 12 đầu điểm).
4. [03-man-hinh-va-ke-hoach-2-tuan.md](docs/03-man-hinh-va-ke-hoach-2-tuan.md) — Sơ đồ 7 màn hình cơ bản, phân công chi tiết cho **3 thành viên không đụng file nhau** và lộ trình **4 Phase trong 14 ngày**.

---

## 3. Phân công Nhanh cho 3 Thành viên

- **Thành viên 1 (Nhóm trưởng):** Tạo khung Project + Kết nối `MySqlHelper.java` + Các bảng danh mục (`admins`, `faculties`, `school_classes`, `semesters`, `subjects`) + Màn hình Login & Dashboard Admin.
- **Thành viên 2:** Phụ trách bảng `students` — Tìm kiếm, lọc, xem chi tiết Sinh viên (Client) + Thêm/Sửa/Xóa Sinh viên (Admin).
- **Thành viên 3:** Phụ trách bảng `grades` — Tra cứu bảng điểm theo Mã SV, tính GPA (Client) + Thêm/Sửa/Xóa Điểm thi (Admin).

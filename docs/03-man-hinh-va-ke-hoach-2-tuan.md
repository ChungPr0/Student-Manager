# LUỒNG MÀN HÌNH & KẾ HOẠCH CODE TRONG 2 TUẦN (NHÓM 3 NGƯỜI)

---

## 1. Sơ đồ Luồng 7 Màn hình Cơ bản (`Activity`)

Tất cả viết trong Android Studio bằng `Activity`, `RecyclerView`, `Spinner` và `AlertDialog` (không cần `Fragment` phức tạp):

```mermaid
flowchart TD
    Main["1. MainActivity (Màn hình chính - Client)\n- Tìm kiếm SV theo Tên / Mã\n- Lọc Spinner theo Khoa & Lớp\n- Nút 'Tra cứu Điểm' & Nút 'Admin'"]

    Main -->|"Chọn 1 SV"| Detail["2. StudentDetailActivity\nHồ sơ chi tiết SV (Lớp, Khoa, Cố vấn, SĐT...)"]
    Detail -->|"Nút 'Xem bảng điểm'"| GradeLookup["3. GradeLookupActivity\nNhập Mã SV + Lọc Học kỳ\n-> Hiện GPA, Tín chỉ & Bảng điểm"]
    Main -->|"Nút 'Tra cứu Điểm'"| GradeLookup

    Main -->|"Nút 'Quản trị'"| Login["4. AdminLoginActivity\nĐăng nhập MySQL (admin / 123456)"]
    Login -->|"Thành công"| AdminHome["5. AdminDashboardActivity\nThống kê số Khoa, Lớp, SV, Môn\n+ Thêm nhanh Lớp / Môn học"]

    AdminHome --> ManageStu["6. ManageStudentActivity\nCRUD Sinh viên\n(Dialog Thêm/Sửa + Xác nhận Xóa)"]
    AdminHome --> ManageGrade["7. ManageGradeActivity\nCRUD Điểm thi (Lọc theo Mã SV/Học kỳ\n+ Dialog Nhập/Sửa điểm tự tính Tổng kết)"]
```

---

## 2. Phân công 3 Thành viên (Tách file rõ ràng, không xung đột Git)

| Thành viên | Mảng phụ trách (tương ứng 7 bảng MySQL) | Các file Java & Layout XML đảm nhận |
| :--- | :--- | :--- |
| **Thành viên 1**<br>*(Nhóm trưởng)* | **Kết nối JDBC + Bảng `admins`, `faculties`, `school_classes`, `semesters`, `subjects`** | - `MySqlHelper.java`<br>- `Admin.java`, `Faculty.java`, `SchoolClass.java`, `Semester.java`, `Subject.java`<br>- `AdminDao.java`, `CategoryDao.java` (lấy danh sách đổ vào `Spinner` cho cả nhóm dùng)<br>- `AdminLoginActivity`, `AdminDashboardActivity` (+ Dialog thêm Lớp / Môn học) |
| **Thành viên 2** | **Bảng `students` (Client Tìm kiếm + Admin CRUD Sinh viên)** | - `Student.java`, `StudentDao.java`, `StudentAdapter.java`<br>- `MainActivity` (`activity_main.xml`)<br>- `StudentDetailActivity` (`activity_student_detail.xml`)<br>- `ManageStudentActivity` (`activity_manage_student.xml` + `dialog_student.xml`) |
| **Thành viên 3** | **Bảng `grades` (Client Tra cứu Điểm + Admin CRUD Điểm thi)** | - `Grade.java`, `GradeDao.java`, `GradeAdapter.java`<br>- `GradeLookupActivity` (`activity_grade_lookup.xml`)<br>- `ManageGradeActivity` (`activity_manage_grade.xml` + `dialog_grade.xml`) |

---

## 3. Lộ trình 4 Phase Thực hiện trong 2 Tuần (14 Ngày)

### PHASE 1 (Ngày 1 - Ngày 3): Dựng CSDL MySQL, Kết nối JDBC & Tầng DAO
**Mục tiêu:** Cả 3 máy import xong `qlsv_db`, Android Studio kết nối thành công tới MySQL trên XAMPP/Workbench và in được danh sách sinh viên ra Logcat.
- **TV1:**
  - Tạo project Android Studio (Empty Views Activity, **Java**, Min SDK 24), thêm dependency `mysql:mysql-connector-java:5.1.49` và quyền `INTERNET`.
  - Chạy file [qlsv_mysql.sql](file:///d:/Workspace/Other/didong/database/qlsv_mysql.sql) và tạo user `app_qlsv` / `123456`.
  - Code `MySqlHelper.java`, 5 Model danh mục, `AdminDao` và `CategoryDao`.
- **TV2:** Code `Student.java` và `StudentDao.java` (tìm kiếm theo từ khóa, lọc theo Khoa/Lớp, thêm, sửa, xóa bằng `PreparedStatement`).
- **TV3:** Code `Grade.java` và `GradeDao.java` (lấy bảng điểm theo `student_code` & `semester_id`, tính GPA tích lũy, hàm quy đổi điểm chữ `A-F`, thêm, sửa, xóa điểm).
- **Chốt Phase 1:** Cả 3 pull code về máy mình, chạy hàm test kết nối MySQL thành công không lỗi đỏ.

---

### PHASE 2 (Ngày 4 - Ngày 7): Hoàn thiện Phần Client (Tra cứu)
**Mục tiêu:** Chạy mượt chức năng tìm kiếm thông tin sinh viên và tra cứu điểm thi theo mã.
- **TV1:** Code `AdminLoginActivity` và giao diện khung `AdminDashboardActivity` (hiển thị 4 ô thống kê `COUNT(*)` từ MySQL: số Khoa, số Lớp, số SV, số Môn).
- **TV2:**
  - Code `MainActivity`: ô nhập từ khóa tìm kiếm + 2 `Spinner` lọc theo Khoa & Lớp + `RecyclerView` hiển thị danh sách SV.
  - Code `StudentDetailActivity`: hiển thị đầy đủ thông tin cá nhân & lớp/khoa + nút *"Tra cứu điểm của SV này"*.
- **TV3:**
  - Code `GradeLookupActivity`: ô nhập Mã SV (`VD: SV23001`) + `Spinner` chọn Học kỳ + nút **Tra cứu**.
  - Hiển thị thẻ tổng kết (**Tổng tín chỉ đạt**, **GPA hệ 10**) và `RecyclerView` danh sách điểm môn học (tô xanh môn `Đạt`, tô đỏ môn `F - Học lại`).

---

### PHASE 3 (Ngày 8 - Ngày 11): Hoàn thiện Phần Admin (CRUD vào MySQL)
**Mục tiêu:** Admin thêm/sửa/xóa dữ liệu trên App -> Mở phpMyAdmin thấy dữ liệu trong MySQL cập nhật ngay lập tức.
- **TV1:** Hoàn thiện chức năng Xem & Thêm nhanh **Lớp học** và **Môn học** ngay từ `AdminDashboardActivity` bằng `AlertDialog`.
- **TV2:** Code `ManageStudentActivity`:
  - Nút `(+)` mở `dialog_student.xml` để thêm Sinh viên (chọn Lớp từ `Spinner`, chọn Ngày sinh bằng `DatePickerDialog`, kiểm tra không trùng `student_code`).
  - Nút Sửa và nút Xóa trên từng dòng Sinh viên (kèm hộp thoại xác nhận).
- **TV3:** Code `ManageGradeActivity`:
  - Bộ lọc điểm theo Mã SV / Học kỳ + Nút `(+)` mở `dialog_grade.xml` nhập điểm (chọn SV, chọn Học kỳ, chọn Môn học, nhập Chuyên cần / Giữa kỳ / Cuối kỳ -> tự tính Tổng kết & Điểm chữ lưu xuống MySQL).
  - Bắt lỗi nhập trùng môn trong cùng học kỳ và làm nút Sửa / Xóa điểm.

---

### PHASE 4 (Ngày 12 - Ngày 14): Kiểm thử Bắt lỗi & Viết Báo cáo
**Mục tiêu:** Chống văng App trong mọi tình huống thầy cô test thử và đóng gói nộp bài.
- **Checklist kiểm thử bắt buộc:**
  1. **Tắt thử MySQL trên XAMPP:** App phải bắt được `SQLException` và hiện `Toast` *"Không kết nối được CSDL MySQL!"* chứ không được văng App.
  2. **Kiểm tra dữ liệu nhập:** Không cho bỏ trống Mã SV/Họ tên; Điểm chuyên cần, giữa kỳ, cuối kỳ bắt buộc nằm trong khoảng `0.0 -> 10.0`.
  3. **Cập nhật giao diện tự động:** Gọi lại hàm load dữ liệu trong `onResume()` để khi Admin sửa xong quay ra màn hình ngoài danh sách tự làm mới ngay.
  4. **Đóng gói:** Xuất file `app-debug.apk` và chụp ảnh sơ đồ ERD 7 bảng + ảnh màn hình App đưa vào báo cáo Word.

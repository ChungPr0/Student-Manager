# ĐẶC TẢ YÊU CẦU & KIẾN TRÚC ĐƠN GIẢN (ANDROID JAVA + JDBC MYSQL)
**Thời gian thực hiện:** 2 tuần  
**Quy mô nhóm:** 3 sinh viên  
**Công nghệ:** 100% code trong **Android Studio (Java)** kết nối thẳng tới **MySQL** qua thư viện **JDBC (`mysql-connector-java:5.1.49`)** — Không cần viết Backend/Web API riêng.

---

## 1. Phạm vi Chức năng (Trong 1 App Android duy nhất)

### A. Phần Client (Tra cứu - Mở app dùng ngay, không cần đăng nhập)
1. **Tìm kiếm & Hiển thị thông tin Sinh viên:**
   - Tìm kiếm nhanh sinh viên theo **Mã SV** hoặc **Họ tên**.
   - Lọc danh sách sinh viên theo **Khoa** hoặc **Lớp**.
   - Bấm vào 1 sinh viên để xem hồ sơ chi tiết: Mã SV, Họ tên, Giới tính, Ngày sinh, Lớp, Khoa, Cố vấn học tập, SĐT, Email, Quê quán, Trạng thái học tập.
2. **Tra cứu Điểm thi theo Mã Sinh viên:**
   - Nhập **Mã sinh viên** (VD: `SV23001`) -> Bấm **Tra cứu**.
   - Lọc bảng điểm theo **Tất cả học kỳ** hoặc từng **Học kỳ** cụ thể.
   - Hiển thị thông tin tóm tắt của sinh viên + **Tổng tín chỉ đạt** + **Điểm trung bình tích lũy (GPA hệ 10 & Điểm chữ)**.
   - Hiển thị danh sách điểm các môn: Mã môn, Tên môn, Số tín chỉ, Điểm chuyên cần (10%), Điểm giữa kỳ (30%), Điểm cuối kỳ (60%), Điểm tổng kết hệ 10, Điểm chữ (`A, B, C, D, F`) và kết quả (`Đạt` / `Học lại`).

### B. Phần Admin (Quản trị - Đăng nhập tài khoản Admin trong bảng `admins`)
1. **Đăng nhập Admin:** Kiểm tra `username` và `password` từ bảng `admins` trong MySQL (mặc định: `admin` / `123456`).
2. **Dashboard Quản trị:** Hiển thị thống kê số lượng Khoa, Lớp, Sinh viên, Môn học và menu điều hướng quản lý.
3. **CRUD Thông tin Sinh viên:**
   - Xem danh sách, **Thêm mới** sinh viên (chọn Lớp từ `Spinner`, kiểm tra không trùng Mã SV), **Sửa** hồ sơ sinh viên, **Xóa** sinh viên (có `AlertDialog` xác nhận).
4. **CRUD Điểm thi Sinh viên:**
   - Xem / lọc điểm theo Mã SV hoặc Học kỳ.
   - **Nhập điểm mới** (chọn Sinh viên + Học kỳ + Môn học, nhập 3 cột điểm thành phần -> tự động tính Điểm hệ 10, Điểm chữ và Đạt/Trượt).
   - **Sửa điểm** và **Xóa điểm**.
5. **Quản lý Danh mục cơ bản (Khoa / Lớp / Môn học):** Cho phép xem danh sách và thêm nhanh Lớp hoặc Môn học mới ngay bằng Dialog để tiện demo.

---

## 2. Quy tắc Tính điểm Gọn & Chuẩn

- **Điểm tổng kết hệ 10** (làm tròn 1 chữ số thập phân):
  $$D_{10} = \text{round}(D_{cc} \times 0.1 + D_{gk} \times 0.3 + D_{ck} \times 0.6, 1)$$
- **Quy đổi Điểm chữ & Kết quả:**
  - `8.5 - 10.0`: **A** (`Đạt`)
  - `7.0 - 8.4`: **B** (`Đạt`)
  - `5.5 - 6.9`: **C** (`Đạt`)
  - `4.0 - 5.4`: **D** (`Đạt`)
  - `< 4.0`: **F** (`Học lại`)

---

## 3. Kiến trúc Kết nối JDBC MySQL Chuẩn trong Android Studio

### 3.1. Cấu hình `build.gradle` (Module `:app`)
> **Bắt buộc dùng phiên bản `5.1.49`** vì bản `8.x` dùng các gói `javax.naming` không tồn tại trên máy ảo Android sẽ gây lỗi build/crash.

```groovy
dependencies {
    implementation 'mysql:mysql-connector-java:5.1.49'
    // Các thư viện mặc định sẵn có của Android Studio: appcompat, material, constraintlayout
}
```

### 3.2. Cấu hình Quyền mạng & Địa chỉ IP kết nối
1. Trong `AndroidManifest.xml`, thêm quyền Internet:
   ```xml
   <uses-permission android:name="android.permission.INTERNET" />
   <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
   ```
2. Địa chỉ kết nối trong class `MySqlHelper.java`:
   - Khi chạy trên **Máy ảo Android Studio (Emulator)** kết nối tới MySQL (XAMPP / MySQL Server) trên cùng Laptop: dùng IP **`10.0.2.2`** thay cho `localhost`:
     ```java
     private static final String URL = "jdbc:mysql://10.0.2.2:3306/qlsv_db?useUnicode=true&characterEncoding=UTF-8&useSSL=false&connectTimeout=5000";
     ```
   - Khi chạy trên **Điện thoại thật**: dùng IP Wi-Fi LAN của Laptop (VD: `192.168.1.10`).

### 3.3. Quy tắc chạy truy vấn trên Luồng phụ (`ExecutorService`)
Android cấm gọi mạng trực tiếp trên giao diện chính (`Main Thread` -> sẽ văng lỗi `NetworkOnMainThreadException`). Cách chuẩn và gọn nhất trong Java (chỉ 6 dòng code, **không** dùng `AsyncTask` đã bị khai tử):

```java
ExecutorService executor = Executors.newSingleThreadExecutor();
executor.execute(() -> {
    List<Student> list = studentDao.searchStudents(keyword); // Chạy SQL ở luồng ngầm
    runOnUiThread(() -> {
        studentAdapter.setData(list); // Cập nhật lên RecyclerView ở luồng giao diện
    });
});
```

---

## 4. Cấu trúc Thư mục Code trong Android Studio

```text
app/src/main/java/com/nhom9/studentmanager/
├── database/
│   └── MySqlHelper.java                 # Hàm getConnection() kết nối JDBC tới MySQL
├── model/                               # 7 lớp đối tượng (POJO) tương ứng 7 bảng
│   ├── Admin.java
│   ├── Faculty.java                     # Khoa
│   ├── SchoolClass.java                 # Lớp hành chính
│   ├── Student.java                     # Sinh viên
│   ├── Semester.java                    # Học kỳ
│   ├── Subject.java                     # Môn học
│   └── Grade.java                       # Điểm thi
├── dao/                                 # Chứa các câu lệnh SELECT, INSERT, UPDATE, DELETE (PreparedStatement)
│   ├── AdminDao.java
│   ├── CategoryDao.java                 # Xử lý bảng Khoa, Lớp, Học kỳ, Môn học
│   ├── StudentDao.java                  # Xử lý bảng Sinh viên
│   └── GradeDao.java                    # Xử lý bảng Điểm thi & tính GPA
├── adapter/
│   ├── StudentAdapter.java
│   └── GradeAdapter.java
└── ui/
    ├── MainActivity.java                # Client: Tìm kiếm, lọc SV + Nút sang Tra cứu điểm & Admin
    ├── StudentDetailActivity.java       # Client: Chi tiết thông tin SV
    ├── GradeLookupActivity.java         # Client: Tra cứu điểm theo Mã SV & lọc theo Học kỳ
    ├── AdminLoginActivity.java          # Admin: Đăng nhập
    ├── AdminDashboardActivity.java      # Admin: Thống kê + Quản lý nhanh Lớp/Môn học
    ├── ManageStudentActivity.java       # Admin: CRUD Sinh viên (kèm Dialog Thêm/Sửa)
    └── ManageGradeActivity.java         # Admin: CRUD Điểm thi (kèm Dialog Thêm/Sửa)
```

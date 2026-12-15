package com.nhom9.studentmanager;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.nhom9.studentmanager.dao.CategoryDao;
import com.nhom9.studentmanager.model.Faculty;
import com.nhom9.studentmanager.model.SchoolClass;
import com.nhom9.studentmanager.model.Semester;
import com.nhom9.studentmanager.model.Subject;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdminDashboardActivity extends AppCompatActivity {
    private TextView tvFacultyCount;
    private TextView tvClassCount;
    private TextView tvStudentCount;
    private TextView tvSubjectCount;
    private final CategoryDao categoryDao = new CategoryDao();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean isLoadingDialog = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        TextView tvAdminName = findViewById(R.id.tvAdminName);
        tvFacultyCount = findViewById(R.id.tvFacultyCount);
        tvClassCount = findViewById(R.id.tvClassCount);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        tvSubjectCount = findViewById(R.id.tvSubjectCount);

        Button btnManageStudent = findViewById(R.id.btnManageStudent);
        Button btnManageGrade = findViewById(R.id.btnManageGrade);
        Button btnManageFaculty = findViewById(R.id.btnManageFaculty);
        Button btnManageClass = findViewById(R.id.btnManageClass);
        Button btnManageSubject = findViewById(R.id.btnManageSubject);
        Button btnManageSemester = findViewById(R.id.btnManageSemester);
        Button btnLogout = findViewById(R.id.btnLogout);

        String adminName = getIntent().getStringExtra("admin_name");
        if (adminName != null && !adminName.isEmpty()) {
            tvAdminName.setText("Xin chào, " + adminName);
        }

        btnManageStudent.setOnClickListener(v ->
                startActivity(new Intent(this, ManageStudentActivity.class))
        );
        btnManageGrade.setOnClickListener(v -> openActivityIfExists(
                "com.nhom9.studentmanager.ManageGradeActivity",
                "Chức năng Quản lý Điểm thi chưa sẵn sàng"
        ));
        btnManageFaculty.setOnClickListener(v -> openFacultyListDialog());
        btnManageClass.setOnClickListener(v -> openClassListDialog());
        btnManageSubject.setOnClickListener(v -> openSubjectListDialog());
        btnManageSemester.setOnClickListener(v -> openSemesterListDialog());
        btnLogout.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void loadStatistics() {
        executor.execute(() -> {
            try {
                int facultyCount = categoryDao.countFaculties();
                int classCount = categoryDao.countClasses();
                int studentCount = categoryDao.countStudents();
                int subjectCount = categoryDao.countSubjects();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    tvFacultyCount.setText(String.valueOf(facultyCount));
                    tvClassCount.setText(String.valueOf(classCount));
                    tvStudentCount.setText(String.valueOf(studentCount));
                    tvSubjectCount.setText(String.valueOf(subjectCount));
                });
            } catch (SQLException e) {
                showDbError();
            }
        });
    }

    // ==================== QUẢN LÝ KHOA ====================

    private void openFacultyListDialog() {
        if (isLoadingDialog) {
            return;
        }
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<Faculty> faculties = categoryDao.getAllFaculties();
                String[] items = new String[faculties.size()];
                for (int i = 0; i < faculties.size(); i++) {
                    Faculty faculty = faculties.get(i);
                    String phone = faculty.getPhone() != null ? faculty.getPhone().trim() : "";
                    items[i] = faculty.getFacultyCode() + " - " + faculty.getFacultyName()
                            + (phone.isEmpty() ? "" : "\nSĐT: " + phone);
                }

                runOnUiThread(() -> {
                    isLoadingDialog = false;
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this)
                            .setTitle("Danh sách Khoa (" + faculties.size() + ")")
                            .setPositiveButton("+ Thêm khoa", (d, w) -> showFacultyDialog(null))
                            .setNegativeButton("Đóng", null);
                    if (items.length == 0) {
                        builder.setMessage("Chưa có khoa nào.");
                    } else {
                        builder.setItems(items, (d, which) -> {
                            Faculty selected = faculties.get(which);
                            showActionDialog(
                                    selected.getFacultyCode() + " - " + selected.getFacultyName(),
                                    () -> showFacultyDialog(selected),
                                    () -> confirmDeleteFaculty(selected)
                            );
                        });
                    }
                    builder.show();
                });
            } catch (SQLException e) {
                runOnUiThread(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showFacultyDialog(Faculty existing) {
        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_faculty, null);
        EditText etFacultyCode = view.findViewById(R.id.etFacultyCode);
        EditText etFacultyName = view.findViewById(R.id.etFacultyName);
        EditText etFacultyPhone = view.findViewById(R.id.etFacultyPhone);

        if (isEdit) {
            etFacultyCode.setText(existing.getFacultyCode());
            etFacultyName.setText(existing.getFacultyName());
            etFacultyPhone.setText(existing.getPhone() != null ? existing.getPhone() : "");
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Cập nhật Khoa" : "Thêm Khoa mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = etFacultyCode.getText().toString().trim().toUpperCase(Locale.ROOT);
                String name = etFacultyName.getText().toString().trim();
                String phone = etFacultyPhone.getText().toString().trim();

                if (code.isEmpty() || name.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đủ Mã khoa và Tên khoa!", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSave.setEnabled(false);
                int excludeId = isEdit ? existing.getId() : 0;
                executor.execute(() -> {
                    try {
                        if (categoryDao.isFacultyCodeExists(code, excludeId)) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Mã khoa " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        Faculty faculty = new Faculty(excludeId, code, name, phone);
                        boolean success = isEdit
                                ? categoryDao.updateFaculty(faculty)
                                : categoryDao.insertFaculty(faculty);

                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (success) {
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật khoa thành công!" : "Thêm khoa thành công!",
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadStatistics();
                                openFacultyListDialog();
                            } else {
                                btnSave.setEnabled(true);
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật khoa thất bại!" : "Thêm khoa thất bại!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Mã khoa " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                        });
                    } catch (SQLException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            });
        });

        dialog.show();
    }

    private void confirmDeleteFaculty(Faculty faculty) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa khoa " + faculty.getFacultyCode() + " - " + faculty.getFacultyName() + "?")
                .setPositiveButton("Xóa", (d, w) -> executor.execute(() -> {
                    try {
                        if (categoryDao.isFacultyInUse(faculty.getId())) {
                            showToast("Không thể xóa: Khoa này đang có Lớp học hoặc Môn học!");
                            return;
                        }
                        boolean deleted = categoryDao.deleteFaculty(faculty.getId());
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (deleted) {
                                Toast.makeText(this, "Đã xóa khoa!", Toast.LENGTH_SHORT).show();
                                loadStatistics();
                                openFacultyListDialog();
                            } else {
                                Toast.makeText(this, "Xóa khoa thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Khoa này đang có Lớp học hoặc Môn học!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    // ==================== QUẢN LÝ LỚP HỌC ====================

    private void openClassListDialog() {
        if (isLoadingDialog) {
            return;
        }
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<SchoolClass> classes = categoryDao.getAllClasses();
                List<Faculty> faculties = categoryDao.getAllFaculties();
                Map<Integer, String> facultyMap = buildFacultyMap(faculties);

                String[] items = new String[classes.size()];
                for (int i = 0; i < classes.size(); i++) {
                    SchoolClass sc = classes.get(i);
                    String facultyName = facultyMap.getOrDefault(sc.getFacultyId(), "");
                    String teacher = sc.getHomeroomTeacher() != null ? sc.getHomeroomTeacher().trim() : "";
                    items[i] = sc.getClassCode() + " - " + sc.getClassName()
                            + "\n" + facultyName + " | Khóa: " + sc.getCourseYear()
                            + (teacher.isEmpty() ? "" : " | CVHT: " + teacher);
                }

                runOnUiThread(() -> {
                    isLoadingDialog = false;
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this)
                            .setTitle("Danh sách Lớp học (" + classes.size() + ")")
                            .setPositiveButton("+ Thêm lớp", (d, w) -> showClassDialog(null, faculties))
                            .setNegativeButton("Đóng", null);
                    if (items.length == 0) {
                        builder.setMessage("Chưa có lớp học nào.");
                    } else {
                        builder.setItems(items, (d, which) -> {
                            SchoolClass selected = classes.get(which);
                            showActionDialog(
                                    selected.getClassCode() + " - " + selected.getClassName(),
                                    () -> showClassDialog(selected, faculties),
                                    () -> confirmDeleteClass(selected)
                            );
                        });
                    }
                    builder.show();
                });
            } catch (SQLException e) {
                runOnUiThread(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showClassDialog(SchoolClass existing, List<Faculty> faculties) {
        if (faculties.isEmpty()) {
            Toast.makeText(this, "Chưa có dữ liệu Khoa!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_class, null);
        EditText etClassCode = view.findViewById(R.id.etClassCode);
        EditText etClassName = view.findViewById(R.id.etClassName);
        EditText etCourseYear = view.findViewById(R.id.etCourseYear);
        EditText etHomeroomTeacher = view.findViewById(R.id.etHomeroomTeacher);
        Spinner spnClassFaculty = view.findViewById(R.id.spnClassFaculty);

        ArrayAdapter<Faculty> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, faculties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnClassFaculty.setAdapter(adapter);

        if (isEdit) {
            etClassCode.setText(existing.getClassCode());
            etClassName.setText(existing.getClassName());
            etCourseYear.setText(existing.getCourseYear());
            etHomeroomTeacher.setText(existing.getHomeroomTeacher() != null ? existing.getHomeroomTeacher() : "");
            spnClassFaculty.setSelection(findFacultyPosition(faculties, existing.getFacultyId()));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Cập nhật Lớp học" : "Thêm Lớp học mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = etClassCode.getText().toString().trim().toUpperCase(Locale.ROOT);
                String name = etClassName.getText().toString().trim();
                String courseYear = etCourseYear.getText().toString().trim();
                String teacher = etHomeroomTeacher.getText().toString().trim();
                Faculty faculty = (Faculty) spnClassFaculty.getSelectedItem();

                if (code.isEmpty() || name.isEmpty() || courseYear.isEmpty() || faculty == null) {
                    Toast.makeText(this, "Vui lòng nhập đủ Mã lớp, Tên lớp và Niên khóa!", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSave.setEnabled(false);
                int excludeId = isEdit ? existing.getId() : 0;
                executor.execute(() -> {
                    try {
                        if (categoryDao.isClassCodeExists(code, excludeId)) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Mã lớp " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        SchoolClass sc = new SchoolClass(excludeId, code, name, courseYear, teacher, faculty.getId());
                        boolean success = isEdit
                                ? categoryDao.updateClass(sc)
                                : categoryDao.insertClass(sc);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (success) {
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật lớp học thành công!" : "Thêm lớp học thành công!",
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadStatistics();
                                openClassListDialog();
                            } else {
                                btnSave.setEnabled(true);
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật lớp học thất bại!" : "Thêm lớp học thất bại!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Mã lớp " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                        });
                    } catch (SQLException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            });
        });

        dialog.show();
    }

    private void confirmDeleteClass(SchoolClass schoolClass) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa lớp " + schoolClass.getClassCode() + " - " + schoolClass.getClassName() + "?")
                .setPositiveButton("Xóa", (d, w) -> executor.execute(() -> {
                    try {
                        if (categoryDao.isClassInUse(schoolClass.getId())) {
                            showToast("Không thể xóa: Lớp học này đang có Sinh viên!");
                            return;
                        }
                        boolean deleted = categoryDao.deleteClass(schoolClass.getId());
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (deleted) {
                                Toast.makeText(this, "Đã xóa lớp học!", Toast.LENGTH_SHORT).show();
                                loadStatistics();
                                openClassListDialog();
                            } else {
                                Toast.makeText(this, "Xóa lớp học thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Lớp học này đang có Sinh viên!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    // ==================== QUẢN LÝ MÔN HỌC ====================

    private void openSubjectListDialog() {
        if (isLoadingDialog) {
            return;
        }
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<Subject> subjects = categoryDao.getAllSubjects();
                List<Faculty> faculties = categoryDao.getAllFaculties();
                Map<Integer, String> facultyMap = buildFacultyMap(faculties);

                String[] items = new String[subjects.size()];
                for (int i = 0; i < subjects.size(); i++) {
                    Subject sub = subjects.get(i);
                    String facultyName = facultyMap.getOrDefault(sub.getFacultyId(), "");
                    items[i] = sub.getSubjectCode() + " - " + sub.getSubjectName()
                            + "\n" + sub.getCredits() + " tín chỉ | " + facultyName;
                }

                runOnUiThread(() -> {
                    isLoadingDialog = false;
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this)
                            .setTitle("Danh sách Môn học (" + subjects.size() + ")")
                            .setPositiveButton("+ Thêm môn", (d, w) -> showSubjectDialog(null, faculties))
                            .setNegativeButton("Đóng", null);
                    if (items.length == 0) {
                        builder.setMessage("Chưa có môn học nào.");
                    } else {
                        builder.setItems(items, (d, which) -> {
                            Subject selected = subjects.get(which);
                            showActionDialog(
                                    selected.getSubjectCode() + " - " + selected.getSubjectName(),
                                    () -> showSubjectDialog(selected, faculties),
                                    () -> confirmDeleteSubject(selected)
                            );
                        });
                    }
                    builder.show();
                });
            } catch (SQLException e) {
                runOnUiThread(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showSubjectDialog(Subject existing, List<Faculty> faculties) {
        if (faculties.isEmpty()) {
            Toast.makeText(this, "Chưa có dữ liệu Khoa!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_subject, null);
        EditText etSubjectCode = view.findViewById(R.id.etSubjectCode);
        EditText etSubjectName = view.findViewById(R.id.etSubjectName);
        EditText etCredits = view.findViewById(R.id.etCredits);
        Spinner spnSubjectFaculty = view.findViewById(R.id.spnSubjectFaculty);

        ArrayAdapter<Faculty> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, faculties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSubjectFaculty.setAdapter(adapter);

        if (isEdit) {
            etSubjectCode.setText(existing.getSubjectCode());
            etSubjectName.setText(existing.getSubjectName());
            etCredits.setText(String.valueOf(existing.getCredits()));
            spnSubjectFaculty.setSelection(findFacultyPosition(faculties, existing.getFacultyId()));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Cập nhật Môn học" : "Thêm Môn học mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = etSubjectCode.getText().toString().trim().toUpperCase(Locale.ROOT);
                String name = etSubjectName.getText().toString().trim();
                String creditsText = etCredits.getText().toString().trim();
                Faculty faculty = (Faculty) spnSubjectFaculty.getSelectedItem();

                if (code.isEmpty() || name.isEmpty() || creditsText.isEmpty() || faculty == null) {
                    Toast.makeText(this, "Vui lòng nhập đủ Mã môn, Tên môn và Số tín chỉ!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int credits;
                try {
                    credits = Integer.parseInt(creditsText);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Số tín chỉ không hợp lệ!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (credits <= 0 || credits > 20) {
                    Toast.makeText(this, "Số tín chỉ phải nằm trong khoảng 1 đến 20!", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSave.setEnabled(false);
                int excludeId = isEdit ? existing.getId() : 0;
                executor.execute(() -> {
                    try {
                        if (categoryDao.isSubjectCodeExists(code, excludeId)) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Mã môn " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        Subject subject = new Subject(excludeId, code, name, credits, faculty.getId());
                        boolean success = isEdit
                                ? categoryDao.updateSubject(subject)
                                : categoryDao.insertSubject(subject);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (success) {
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật môn học thành công!" : "Thêm môn học thành công!",
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadStatistics();
                                openSubjectListDialog();
                            } else {
                                btnSave.setEnabled(true);
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật môn học thất bại!" : "Thêm môn học thất bại!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Mã môn " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                        });
                    } catch (SQLException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            });
        });

        dialog.show();
    }

    private void confirmDeleteSubject(Subject subject) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa môn " + subject.getSubjectCode() + " - " + subject.getSubjectName() + "?")
                .setPositiveButton("Xóa", (d, w) -> executor.execute(() -> {
                    try {
                        if (categoryDao.isSubjectInUse(subject.getId())) {
                            showToast("Không thể xóa: Môn học này đang có dữ liệu Điểm thi!");
                            return;
                        }
                        boolean deleted = categoryDao.deleteSubject(subject.getId());
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (deleted) {
                                Toast.makeText(this, "Đã xóa môn học!", Toast.LENGTH_SHORT).show();
                                loadStatistics();
                                openSubjectListDialog();
                            } else {
                                Toast.makeText(this, "Xóa môn học thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Môn học này đang có dữ liệu Điểm thi!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    // ==================== QUẢN LÝ HỌC KỲ ====================

    private void openSemesterListDialog() {
        if (isLoadingDialog) {
            return;
        }
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<Semester> semesters = categoryDao.getAllSemesters();
                String[] items = new String[semesters.size()];
                for (int i = 0; i < semesters.size(); i++) {
                    Semester sem = semesters.get(i);
                    items[i] = sem.getSemesterCode() + " - " + sem.getSemesterName()
                            + "\nNăm học: " + sem.getAcademicYear();
                }

                runOnUiThread(() -> {
                    isLoadingDialog = false;
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this)
                            .setTitle("Danh sách Học kỳ (" + semesters.size() + ")")
                            .setPositiveButton("+ Thêm học kỳ", (d, w) -> showSemesterDialog(null))
                            .setNegativeButton("Đóng", null);
                    if (items.length == 0) {
                        builder.setMessage("Chưa có học kỳ nào.");
                    } else {
                        builder.setItems(items, (d, which) -> {
                            Semester selected = semesters.get(which);
                            showActionDialog(
                                    selected.getSemesterCode() + " - " + selected.getSemesterName(),
                                    () -> showSemesterDialog(selected),
                                    () -> confirmDeleteSemester(selected)
                            );
                        });
                    }
                    builder.show();
                });
            } catch (SQLException e) {
                runOnUiThread(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showSemesterDialog(Semester existing) {
        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_semester, null);
        EditText etSemesterCode = view.findViewById(R.id.etSemesterCode);
        EditText etSemesterName = view.findViewById(R.id.etSemesterName);
        EditText etAcademicYear = view.findViewById(R.id.etAcademicYear);

        if (isEdit) {
            etSemesterCode.setText(existing.getSemesterCode());
            etSemesterName.setText(existing.getSemesterName());
            etAcademicYear.setText(existing.getAcademicYear());
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Cập nhật Học kỳ" : "Thêm Học kỳ mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = etSemesterCode.getText().toString().trim().toUpperCase(Locale.ROOT);
                String name = etSemesterName.getText().toString().trim();
                String academicYear = etAcademicYear.getText().toString().trim();

                if (code.isEmpty() || name.isEmpty() || academicYear.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đủ Mã học kỳ, Tên học kỳ và Năm học!", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSave.setEnabled(false);
                int excludeId = isEdit ? existing.getId() : 0;
                executor.execute(() -> {
                    try {
                        if (categoryDao.isSemesterCodeExists(code, excludeId)) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Mã học kỳ " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        Semester semester = new Semester(excludeId, code, name, academicYear);
                        boolean success = isEdit
                                ? categoryDao.updateSemester(semester)
                                : categoryDao.insertSemester(semester);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (success) {
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật học kỳ thành công!" : "Thêm học kỳ thành công!",
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                openSemesterListDialog();
                            } else {
                                btnSave.setEnabled(true);
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật học kỳ thất bại!" : "Thêm học kỳ thất bại!",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Mã học kỳ " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                        });
                    } catch (SQLException e) {
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            });
        });

        dialog.show();
    }

    private void confirmDeleteSemester(Semester semester) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa học kỳ " + semester.getSemesterCode() + " - " + semester.getSemesterName() + "?")
                .setPositiveButton("Xóa", (d, w) -> executor.execute(() -> {
                    try {
                        if (categoryDao.isSemesterInUse(semester.getId())) {
                            showToast("Không thể xóa: Học kỳ này đang có dữ liệu Điểm thi!");
                            return;
                        }
                        boolean deleted = categoryDao.deleteSemester(semester.getId());
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (deleted) {
                                Toast.makeText(this, "Đã xóa học kỳ!", Toast.LENGTH_SHORT).show();
                                openSemesterListDialog();
                            } else {
                                Toast.makeText(this, "Xóa học kỳ thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Học kỳ này đang có dữ liệu Điểm thi!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    // ==================== TIỆN ÍCH CHUNG ====================

    private void showActionDialog(String title, Runnable onEdit, Runnable onDelete) {
        String[] actions = {"Sửa thông tin", "Xóa"};
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(actions, (d, which) -> {
                    if (which == 0) {
                        onEdit.run();
                    } else if (which == 1) {
                        onDelete.run();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private int findFacultyPosition(List<Faculty> faculties, int facultyId) {
        for (int i = 0; i < faculties.size(); i++) {
            if (faculties.get(i).getId() == facultyId) {
                return i;
            }
        }
        return 0;
    }

    private Map<Integer, String> buildFacultyMap(List<Faculty> faculties) {
        Map<Integer, String> map = new HashMap<>();
        for (Faculty faculty : faculties) {
            map.put(faculty.getId(), faculty.getFacultyName());
        }
        return map;
    }

    private void showToast(String message) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            Toast.makeText(AdminDashboardActivity.this, message, Toast.LENGTH_SHORT).show();
        });
    }

    private void showDbError() {
        showToast("Không kết nối được CSDL MySQL!");
    }

    private void openActivityIfExists(String className, String fallbackMessage) {
        try {
            Class<?> target = Class.forName(className);
            startActivity(new Intent(this, target));
            return;
        } catch (ClassNotFoundException ignored) {
        }
        Toast.makeText(this, fallbackMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

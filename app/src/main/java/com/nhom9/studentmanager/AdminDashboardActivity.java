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
import com.nhom9.studentmanager.model.Subject;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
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
        Button btnManageClass = findViewById(R.id.btnManageClass);
        Button btnManageSubject = findViewById(R.id.btnManageSubject);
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
        btnManageClass.setOnClickListener(v -> openClassListDialog());
        btnManageSubject.setOnClickListener(v -> openSubjectListDialog());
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

    private void openClassListDialog() {
        executor.execute(() -> {
            try {
                List<SchoolClass> classes = categoryDao.getAllClasses();
                List<Faculty> faculties = categoryDao.getAllFaculties();
                Map<Integer, String> facultyMap = buildFacultyMap(faculties);

                String[] items = new String[classes.size()];
                for (int i = 0; i < classes.size(); i++) {
                    SchoolClass sc = classes.get(i);
                    String facultyName = facultyMap.getOrDefault(sc.getFacultyId(), "");
                    String teacher = sc.getHomeroomTeacher() != null ? sc.getHomeroomTeacher() : "";
                    items[i] = sc.getClassCode() + " - " + sc.getClassName()
                            + "\n" + facultyName + " | Khóa: " + sc.getCourseYear()
                            + (teacher.isEmpty() ? "" : " | CVHT: " + teacher);
                }

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this)
                            .setTitle("Danh sách Lớp học (" + classes.size() + ")")
                            .setPositiveButton("+ Thêm lớp", (d, w) -> showAddClassDialog(faculties))
                            .setNegativeButton("Đóng", null);
                    if (items.length == 0) {
                        builder.setMessage("Chưa có lớp học nào.");
                    } else {
                        builder.setItems(items, null);
                    }
                    builder.show();
                });
            } catch (SQLException e) {
                showDbError();
            }
        });
    }

    private void showAddClassDialog(List<Faculty> faculties) {
        if (faculties.isEmpty()) {
            Toast.makeText(this, "Chưa có dữ liệu Khoa!", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_class, null);
        EditText etClassCode = view.findViewById(R.id.etClassCode);
        EditText etClassName = view.findViewById(R.id.etClassName);
        EditText etCourseYear = view.findViewById(R.id.etCourseYear);
        EditText etHomeroomTeacher = view.findViewById(R.id.etHomeroomTeacher);
        Spinner spnClassFaculty = view.findViewById(R.id.spnClassFaculty);

        ArrayAdapter<Faculty> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, faculties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnClassFaculty.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm Lớp học mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = etClassCode.getText().toString().trim().toUpperCase();
                String name = etClassName.getText().toString().trim();
                String courseYear = etCourseYear.getText().toString().trim();
                String teacher = etHomeroomTeacher.getText().toString().trim();
                Faculty faculty = (Faculty) spnClassFaculty.getSelectedItem();

                if (code.isEmpty() || name.isEmpty() || courseYear.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đủ Mã lớp, Tên lớp và Niên khóa!", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSave.setEnabled(false);
                executor.execute(() -> {
                    try {
                        if (categoryDao.isClassCodeExists(code)) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Mã lớp " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        SchoolClass sc = new SchoolClass(0, code, name, courseYear, teacher, faculty.getId());
                        boolean inserted = categoryDao.insertClass(sc);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (inserted) {
                                Toast.makeText(this, "Thêm lớp học thành công!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadStatistics();
                            } else {
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Thêm lớp học thất bại!", Toast.LENGTH_SHORT).show();
                            }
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

    private void openSubjectListDialog() {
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
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    AlertDialog.Builder builder = new AlertDialog.Builder(this)
                            .setTitle("Danh sách Môn học (" + subjects.size() + ")")
                            .setPositiveButton("+ Thêm môn", (d, w) -> showAddSubjectDialog(faculties))
                            .setNegativeButton("Đóng", null);
                    if (items.length == 0) {
                        builder.setMessage("Chưa có môn học nào.");
                    } else {
                        builder.setItems(items, null);
                    }
                    builder.show();
                });
            } catch (SQLException e) {
                showDbError();
            }
        });
    }

    private void showAddSubjectDialog(List<Faculty> faculties) {
        if (faculties.isEmpty()) {
            Toast.makeText(this, "Chưa có dữ liệu Khoa!", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_subject, null);
        EditText etSubjectCode = view.findViewById(R.id.etSubjectCode);
        EditText etSubjectName = view.findViewById(R.id.etSubjectName);
        EditText etCredits = view.findViewById(R.id.etCredits);
        Spinner spnSubjectFaculty = view.findViewById(R.id.spnSubjectFaculty);

        ArrayAdapter<Faculty> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, faculties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSubjectFaculty.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Thêm Môn học mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = etSubjectCode.getText().toString().trim().toUpperCase();
                String name = etSubjectName.getText().toString().trim();
                String creditsText = etCredits.getText().toString().trim();
                Faculty faculty = (Faculty) spnSubjectFaculty.getSelectedItem();

                if (code.isEmpty() || name.isEmpty() || creditsText.isEmpty()) {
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

                if (credits <= 0) {
                    Toast.makeText(this, "Số tín chỉ phải lớn hơn 0!", Toast.LENGTH_SHORT).show();
                    return;
                }

                btnSave.setEnabled(false);
                executor.execute(() -> {
                    try {
                        if (categoryDao.isSubjectCodeExists(code)) {
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) {
                                    return;
                                }
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Mã môn " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show();
                            });
                            return;
                        }

                        Subject subject = new Subject(0, code, name, credits, faculty.getId());
                        boolean inserted = categoryDao.insertSubject(subject);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) {
                                return;
                            }
                            if (inserted) {
                                Toast.makeText(this, "Thêm môn học thành công!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadStatistics();
                            } else {
                                btnSave.setEnabled(true);
                                Toast.makeText(this, "Thêm môn học thất bại!", Toast.LENGTH_SHORT).show();
                            }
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

    private Map<Integer, String> buildFacultyMap(List<Faculty> faculties) {
        Map<Integer, String> map = new HashMap<>();
        for (Faculty faculty : faculties) {
            map.put(faculty.getId(), faculty.getFacultyName());
        }
        return map;
    }

    private void showDbError() {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            Toast.makeText(AdminDashboardActivity.this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
        });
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

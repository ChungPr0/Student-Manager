package com.nhom9.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.nhom9.studentmanager.dao.CategoryDao;

import java.sql.SQLException;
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
                new String[]{
                        "com.nhom9.studentmanager.ManageGradeActivity",
                        "com.nhom9.studentmanager.ui.ManageGradeActivity"
                },
                "Chức năng Quản lý Điểm thi chưa sẵn sàng"
        ));
        btnManageClass.setOnClickListener(v ->
                Toast.makeText(this, "Chức năng Quản lý Lớp học sẽ cập nhật ở bước tiếp theo", Toast.LENGTH_SHORT).show()
        );
        btnManageSubject.setOnClickListener(v ->
                Toast.makeText(this, "Chức năng Quản lý Môn học sẽ cập nhật ở bước tiếp theo", Toast.LENGTH_SHORT).show()
        );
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
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    Toast.makeText(AdminDashboardActivity.this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void openActivityIfExists(String[] classNames, String fallbackMessage) {
        for (String className : classNames) {
            try {
                Class<?> target = Class.forName(className);
                startActivity(new Intent(this, target));
                return;
            } catch (ClassNotFoundException ignored) {
            }
        }
        Toast.makeText(this, fallbackMessage, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

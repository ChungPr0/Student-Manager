package com.nhom9.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom9.studentmanager.adapter.StudentAdapter;
import com.nhom9.studentmanager.dao.CategoryDao;
import com.nhom9.studentmanager.dao.StudentDao;
import com.nhom9.studentmanager.model.Faculty;
import com.nhom9.studentmanager.model.SchoolClass;
import com.nhom9.studentmanager.model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText edtSearchKeyword;
    private Button btnSearchStudent, btnGoGradeLookup, btnGoAdmin;
    private Spinner spnFilterFaculty, spnFilterClass;
    private TextView tvStudentCount;
    private RecyclerView rvStudents;

    private StudentDao studentDao;
    private CategoryDao categoryDao;
    private StudentAdapter adapter;

    private final List<Faculty> facultyList = new ArrayList<>();
    private final List<SchoolClass> allClassList = new ArrayList<>();
    private final List<SchoolClass> filteredClassList = new ArrayList<>();

    private int selectedFacultyId = 0;
    private int selectedClassId = 0;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        studentDao = new StudentDao();
        categoryDao = new CategoryDao();

        initViews();
        setupEvents();
        loadFiltersAndStudents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private void initViews() {
        edtSearchKeyword = findViewById(R.id.edtSearchKeyword);
        btnSearchStudent = findViewById(R.id.btnSearchStudent);
        btnGoGradeLookup = findViewById(R.id.btnGoGradeLookup);
        btnGoAdmin = findViewById(R.id.btnGoAdmin);
        spnFilterFaculty = findViewById(R.id.spnFilterFaculty);
        spnFilterClass = findViewById(R.id.spnFilterClass);
        tvStudentCount = findViewById(R.id.tvStudentCount);
        rvStudents = findViewById(R.id.rvStudents);

        adapter = new StudentAdapter(false, new StudentAdapter.OnStudentActionListener() {
            @Override
            public void onItemClick(Student student) {
                Intent intent = new Intent(MainActivity.this, StudentDetailActivity.class);
                intent.putExtra("STUDENT_DATA", student);
                startActivity(intent);
            }

            @Override
            public void onEditClick(Student student) {}

            @Override
            public void onDeleteClick(Student student) {}
        });

        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        rvStudents.setAdapter(adapter);
    }

    private void setupEvents() {
        btnSearchStudent.setOnClickListener(v -> loadStudents());

        // Mở màn hình Tra cứu điểm của TV3 (tìm động theo tên class để tránh lỗi đỏ khi TV3 chưa push)
        btnGoGradeLookup.setOnClickListener(v -> openActivityByName(
                "com.nhom9.studentmanager.GradeLookupActivity", null, null));

        // Mở màn hình Login Admin của TV1 (hoặc mở thẳng ManageStudentActivity nếu TV1 chưa tạo Login)
        btnGoAdmin.setOnClickListener(v -> {
            try {
                Class<?> loginCls = Class.forName("com.nhom9.studentmanager.AdminLoginActivity");
                startActivity(new Intent(MainActivity.this, loginCls));
            } catch (ClassNotFoundException e) {
                // Tạm mở thẳng màn hình Quản lý SV để test CRUD khi TV1 chưa push AdminLoginActivity
                startActivity(new Intent(MainActivity.this, ManageStudentActivity.class));
            }
        });

        spnFilterFaculty.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int newFacultyId = facultyList.get(position).getId();
                if (newFacultyId == selectedFacultyId) {
                    return;
                }
                selectedFacultyId = newFacultyId;
                updateClassSpinnerByFaculty(selectedFacultyId);
                loadStudents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spnFilterClass.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int newClassId = filteredClassList.get(position).getId();
                if (newClassId == selectedClassId) {
                    return;
                }
                selectedClassId = newClassId;
                loadStudents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void openActivityByName(String className, String extraKey, String extraVal) {
        try {
            Class<?> target = Class.forName(className);
            Intent intent = new Intent(MainActivity.this, target);
            if (extraKey != null) intent.putExtra(extraKey, extraVal);
            startActivity(intent);
        } catch (ClassNotFoundException e) {
            Toast.makeText(this, "Chức năng đang được TV3 hoàn thiện!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadFiltersAndStudents() {
        executor.execute(() -> {
            try {
                List<Faculty> faculties = categoryDao.getAllFaculties();
                List<SchoolClass> classes = categoryDao.getAllClasses();

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    facultyList.clear();
                    Faculty allFac = new Faculty();
                    allFac.setId(0);
                    allFac.setFacultyName("-- Tất cả Khoa --");
                    facultyList.add(allFac);
                    facultyList.addAll(faculties);

                    ArrayAdapter<Faculty> facAdapter = new ArrayAdapter<>(
                            this, android.R.layout.simple_spinner_item, facultyList);
                    facAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spnFilterFaculty.setAdapter(facAdapter);

                    allClassList.clear();
                    allClassList.addAll(classes);
                    updateClassSpinnerByFaculty(0);
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_LONG).show());
            }
        });
    }

    private void updateClassSpinnerByFaculty(int facultyId) {
        filteredClassList.clear();
        SchoolClass allCls = new SchoolClass();
        allCls.setId(0);
        allCls.setClassName("-- Tất cả Lớp --");
        filteredClassList.add(allCls);

        for (SchoolClass sc : allClassList) {
            if (facultyId == 0 || sc.getFacultyId() == facultyId) {
                filteredClassList.add(sc);
            }
        }

        ArrayAdapter<SchoolClass> clsAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, filteredClassList);
        clsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnFilterClass.setAdapter(clsAdapter);
        selectedClassId = 0;
    }

    private void loadStudents() {
        String keyword = edtSearchKeyword.getText().toString();
        executor.execute(() -> {
            try {
                List<Student> result = studentDao.searchStudents(keyword, selectedFacultyId, selectedClassId);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    adapter.setData(result);
                    tvStudentCount.setText("Tìm thấy: " + result.size() + " sinh viên");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
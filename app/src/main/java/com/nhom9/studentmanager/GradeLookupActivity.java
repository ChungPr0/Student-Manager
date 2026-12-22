package com.nhom9.studentmanager;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom9.studentmanager.adapter.GradeAdapter;
import com.nhom9.studentmanager.dao.CategoryDao;
import com.nhom9.studentmanager.dao.GradeDao;
import com.nhom9.studentmanager.dao.StudentDao;
import com.nhom9.studentmanager.model.Grade;
import com.nhom9.studentmanager.model.Semester;
import com.nhom9.studentmanager.model.Student;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GradeLookupActivity extends AppCompatActivity {

    private ImageButton btnBackGradeLookup;
    private EditText edtStudentCode;
    private Button btnLookupGrade;
    private Spinner spnSemester;

    private CardView cardSummary;
    private TextView tvStudentInfo;
    private TextView tvStudentClassFaculty;
    private TextView tvEarnedCredits;
    private TextView tvSubjectCount;
    private TextView tvGpa10;
    private TextView tvGpa4;

    private ProgressBar progressLookup;
    private TextView tvEmptyState;

    private GradeDao gradeDao;
    private CategoryDao categoryDao;
    private StudentDao studentDao;
    private GradeAdapter gradeAdapter;

    private final List<Semester> semesterList = new ArrayList<>();
    private int selectedSemesterId = 0;
    private boolean hasSearchedOnce = false;
    private boolean isSpinnerInitialized = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade_lookup);

        gradeDao = new GradeDao();
        categoryDao = new CategoryDao();
        studentDao = new StudentDao();

        initViews();
        setupEvents();
        loadSemesters();

        // Nhận Mã SV truyền từ StudentDetailActivity (nếu có) và tự động tra cứu
        String initialStudentCode = getIntent().getStringExtra("STUDENT_CODE");
        if (initialStudentCode != null && !initialStudentCode.trim().isEmpty()) {
            edtStudentCode.setText(initialStudentCode.trim().toUpperCase(Locale.US));
            edtStudentCode.setSelection(edtStudentCode.getText().length());
            lookupGrades();
        }
    }

    private void initViews() {
        btnBackGradeLookup = findViewById(R.id.btnBackGradeLookup);
        edtStudentCode = findViewById(R.id.edtStudentCode);
        btnLookupGrade = findViewById(R.id.btnLookupGrade);
        spnSemester = findViewById(R.id.spnSemester);

        cardSummary = findViewById(R.id.cardSummary);
        tvStudentInfo = findViewById(R.id.tvStudentInfo);
        tvStudentClassFaculty = findViewById(R.id.tvStudentClassFaculty);
        tvEarnedCredits = findViewById(R.id.tvEarnedCredits);
        tvSubjectCount = findViewById(R.id.tvSubjectCount);
        tvGpa10 = findViewById(R.id.tvGpa10);
        tvGpa4 = findViewById(R.id.tvGpa4);

        progressLookup = findViewById(R.id.progressLookup);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        RecyclerView rvGrades = findViewById(R.id.rvGrades);

        gradeAdapter = new GradeAdapter();
        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        rvGrades.setAdapter(gradeAdapter);

        // Khởi tạo giá trị mặc định cho Spinner trong lúc tải danh sách học kỳ
        setupSemesterSpinner(new ArrayList<>());
    }

    private void setupEvents() {
        btnBackGradeLookup.setOnClickListener(v -> finish());

        btnLookupGrade.setOnClickListener(v -> {
            hideKeyboard();
            lookupGrades();
        });

        edtStudentCode.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                hideKeyboard();
                lookupGrades();
                return true;
            }
            return false;
        });

        spnSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= semesterList.size()) {
                    return;
                }
                int newSemesterId = semesterList.get(position).getId();
                boolean changed = newSemesterId != selectedSemesterId;
                selectedSemesterId = newSemesterId;

                if (!isSpinnerInitialized) {
                    isSpinnerInitialized = true;
                    return;
                }

                // Tự động tra cứu lại khi đổi học kỳ nếu người dùng đã nhập Mã SV
                String currentCode = edtStudentCode.getText().toString().trim();
                if (changed && hasSearchedOnce && !currentCode.isEmpty()) {
                    lookupGrades();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupSemesterSpinner(List<Semester> semestersFromDb) {
        semesterList.clear();
        Semester allSemester = new Semester();
        allSemester.setId(0);
        allSemester.setSemesterName("-- Tất cả học kỳ --");
        allSemester.setAcademicYear("");
        semesterList.add(allSemester);

        if (semestersFromDb != null) {
            semesterList.addAll(semestersFromDb);
        }

        ArrayAdapter<Semester> semAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                semesterList
        );
        semAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        isSpinnerInitialized = false;
        spnSemester.setAdapter(semAdapter);
        selectedSemesterId = 0;
    }

    private void loadSemesters() {
        executor.execute(() -> {
            try {
                List<Semester> semesters = categoryDao.getAllSemesters();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    setupSemesterSpinner(semesters);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    Toast.makeText(this, "Không tải được danh sách học kỳ!", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void lookupGrades() {
        String studentCode = edtStudentCode.getText().toString().trim();
        if (studentCode.isEmpty()) {
            edtStudentCode.setError("Vui lòng nhập Mã sinh viên!");
            edtStudentCode.requestFocus();
            Toast.makeText(this, "Vui lòng nhập Mã sinh viên (VD: SV23001)!", Toast.LENGTH_SHORT).show();
            return;
        }

        hasSearchedOnce = true;
        final int semesterIdToQuery = selectedSemesterId;

        progressLookup.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
        btnLookupGrade.setEnabled(false);

        executor.execute(() -> {
            try {
                Student student = studentDao.findByStudentCode(studentCode);
                List<Grade> grades = gradeDao.getGradesByStudentAndSemester(studentCode, semesterIdToQuery);
                int earnedCredits = gradeDao.calculateEarnedCredits(grades);
                float gpa10 = gradeDao.calculateGPA10(grades);
                float gpa4 = gradeDao.calculateGPA4(grades);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    progressLookup.setVisibility(View.GONE);
                    btnLookupGrade.setEnabled(true);

                    if (student == null && grades.isEmpty()) {
                        cardSummary.setVisibility(View.GONE);
                        gradeAdapter.setData(new ArrayList<>());
                        tvEmptyState.setText("Không tìm thấy sinh viên có mã \"" + studentCode.toUpperCase(Locale.US) + "\".");
                        tvEmptyState.setVisibility(View.VISIBLE);
                        return;
                    }

                    // Hiển thị thẻ tổng kết
                    cardSummary.setVisibility(View.VISIBLE);
                    if (student != null) {
                        tvStudentInfo.setText(student.getStudentCode() + " - " + student.getFullName());
                        tvStudentClassFaculty.setText("Lớp: " + student.getClassCode() + " | Khoa: " + student.getFacultyName());
                        tvStudentClassFaculty.setVisibility(View.VISIBLE);
                    } else {
                        Grade first = grades.get(0);
                        tvStudentInfo.setText(first.getStudentCode() + " - " + first.getStudentName());
                        tvStudentClassFaculty.setVisibility(View.GONE);
                    }

                    tvEarnedCredits.setText(earnedCredits + " TC");
                    tvSubjectCount.setText(grades.size() + " môn học");
                    tvGpa10.setText(String.format(Locale.US, "%.2f", gpa10));
                    tvGpa4.setText(String.format(Locale.US, "GPA hệ 4: %.2f", gpa4));

                    // Hiển thị danh sách điểm môn học
                    gradeAdapter.setData(grades);
                    if (grades.isEmpty()) {
                        tvEmptyState.setText("Sinh viên chưa có dữ liệu điểm trong học kỳ đã chọn.");
                        tvEmptyState.setVisibility(View.VISIBLE);
                    } else {
                        tvEmptyState.setVisibility(View.GONE);
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    progressLookup.setVisibility(View.GONE);
                    btnLookupGrade.setEnabled(true);
                    Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void hideKeyboard() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

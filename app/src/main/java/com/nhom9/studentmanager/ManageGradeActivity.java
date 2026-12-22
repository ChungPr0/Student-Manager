package com.nhom9.studentmanager;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom9.studentmanager.adapter.GradeAdapter;
import com.nhom9.studentmanager.dao.CategoryDao;
import com.nhom9.studentmanager.dao.GradeDao;
import com.nhom9.studentmanager.dao.StudentDao;
import com.nhom9.studentmanager.model.Grade;
import com.nhom9.studentmanager.model.Semester;
import com.nhom9.studentmanager.model.Student;
import com.nhom9.studentmanager.model.Subject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageGradeActivity extends AppCompatActivity {

    private EditText edtFilterGradeKeyword;
    private Button btnFilterGrade;
    private Button btnAddGrade;
    private ImageButton btnBackManageGrade;
    private Spinner spnFilterGradeSemester;
    private TextView tvManageGradeCount;
    private TextView tvManageGradeEmpty;
    private RecyclerView rvManageGrades;

    private GradeDao gradeDao;
    private StudentDao studentDao;
    private CategoryDao categoryDao;
    private GradeAdapter gradeAdapter;

    // Danh sách dữ liệu để đổ vào các Spinner
    private final List<Student> studentList = new ArrayList<>();
    private final List<Semester> semesterList = new ArrayList<>();
    private final List<Semester> filterSemesterList = new ArrayList<>();
    private final List<Subject> subjectList = new ArrayList<>();

    private int selectedFilterSemesterId = 0;
    private boolean isFilterSpinnerReady = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_grade);

        gradeDao = new GradeDao();
        studentDao = new StudentDao();
        categoryDao = new CategoryDao();

        initViews();
        setupEvents();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInitialData();
    }

    private void initViews() {
        btnBackManageGrade = findViewById(R.id.btnBackManageGrade);
        btnAddGrade = findViewById(R.id.btnAddGrade);
        edtFilterGradeKeyword = findViewById(R.id.edtFilterGradeKeyword);
        btnFilterGrade = findViewById(R.id.btnFilterGrade);
        spnFilterGradeSemester = findViewById(R.id.spnFilterGradeSemester);
        tvManageGradeCount = findViewById(R.id.tvManageGradeCount);
        tvManageGradeEmpty = findViewById(R.id.tvManageGradeEmpty);
        rvManageGrades = findViewById(R.id.rvManageGrades);

        gradeAdapter = new GradeAdapter(true, new GradeAdapter.OnGradeActionListener() {
            @Override
            public void onEditClick(Grade grade) {
                showGradeDialog(grade);
            }

            @Override
            public void onDeleteClick(Grade grade) {
                confirmDeleteGrade(grade);
            }
        });

        rvManageGrades.setLayoutManager(new LinearLayoutManager(this));
        rvManageGrades.setAdapter(gradeAdapter);
    }

    private void setupEvents() {
        btnBackManageGrade.setOnClickListener(v -> finish());
        btnFilterGrade.setOnClickListener(v -> loadGrades());
        btnAddGrade.setOnClickListener(v -> showGradeDialog(null));

        spnFilterGradeSemester.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position < 0 || position >= filterSemesterList.size()) {
                    return;
                }
                int newSemesterId = filterSemesterList.get(position).getId();
                if (!isFilterSpinnerReady) {
                    isFilterSpinnerReady = true;
                    selectedFilterSemesterId = newSemesterId;
                    return;
                }
                if (newSemesterId != selectedFilterSemesterId) {
                    selectedFilterSemesterId = newSemesterId;
                    loadGrades();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    // Tải danh sách SV, Học kỳ, Môn học và danh sách điểm hiện tại
    private void loadInitialData() {
        String keyword = edtFilterGradeKeyword.getText().toString().trim();
        int currentSemesterId = selectedFilterSemesterId;

        executor.execute(() -> {
            try {
                List<Student> students = studentDao.searchStudents("", 0, 0);
                List<Semester> semesters = categoryDao.getAllSemesters();
                List<Subject> subjects = categoryDao.getAllSubjects();
                List<Grade> grades = gradeDao.searchGrades(keyword, currentSemesterId);

                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    studentList.clear();
                    studentList.addAll(students);

                    semesterList.clear();
                    semesterList.addAll(semesters);

                    subjectList.clear();
                    subjectList.addAll(subjects);

                    // Đổ dữ liệu vào Spinner lọc học kỳ (giữ nguyên học kỳ đang chọn nếu có)
                    setupFilterSemesterSpinner(currentSemesterId);

                    showGradeList(grades);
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

    private void setupFilterSemesterSpinner(int keepSemesterId) {
        filterSemesterList.clear();
        Semester allSem = new Semester();
        allSem.setId(0);
        allSem.setSemesterName("-- Tất cả học kỳ --");
        allSem.setAcademicYear("");
        filterSemesterList.add(allSem);
        filterSemesterList.addAll(semesterList);

        ArrayAdapter<Semester> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, filterSemesterList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        isFilterSpinnerReady = false;
        spnFilterGradeSemester.setAdapter(adapter);

        int selectedIndex = 0;
        for (int i = 0; i < filterSemesterList.size(); i++) {
            if (filterSemesterList.get(i).getId() == keepSemesterId) {
                selectedIndex = i;
                break;
            }
        }
        selectedFilterSemesterId = filterSemesterList.get(selectedIndex).getId();
        spnFilterGradeSemester.setSelection(selectedIndex);
    }

    // Lọc danh sách điểm theo Mã SV / Tên SV và Học kỳ
    private void loadGrades() {
        String keyword = edtFilterGradeKeyword.getText().toString().trim();
        int semesterId = selectedFilterSemesterId;

        executor.execute(() -> {
            try {
                List<Grade> grades = gradeDao.searchGrades(keyword, semesterId);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    showGradeList(grades);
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

    private void showGradeList(List<Grade> grades) {
        gradeAdapter.setData(grades);
        tvManageGradeCount.setText("Tổng số đầu điểm: " + grades.size());
        if (grades.isEmpty()) {
            tvManageGradeEmpty.setVisibility(View.VISIBLE);
        } else {
            tvManageGradeEmpty.setVisibility(View.GONE);
        }
    }

    // Mở dialog_grade.xml để Thêm điểm mới (existingGrade == null) hoặc Sửa điểm
    private void showGradeDialog(Grade existingGrade) {
        if (studentList.isEmpty() || semesterList.isEmpty() || subjectList.isEmpty()) {
            Toast.makeText(this, "Cần có đủ dữ liệu Sinh viên, Học kỳ và Môn học!", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_grade, null);
        Spinner spnStudent = view.findViewById(R.id.spnDialogGradeStudent);
        Spinner spnSemester = view.findViewById(R.id.spnDialogGradeSemester);
        Spinner spnSubject = view.findViewById(R.id.spnDialogGradeSubject);
        EditText edtAttendance = view.findViewById(R.id.edtDialogAttendance);
        EditText edtMidterm = view.findViewById(R.id.edtDialogMidterm);
        EditText edtFinal = view.findViewById(R.id.edtDialogFinal);
        TextView tvPreview = view.findViewById(R.id.tvDialogGradePreview);

        // Đổ dữ liệu vào 3 Spinner
        ArrayAdapter<Student> studentAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, studentList);
        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStudent.setAdapter(studentAdapter);

        ArrayAdapter<Semester> semesterAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, semesterList);
        semesterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSemester.setAdapter(semesterAdapter);

        ArrayAdapter<Subject> subjectAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, subjectList);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnSubject.setAdapter(subjectAdapter);

        // Tự động tính lại Tổng kết & Điểm chữ mỗi khi nhập điểm
        TextWatcher scoreWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePreview(edtAttendance, edtMidterm, edtFinal, tvPreview);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };
        edtAttendance.addTextChangedListener(scoreWatcher);
        edtMidterm.addTextChangedListener(scoreWatcher);
        edtFinal.addTextChangedListener(scoreWatcher);

        boolean isEdit = (existingGrade != null);
        if (isEdit) {
            // Chọn đúng Sinh viên, Học kỳ, Môn học của bản ghi đang sửa
            for (int i = 0; i < studentList.size(); i++) {
                if (studentList.get(i).getId() == existingGrade.getStudentId()) {
                    spnStudent.setSelection(i);
                    break;
                }
            }
            for (int i = 0; i < semesterList.size(); i++) {
                if (semesterList.get(i).getId() == existingGrade.getSemesterId()) {
                    spnSemester.setSelection(i);
                    break;
                }
            }
            for (int i = 0; i < subjectList.size(); i++) {
                if (subjectList.get(i).getId() == existingGrade.getSubjectId()) {
                    spnSubject.setSelection(i);
                    break;
                }
            }

            // Khi sửa điểm thì khóa 3 Spinner để tránh đổi nhầm SV/Môn/Học kỳ
            spnStudent.setEnabled(false);
            spnSemester.setEnabled(false);
            spnSubject.setEnabled(false);

            edtAttendance.setText(String.valueOf(existingGrade.getAttendanceScore()));
            edtMidterm.setText(String.valueOf(existingGrade.getMidtermScore()));
            edtFinal.setText(String.valueOf(existingGrade.getFinalScore()));
            updatePreview(edtAttendance, edtMidterm, edtFinal, tvPreview);
        } else if (selectedFilterSemesterId != 0) {
            // Nếu đang lọc theo 1 học kỳ thì chọn sẵn học kỳ đó trong dialog cho tiện
            for (int i = 0; i < semesterList.size(); i++) {
                if (semesterList.get(i).getId() == selectedFilterSemesterId) {
                    spnSemester.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Cập nhật Điểm thi" : "Nhập Điểm thi mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String ccStr = edtAttendance.getText().toString().trim();
                String gkStr = edtMidterm.getText().toString().trim();
                String ckStr = edtFinal.getText().toString().trim();

                if (ccStr.isEmpty() || gkStr.isEmpty() || ckStr.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ điểm Chuyên cần, Giữa kỳ và Cuối kỳ!", Toast.LENGTH_SHORT).show();
                    return;
                }

                float cc, gk, ck;
                try {
                    cc = Float.parseFloat(ccStr);
                    gk = Float.parseFloat(gkStr);
                    ck = Float.parseFloat(ckStr);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Điểm nhập vào phải là số hợp lệ!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (cc < 0 || cc > 10 || gk < 0 || gk > 10 || ck < 0 || ck > 10) {
                    Toast.makeText(this, "Điểm phải nằm trong khoảng từ 0.0 đến 10.0!", Toast.LENGTH_SHORT).show();
                    return;
                }

                Student selectedStudent = (Student) spnStudent.getSelectedItem();
                Semester selectedSemester = (Semester) spnSemester.getSelectedItem();
                Subject selectedSubject = (Subject) spnSubject.getSelectedItem();

                Grade grade = new Grade();
                if (isEdit) {
                    grade.setId(existingGrade.getId());
                }
                grade.setStudentId(selectedStudent.getId());
                grade.setSemesterId(selectedSemester.getId());
                grade.setSubjectId(selectedSubject.getId());
                grade.setAttendanceScore(cc);
                grade.setMidtermScore(gk);
                grade.setFinalScore(ck);
                grade.calculateTotalAndLetter();

                btnSave.setEnabled(false);
                executor.execute(() -> {
                    try {
                        int excludeId = isEdit ? existingGrade.getId() : 0;
                        // Bắt lỗi nhập trùng môn trong cùng học kỳ của cùng sinh viên
                        if (gradeDao.isGradeExists(grade.getStudentId(), grade.getSubjectId(), grade.getSemesterId(), excludeId)) {
                            runOnUiThread(() -> {
                                btnSave.setEnabled(true);
                                Toast.makeText(this,
                                        "Lỗi: Sinh viên này đã có điểm môn này trong học kỳ đã chọn!",
                                        Toast.LENGTH_LONG).show();
                            });
                            return;
                        }

                        boolean ok = isEdit ? gradeDao.updateGrade(grade) : gradeDao.insertGrade(grade);
                        runOnUiThread(() -> {
                            btnSave.setEnabled(true);
                            if (ok) {
                                Toast.makeText(this,
                                        isEdit ? "Cập nhật điểm thành công!" : "Lưu điểm thành công!",
                                        Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadGrades();
                            } else {
                                Toast.makeText(this, "Lưu điểm thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> {
                            btnSave.setEnabled(true);
                            Toast.makeText(this, "Lỗi MySQL: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
                    }
                });
            });
        });

        dialog.show();
    }

    // Hiển thị xem trước Tổng kết, Điểm chữ và Trạng thái ngay trên Dialog
    private void updatePreview(EditText edtCC, EditText edtGK, EditText edtCK, TextView tvPreview) {
        String ccStr = edtCC.getText().toString().trim();
        String gkStr = edtGK.getText().toString().trim();
        String ckStr = edtCK.getText().toString().trim();

        if (ccStr.isEmpty() || gkStr.isEmpty() || ckStr.isEmpty()) {
            tvPreview.setText("Tổng kết: -- | Điểm chữ: -- | Trạng thái: --");
            tvPreview.setTextColor(Color.parseColor("#1A237E"));
            return;
        }

        try {
            float cc = Float.parseFloat(ccStr);
            float gk = Float.parseFloat(gkStr);
            float ck = Float.parseFloat(ckStr);

            if (cc < 0 || cc > 10 || gk < 0 || gk > 10 || ck < 0 || ck > 10) {
                tvPreview.setText("Điểm phải nằm trong khoảng 0.0 - 10.0");
                tvPreview.setTextColor(Color.parseColor("#C62828"));
                return;
            }

            Grade temp = new Grade();
            temp.setAttendanceScore(cc);
            temp.setMidtermScore(gk);
            temp.setFinalScore(ck);
            temp.calculateTotalAndLetter();

            String previewText = String.format(
                    Locale.US,
                    "Tổng kết: %.1f | Điểm chữ: %s | %s",
                    temp.getTotalScore(),
                    temp.getLetterGrade(),
                    temp.getPassStatus()
            );
            tvPreview.setText(previewText);

            if ("F".equalsIgnoreCase(temp.getLetterGrade())) {
                tvPreview.setTextColor(Color.parseColor("#C62828"));
            } else {
                tvPreview.setTextColor(Color.parseColor("#2E7D32"));
            }
        } catch (NumberFormatException e) {
            tvPreview.setText("Vui lòng nhập số hợp lệ");
            tvPreview.setTextColor(Color.parseColor("#C62828"));
        }
    }

    private void confirmDeleteGrade(Grade grade) {
        String message = "Bạn có chắc muốn xóa điểm môn " + grade.getSubjectCode() + " - " + grade.getSubjectName()
                + "\ncủa sinh viên " + grade.getStudentCode() + " - " + grade.getStudentName()
                + "\n(" + grade.getSemesterName() + " - " + grade.getAcademicYear() + ")?";

        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa điểm")
                .setMessage(message)
                .setPositiveButton("Xóa", (dialog, which) -> executor.execute(() -> {
                    try {
                        boolean ok = gradeDao.deleteGrade(grade.getId());
                        runOnUiThread(() -> {
                            if (ok) {
                                Toast.makeText(this, "Đã xóa điểm!", Toast.LENGTH_SHORT).show();
                                loadGrades();
                            } else {
                                Toast.makeText(this, "Xóa điểm thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(this, "Không kết nối được CSDL MySQL!", Toast.LENGTH_SHORT).show());
                    }
                }))
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

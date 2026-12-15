package com.nhom9.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.nhom9.studentmanager.dao.CategoryDao;
import com.nhom9.studentmanager.model.Faculty;
import com.nhom9.studentmanager.model.SchoolClass;
import com.nhom9.studentmanager.model.Semester;
import com.nhom9.studentmanager.model.Subject;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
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

        String adminName = getIntent().getStringExtra("admin_name");
        if (adminName != null && !adminName.isEmpty()) {
            tvAdminName.setText("Xin chào, " + adminName);
        }

        findViewById(R.id.btnDashboardBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnLogout).setOnClickListener(v -> finish());

        findViewById(R.id.cardStatFaculty).setOnClickListener(v -> openFacultyListDialog());
        findViewById(R.id.cardStatClass).setOnClickListener(v -> openClassListDialog());
        findViewById(R.id.cardStatStudent).setOnClickListener(v ->
                startActivity(new Intent(this, ManageStudentActivity.class)));
        findViewById(R.id.cardStatSubject).setOnClickListener(v -> openSubjectListDialog());

        findViewById(R.id.btnManageStudent).setOnClickListener(v ->
                startActivity(new Intent(this, ManageStudentActivity.class)));
        findViewById(R.id.btnManageGrade).setOnClickListener(v -> openActivityIfExists(
                "com.nhom9.studentmanager.ManageGradeActivity",
                "Chức năng Quản lý Điểm thi chưa sẵn sàng"));
        findViewById(R.id.btnManageFaculty).setOnClickListener(v -> openFacultyListDialog());
        findViewById(R.id.btnManageClass).setOnClickListener(v -> openClassListDialog());
        findViewById(R.id.btnManageSubject).setOnClickListener(v -> openSubjectListDialog());
        findViewById(R.id.btnManageSemester).setOnClickListener(v -> openSemesterListDialog());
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
                runOnUi(() -> {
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

    private void openFacultyListDialog() {
        if (isLoadingDialog) return;
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<Faculty> list = categoryDao.getAllFaculties();
                List<String> codes = new ArrayList<>();
                List<String> titles = new ArrayList<>();
                List<String> subs = new ArrayList<>();
                for (Faculty f : list) {
                    codes.add(f.getFacultyCode());
                    titles.add(f.getFacultyName());
                    String phone = f.getPhone() != null ? f.getPhone().trim() : "";
                    subs.add(phone.isEmpty() ? "" : "SĐT: " + phone);
                }
                runOnUi(() -> {
                    isLoadingDialog = false;
                    DialogHelper.showListDialog(
                            this,
                            "Danh sách Khoa (" + list.size() + ")",
                            codes, titles, subs,
                            "Chưa có khoa nào.",
                            "+ Thêm khoa",
                            () -> showFacultyDialog(null),
                            i -> showFacultyDialog(list.get(i)),
                            i -> confirmDeleteFaculty(list.get(i))
                    );
                });
            } catch (SQLException e) {
                runOnUi(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showFacultyDialog(Faculty existing) {
        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_faculty, null);
        EditText etCode = view.findViewById(R.id.etFacultyCode);
        EditText etName = view.findViewById(R.id.etFacultyName);
        EditText etPhone = view.findViewById(R.id.etFacultyPhone);

        if (isEdit) {
            etCode.setText(existing.getFacultyCode());
            etName.setText(existing.getFacultyName());
            etPhone.setText(existing.getPhone() != null ? existing.getPhone() : "");
        }

        AlertDialog dialog = DialogHelper.showFormDialog(
                this,
                isEdit ? "Cập nhật Khoa" : "Thêm Khoa mới",
                view,
                "Lưu",
                this::openFacultyListDialog
        );

        Button btnSave = dialog.findViewById(R.id.btnDialogPositive);
        btnSave.setOnClickListener(v -> {
            String code = etCode.getText().toString().trim().toUpperCase(Locale.ROOT);
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            if (code.isEmpty() || name.isEmpty()) {
                showToast("Vui lòng nhập đủ Mã khoa và Tên khoa!");
                return;
            }
            btnSave.setEnabled(false);
            int id = isEdit ? existing.getId() : 0;
            executor.execute(() -> {
                try {
                    if (categoryDao.isFacultyCodeExists(code, id)) {
                        runOnUi(() -> {
                            btnSave.setEnabled(true);
                            showToast("Mã khoa " + code + " đã tồn tại!");
                        });
                        return;
                    }
                    Faculty faculty = new Faculty(id, code, name, phone);
                    boolean ok = isEdit ? categoryDao.updateFaculty(faculty) : categoryDao.insertFaculty(faculty);
                    runOnUi(() -> {
                        if (ok) {
                            showToast(isEdit ? "Cập nhật khoa thành công!" : "Thêm khoa thành công!");
                            dialog.dismiss();
                            loadStatistics();
                            openFacultyListDialog();
                        } else {
                            btnSave.setEnabled(true);
                            showToast("Lưu khoa thất bại!");
                        }
                    });
                } catch (SQLIntegrityConstraintViolationException e) {
                    runOnUi(() -> {
                        btnSave.setEnabled(true);
                        showToast("Mã khoa " + code + " đã tồn tại!");
                    });
                } catch (SQLException e) {
                    runOnUi(() -> btnSave.setEnabled(true));
                    showDbError();
                }
            });
        });
    }

    private void confirmDeleteFaculty(Faculty faculty) {
        DialogHelper.showDeleteDialog(
                this,
                "Xác nhận xóa",
                "Bạn có chắc muốn xóa khoa " + faculty.getFacultyCode() + " - " + faculty.getFacultyName() + "?",
                () -> executor.execute(() -> {
                    try {
                        if (categoryDao.isFacultyInUse(faculty.getId())) {
                            runOnUi(() -> {
                                showToast("Không thể xóa: Khoa này đang có Lớp học hoặc Môn học!");
                                openFacultyListDialog();
                            });
                            return;
                        }
                        boolean deleted = categoryDao.deleteFaculty(faculty.getId());
                        runOnUi(() -> {
                            if (deleted) {
                                showToast("Đã xóa khoa!");
                                loadStatistics();
                                openFacultyListDialog();
                            } else {
                                showToast("Xóa khoa thất bại!");
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Khoa này đang có Lớp học hoặc Môn học!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }),
                this::openFacultyListDialog
        );
    }

    private void openClassListDialog() {
        if (isLoadingDialog) return;
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<SchoolClass> list = categoryDao.getAllClasses();
                List<Faculty> faculties = categoryDao.getAllFaculties();
                Map<Integer, String> facultyMap = buildFacultyMap(faculties);

                List<String> codes = new ArrayList<>();
                List<String> titles = new ArrayList<>();
                List<String> subs = new ArrayList<>();
                for (SchoolClass sc : list) {
                    codes.add(sc.getClassCode());
                    titles.add(sc.getClassName());
                    String teacher = sc.getHomeroomTeacher() != null ? sc.getHomeroomTeacher().trim() : "";
                    String sub = facultyMap.getOrDefault(sc.getFacultyId(), "") + " | Khóa: " + sc.getCourseYear();
                    if (!teacher.isEmpty()) sub += "\nCVHT: " + teacher;
                    subs.add(sub);
                }
                runOnUi(() -> {
                    isLoadingDialog = false;
                    DialogHelper.showListDialog(
                            this,
                            "Danh sách Lớp học (" + list.size() + ")",
                            codes, titles, subs,
                            "Chưa có lớp học nào.",
                            "+ Thêm lớp",
                            () -> showClassDialog(null, faculties),
                            i -> showClassDialog(list.get(i), faculties),
                            i -> confirmDeleteClass(list.get(i))
                    );
                });
            } catch (SQLException e) {
                runOnUi(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showClassDialog(SchoolClass existing, List<Faculty> faculties) {
        if (faculties.isEmpty()) {
            showToast("Chưa có dữ liệu Khoa!");
            return;
        }
        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_class, null);
        EditText etCode = view.findViewById(R.id.etClassCode);
        EditText etName = view.findViewById(R.id.etClassName);
        EditText etYear = view.findViewById(R.id.etCourseYear);
        EditText etTeacher = view.findViewById(R.id.etHomeroomTeacher);
        Spinner spnFaculty = view.findViewById(R.id.spnClassFaculty);
        spnFaculty.setAdapter(DialogHelper.createSpinnerAdapter(this, faculties));

        if (isEdit) {
            etCode.setText(existing.getClassCode());
            etName.setText(existing.getClassName());
            etYear.setText(existing.getCourseYear());
            etTeacher.setText(existing.getHomeroomTeacher() != null ? existing.getHomeroomTeacher() : "");
            spnFaculty.setSelection(findFacultyPosition(faculties, existing.getFacultyId()));
        }

        AlertDialog dialog = DialogHelper.showFormDialog(
                this,
                isEdit ? "Cập nhật Lớp học" : "Thêm Lớp học mới",
                view,
                "Lưu",
                this::openClassListDialog
        );

        Button btnSave = dialog.findViewById(R.id.btnDialogPositive);
        btnSave.setOnClickListener(v -> {
            String code = etCode.getText().toString().trim().toUpperCase(Locale.ROOT);
            String name = etName.getText().toString().trim();
            String year = etYear.getText().toString().trim();
            String teacher = etTeacher.getText().toString().trim();
            Faculty faculty = (Faculty) spnFaculty.getSelectedItem();

            if (code.isEmpty() || name.isEmpty() || year.isEmpty() || faculty == null) {
                showToast("Vui lòng nhập đủ Mã lớp, Tên lớp và Niên khóa!");
                return;
            }
            btnSave.setEnabled(false);
            int id = isEdit ? existing.getId() : 0;
            executor.execute(() -> {
                try {
                    if (categoryDao.isClassCodeExists(code, id)) {
                        runOnUi(() -> {
                            btnSave.setEnabled(true);
                            showToast("Mã lớp " + code + " đã tồn tại!");
                        });
                        return;
                    }
                    SchoolClass sc = new SchoolClass(id, code, name, year, teacher, faculty.getId());
                    boolean ok = isEdit ? categoryDao.updateClass(sc) : categoryDao.insertClass(sc);
                    runOnUi(() -> {
                        if (ok) {
                            showToast(isEdit ? "Cập nhật lớp học thành công!" : "Thêm lớp học thành công!");
                            dialog.dismiss();
                            loadStatistics();
                            openClassListDialog();
                        } else {
                            btnSave.setEnabled(true);
                            showToast("Lưu lớp học thất bại!");
                        }
                    });
                } catch (SQLIntegrityConstraintViolationException e) {
                    runOnUi(() -> {
                        btnSave.setEnabled(true);
                        showToast("Mã lớp " + code + " đã tồn tại!");
                    });
                } catch (SQLException e) {
                    runOnUi(() -> btnSave.setEnabled(true));
                    showDbError();
                }
            });
        });
    }

    private void confirmDeleteClass(SchoolClass sc) {
        DialogHelper.showDeleteDialog(
                this,
                "Xác nhận xóa",
                "Bạn có chắc muốn xóa lớp " + sc.getClassCode() + " - " + sc.getClassName() + "?",
                () -> executor.execute(() -> {
                    try {
                        if (categoryDao.isClassInUse(sc.getId())) {
                            runOnUi(() -> {
                                showToast("Không thể xóa: Lớp học này đang có Sinh viên!");
                                openClassListDialog();
                            });
                            return;
                        }
                        boolean deleted = categoryDao.deleteClass(sc.getId());
                        runOnUi(() -> {
                            if (deleted) {
                                showToast("Đã xóa lớp học!");
                                loadStatistics();
                                openClassListDialog();
                            } else {
                                showToast("Xóa lớp học thất bại!");
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Lớp học này đang có Sinh viên!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }),
                this::openClassListDialog
        );
    }

    private void openSubjectListDialog() {
        if (isLoadingDialog) return;
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<Subject> list = categoryDao.getAllSubjects();
                List<Faculty> faculties = categoryDao.getAllFaculties();
                Map<Integer, String> facultyMap = buildFacultyMap(faculties);

                List<String> codes = new ArrayList<>();
                List<String> titles = new ArrayList<>();
                List<String> subs = new ArrayList<>();
                for (Subject sub : list) {
                    codes.add(sub.getSubjectCode());
                    titles.add(sub.getSubjectName());
                    subs.add(sub.getCredits() + " tín chỉ | " + facultyMap.getOrDefault(sub.getFacultyId(), ""));
                }
                runOnUi(() -> {
                    isLoadingDialog = false;
                    DialogHelper.showListDialog(
                            this,
                            "Danh sách Môn học (" + list.size() + ")",
                            codes, titles, subs,
                            "Chưa có môn học nào.",
                            "+ Thêm môn",
                            () -> showSubjectDialog(null, faculties),
                            i -> showSubjectDialog(list.get(i), faculties),
                            i -> confirmDeleteSubject(list.get(i))
                    );
                });
            } catch (SQLException e) {
                runOnUi(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showSubjectDialog(Subject existing, List<Faculty> faculties) {
        if (faculties.isEmpty()) {
            showToast("Chưa có dữ liệu Khoa!");
            return;
        }
        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_subject, null);
        EditText etCode = view.findViewById(R.id.etSubjectCode);
        EditText etName = view.findViewById(R.id.etSubjectName);
        EditText etCredits = view.findViewById(R.id.etCredits);
        Spinner spnFaculty = view.findViewById(R.id.spnSubjectFaculty);
        spnFaculty.setAdapter(DialogHelper.createSpinnerAdapter(this, faculties));

        if (isEdit) {
            etCode.setText(existing.getSubjectCode());
            etName.setText(existing.getSubjectName());
            etCredits.setText(String.valueOf(existing.getCredits()));
            spnFaculty.setSelection(findFacultyPosition(faculties, existing.getFacultyId()));
        }

        AlertDialog dialog = DialogHelper.showFormDialog(
                this,
                isEdit ? "Cập nhật Môn học" : "Thêm Môn học mới",
                view,
                "Lưu",
                this::openSubjectListDialog
        );

        Button btnSave = dialog.findViewById(R.id.btnDialogPositive);
        btnSave.setOnClickListener(v -> {
            String code = etCode.getText().toString().trim().toUpperCase(Locale.ROOT);
            String name = etName.getText().toString().trim();
            String creditsText = etCredits.getText().toString().trim();
            Faculty faculty = (Faculty) spnFaculty.getSelectedItem();

            if (code.isEmpty() || name.isEmpty() || creditsText.isEmpty() || faculty == null) {
                showToast("Vui lòng nhập đủ Mã môn, Tên môn và Số tín chỉ!");
                return;
            }
            int credits;
            try {
                credits = Integer.parseInt(creditsText);
            } catch (NumberFormatException e) {
                showToast("Số tín chỉ không hợp lệ!");
                return;
            }
            if (credits <= 0 || credits > 20) {
                showToast("Số tín chỉ phải nằm trong khoảng 1 đến 20!");
                return;
            }

            btnSave.setEnabled(false);
            int id = isEdit ? existing.getId() : 0;
            executor.execute(() -> {
                try {
                    if (categoryDao.isSubjectCodeExists(code, id)) {
                        runOnUi(() -> {
                            btnSave.setEnabled(true);
                            showToast("Mã môn " + code + " đã tồn tại!");
                        });
                        return;
                    }
                    Subject subject = new Subject(id, code, name, credits, faculty.getId());
                    boolean ok = isEdit ? categoryDao.updateSubject(subject) : categoryDao.insertSubject(subject);
                    runOnUi(() -> {
                        if (ok) {
                            showToast(isEdit ? "Cập nhật môn học thành công!" : "Thêm môn học thành công!");
                            dialog.dismiss();
                            loadStatistics();
                            openSubjectListDialog();
                        } else {
                            btnSave.setEnabled(true);
                            showToast("Lưu môn học thất bại!");
                        }
                    });
                } catch (SQLIntegrityConstraintViolationException e) {
                    runOnUi(() -> {
                        btnSave.setEnabled(true);
                        showToast("Mã môn " + code + " đã tồn tại!");
                    });
                } catch (SQLException e) {
                    runOnUi(() -> btnSave.setEnabled(true));
                    showDbError();
                }
            });
        });
    }

    private void confirmDeleteSubject(Subject subject) {
        DialogHelper.showDeleteDialog(
                this,
                "Xác nhận xóa",
                "Bạn có chắc muốn xóa môn " + subject.getSubjectCode() + " - " + subject.getSubjectName() + "?",
                () -> executor.execute(() -> {
                    try {
                        if (categoryDao.isSubjectInUse(subject.getId())) {
                            runOnUi(() -> {
                                showToast("Không thể xóa: Môn học này đang có dữ liệu Điểm thi!");
                                openSubjectListDialog();
                            });
                            return;
                        }
                        boolean deleted = categoryDao.deleteSubject(subject.getId());
                        runOnUi(() -> {
                            if (deleted) {
                                showToast("Đã xóa môn học!");
                                loadStatistics();
                                openSubjectListDialog();
                            } else {
                                showToast("Xóa môn học thất bại!");
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Môn học này đang có dữ liệu Điểm thi!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }),
                this::openSubjectListDialog
        );
    }

    private void openSemesterListDialog() {
        if (isLoadingDialog) return;
        isLoadingDialog = true;
        executor.execute(() -> {
            try {
                List<Semester> list = categoryDao.getAllSemesters();
                List<String> codes = new ArrayList<>();
                List<String> titles = new ArrayList<>();
                List<String> subs = new ArrayList<>();
                for (Semester s : list) {
                    codes.add(s.getSemesterCode());
                    titles.add(s.getSemesterName());
                    subs.add("Năm học: " + s.getAcademicYear());
                }
                runOnUi(() -> {
                    isLoadingDialog = false;
                    DialogHelper.showListDialog(
                            this,
                            "Danh sách Học kỳ (" + list.size() + ")",
                            codes, titles, subs,
                            "Chưa có học kỳ nào.",
                            "+ Thêm học kỳ",
                            () -> showSemesterDialog(null),
                            i -> showSemesterDialog(list.get(i)),
                            i -> confirmDeleteSemester(list.get(i))
                    );
                });
            } catch (SQLException e) {
                runOnUi(() -> isLoadingDialog = false);
                showDbError();
            }
        });
    }

    private void showSemesterDialog(Semester existing) {
        boolean isEdit = existing != null;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_semester, null);
        EditText etCode = view.findViewById(R.id.etSemesterCode);
        EditText etName = view.findViewById(R.id.etSemesterName);
        EditText etYear = view.findViewById(R.id.etAcademicYear);

        if (isEdit) {
            etCode.setText(existing.getSemesterCode());
            etName.setText(existing.getSemesterName());
            etYear.setText(existing.getAcademicYear());
        }

        AlertDialog dialog = DialogHelper.showFormDialog(
                this,
                isEdit ? "Cập nhật Học kỳ" : "Thêm Học kỳ mới",
                view,
                "Lưu",
                this::openSemesterListDialog
        );

        Button btnSave = dialog.findViewById(R.id.btnDialogPositive);
        btnSave.setOnClickListener(v -> {
            String code = etCode.getText().toString().trim().toUpperCase(Locale.ROOT);
            String name = etName.getText().toString().trim();
            String year = etYear.getText().toString().trim();
            if (code.isEmpty() || name.isEmpty() || year.isEmpty()) {
                showToast("Vui lòng nhập đủ Mã học kỳ, Tên học kỳ và Năm học!");
                return;
            }
            btnSave.setEnabled(false);
            int id = isEdit ? existing.getId() : 0;
            executor.execute(() -> {
                try {
                    if (categoryDao.isSemesterCodeExists(code, id)) {
                        runOnUi(() -> {
                            btnSave.setEnabled(true);
                            showToast("Mã học kỳ " + code + " đã tồn tại!");
                        });
                        return;
                    }
                    Semester semester = new Semester(id, code, name, year);
                    boolean ok = isEdit ? categoryDao.updateSemester(semester) : categoryDao.insertSemester(semester);
                    runOnUi(() -> {
                        if (ok) {
                            showToast(isEdit ? "Cập nhật học kỳ thành công!" : "Thêm học kỳ thành công!");
                            dialog.dismiss();
                            openSemesterListDialog();
                        } else {
                            btnSave.setEnabled(true);
                            showToast("Lưu học kỳ thất bại!");
                        }
                    });
                } catch (SQLIntegrityConstraintViolationException e) {
                    runOnUi(() -> {
                        btnSave.setEnabled(true);
                        showToast("Mã học kỳ " + code + " đã tồn tại!");
                    });
                } catch (SQLException e) {
                    runOnUi(() -> btnSave.setEnabled(true));
                    showDbError();
                }
            });
        });
    }

    private void confirmDeleteSemester(Semester semester) {
        DialogHelper.showDeleteDialog(
                this,
                "Xác nhận xóa",
                "Bạn có chắc muốn xóa học kỳ " + semester.getSemesterCode() + " - " + semester.getSemesterName() + "?",
                () -> executor.execute(() -> {
                    try {
                        if (categoryDao.isSemesterInUse(semester.getId())) {
                            runOnUi(() -> {
                                showToast("Không thể xóa: Học kỳ này đang có dữ liệu Điểm thi!");
                                openSemesterListDialog();
                            });
                            return;
                        }
                        boolean deleted = categoryDao.deleteSemester(semester.getId());
                        runOnUi(() -> {
                            if (deleted) {
                                showToast("Đã xóa học kỳ!");
                                openSemesterListDialog();
                            } else {
                                showToast("Xóa học kỳ thất bại!");
                            }
                        });
                    } catch (SQLIntegrityConstraintViolationException e) {
                        showToast("Không thể xóa: Học kỳ này đang có dữ liệu Điểm thi!");
                    } catch (SQLException e) {
                        showDbError();
                    }
                }),
                this::openSemesterListDialog
        );
    }

    private int findFacultyPosition(List<Faculty> faculties, int facultyId) {
        for (int i = 0; i < faculties.size(); i++) {
            if (faculties.get(i).getId() == facultyId) return i;
        }
        return 0;
    }

    private Map<Integer, String> buildFacultyMap(List<Faculty> faculties) {
        Map<Integer, String> map = new HashMap<>();
        for (Faculty f : faculties) {
            map.put(f.getId(), f.getFacultyName());
        }
        return map;
    }

    private void runOnUi(Runnable action) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                action.run();
            }
        });
    }

    private void showToast(String message) {
        runOnUi(() -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show());
    }

    private void showDbError() {
        showToast("Không kết nối được CSDL MySQL!");
    }

    private void openActivityIfExists(String className, String fallbackMessage) {
        try {
            startActivity(new Intent(this, Class.forName(className)));
        } catch (ClassNotFoundException e) {
            showToast(fallbackMessage);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

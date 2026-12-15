package com.nhom9.studentmanager;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom9.studentmanager.adapter.StudentAdapter;
import com.nhom9.studentmanager.dao.CategoryDao;
import com.nhom9.studentmanager.dao.StudentDao;
import com.nhom9.studentmanager.model.SchoolClass;
import com.nhom9.studentmanager.model.Student;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManageStudentActivity extends AppCompatActivity {

    private EditText edtAdminSearchStudent;
    private StudentDao studentDao;
    private CategoryDao categoryDao;
    private StudentAdapter adapter;
    private final List<SchoolClass> classList = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_student);

        studentDao = new StudentDao();
        categoryDao = new CategoryDao();

        edtAdminSearchStudent = findViewById(R.id.edtAdminSearchStudent);
        RecyclerView rvManageStudents = findViewById(R.id.rvManageStudents);

        findViewById(R.id.btnBackManageStudent).setOnClickListener(v -> finish());
        findViewById(R.id.btnAdminSearchStudent).setOnClickListener(v -> loadStudents());
        findViewById(R.id.btnAddStudent).setOnClickListener(v -> showStudentDialog(null));

        adapter = new StudentAdapter(true, new StudentAdapter.OnStudentActionListener() {
            @Override
            public void onItemClick(Student student) {
                Intent intent = new Intent(ManageStudentActivity.this, StudentDetailActivity.class);
                intent.putExtra("STUDENT_DATA", student);
                startActivity(intent);
            }

            @Override
            public void onEditClick(Student student) {
                showStudentDialog(student);
            }

            @Override
            public void onDeleteClick(Student student) {
                confirmDeleteStudent(student);
            }
        });

        rvManageStudents.setLayoutManager(new LinearLayoutManager(this));
        rvManageStudents.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadInitialData();
    }

    private void loadInitialData() {
        String kw = edtAdminSearchStudent.getText().toString();
        executor.execute(() -> {
            try {
                List<SchoolClass> classes = categoryDao.getAllClasses();
                List<Student> students = studentDao.searchStudents(kw, 0, 0);
                runOnUi(() -> {
                    classList.clear();
                    classList.addAll(classes);
                    adapter.setData(students);
                });
            } catch (Exception e) {
                showToast("Không kết nối được CSDL MySQL!");
            }
        });
    }

    private void loadStudents() {
        String kw = edtAdminSearchStudent.getText().toString();
        executor.execute(() -> {
            try {
                List<Student> students = studentDao.searchStudents(kw, 0, 0);
                runOnUi(() -> adapter.setData(students));
            } catch (Exception e) {
                showToast("Không kết nối được CSDL MySQL!");
            }
        });
    }

    private void showStudentDialog(Student existingStudent) {
        if (classList.isEmpty()) {
            showToast("Chưa có danh sách Lớp học!");
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_student, null);
        EditText edtCode = view.findViewById(R.id.edtDialogStudentCode);
        EditText edtName = view.findViewById(R.id.edtDialogFullName);
        RadioGroup rgGender = view.findViewById(R.id.rgDialogGender);
        RadioButton rbMale = view.findViewById(R.id.rbMale);
        RadioButton rbFemale = view.findViewById(R.id.rbFemale);
        EditText edtDob = view.findViewById(R.id.edtDialogDob);
        Spinner spnClass = view.findViewById(R.id.spnDialogClass);
        EditText edtPhone = view.findViewById(R.id.edtDialogPhone);
        EditText edtEmail = view.findViewById(R.id.edtDialogEmail);
        EditText edtAddress = view.findViewById(R.id.edtDialogAddress);
        Spinner spnStatus = view.findViewById(R.id.spnDialogStatus);

        spnClass.setAdapter(DialogHelper.createSpinnerAdapter(this, classList));
        String[] statuses = {"Đang học", "Bảo lưu", "Tốt nghiệp"};
        spnStatus.setAdapter(DialogHelper.createSpinnerAdapter(this, statuses));

        edtDob.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (picker, year, month, day) ->
                    edtDob.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)),
                    cal.get(Calendar.YEAR) - 20, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        boolean isEdit = existingStudent != null;
        if (isEdit) {
            edtCode.setText(existingStudent.getStudentCode());
            edtName.setText(existingStudent.getFullName());
            if ("Nữ".equalsIgnoreCase(existingStudent.getGender())) rbFemale.setChecked(true);
            else rbMale.setChecked(true);
            edtDob.setText(existingStudent.getDob());
            edtPhone.setText(existingStudent.getPhone());
            edtEmail.setText(existingStudent.getEmail());
            edtAddress.setText(existingStudent.getAddress());

            for (int i = 0; i < classList.size(); i++) {
                if (classList.get(i).getId() == existingStudent.getClassId()) {
                    spnClass.setSelection(i);
                    break;
                }
            }
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equalsIgnoreCase(existingStudent.getStatus())) {
                    spnStatus.setSelection(i);
                    break;
                }
            }
        }

        AlertDialog dialog = DialogHelper.showFormDialog(
                this,
                isEdit ? "Cập nhật Sinh viên" : "Thêm Sinh viên mới",
                view,
                "Lưu",
                null
        );

        Button btnSave = dialog.findViewById(R.id.btnDialogPositive);
        btnSave.setOnClickListener(v -> {
            String code = edtCode.getText().toString().trim().toUpperCase(Locale.ROOT);
            String name = edtName.getText().toString().trim();
            String dob = edtDob.getText().toString().trim();

            if (code.isEmpty() || name.isEmpty()) {
                showToast("Vui lòng nhập đủ Mã SV và Họ tên!");
                return;
            }
            if (dob.isEmpty()) {
                showToast("Vui lòng chọn Ngày sinh!");
                return;
            }

            Student st = new Student();
            if (isEdit) st.setId(existingStudent.getId());
            st.setStudentCode(code);
            st.setFullName(name);
            st.setGender(rgGender.getCheckedRadioButtonId() == R.id.rbFemale ? "Nữ" : "Nam");
            st.setDob(dob);
            st.setClassId(((SchoolClass) spnClass.getSelectedItem()).getId());
            st.setPhone(edtPhone.getText().toString().trim());
            st.setEmail(edtEmail.getText().toString().trim());
            st.setAddress(edtAddress.getText().toString().trim());
            st.setStatus(spnStatus.getSelectedItem().toString());

            btnSave.setEnabled(false);
            executor.execute(() -> {
                try {
                    int excludeId = isEdit ? existingStudent.getId() : 0;
                    if (studentDao.isStudentCodeExists(code, excludeId)) {
                        runOnUi(() -> {
                            btnSave.setEnabled(true);
                            showToast("Mã SV " + code + " đã tồn tại!");
                        });
                        return;
                    }
                    boolean ok = isEdit ? studentDao.updateStudent(st) : studentDao.insertStudent(st);
                    runOnUi(() -> {
                        if (ok) {
                            showToast(isEdit ? "Cập nhật thành công!" : "Thêm mới thành công!");
                            dialog.dismiss();
                            loadStudents();
                        } else {
                            btnSave.setEnabled(true);
                            showToast("Thao tác thất bại!");
                        }
                    });
                } catch (Exception e) {
                    runOnUi(() -> {
                        btnSave.setEnabled(true);
                        showToast("Lỗi MySQL: " + e.getMessage());
                    });
                }
            });
        });
    }

    private void confirmDeleteStudent(Student student) {
        DialogHelper.showDeleteDialog(
                this,
                "Xác nhận xóa",
                "Bạn có chắc muốn xóa sinh viên " + student.getStudentCode() + " - " + student.getFullName()
                        + "?\n(Toàn bộ điểm thi của SV này cũng sẽ bị xóa)",
                () -> executor.execute(() -> {
                    try {
                        boolean ok = studentDao.deleteStudent(student.getId());
                        runOnUi(() -> {
                            if (ok) {
                                showToast("Đã xóa sinh viên!");
                                loadStudents();
                            }
                        });
                    } catch (Exception e) {
                        showToast("Lỗi khi xóa: " + e.getMessage());
                    }
                }),
                null
        );
    }

    private void runOnUi(Runnable action) {
        runOnUiThread(() -> {
            if (!isFinishing() && !isDestroyed()) {
                action.run();
            }
        });
    }

    private void showToast(String msg) {
        runOnUi(() -> Toast.makeText(this, msg, Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}

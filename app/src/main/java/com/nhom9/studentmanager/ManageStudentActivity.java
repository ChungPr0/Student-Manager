package com.nhom9.studentmanager;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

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
    private Button btnAdminSearchStudent, btnAddStudent;
    private RecyclerView rvManageStudents;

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
        btnAdminSearchStudent = findViewById(R.id.btnAdminSearchStudent);
        btnAddStudent = findViewById(R.id.btnAddStudent);
        rvManageStudents = findViewById(R.id.rvManageStudents);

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

        btnAdminSearchStudent.setOnClickListener(v -> loadStudents());
        btnAddStudent.setOnClickListener(v -> showStudentDialog(null));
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
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    classList.clear();
                    classList.addAll(classes);
                    adapter.setData(students);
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

    private void loadStudents() {
        String kw = edtAdminSearchStudent.getText().toString();
        executor.execute(() -> {
            try {
                List<Student> students = studentDao.searchStudents(kw, 0, 0);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    adapter.setData(students);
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

    private void showStudentDialog(Student existingStudent) {
        if (classList.isEmpty()) {
            Toast.makeText(this, "Chưa có danh sách Lớp học!", Toast.LENGTH_SHORT).show();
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

        ArrayAdapter<SchoolClass> classAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, classList);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnClass.setAdapter(classAdapter);

        String[] statuses = {"Đang học", "Bảo lưu", "Tốt nghiệp"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStatus.setAdapter(statusAdapter);

        edtDob.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            new DatePickerDialog(this, (datePicker, year, month, day) -> {
                String formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                edtDob.setText(formatted);
            }, cal.get(Calendar.YEAR) - 20, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        });

        boolean isEdit = (existingStudent != null);
        if (isEdit) {
            edtCode.setText(existingStudent.getStudentCode());
            edtName.setText(existingStudent.getFullName());
            if ("Nữ".equalsIgnoreCase(existingStudent.getGender())) {
                rbFemale.setChecked(true);
            } else {
                rbMale.setChecked(true);
            }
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

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Cập nhật Sinh viên" : "Thêm Sinh viên mới")
                .setView(view)
                .setPositiveButton("Lưu", null)
                .setNegativeButton("Hủy", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String code = edtCode.getText().toString().trim().toUpperCase();
                String name = edtName.getText().toString().trim();
                String dob = edtDob.getText().toString().trim();

                if (code.isEmpty() || name.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đủ Mã SV và Họ tên!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (dob.isEmpty()) {
                    Toast.makeText(this, "Vui lòng chọn Ngày sinh!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String gender = (rgGender.getCheckedRadioButtonId() == R.id.rbFemale) ? "Nữ" : "Nam";
                SchoolClass selectedClass = (SchoolClass) spnClass.getSelectedItem();
                String phone = edtPhone.getText().toString().trim();
                String email = edtEmail.getText().toString().trim();
                String address = edtAddress.getText().toString().trim();
                String status = spnStatus.getSelectedItem().toString();

                Student st = new Student();
                if (isEdit) {
                    st.setId(existingStudent.getId());
                }
                st.setStudentCode(code);
                st.setFullName(name);
                st.setGender(gender);
                st.setDob(dob);
                st.setClassId(selectedClass.getId());
                st.setPhone(phone);
                st.setEmail(email);
                st.setAddress(address);
                st.setStatus(status);

                executor.execute(() -> {
                    try {
                        int excludeId = isEdit ? existingStudent.getId() : 0;
                        if (studentDao.isStudentCodeExists(code, excludeId)) {
                            runOnUiThread(() -> Toast.makeText(this, "Mã SV " + code + " đã tồn tại!", Toast.LENGTH_SHORT).show());
                            return;
                        }

                        boolean success = isEdit ? studentDao.updateStudent(st) : studentDao.insertStudent(st);
                        runOnUiThread(() -> {
                            if (success) {
                                Toast.makeText(this, isEdit ? "Cập nhật thành công!" : "Thêm mới thành công!", Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                                loadStudents();
                            } else {
                                Toast.makeText(this, "Thao tác thất bại!", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(this, "Lỗi MySQL: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                });
            });
        });

        dialog.show();
    }

    private void confirmDeleteStudent(Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa sinh viên " + student.getStudentCode() + " - " + student.getFullName() + "?\n(Toàn bộ điểm thi của SV này cũng sẽ bị xóa)")
                .setPositiveButton("Xóa", (dialog, which) -> executor.execute(() -> {
                    try {
                        boolean ok = studentDao.deleteStudent(student.getId());
                        runOnUiThread(() -> {
                            if (ok) {
                                Toast.makeText(this, "Đã xóa sinh viên!", Toast.LENGTH_SHORT).show();
                                loadStudents();
                            }
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> Toast.makeText(this, "Lỗi khi xóa: " + e.getMessage(), Toast.LENGTH_SHORT).show());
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
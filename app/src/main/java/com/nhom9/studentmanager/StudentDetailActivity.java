package com.nhom9.studentmanager;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.nhom9.studentmanager.model.Student;

public class StudentDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        Student st = (Student) getIntent().getSerializableExtra("STUDENT_DATA");
        if (st == null) {
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvDetailCode)).setText("Mã SV: " + st.getStudentCode());
        ((TextView) findViewById(R.id.tvDetailName)).setText(st.getFullName());
        ((TextView) findViewById(R.id.tvDetailGender)).setText("Giới tính: " + st.getGender());
        ((TextView) findViewById(R.id.tvDetailDob)).setText("Ngày sinh: " + (st.getDob() != null ? st.getDob() : "Chưa cập nhật"));
        ((TextView) findViewById(R.id.tvDetailClass)).setText("Lớp hành chính: " + st.getClassName() + " (" + st.getClassCode() + ")");
        ((TextView) findViewById(R.id.tvDetailFaculty)).setText("Khoa: " + st.getFacultyName());
        ((TextView) findViewById(R.id.tvDetailTeacher)).setText("Cố vấn học tập: " + (st.getHomeroomTeacher() != null ? st.getHomeroomTeacher() : ""));
        ((TextView) findViewById(R.id.tvDetailPhone)).setText("Số điện thoại: " + (st.getPhone() != null ? st.getPhone() : ""));
        ((TextView) findViewById(R.id.tvDetailEmail)).setText("Email: " + (st.getEmail() != null ? st.getEmail() : ""));
        ((TextView) findViewById(R.id.tvDetailAddress)).setText("Quê quán: " + (st.getAddress() != null ? st.getAddress() : ""));

        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        tvStatus.setText("Trạng thái học tập: " + st.getStatus());
        tvStatus.setTextColor(ContextCompat.getColor(
                this,
                "Đang học".equalsIgnoreCase(st.getStatus()) ? R.color.green : R.color.orange
        ));

        Button btnViewGrades = findViewById(R.id.btnViewStudentGrades);
        btnViewGrades.setOnClickListener(v -> {
            try {
                Class<?> gradeCls = Class.forName("com.nhom9.studentmanager.GradeLookupActivity");
                Intent intent = new Intent(this, gradeCls);
                intent.putExtra("STUDENT_CODE", st.getStudentCode());
                startActivity(intent);
            } catch (ClassNotFoundException e) {
                Toast.makeText(this, "Màn hình Tra cứu điểm đang được TV3 hoàn thiện!", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.btnDetailHeaderBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnBackFromDetail).setOnClickListener(v -> finish());
    }
}

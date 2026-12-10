package com.nhom9.studentmanager.dao;

import com.nhom9.studentmanager.database.MySqlHelper;
import com.nhom9.studentmanager.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {

    public List<Student> searchStudents(String keyword, int facultyId, int classId) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.*, c.class_code, c.class_name, c.homeroom_teacher, c.faculty_id, f.faculty_name " +
                "FROM students s " +
                "JOIN school_classes c ON s.class_id = c.id " +
                "JOIN faculties f ON c.faculty_id = f.id " +
                "WHERE (s.student_code LIKE ? OR s.full_name LIKE ?) " +
                "  AND (? = 0 OR c.faculty_id = ?) " +
                "  AND (? = 0 OR s.class_id = ?) " +
                "ORDER BY s.student_code ASC";

        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setInt(3, facultyId);
            ps.setInt(4, facultyId);
            ps.setInt(5, classId);
            ps.setInt(6, classId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractStudent(rs));
                }
            }
        }
        return list;
    }

    public Student findByStudentCode(String studentCode) throws SQLException {
        String sql = "SELECT s.*, c.class_code, c.class_name, c.homeroom_teacher, c.faculty_id, f.faculty_name " +
                "FROM students s " +
                "JOIN school_classes c ON s.class_id = c.id " +
                "JOIN faculties f ON c.faculty_id = f.id " +
                "WHERE LOWER(s.student_code) = LOWER(?)";

        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentCode == null ? "" : studentCode.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return extractStudent(rs);
                }
            }
        }
        return null;
    }

    private Student extractStudent(ResultSet rs) throws SQLException {
        Student st = new Student();
        st.setId(rs.getInt("id"));
        st.setStudentCode(rs.getString("student_code"));
        st.setFullName(rs.getString("full_name"));
        st.setGender(rs.getString("gender"));
        st.setDob(rs.getString("dob"));
        st.setPhone(rs.getString("phone"));
        st.setEmail(rs.getString("email"));
        st.setAddress(rs.getString("address"));
        st.setStatus(rs.getString("status"));
        st.setClassId(rs.getInt("class_id"));
        st.setClassCode(rs.getString("class_code"));
        st.setClassName(rs.getString("class_name"));
        st.setHomeroomTeacher(rs.getString("homeroom_teacher"));
        st.setFacultyId(rs.getInt("faculty_id"));
        st.setFacultyName(rs.getString("faculty_name"));
        return st;
    }

    public boolean isStudentCodeExists(String studentCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE student_code = ? AND id != ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentCode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean insertStudent(Student st) throws SQLException {
        String sql = "INSERT INTO students (student_code, full_name, gender, dob, phone, email, address, status, class_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st.getStudentCode().trim().toUpperCase());
            ps.setString(2, st.getFullName().trim());
            ps.setString(3, st.getGender());
            ps.setString(4, (st.getDob() == null || st.getDob().isEmpty()) ? null : st.getDob());
            ps.setString(5, st.getPhone());
            ps.setString(6, st.getEmail());
            ps.setString(7, st.getAddress());
            ps.setString(8, st.getStatus());
            ps.setInt(9, st.getClassId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStudent(Student st) throws SQLException {
        String sql = "UPDATE students SET student_code=?, full_name=?, gender=?, dob=?, phone=?, email=?, address=?, status=?, class_id=? " +
                "WHERE id=?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st.getStudentCode().trim().toUpperCase());
            ps.setString(2, st.getFullName().trim());
            ps.setString(3, st.getGender());
            ps.setString(4, (st.getDob() == null || st.getDob().isEmpty()) ? null : st.getDob());
            ps.setString(5, st.getPhone());
            ps.setString(6, st.getEmail());
            ps.setString(7, st.getAddress());
            ps.setString(8, st.getStatus());
            ps.setInt(9, st.getClassId());
            ps.setInt(10, st.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteStudent(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
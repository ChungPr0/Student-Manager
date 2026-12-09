package com.nhom9.studentmanager.dao;

import com.nhom9.studentmanager.database.MySqlHelper;
import com.nhom9.studentmanager.model.Grade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class GradeDao {

    /**
     * Lấy danh sách điểm theo Mã Sinh viên và Mã Học kỳ (Client Tra cứu điểm)
     * @param studentCode Mã SV (VD: SV23001)
     * @param semesterId  ID học kỳ (0: lấy tất cả học kỳ)
     */
    public List<Grade> getGradesByStudentAndSemester(String studentCode, int semesterId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT g.*, st.student_code, st.full_name, sub.subject_code, sub.subject_name, sub.credits, " +
                "sem.semester_code, sem.semester_name, sem.academic_year " +
                "FROM grades g " +
                "JOIN students st ON g.student_id = st.id " +
                "JOIN subjects sub ON g.subject_id = sub.id " +
                "JOIN semesters sem ON g.semester_id = sem.id " +
                "WHERE LOWER(st.student_code) = LOWER(?) " +
                "  AND (? = 0 OR g.semester_id = ?) " +
                "ORDER BY sem.id DESC, sub.subject_code ASC";

        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentCode == null ? "" : studentCode.trim());
            ps.setInt(2, semesterId);
            ps.setInt(3, semesterId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractGradeFromResultSet(rs));
                }
            }
        }
        return list;
    }

    /**
     * Tìm kiếm danh sách điểm dành cho Admin (lọc theo từ khóa sinh viên & học kỳ)
     */
    public List<Grade> searchGrades(String keyword, int semesterId) throws SQLException {
        List<Grade> list = new ArrayList<>();
        String sql = "SELECT g.*, st.student_code, st.full_name, sub.subject_code, sub.subject_name, sub.credits, " +
                "sem.semester_code, sem.semester_name, sem.academic_year " +
                "FROM grades g " +
                "JOIN students st ON g.student_id = st.id " +
                "JOIN subjects sub ON g.subject_id = sub.id " +
                "JOIN semesters sem ON g.semester_id = sem.id " +
                "WHERE (st.student_code LIKE ? OR st.full_name LIKE ?) " +
                "  AND (? = 0 OR g.semester_id = ?) " +
                "ORDER BY g.id DESC";

        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String kw = "%" + (keyword == null ? "" : keyword.trim()) + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setInt(3, semesterId);
            ps.setInt(4, semesterId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(extractGradeFromResultSet(rs));
                }
            }
        }
        return list;
    }

    /**
     * Kiểm tra môn học đã có điểm cho sinh viên trong học kỳ chưa (tránh trùng UNIQUE(student_id, subject_id, semester_id))
     */
    public boolean isGradeExists(int studentId, int subjectId, int semesterId, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM grades WHERE student_id = ? AND subject_id = ? AND semester_id = ? AND id != ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, subjectId);
            ps.setInt(3, semesterId);
            ps.setInt(4, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    /**
     * Thêm mới điểm thi
     */
    public boolean insertGrade(Grade g) throws SQLException {
        g.calculateTotalAndLetter();
        String sql = "INSERT INTO grades (student_id, subject_id, semester_id, attendance_score, midterm_score, final_score, total_score, letter_grade, pass_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, g.getStudentId());
            ps.setInt(2, g.getSubjectId());
            ps.setInt(3, g.getSemesterId());
            ps.setFloat(4, g.getAttendanceScore());
            ps.setFloat(5, g.getMidtermScore());
            ps.setFloat(6, g.getFinalScore());
            ps.setFloat(7, g.getTotalScore());
            ps.setString(8, g.getLetterGrade());
            ps.setString(9, g.getPassStatus());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Cập nhật điểm thi
     */
    public boolean updateGrade(Grade g) throws SQLException {
        g.calculateTotalAndLetter();
        String sql = "UPDATE grades SET attendance_score=?, midterm_score=?, final_score=?, total_score=?, letter_grade=?, pass_status=? " +
                "WHERE id=?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setFloat(1, g.getAttendanceScore());
            ps.setFloat(2, g.getMidtermScore());
            ps.setFloat(3, g.getFinalScore());
            ps.setFloat(4, g.getTotalScore());
            ps.setString(5, g.getLetterGrade());
            ps.setString(6, g.getPassStatus());
            ps.setInt(7, g.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa điểm thi theo ID
     */
    public boolean deleteGrade(int id) throws SQLException {
        String sql = "DELETE FROM grades WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Hàm quy đổi điểm hệ 10 sang Điểm chữ (A, B, C, D, F)
     */
    public String getLetterGrade(float totalScore) {
        return Grade.convertToLetterGrade(totalScore);
    }

    /**
     * Hàm quy đổi điểm sang Trạng thái Đạt / Học lại
     */
    public String getPassStatus(float totalScore) {
        return Grade.convertToPassStatus(totalScore);
    }

    /**
     * Tính GPA tích lũy hệ 10 từ danh sách điểm
     */
    public float calculateGPA10(List<Grade> grades) {
        if (grades == null || grades.isEmpty()) return 0.0f;
        float totalWeightedScore = 0.0f;
        int totalCredits = 0;
        for (Grade g : grades) {
            totalWeightedScore += g.getTotalScore() * g.getCredits();
            totalCredits += g.getCredits();
        }
        if (totalCredits == 0) return 0.0f;
        return Math.round((totalWeightedScore / totalCredits) * 100.0f) / 100.0f;
    }

    /**
     * Tính GPA tích lũy hệ 4 từ danh sách điểm
     */
    public float calculateGPA4(List<Grade> grades) {
        if (grades == null || grades.isEmpty()) return 0.0f;
        float totalWeightedGpa4 = 0.0f;
        int totalCredits = 0;
        for (Grade g : grades) {
            float gpa4 = Grade.convertToGpa4(g.getLetterGrade());
            totalWeightedGpa4 += gpa4 * g.getCredits();
            totalCredits += g.getCredits();
        }
        if (totalCredits == 0) return 0.0f;
        return Math.round((totalWeightedGpa4 / totalCredits) * 100.0f) / 100.0f;
    }

    /**
     * Tính tổng số tín chỉ tích lũy (các môn đạt)
     */
    public int calculateEarnedCredits(List<Grade> grades) {
        if (grades == null || grades.isEmpty()) return 0;
        int earnedCredits = 0;
        for (Grade g : grades) {
            if ("Đạt".equalsIgnoreCase(g.getPassStatus()) || !"F".equalsIgnoreCase(g.getLetterGrade())) {
                earnedCredits += g.getCredits();
            }
        }
        return earnedCredits;
    }

    /**
     * Trích xuất đối tượng Grade từ ResultSet
     */
    private Grade extractGradeFromResultSet(ResultSet rs) throws SQLException {
        Grade g = new Grade();
        g.setId(rs.getInt("id"));
        g.setStudentId(rs.getInt("student_id"));
        g.setSubjectId(rs.getInt("subject_id"));
        g.setSemesterId(rs.getInt("semester_id"));
        g.setAttendanceScore(rs.getFloat("attendance_score"));
        g.setMidtermScore(rs.getFloat("midterm_score"));
        g.setFinalScore(rs.getFloat("final_score"));
        g.setTotalScore(rs.getFloat("total_score"));
        g.setLetterGrade(rs.getString("letter_grade"));
        g.setPassStatus(rs.getString("pass_status"));

        g.setStudentCode(rs.getString("student_code"));
        g.setStudentName(rs.getString("full_name"));
        g.setSubjectCode(rs.getString("subject_code"));
        g.setSubjectName(rs.getString("subject_name"));
        g.setCredits(rs.getInt("credits"));
        g.setSemesterCode(rs.getString("semester_code"));
        g.setSemesterName(rs.getString("semester_name"));
        g.setAcademicYear(rs.getString("academic_year"));
        return g;
    }
}

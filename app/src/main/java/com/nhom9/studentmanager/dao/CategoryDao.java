package com.nhom9.studentmanager.dao;

import com.nhom9.studentmanager.database.MySqlHelper;
import com.nhom9.studentmanager.model.Faculty;
import com.nhom9.studentmanager.model.SchoolClass;
import com.nhom9.studentmanager.model.Semester;
import com.nhom9.studentmanager.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDao {

    public List<Faculty> getAllFaculties() throws SQLException {
        List<Faculty> list = new ArrayList<>();
        String sql = "SELECT id, faculty_code, faculty_name, phone " +
                "FROM faculties " +
                "ORDER BY faculty_name ASC";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Faculty(
                        rs.getInt("id"),
                        rs.getString("faculty_code"),
                        rs.getString("faculty_name"),
                        rs.getString("phone")
                ));
            }
        }
        return list;
    }

    public List<SchoolClass> getAllClasses() throws SQLException {
        List<SchoolClass> list = new ArrayList<>();
        String sql = "SELECT id, class_code, class_name, course_year, homeroom_teacher, faculty_id " +
                "FROM school_classes " +
                "ORDER BY class_code ASC";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new SchoolClass(
                        rs.getInt("id"),
                        rs.getString("class_code"),
                        rs.getString("class_name"),
                        rs.getString("course_year"),
                        rs.getString("homeroom_teacher"),
                        rs.getInt("faculty_id")
                ));
            }
        }
        return list;
    }

    public List<SchoolClass> getClassesByFaculty(int facultyId) throws SQLException {
        if (facultyId <= 0) {
            return getAllClasses();
        }
        List<SchoolClass> list = new ArrayList<>();
        String sql = "SELECT id, class_code, class_name, course_year, homeroom_teacher, faculty_id " +
                "FROM school_classes " +
                "WHERE faculty_id = ? " +
                "ORDER BY class_code ASC";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SchoolClass(
                            rs.getInt("id"),
                            rs.getString("class_code"),
                            rs.getString("class_name"),
                            rs.getString("course_year"),
                            rs.getString("homeroom_teacher"),
                            rs.getInt("faculty_id")
                    ));
                }
            }
        }
        return list;
    }

    public List<Semester> getAllSemesters() throws SQLException {
        List<Semester> list = new ArrayList<>();
        String sql = "SELECT id, semester_code, semester_name, academic_year " +
                "FROM semesters " +
                "ORDER BY id DESC";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Semester(
                        rs.getInt("id"),
                        rs.getString("semester_code"),
                        rs.getString("semester_name"),
                        rs.getString("academic_year")
                ));
            }
        }
        return list;
    }

    public List<Subject> getAllSubjects() throws SQLException {
        List<Subject> list = new ArrayList<>();
        String sql = "SELECT id, subject_code, subject_name, credits, faculty_id " +
                "FROM subjects " +
                "ORDER BY subject_code ASC";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Subject(
                        rs.getInt("id"),
                        rs.getString("subject_code"),
                        rs.getString("subject_name"),
                        rs.getInt("credits"),
                        rs.getInt("faculty_id")
                ));
            }
        }
        return list;
    }

    public boolean isFacultyCodeExists(String facultyCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM faculties WHERE LOWER(faculty_code) = LOWER(?) AND id != ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, facultyCode == null ? "" : facultyCode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean insertFaculty(Faculty faculty) throws SQLException {
        String sql = "INSERT INTO faculties (faculty_code, faculty_name, phone) VALUES (?, ?, ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, faculty.getFacultyCode());
            ps.setString(2, faculty.getFacultyName());
            ps.setString(3, faculty.getPhone());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateFaculty(Faculty faculty) throws SQLException {
        String sql = "UPDATE faculties SET faculty_code = ?, faculty_name = ?, phone = ? WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, faculty.getFacultyCode());
            ps.setString(2, faculty.getFacultyName());
            ps.setString(3, faculty.getPhone());
            ps.setInt(4, faculty.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isFacultyInUse(int facultyId) throws SQLException {
        String sql = "SELECT (SELECT COUNT(*) FROM school_classes WHERE faculty_id = ?) " +
                "+ (SELECT COUNT(*) FROM subjects WHERE faculty_id = ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ps.setInt(2, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean deleteFaculty(int id) throws SQLException {
        String sql = "DELETE FROM faculties WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isClassCodeExists(String classCode) throws SQLException {
        return isClassCodeExists(classCode, 0);
    }

    public boolean isClassCodeExists(String classCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM school_classes WHERE LOWER(class_code) = LOWER(?) AND id != ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, classCode == null ? "" : classCode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean isSubjectCodeExists(String subjectCode) throws SQLException {
        return isSubjectCodeExists(subjectCode, 0);
    }

    public boolean isSubjectCodeExists(String subjectCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM subjects WHERE LOWER(subject_code) = LOWER(?) AND id != ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subjectCode == null ? "" : subjectCode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean isSemesterCodeExists(String semesterCode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM semesters WHERE LOWER(semester_code) = LOWER(?) AND id != ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semesterCode == null ? "" : semesterCode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean insertClass(SchoolClass schoolClass) throws SQLException {
        String sql = "INSERT INTO school_classes (class_code, class_name, course_year, homeroom_teacher, faculty_id) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schoolClass.getClassCode());
            ps.setString(2, schoolClass.getClassName());
            ps.setString(3, schoolClass.getCourseYear());
            ps.setString(4, schoolClass.getHomeroomTeacher());
            ps.setInt(5, schoolClass.getFacultyId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateClass(SchoolClass schoolClass) throws SQLException {
        String sql = "UPDATE school_classes SET class_code = ?, class_name = ?, course_year = ?, " +
                "homeroom_teacher = ?, faculty_id = ? WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schoolClass.getClassCode());
            ps.setString(2, schoolClass.getClassName());
            ps.setString(3, schoolClass.getCourseYear());
            ps.setString(4, schoolClass.getHomeroomTeacher());
            ps.setInt(5, schoolClass.getFacultyId());
            ps.setInt(6, schoolClass.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isClassInUse(int classId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE class_id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean deleteClass(int id) throws SQLException {
        String sql = "DELETE FROM school_classes WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean insertSubject(Subject subject) throws SQLException {
        String sql = "INSERT INTO subjects (subject_code, subject_name, credits, faculty_id) " +
                "VALUES (?, ?, ?, ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getCredits());
            ps.setInt(4, subject.getFacultyId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateSubject(Subject subject) throws SQLException {
        String sql = "UPDATE subjects SET subject_code = ?, subject_name = ?, credits = ?, faculty_id = ? WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subject.getSubjectCode());
            ps.setString(2, subject.getSubjectName());
            ps.setInt(3, subject.getCredits());
            ps.setInt(4, subject.getFacultyId());
            ps.setInt(5, subject.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isSubjectInUse(int subjectId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM grades WHERE subject_id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, subjectId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean deleteSubject(int id) throws SQLException {
        String sql = "DELETE FROM subjects WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean insertSemester(Semester semester) throws SQLException {
        String sql = "INSERT INTO semesters (semester_code, semester_name, academic_year) VALUES (?, ?, ?)";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semester.getSemesterCode());
            ps.setString(2, semester.getSemesterName());
            ps.setString(3, semester.getAcademicYear());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateSemester(Semester semester) throws SQLException {
        String sql = "UPDATE semesters SET semester_code = ?, semester_name = ?, academic_year = ? WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, semester.getSemesterCode());
            ps.setString(2, semester.getSemesterName());
            ps.setString(3, semester.getAcademicYear());
            ps.setInt(4, semester.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean isSemesterInUse(int semesterId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM grades WHERE semester_id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, semesterId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean deleteSemester(int id) throws SQLException {
        String sql = "DELETE FROM semesters WHERE id = ?";
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int countFaculties() throws SQLException {
        return executeCount("SELECT COUNT(*) FROM faculties");
    }

    public int countClasses() throws SQLException {
        return executeCount("SELECT COUNT(*) FROM school_classes");
    }

    public int countStudents() throws SQLException {
        return executeCount("SELECT COUNT(*) FROM students");
    }

    public int countSubjects() throws SQLException {
        return executeCount("SELECT COUNT(*) FROM subjects");
    }

    private int executeCount(String sql) throws SQLException {
        try (Connection conn = MySqlHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
}

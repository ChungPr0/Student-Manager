package com.nhom9.studentmanager.model;

import java.io.Serializable;

@SuppressWarnings("unused")
public class Grade implements Serializable {
    private int id;
    private int studentId;
    private int subjectId;
    private int semesterId;
    private float attendanceScore;
    private float midtermScore;
    private float finalScore;
    private float totalScore;
    private String letterGrade;
    private String passStatus;

    // Thuộc tính mở rộng từ JOIN students, subjects, semesters
    private String studentCode;
    private String studentName;
    private String subjectCode;
    private String subjectName;
    private int credits;
    private String semesterCode;
    private String semesterName;
    private String academicYear;

    public Grade() {
    }

    public Grade(int id, int studentId, int subjectId, int semesterId,
                 float attendanceScore, float midtermScore, float finalScore,
                 float totalScore, String letterGrade, String passStatus) {
        this.id = id;
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.semesterId = semesterId;
        this.attendanceScore = attendanceScore;
        this.midtermScore = midtermScore;
        this.finalScore = finalScore;
        this.totalScore = totalScore;
        this.letterGrade = letterGrade;
        this.passStatus = passStatus;
    }

    // Tự động tính toán điểm tổng kết theo công thức (10% CC + 30% GK + 60% CK) làm tròn 1 chữ số thập phân
    public void calculateTotalAndLetter() {
        double rawTotal = attendanceScore * 0.1 + midtermScore * 0.3 + finalScore * 0.6;
        this.totalScore = (float) (Math.round(rawTotal * 10.0) / 10.0);
        this.letterGrade = convertToLetterGrade(this.totalScore);
        this.passStatus = convertToPassStatus(this.totalScore);
    }

    // Hàm quy đổi điểm hệ 10 sang điểm chữ (A, B, C, D, F)
    public static String convertToLetterGrade(float score) {
        if (score >= 8.5f) return "A";
        if (score >= 7.0f) return "B";
        if (score >= 5.5f) return "C";
        if (score >= 4.0f) return "D";
        return "F";
    }

    // Hàm xác định trạng thái Đạt / Học lại
    public static String convertToPassStatus(float score) {
        return score >= 4.0f ? "Đạt" : "Học lại";
    }

    // Quy đổi điểm chữ sang hệ 4 để tính GPA
    public static float convertToGpa4(String letterGrade) {
        if (letterGrade == null) return 0.0f;
        switch (letterGrade.trim().toUpperCase()) {
            case "A": return 4.0f;
            case "B": return 3.0f;
            case "C": return 2.0f;
            case "D": return 1.0f;
            case "F": default: return 0.0f;
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public int getSemesterId() {
        return semesterId;
    }

    public void setSemesterId(int semesterId) {
        this.semesterId = semesterId;
    }

    public float getAttendanceScore() {
        return attendanceScore;
    }

    public void setAttendanceScore(float attendanceScore) {
        this.attendanceScore = attendanceScore;
    }

    public float getMidtermScore() {
        return midtermScore;
    }

    public void setMidtermScore(float midtermScore) {
        this.midtermScore = midtermScore;
    }

    public float getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(float finalScore) {
        this.finalScore = finalScore;
    }

    public float getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(float totalScore) {
        this.totalScore = totalScore;
    }

    public String getLetterGrade() {
        return letterGrade;
    }

    public void setLetterGrade(String letterGrade) {
        this.letterGrade = letterGrade;
    }

    public String getPassStatus() {
        return passStatus;
    }

    public void setPassStatus(String passStatus) {
        this.passStatus = passStatus;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public String getSemesterCode() {
        return semesterCode;
    }

    public void setSemesterCode(String semesterCode) {
        this.semesterCode = semesterCode;
    }

    public String getSemesterName() {
        return semesterName;
    }

    public void setSemesterName(String semesterName) {
        this.semesterName = semesterName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
}

package com.nhom9.studentmanager.model;

import androidx.annotation.NonNull;

public class Semester {
    private int id;
    private String semesterCode;
    private String semesterName;
    private String academicYear;

    public Semester() {
    }

    public Semester(int id, String semesterCode, String semesterName, String academicYear) {
        this.id = id;
        this.semesterCode = semesterCode;
        this.semesterName = semesterName;
        this.academicYear = academicYear;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    @NonNull
    @Override
    public String toString() {
        if (academicYear != null && !academicYear.isEmpty()) {
            return semesterName + " (" + academicYear + ")";
        }
        return semesterName != null ? semesterName : "";
    }
}

package com.nhom9.studentmanager.model;

import androidx.annotation.NonNull;

public class Faculty {
    private int id;
    private String facultyCode;
    private String facultyName;
    private String phone;

    public Faculty() {
    }

    public Faculty(int id, String facultyCode, String facultyName, String phone) {
        this.id = id;
        this.facultyCode = facultyCode;
        this.facultyName = facultyName;
        this.phone = phone;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFacultyCode() {
        return facultyCode;
    }

    public void setFacultyCode(String facultyCode) {
        this.facultyCode = facultyCode;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    @NonNull
    @Override
    public String toString() {
        return facultyName != null ? facultyName : "";
    }
}

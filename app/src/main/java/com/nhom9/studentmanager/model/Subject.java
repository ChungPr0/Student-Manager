package com.nhom9.studentmanager.model;

import androidx.annotation.NonNull;

public class Subject {
    private int id;
    private String subjectCode;
    private String subjectName;
    private int credits;
    private int facultyId;

    public Subject() {
    }

    public Subject(int id, String subjectCode, String subjectName, int credits, int facultyId) {
        this.id = id;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.credits = credits;
        this.facultyId = facultyId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public int getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    @NonNull
    @Override
    public String toString() {
        if (subjectCode != null && !subjectCode.isEmpty()) {
            return subjectCode + " - " + subjectName;
        }
        return subjectName != null ? subjectName : "";
    }
}

package com.nhom9.studentmanager.model;

import androidx.annotation.NonNull;

public class SchoolClass {
    private int id;
    private String classCode;
    private String className;
    private String courseYear;
    private String homeroomTeacher;
    private int facultyId;

    public SchoolClass() {
    }

    public SchoolClass(int id, String classCode, String className, String courseYear, String homeroomTeacher, int facultyId) {
        this.id = id;
        this.classCode = classCode;
        this.className = className;
        this.courseYear = courseYear;
        this.homeroomTeacher = homeroomTeacher;
        this.facultyId = facultyId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getCourseYear() {
        return courseYear;
    }

    public void setCourseYear(String courseYear) {
        this.courseYear = courseYear;
    }

    public String getHomeroomTeacher() {
        return homeroomTeacher;
    }

    public void setHomeroomTeacher(String homeroomTeacher) {
        this.homeroomTeacher = homeroomTeacher;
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
        return className != null ? className : "";
    }
}

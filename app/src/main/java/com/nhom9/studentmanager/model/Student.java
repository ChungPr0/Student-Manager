package com.nhom9.studentmanager.model;

import java.io.Serializable;

public class Student implements Serializable {
    private int id;
    private String studentCode;
    private String fullName;
    private String gender;
    private String dob;
    private String phone;
    private String email;
    private String address;
    private String status;
    private int classId;

    // Thuộc tính mở rộng từ JOIN school_classes & faculties
    private String classCode;
    private String className;
    private String homeroomTeacher;
    private int facultyId;
    private String facultyName;

    public Student() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getClassId() { return classId; }
    public void setClassId(int classId) { this.classId = classId; }

    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }

    public String getHomeroomTeacher() { return homeroomTeacher; }
    public void setHomeroomTeacher(String homeroomTeacher) { this.homeroomTeacher = homeroomTeacher; }

    public int getFacultyId() { return facultyId; }
    public void setFacultyId(int facultyId) { this.facultyId = facultyId; }

    public String getFacultyName() { return facultyName; }
    public void setFacultyName(String facultyName) { this.facultyName = facultyName; }

    @Override
    public String toString() {
        return studentCode + " - " + fullName;
    }
}
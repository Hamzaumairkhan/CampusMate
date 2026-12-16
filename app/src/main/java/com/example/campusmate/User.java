package com.example.campusmate;

public class User {
    private int id;
    private String fullName;
    private String studentId;
    private String email;
    private String password;
    private String department;

    public User() {
    }

    public User(String fullName, String studentId, String email, String password, String department) {
        this.fullName = fullName;
        this.studentId = studentId;
        this.email = email;
        this.password = password;
        this.department = department;
    }

    public User(int id, String fullName, String studentId, String email, String password, String department) {
        this.id = id;
        this.fullName = fullName;
        this.studentId = studentId;
        this.email = email;
        this.password = password;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}

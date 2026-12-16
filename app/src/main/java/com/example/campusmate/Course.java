package com.example.campusmate;

public class Course {
    private int id;
    private String userEmail;
    private String code;
    private String name;
    private String instructor;
    private int credits;

    public Course() {
    }

    public Course(String userEmail, String code, String name, String instructor, int credits) {
        this.userEmail = userEmail;
        this.code = code;
        this.name = name;
        this.instructor = instructor;
        this.credits = credits;
    }

    public Course(int id, String userEmail, String code, String name, String instructor, int credits) {
        this.id = id;
        this.userEmail = userEmail;
        this.code = code;
        this.name = name;
        this.instructor = instructor;
        this.credits = credits;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getInstructor() {
        return instructor;
    }

    public void setInstructor(String instructor) {
        this.instructor = instructor;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }
}

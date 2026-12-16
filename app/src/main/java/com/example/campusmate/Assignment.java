package com.example.campusmate;

public class Assignment {
    private int id;
    private String userEmail;
    private String title;
    private String courseName;
    private String dueDate;
    private String status;

    public Assignment() {
    }

    public Assignment(String userEmail, String title, String courseName, String dueDate, String status) {
        this.userEmail = userEmail;
        this.title = title;
        this.courseName = courseName;
        this.dueDate = dueDate;
        this.status = status;
    }

    public Assignment(int id, String userEmail, String title, String courseName, String dueDate, String status) {
        this.id = id;
        this.userEmail = userEmail;
        this.title = title;
        this.courseName = courseName;
        this.dueDate = dueDate;
        this.status = status;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

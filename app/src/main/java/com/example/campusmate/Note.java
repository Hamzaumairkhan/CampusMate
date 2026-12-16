package com.example.campusmate;

public class Note {
    private int id;
    private String userEmail;
    private String title;
    private String content;
    private String dateCreated;

    public Note() {
    }

    public Note(String userEmail, String title, String content, String dateCreated) {
        this.userEmail = userEmail;
        this.title = title;
        this.content = content;
        this.dateCreated = dateCreated;
    }

    public Note(int id, String userEmail, String title, String content, String dateCreated) {
        this.id = id;
        this.userEmail = userEmail;
        this.title = title;
        this.content = content;
        this.dateCreated = dateCreated;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}

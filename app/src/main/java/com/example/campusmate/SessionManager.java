package com.example.campusmate;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "CampusMateSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_NAME = "fullName";
    private static final String KEY_STUDENT_ID = "studentId";
    private static final String KEY_DEPARTMENT = "department";
    private static final String KEY_DARK_MODE = "darkMode";

    private final SharedPreferences pref;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = pref.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_EMAIL, user.getEmail());
        editor.putString(KEY_NAME, user.getFullName());
        editor.putString(KEY_STUDENT_ID, user.getStudentId());
        editor.putString(KEY_DEPARTMENT, user.getDepartment());
        editor.apply();
    }

    public void updateSession(String fullName, String department) {
        editor.putString(KEY_NAME, fullName);
        editor.putString(KEY_DEPARTMENT, department);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return pref.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getEmail() {
        return pref.getString(KEY_EMAIL, "");
    }

    public String getFullName() {
        return pref.getString(KEY_NAME, "Student");
    }

    public String getStudentId() {
        return pref.getString(KEY_STUDENT_ID, "N/A");
    }

    public String getDepartment() {
        return pref.getString(KEY_DEPARTMENT, "Computer Science");
    }

    public void setDarkMode(boolean isNight) {
        editor.putBoolean(KEY_DARK_MODE, isNight);
        editor.apply();
    }

    public boolean isDarkMode() {
        return pref.getBoolean(KEY_DARK_MODE, false);
    }

    public void logoutUser() {
        editor.clear();
        editor.apply();
    }
}

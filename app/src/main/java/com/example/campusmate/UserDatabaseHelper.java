package com.example.campusmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class UserDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CampusMate.db";
    private static final int DATABASE_VERSION = 2;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_NAME = "full_name";
    private static final String COLUMN_STUDENT_ID = "student_id";
    private static final String COLUMN_EMAIL = "email";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_DEPARTMENT = "department";

    // Assignments Table
    private static final String TABLE_ASSIGNMENTS = "assignments";
    private static final String COLUMN_ASSIGNMENT_ID = "id";
    private static final String COLUMN_ASSIGNMENT_USER = "user_email";
    private static final String COLUMN_ASSIGNMENT_TITLE = "title";
    private static final String COLUMN_ASSIGNMENT_COURSE = "course_name";
    private static final String COLUMN_ASSIGNMENT_DUE = "due_date";
    private static final String COLUMN_ASSIGNMENT_STATUS = "status";

    // Notes Table
    private static final String TABLE_NOTES = "notes";
    private static final String COLUMN_NOTE_ID = "id";
    private static final String COLUMN_NOTE_USER = "user_email";
    private static final String COLUMN_NOTE_TITLE = "title";
    private static final String COLUMN_NOTE_CONTENT = "content";
    private static final String COLUMN_NOTE_DATE = "date_created";

    // Courses Table
    private static final String TABLE_COURSES = "courses";
    private static final String COLUMN_COURSE_ID = "id";
    private static final String COLUMN_COURSE_USER = "user_email";
    private static final String COLUMN_COURSE_CODE = "code";
    private static final String COLUMN_COURSE_NAME = "name";
    private static final String COLUMN_COURSE_INSTRUCTOR = "instructor";
    private static final String COLUMN_COURSE_CREDITS = "credits";

    public UserDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT, "
                + COLUMN_STUDENT_ID + " TEXT, "
                + COLUMN_EMAIL + " TEXT UNIQUE, "
                + COLUMN_PASSWORD + " TEXT, "
                + COLUMN_DEPARTMENT + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        String CREATE_ASSIGNMENTS_TABLE = "CREATE TABLE " + TABLE_ASSIGNMENTS + " ("
                + COLUMN_ASSIGNMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_ASSIGNMENT_USER + " TEXT, "
                + COLUMN_ASSIGNMENT_TITLE + " TEXT, "
                + COLUMN_ASSIGNMENT_COURSE + " TEXT, "
                + COLUMN_ASSIGNMENT_DUE + " TEXT, "
                + COLUMN_ASSIGNMENT_STATUS + " TEXT" + ")";
        db.execSQL(CREATE_ASSIGNMENTS_TABLE);

        String CREATE_NOTES_TABLE = "CREATE TABLE " + TABLE_NOTES + " ("
                + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NOTE_USER + " TEXT, "
                + COLUMN_NOTE_TITLE + " TEXT, "
                + COLUMN_NOTE_CONTENT + " TEXT, "
                + COLUMN_NOTE_DATE + " TEXT" + ")";
        db.execSQL(CREATE_NOTES_TABLE);

        String CREATE_COURSES_TABLE = "CREATE TABLE " + TABLE_COURSES + " ("
                + COLUMN_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_COURSE_USER + " TEXT, "
                + COLUMN_COURSE_CODE + " TEXT, "
                + COLUMN_COURSE_NAME + " TEXT, "
                + COLUMN_COURSE_INSTRUCTOR + " TEXT, "
                + COLUMN_COURSE_CREDITS + " INTEGER" + ")";
        db.execSQL(CREATE_COURSES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            String CREATE_ASSIGNMENTS_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_ASSIGNMENTS + " ("
                    + COLUMN_ASSIGNMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_ASSIGNMENT_USER + " TEXT, "
                    + COLUMN_ASSIGNMENT_TITLE + " TEXT, "
                    + COLUMN_ASSIGNMENT_COURSE + " TEXT, "
                    + COLUMN_ASSIGNMENT_DUE + " TEXT, "
                    + COLUMN_ASSIGNMENT_STATUS + " TEXT" + ")";
            db.execSQL(CREATE_ASSIGNMENTS_TABLE);

            String CREATE_NOTES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_NOTES + " ("
                    + COLUMN_NOTE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_NOTE_USER + " TEXT, "
                    + COLUMN_NOTE_TITLE + " TEXT, "
                    + COLUMN_NOTE_CONTENT + " TEXT, "
                    + COLUMN_NOTE_DATE + " TEXT" + ")";
            db.execSQL(CREATE_NOTES_TABLE);

            String CREATE_COURSES_TABLE = "CREATE TABLE IF NOT EXISTS " + TABLE_COURSES + " ("
                    + COLUMN_COURSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_COURSE_USER + " TEXT, "
                    + COLUMN_COURSE_CODE + " TEXT, "
                    + COLUMN_COURSE_NAME + " TEXT, "
                    + COLUMN_COURSE_INSTRUCTOR + " TEXT, "
                    + COLUMN_COURSE_CREDITS + " INTEGER" + ")";
            db.execSQL(CREATE_COURSES_TABLE);
        }
    }

    // ==================== USER AUTHENTICATION & PROFILE ====================

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, user.getFullName());
        values.put(COLUMN_STUDENT_ID, user.getStudentId());
        values.put(COLUMN_EMAIL, user.getEmail().toLowerCase().trim());
        values.put(COLUMN_PASSWORD, user.getPassword());
        values.put(COLUMN_DEPARTMENT, user.getDepartment());

        long result = db.insert(TABLE_USERS, null, values);
        db.close();

        if (result != -1) {
            seedInitialDataForUser(user.getEmail().toLowerCase().trim());
            return true;
        }
        return false;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_EMAIL + "=?", new String[]{email.toLowerCase().trim()},
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public boolean validateUserCredentials(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_EMAIL + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{email.toLowerCase().trim(), password},
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count > 0;
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID, COLUMN_NAME, COLUMN_STUDENT_ID, COLUMN_EMAIL, COLUMN_PASSWORD, COLUMN_DEPARTMENT},
                COLUMN_EMAIL + "=?", new String[]{email.toLowerCase().trim()},
                null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STUDENT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DEPARTMENT))
            );
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PASSWORD, newPassword);

        int rows = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?",
                new String[]{email.toLowerCase().trim()});
        db.close();
        return rows > 0;
    }

    public boolean updateProfile(String email, String newName, String newDept) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, newName);
        values.put(COLUMN_DEPARTMENT, newDept);

        int rows = db.update(TABLE_USERS, values, COLUMN_EMAIL + "=?",
                new String[]{email.toLowerCase().trim()});
        db.close();
        return rows > 0;
    }

    // ==================== ASSIGNMENTS CRUD ====================

    public boolean addAssignment(Assignment assignment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ASSIGNMENT_USER, assignment.getUserEmail().toLowerCase().trim());
        values.put(COLUMN_ASSIGNMENT_TITLE, assignment.getTitle());
        values.put(COLUMN_ASSIGNMENT_COURSE, assignment.getCourseName());
        values.put(COLUMN_ASSIGNMENT_DUE, assignment.getDueDate());
        values.put(COLUMN_ASSIGNMENT_STATUS, assignment.getStatus());

        long result = db.insert(TABLE_ASSIGNMENTS, null, values);
        db.close();
        return result != -1;
    }

    public List<Assignment> getAssignmentsByUser(String userEmail) {
        List<Assignment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ASSIGNMENTS, null,
                COLUMN_ASSIGNMENT_USER + "=?", new String[]{userEmail.toLowerCase().trim()},
                null, null, COLUMN_ASSIGNMENT_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Assignment a = new Assignment(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ASSIGNMENT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSIGNMENT_USER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSIGNMENT_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSIGNMENT_COURSE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSIGNMENT_DUE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ASSIGNMENT_STATUS))
                );
                list.add(a);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean updateAssignment(Assignment assignment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ASSIGNMENT_TITLE, assignment.getTitle());
        values.put(COLUMN_ASSIGNMENT_COURSE, assignment.getCourseName());
        values.put(COLUMN_ASSIGNMENT_DUE, assignment.getDueDate());
        values.put(COLUMN_ASSIGNMENT_STATUS, assignment.getStatus());

        int rows = db.update(TABLE_ASSIGNMENTS, values, COLUMN_ASSIGNMENT_ID + "=?",
                new String[]{String.valueOf(assignment.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteAssignment(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_ASSIGNMENTS, COLUMN_ASSIGNMENT_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ==================== NOTES CRUD ====================

    public boolean addNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTE_USER, note.getUserEmail().toLowerCase().trim());
        values.put(COLUMN_NOTE_TITLE, note.getTitle());
        values.put(COLUMN_NOTE_CONTENT, note.getContent());
        values.put(COLUMN_NOTE_DATE, note.getDateCreated());

        long result = db.insert(TABLE_NOTES, null, values);
        db.close();
        return result != -1;
    }

    public List<Note> getNotesByUser(String userEmail) {
        List<Note> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NOTES, null,
                COLUMN_NOTE_USER + "=?", new String[]{userEmail.toLowerCase().trim()},
                null, null, COLUMN_NOTE_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Note n = new Note(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_USER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CONTENT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_DATE))
                );
                list.add(n);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean updateNote(Note note) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOTE_TITLE, note.getTitle());
        values.put(COLUMN_NOTE_CONTENT, note.getContent());

        int rows = db.update(TABLE_NOTES, values, COLUMN_NOTE_ID + "=?",
                new String[]{String.valueOf(note.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteNote(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NOTES, COLUMN_NOTE_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ==================== COURSES CRUD ====================

    public boolean addCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_USER, course.getUserEmail().toLowerCase().trim());
        values.put(COLUMN_COURSE_CODE, course.getCode());
        values.put(COLUMN_COURSE_NAME, course.getName());
        values.put(COLUMN_COURSE_INSTRUCTOR, course.getInstructor());
        values.put(COLUMN_COURSE_CREDITS, course.getCredits());

        long result = db.insert(TABLE_COURSES, null, values);
        db.close();
        return result != -1;
    }

    public List<Course> getCoursesByUser(String userEmail) {
        List<Course> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_COURSES, null,
                COLUMN_COURSE_USER + "=?", new String[]{userEmail.toLowerCase().trim()},
                null, null, COLUMN_COURSE_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Course c = new Course(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_USER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COURSE_INSTRUCTOR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COURSE_CREDITS))
                );
                list.add(c);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public boolean updateCourse(Course course) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_COURSE_CODE, course.getCode());
        values.put(COLUMN_COURSE_NAME, course.getName());
        values.put(COLUMN_COURSE_INSTRUCTOR, course.getInstructor());
        values.put(COLUMN_COURSE_CREDITS, course.getCredits());

        int rows = db.update(TABLE_COURSES, values, COLUMN_COURSE_ID + "=?",
                new String[]{String.valueOf(course.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteCourse(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_COURSES, COLUMN_COURSE_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    // ==================== SEED DATA FOR FIRST TIME USERS ====================

    public void seedInitialDataForUser(String userEmail) {
        if (userEmail == null || userEmail.isEmpty()) return;
        userEmail = userEmail.toLowerCase().trim();

        if (getAssignmentsByUser(userEmail).isEmpty()) {
            addAssignment(new Assignment(userEmail, "Android App Assignment 3", "CS101 Java Programming", "Nov 30, 2025", "In Progress"));
            addAssignment(new Assignment(userEmail, "Database Schema Design & ERD", "CS202 Database Systems", "Dec 05, 2025", "Pending"));
            addAssignment(new Assignment(userEmail, "Software Architecture Report", "SE301 Software Arch", "Dec 10, 2025", "Completed"));
        }

        if (getNotesByUser(userEmail).isEmpty()) {
            addNote(new Note(userEmail, "Java RecyclerView & Adapters", "ViewHolder pattern improves scroll performance. Custom Adapters bind XML item views.", "Nov 15, 2025"));
            addNote(new Note(userEmail, "SQLite Open Helper Best Practices", "Always use writable/readable DB instances and close cursors after execution.", "Nov 18, 2025"));
            addNote(new Note(userEmail, "Tab & Drawer Navigation Rules", "DrawerLayout handles navigation drawer, while TabLayout and ViewPager2 manage tabs.", "Nov 20, 2025"));
        }

        if (getCoursesByUser(userEmail).isEmpty()) {
            addCourse(new Course(userEmail, "CS101", "Java Programming & OOP", "Dr. Sarah Ahmed", 4));
            addCourse(new Course(userEmail, "CS202", "Database Management Systems", "Prof. Usman Ali", 3));
            addCourse(new Course(userEmail, "SE301", "Software Architecture & Design", "Dr. Bilal Hassan", 3));
            addCourse(new Course(userEmail, "MATH201", "Discrete Mathematics", "Prof. Zainab Tariq", 3));
        }
    }
}

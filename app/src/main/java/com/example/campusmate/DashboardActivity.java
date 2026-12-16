package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvStudentName, tvStudentInfo;
    private ImageView imgProfileHeader;
    private MaterialCardView cardCourses, cardAttendance, cardEvents, cardGrades, cardLibrary, cardProfile;

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        sessionManager = new SessionManager(this);

        initViews();
        loadStudentData();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudentData();
    }

    private void initViews() {
        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentInfo = findViewById(R.id.tvStudentInfo);
        imgProfileHeader = findViewById(R.id.imgProfileHeader);

        cardCourses = findViewById(R.id.cardCourses);
        cardAttendance = findViewById(R.id.cardAttendance);
        cardEvents = findViewById(R.id.cardEvents);
        cardGrades = findViewById(R.id.cardGrades);
        cardLibrary = findViewById(R.id.cardLibrary);
        cardProfile = findViewById(R.id.cardProfile);
    }

    private void loadStudentData() {
        String name = sessionManager.getFullName();
        String studentId = sessionManager.getStudentId();
        String dept = sessionManager.getDepartment();

        tvStudentName.setText(name);
        String infoStr = "ID: " + studentId + " | " + dept;
        tvStudentInfo.setText(infoStr);
    }

    private void setupListeners() {
        imgProfileHeader.setOnClickListener(v -> openProfileScreen());
        cardProfile.setOnClickListener(v -> openProfileScreen());

        cardCourses.setOnClickListener(v -> showCoursesDialog());
        cardAttendance.setOnClickListener(v -> showAttendanceDialog());
        cardEvents.setOnClickListener(v -> showEventsDialog());
        cardGrades.setOnClickListener(v -> showGradesDialog());
        cardLibrary.setOnClickListener(v -> showLibraryDialog());
    }

    private void openProfileScreen() {
        Intent intent = new Intent(DashboardActivity.this, ProfileActivity.class);
        startActivity(intent);
    }

    private void showCoursesDialog() {
        String[] courses = {
                "• CS101: Java Programming & Object Orientation (4 Credits)",
                "• CS202: Database Management Systems (3 Credits)",
                "• SE301: Software Architecture & Design (3 Credits)",
                "• MATH201: Discrete Mathematics (3 Credits)"
        };
        new AlertDialog.Builder(this)
                .setTitle(R.string.courses_dialog_title)
                .setItems(courses, null)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showAttendanceDialog() {
        String message = "Overall Attendance Rate: 94%\n\n" +
                "• CS101 Java Programming: 96% (24/25 lectures)\n" +
                "• CS202 Database Systems: 92% (22/24 lectures)\n" +
                "• SE301 Software Arch: 95% (19/20 lectures)\n" +
                "• MATH201 Discrete Math: 93% (14/15 lectures)";
        new AlertDialog.Builder(this)
                .setTitle(R.string.attendance_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showEventsDialog() {
        String message = "📢 1. Campus Tech Hackathon 2025\n" +
                "Date: Nov 25, 2025 | Auditorium A\n\n" +
                "📢 2. Assignment 2 Submission Deadline\n" +
                "Date: Nov 30, 2025 | Online Portal\n\n" +
                "📢 3. Mid-Semester Exam Schedule Released\n" +
                "Check student portal for dates and venues.";
        new AlertDialog.Builder(this)
                .setTitle(R.string.events_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showGradesDialog() {
        String message = "Cumulative GPA (CGPA): 3.82 / 4.00\n\n" +
                "Current Semester Breakdown:\n" +
                "• Java Programming: A (4.0)\n" +
                "• Database Systems: A- (3.7)\n" +
                "• Software Engineering: A (4.0)\n" +
                "• Discrete Math: B+ (3.5)";
        new AlertDialog.Builder(this)
                .setTitle(R.string.grades_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showLibraryDialog() {
        String message = "Currently Borrowed Items (3):\n\n" +
                "1. Clean Code by Robert C. Martin\n   Due Date: Nov 28, 2025\n\n" +
                "2. Android Programming Guide (7th Ed)\n   Due Date: Dec 05, 2025\n\n" +
                "3. Database System Concepts\n   Due Date: Dec 12, 2025";
        new AlertDialog.Builder(this)
                .setTitle(R.string.library_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }
}

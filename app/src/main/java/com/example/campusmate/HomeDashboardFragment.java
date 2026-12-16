package com.example.campusmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.card.MaterialCardView;

public class HomeDashboardFragment extends Fragment {

    private MaterialCardView cardCourses, cardAttendance, cardEvents, cardGrades, cardLibrary, cardProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home_dashboard, container, false);

        cardCourses = view.findViewById(R.id.cardCourses);
        cardAttendance = view.findViewById(R.id.cardAttendance);
        cardEvents = view.findViewById(R.id.cardEvents);
        cardGrades = view.findViewById(R.id.cardGrades);
        cardLibrary = view.findViewById(R.id.cardLibrary);
        cardProfile = view.findViewById(R.id.cardProfile);

        setupListeners();
        return view;
    }

    private void setupListeners() {
        cardCourses.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectTab(3); // Courses tab
            }
        });

        cardAttendance.setOnClickListener(v -> showAttendanceDialog());
        cardEvents.setOnClickListener(v -> showEventsDialog());
        cardGrades.setOnClickListener(v -> showGradesDialog());
        cardLibrary.setOnClickListener(v -> showLibraryDialog());

        cardProfile.setOnClickListener(v -> {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), ProfileActivity.class);
                startActivity(intent);
            }
        });
    }

    private void showAttendanceDialog() {
        if (getContext() == null) return;
        String message = "Overall Attendance Rate: 94%\n\n" +
                "• CS101 Java Programming: 96% (24/25 lectures)\n" +
                "• CS202 Database Systems: 92% (22/24 lectures)\n" +
                "• SE301 Software Arch: 95% (19/20 lectures)\n" +
                "• MATH201 Discrete Math: 93% (14/15 lectures)";
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.attendance_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showEventsDialog() {
        if (getContext() == null) return;
        String message = "📢 1. Campus Tech Hackathon 2025\n" +
                "Date: Nov 25, 2025 | Auditorium A\n\n" +
                "📢 2. Assignment 3 Submission Deadline\n" +
                "Date: Nov 30, 2025 | Online Portal\n\n" +
                "📢 3. Mid-Semester Exam Schedule Released\n" +
                "Check student portal for dates and venues.";
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.events_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showGradesDialog() {
        if (getContext() == null) return;
        String message = "Cumulative GPA (CGPA): 3.82 / 4.00\n\n" +
                "Current Semester Breakdown:\n" +
                "• Java Programming: A (4.0)\n" +
                "• Database Systems: A- (3.7)\n" +
                "• Software Engineering: A (4.0)\n" +
                "• Discrete Math: B+ (3.5)";
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.grades_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }

    private void showLibraryDialog() {
        if (getContext() == null) return;
        String message = "Currently Borrowed Items (3):\n\n" +
                "1. Clean Code by Robert C. Martin\n   Due Date: Nov 28, 2025\n\n" +
                "2. Android Programming Guide (7th Ed)\n   Due Date: Dec 05, 2025\n\n" +
                "3. Database System Concepts\n   Due Date: Dec 12, 2025";
        new AlertDialog.Builder(getContext())
                .setTitle(R.string.library_dialog_title)
                .setMessage(message)
                .setPositiveButton(R.string.close, null)
                .show();
    }
}

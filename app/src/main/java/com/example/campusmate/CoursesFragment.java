package com.example.campusmate;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class CoursesFragment extends Fragment implements CourseAdapter.OnCourseListener {

    private RecyclerView rvCourses;
    private TextView tvEmpty;

    private CourseAdapter adapter;
    private UserDatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private List<Course> courseList;

    private Course selectedCourseForContext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_courses, container, false);

        if (getContext() != null) {
            dbHelper = new UserDatabaseHelper(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvCourses = view.findViewById(R.id.rvCourses);
        tvEmpty = view.findViewById(R.id.tvEmptyCourses);
        FloatingActionButton fabAdd = view.findViewById(R.id.fabAddCourse);

        rvCourses.setLayoutManager(new LinearLayoutManager(getContext()));
        registerForContextMenu(rvCourses);

        fabAdd.setOnClickListener(v -> showAddEditCourseDialog(null));

        loadCourses();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCourses();
    }

    private void loadCourses() {
        if (sessionManager == null || dbHelper == null) return;
        String userEmail = sessionManager.getEmail();
        courseList = dbHelper.getCoursesByUser(userEmail);

        if (courseList.isEmpty()) {
            dbHelper.seedInitialDataForUser(userEmail);
            courseList = dbHelper.getCoursesByUser(userEmail);
        }

        if (courseList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvCourses.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvCourses.setVisibility(View.VISIBLE);
        }

        if (adapter == null) {
            adapter = new CourseAdapter(courseList, this);
            rvCourses.setAdapter(adapter);
        } else {
            adapter.updateList(courseList);
        }
    }

    @Override
    public void onItemClick(Course course) {
        showCourseDetails(course);
    }

    @Override
    public void onItemLongClick(Course course, View view) {
        this.selectedCourseForContext = course;
        if (getActivity() != null) {
            getActivity().openContextMenu(rvCourses);
        }
    }

    @Override
    public void onMenuClick(Course course, View anchorView) {
        if (getContext() == null) return;
        PopupMenu popup = new PopupMenu(getContext(), anchorView);
        popup.inflate(R.menu.popup_menu);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_view) {
                showCourseDetails(course);
                return true;
            } else if (id == R.id.popup_edit) {
                showAddEditCourseDialog(course);
                return true;
            } else if (id == R.id.popup_delete) {
                confirmDeleteCourse(course);
                return true;
            }
            return false;
        });
        popup.show();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v, @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (getActivity() != null) {
            getActivity().getMenuInflater().inflate(R.menu.context_menu, menu);
            menu.setHeaderTitle("Course Actions");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedCourseForContext == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.context_edit) {
            showAddEditCourseDialog(selectedCourseForContext);
            return true;
        } else if (id == R.id.context_delete) {
            confirmDeleteCourse(selectedCourseForContext);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showCourseDetails(Course course) {
        if (getContext() == null) return;
        String details = "Code: " + course.getCode() + "\n\n" +
                "Course Name: " + course.getName() + "\n\n" +
                "Instructor: " + course.getInstructor() + "\n\n" +
                "Credits: " + course.getCredits() + " Credit Hours";

        new AlertDialog.Builder(getContext())
                .setTitle("Course Details")
                .setMessage(details)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void showAddEditCourseDialog(Course existing) {
        if (getContext() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(existing == null ? "Add New Course" : "Edit Course");

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_edit_course, null);
        EditText etCode = view.findViewById(R.id.etCourseCode);
        EditText etName = view.findViewById(R.id.etCourseName);
        EditText etInstructor = view.findViewById(R.id.etCourseInstructor);
        EditText etCredits = view.findViewById(R.id.etCourseCredits);

        if (existing != null) {
            etCode.setText(existing.getCode());
            etName.setText(existing.getName());
            etInstructor.setText(existing.getInstructor());
            etCredits.setText(String.valueOf(existing.getCredits()));
        }

        builder.setView(view);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String code = etCode.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String instructor = etInstructor.getText().toString().trim();
            String creditsStr = etCredits.getText().toString().trim();

            if (code.isEmpty() || name.isEmpty()) {
                Toast.makeText(getContext(), "Course Code and Name are required", Toast.LENGTH_SHORT).show();
                return;
            }

            int credits = 3;
            try {
                if (!creditsStr.isEmpty()) credits = Integer.parseInt(creditsStr);
            } catch (Exception ignored) {}

            if (existing == null) {
                Course c = new Course(sessionManager.getEmail(), code, name, instructor, credits);
                boolean added = dbHelper.addCourse(c);
                if (added) Toast.makeText(getContext(), "Course added!", Toast.LENGTH_SHORT).show();
            } else {
                existing.setCode(code);
                existing.setName(name);
                existing.setInstructor(instructor);
                existing.setCredits(credits);
                boolean updated = dbHelper.updateCourse(existing);
                if (updated) Toast.makeText(getContext(), "Course updated!", Toast.LENGTH_SHORT).show();
            }
            loadCourses();
        });

        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void confirmDeleteCourse(Course course) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Course")
                .setMessage("Are you sure you want to delete '" + course.getName() + "'?")
                .setPositiveButton(R.string.menu_delete, (dialog, which) -> {
                    boolean deleted = dbHelper.deleteCourse(course.getId());
                    if (deleted) {
                        Toast.makeText(getContext(), "Course deleted", Toast.LENGTH_SHORT).show();
                        loadCourses();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

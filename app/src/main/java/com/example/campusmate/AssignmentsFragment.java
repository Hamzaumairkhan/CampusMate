package com.example.campusmate;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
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

public class AssignmentsFragment extends Fragment implements AssignmentAdapter.OnAssignmentListener {

    private RecyclerView rvAssignments;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;

    private AssignmentAdapter adapter;
    private UserDatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private List<Assignment> assignmentList;

    private Assignment selectedAssignmentForContext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_assignments, container, false);

        if (getContext() != null) {
            dbHelper = new UserDatabaseHelper(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvAssignments = view.findViewById(R.id.rvAssignments);
        tvEmpty = view.findViewById(R.id.tvEmptyAssignments);
        fabAdd = view.findViewById(R.id.fabAddAssignment);

        rvAssignments.setLayoutManager(new LinearLayoutManager(getContext()));
        registerForContextMenu(rvAssignments);

        fabAdd.setOnClickListener(v -> showAddEditAssignmentDialog(null));

        loadAssignments();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAssignments();
    }

    private void loadAssignments() {
        if (sessionManager == null || dbHelper == null) return;
        String userEmail = sessionManager.getEmail();
        assignmentList = dbHelper.getAssignmentsByUser(userEmail);

        if (assignmentList.isEmpty()) {
            dbHelper.seedInitialDataForUser(userEmail);
            assignmentList = dbHelper.getAssignmentsByUser(userEmail);
        }

        if (assignmentList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvAssignments.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvAssignments.setVisibility(View.VISIBLE);
        }

        if (adapter == null) {
            adapter = new AssignmentAdapter(assignmentList, this);
            rvAssignments.setAdapter(adapter);
        } else {
            adapter.updateList(assignmentList);
        }
    }

    @Override
    public void onItemClick(Assignment assignment) {
        showAssignmentDetails(assignment);
    }

    @Override
    public void onItemLongClick(Assignment assignment, View view) {
        this.selectedAssignmentForContext = assignment;
        if (getActivity() != null) {
            getActivity().openContextMenu(rvAssignments);
        }
    }

    @Override
    public void onMenuClick(Assignment assignment, View anchorView) {
        if (getContext() == null) return;
        PopupMenu popup = new PopupMenu(getContext(), anchorView);
        popup.inflate(R.menu.popup_menu);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_view) {
                showAssignmentDetails(assignment);
                return true;
            } else if (id == R.id.popup_edit) {
                showAddEditAssignmentDialog(assignment);
                return true;
            } else if (id == R.id.popup_delete) {
                confirmDeleteAssignment(assignment);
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
            menu.setHeaderTitle("Assignment Actions");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedAssignmentForContext == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.context_edit) {
            showAddEditAssignmentDialog(selectedAssignmentForContext);
            return true;
        } else if (id == R.id.context_delete) {
            confirmDeleteAssignment(selectedAssignmentForContext);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showAssignmentDetails(Assignment assignment) {
        if (getContext() == null) return;
        String details = "Title: " + assignment.getTitle() + "\n\n" +
                "Course: " + assignment.getCourseName() + "\n\n" +
                "Due Date: " + assignment.getDueDate() + "\n\n" +
                "Status: " + assignment.getStatus();

        new AlertDialog.Builder(getContext())
                .setTitle("Assignment Details")
                .setMessage(details)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void showAddEditAssignmentDialog(Assignment existing) {
        if (getContext() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(existing == null ? "Add New Assignment" : "Edit Assignment");

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_edit_assignment, null);
        EditText etTitle = view.findViewById(R.id.etAssignmentTitle);
        EditText etCourse = view.findViewById(R.id.etAssignmentCourse);
        EditText etDueDate = view.findViewById(R.id.etAssignmentDueDate);
        Spinner spinnerStatus = view.findViewById(R.id.spinnerAssignmentStatus);

        String[] statuses = {"Pending", "In Progress", "Completed"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etCourse.setText(existing.getCourseName());
            etDueDate.setText(existing.getDueDate());
            for (int i = 0; i < statuses.length; i++) {
                if (statuses[i].equalsIgnoreCase(existing.getStatus())) {
                    spinnerStatus.setSelection(i);
                    break;
                }
            }
        }

        builder.setView(view);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String course = etCourse.getText().toString().trim();
            String due = etDueDate.getText().toString().trim();
            String status = spinnerStatus.getSelectedItem().toString();

            if (title.isEmpty() || course.isEmpty()) {
                Toast.makeText(getContext(), "Title and Course are required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (due.isEmpty()) due = "Dec 15, 2025";

            if (existing == null) {
                Assignment a = new Assignment(sessionManager.getEmail(), title, course, due, status);
                boolean added = dbHelper.addAssignment(a);
                if (added) Toast.makeText(getContext(), "Assignment added!", Toast.LENGTH_SHORT).show();
            } else {
                existing.setTitle(title);
                existing.setCourseName(course);
                existing.setDueDate(due);
                existing.setStatus(status);
                boolean updated = dbHelper.updateAssignment(existing);
                if (updated) Toast.makeText(getContext(), "Assignment updated!", Toast.LENGTH_SHORT).show();
            }
            loadAssignments();
        });

        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void confirmDeleteAssignment(Assignment assignment) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Assignment")
                .setMessage("Are you sure you want to delete '" + assignment.getTitle() + "'?")
                .setPositiveButton(R.string.menu_delete, (dialog, which) -> {
                    boolean deleted = dbHelper.deleteAssignment(assignment.getId());
                    if (deleted) {
                        Toast.makeText(getContext(), "Assignment deleted", Toast.LENGTH_SHORT).show();
                        loadAssignments();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

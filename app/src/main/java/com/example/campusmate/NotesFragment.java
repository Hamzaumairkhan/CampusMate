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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesFragment extends Fragment implements NoteAdapter.OnNoteListener {

    private RecyclerView rvNotes;
    private TextView tvEmpty;

    private NoteAdapter adapter;
    private UserDatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private List<Note> noteList;

    private Note selectedNoteForContext;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notes, container, false);

        if (getContext() != null) {
            dbHelper = new UserDatabaseHelper(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvNotes = view.findViewById(R.id.rvNotes);
        tvEmpty = view.findViewById(R.id.tvEmptyNotes);
        FloatingActionButton fabAdd = view.findViewById(R.id.fabAddNote);

        rvNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        registerForContextMenu(rvNotes);

        fabAdd.setOnClickListener(v -> showAddEditNoteDialog(null));

        loadNotes();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        if (sessionManager == null || dbHelper == null) return;
        String userEmail = sessionManager.getEmail();
        noteList = dbHelper.getNotesByUser(userEmail);

        if (noteList.isEmpty()) {
            dbHelper.seedInitialDataForUser(userEmail);
            noteList = dbHelper.getNotesByUser(userEmail);
        }

        if (noteList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvNotes.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvNotes.setVisibility(View.VISIBLE);
        }

        if (adapter == null) {
            adapter = new NoteAdapter(noteList, this);
            rvNotes.setAdapter(adapter);
        } else {
            adapter.updateList(noteList);
        }
    }

    @Override
    public void onItemClick(Note note) {
        showNoteDetails(note);
    }

    @Override
    public void onItemLongClick(Note note, View view) {
        this.selectedNoteForContext = note;
        if (getActivity() != null) {
            getActivity().openContextMenu(rvNotes);
        }
    }

    @Override
    public void onMenuClick(Note note, View anchorView) {
        if (getContext() == null) return;
        PopupMenu popup = new PopupMenu(getContext(), anchorView);
        popup.inflate(R.menu.popup_menu);
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_view) {
                showNoteDetails(note);
                return true;
            } else if (id == R.id.popup_edit) {
                showAddEditNoteDialog(note);
                return true;
            } else if (id == R.id.popup_delete) {
                confirmDeleteNote(note);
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
            menu.setHeaderTitle("Note Actions");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (selectedNoteForContext == null) return super.onContextItemSelected(item);

        int id = item.getItemId();
        if (id == R.id.context_edit) {
            showAddEditNoteDialog(selectedNoteForContext);
            return true;
        } else if (id == R.id.context_delete) {
            confirmDeleteNote(selectedNoteForContext);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showNoteDetails(Note note) {
        if (getContext() == null) return;
        String details = "Title: " + note.getTitle() + "\n\n" +
                "Date: " + note.getDateCreated() + "\n\n" +
                "Content:\n" + note.getContent();

        new AlertDialog.Builder(getContext())
                .setTitle("Study Note Details")
                .setMessage(details)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    private void showAddEditNoteDialog(Note existing) {
        if (getContext() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(existing == null ? "Create New Note" : "Edit Note");

        View view = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_edit_note, null);
        EditText etTitle = view.findViewById(R.id.etNoteTitle);
        EditText etContent = view.findViewById(R.id.etNoteContent);

        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etContent.setText(existing.getContent());
        }

        builder.setView(view);
        builder.setPositiveButton(R.string.save, (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(getContext(), "Note title is required", Toast.LENGTH_SHORT).show();
                return;
            }

            String dateStr = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(new Date());

            if (existing == null) {
                Note n = new Note(sessionManager.getEmail(), title, content, dateStr);
                boolean added = dbHelper.addNote(n);
                if (added) Toast.makeText(getContext(), "Note saved!", Toast.LENGTH_SHORT).show();
            } else {
                existing.setTitle(title);
                existing.setContent(content);
                boolean updated = dbHelper.updateNote(existing);
                if (updated) Toast.makeText(getContext(), "Note updated!", Toast.LENGTH_SHORT).show();
            }
            loadNotes();
        });

        builder.setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    private void confirmDeleteNote(Note note) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Note")
                .setMessage("Are you sure you want to delete '" + note.getTitle() + "'?")
                .setPositiveButton(R.string.menu_delete, (dialog, which) -> {
                    boolean deleted = dbHelper.deleteNote(note.getId());
                    if (deleted) {
                        Toast.makeText(getContext(), "Note deleted", Toast.LENGTH_SHORT).show();
                        loadNotes();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}

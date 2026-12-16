package com.example.campusmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

    public interface OnAssignmentListener {
        void onItemClick(Assignment assignment);
        void onItemLongClick(Assignment assignment, View view);
        void onMenuClick(Assignment assignment, View anchorView);
    }

    private List<Assignment> list;
    private final OnAssignmentListener listener;

    public AssignmentAdapter(List<Assignment> list, OnAssignmentListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<Assignment> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        Assignment assignment = list.get(position);
        holder.tvTitle.setText(assignment.getTitle());
        holder.tvCourse.setText(assignment.getCourseName());
        String dueStr = "Due: " + assignment.getDueDate();
        holder.tvDueDate.setText(dueStr);
        holder.tvStatus.setText(assignment.getStatus());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(assignment);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onItemLongClick(assignment, v);
            return true;
        });

        holder.btnMenu.setOnClickListener(v -> {
            if (listener != null) listener.onMenuClick(assignment, v);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class AssignmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCourse, tvDueDate, tvStatus;
        ImageView btnMenu;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvAssignmentTitle);
            tvCourse = itemView.findViewById(R.id.tvAssignmentCourse);
            tvDueDate = itemView.findViewById(R.id.tvAssignmentDueDate);
            tvStatus = itemView.findViewById(R.id.tvAssignmentStatus);
            btnMenu = itemView.findViewById(R.id.btnAssignmentMenu);
        }
    }
}

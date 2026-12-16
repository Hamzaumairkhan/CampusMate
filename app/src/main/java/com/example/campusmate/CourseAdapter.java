package com.example.campusmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseViewHolder> {

    public interface OnCourseListener {
        void onItemClick(Course course);
        void onItemLongClick(Course course, View view);
        void onMenuClick(Course course, View anchorView);
    }

    private List<Course> list;
    private final OnCourseListener listener;

    public CourseAdapter(List<Course> list, OnCourseListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public void updateList(List<Course> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new CourseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        Course course = list.get(position);
        holder.tvCode.setText(course.getCode());
        holder.tvName.setText(course.getName());
        String instStr = "Instructor: " + course.getInstructor();
        holder.tvInstructor.setText(instStr);
        String credStr = course.getCredits() + " Credits";
        holder.tvCredits.setText(credStr);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(course);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onItemLongClick(course, v);
            return true;
        });

        holder.btnMenu.setOnClickListener(v -> {
            if (listener != null) listener.onMenuClick(course, v);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class CourseViewHolder extends RecyclerView.ViewHolder {
        TextView tvCode, tvName, tvInstructor, tvCredits;
        ImageView btnMenu;

        public CourseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tvCourseCode);
            tvName = itemView.findViewById(R.id.tvCourseName);
            tvInstructor = itemView.findViewById(R.id.tvCourseInstructor);
            tvCredits = itemView.findViewById(R.id.tvCourseCredits);
            btnMenu = itemView.findViewById(R.id.btnCourseMenu);
        }
    }
}

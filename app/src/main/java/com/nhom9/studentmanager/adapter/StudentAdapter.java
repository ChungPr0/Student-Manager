package com.nhom9.studentmanager.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom9.studentmanager.R;
import com.nhom9.studentmanager.model.Student;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentActionListener {
        void onItemClick(Student student);
        void onEditClick(Student student);
        void onDeleteClick(Student student);
    }

    private List<Student> list = new ArrayList<>();
    private final boolean isAdminMode;
    private final OnStudentActionListener listener;

    public StudentAdapter(boolean isAdminMode, OnStudentActionListener listener) {
        this.isAdminMode = isAdminMode;
        this.listener = listener;
    }

    public void setData(List<Student> newList) {
        this.list = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student st = list.get(position);
        holder.tvItemName.setText(st.getStudentCode() + " - " + st.getFullName());
        holder.tvItemClassFaculty.setText("Lớp: " + st.getClassCode() + " | Khoa: " + st.getFacultyName());
        holder.tvItemStatus.setText("Trạng thái: " + st.getStatus());

        if ("Đang học".equalsIgnoreCase(st.getStatus())) {
            holder.tvItemStatus.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvItemStatus.setTextColor(Color.parseColor("#E65100"));
        }

        holder.layoutAdminActions.setVisibility(isAdminMode ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(st);
        });
        holder.btnEditStudent.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(st);
        });
        holder.btnDeleteStudent.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(st);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemName, tvItemClassFaculty, tvItemStatus;
        LinearLayout layoutAdminActions;
        ImageButton btnEditStudent, btnDeleteStudent;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemName = itemView.findViewById(R.id.tvItemName);
            tvItemClassFaculty = itemView.findViewById(R.id.tvItemClassFaculty);
            tvItemStatus = itemView.findViewById(R.id.tvItemStatus);
            layoutAdminActions = itemView.findViewById(R.id.layoutAdminActions);
            btnEditStudent = itemView.findViewById(R.id.btnEditStudent);
            btnDeleteStudent = itemView.findViewById(R.id.btnDeleteStudent);
        }
    }
}
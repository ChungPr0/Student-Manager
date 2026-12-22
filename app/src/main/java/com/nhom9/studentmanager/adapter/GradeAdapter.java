package com.nhom9.studentmanager.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.nhom9.studentmanager.R;
import com.nhom9.studentmanager.model.Grade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.GradeViewHolder> {

    public interface OnGradeActionListener {
        void onEditClick(Grade grade);
        void onDeleteClick(Grade grade);
    }

    private static final int COLOR_PASS_PRIMARY = Color.parseColor("#2E7D32");
    private static final int COLOR_PASS_DARK = Color.parseColor("#1B5E20");
    private static final int COLOR_PASS_BADGE_BG = Color.parseColor("#C8E6C9");
    private static final int COLOR_PASS_CARD_BG = Color.parseColor("#F1F8E9");

    private static final int COLOR_FAIL_PRIMARY = Color.parseColor("#C62828");
    private static final int COLOR_FAIL_DARK = Color.parseColor("#B71C1C");
    private static final int COLOR_FAIL_BADGE_BG = Color.parseColor("#FFCDD2");
    private static final int COLOR_FAIL_CARD_BG = Color.parseColor("#FFEBEE");

    private List<Grade> gradeList = new ArrayList<>();
    private final boolean isAdminMode;
    private final OnGradeActionListener listener;

    // Constructor dùng cho màn hình Tra cứu điểm (Client)
    public GradeAdapter() {
        this(false, null);
    }

    // Constructor dùng cho màn hình Quản lý điểm (Admin)
    public GradeAdapter(boolean isAdminMode, OnGradeActionListener listener) {
        this.isAdminMode = isAdminMode;
        this.listener = listener;
    }

    public void setData(List<Grade> newList) {
        this.gradeList = newList != null ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grade, parent, false);
        return new GradeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GradeViewHolder holder, int position) {
        Grade grade = gradeList.get(position);

        // Nếu là Admin thì hiện thêm dòng Mã SV - Họ tên và 2 nút Sửa / Xóa
        if (isAdminMode) {
            String studentCode = grade.getStudentCode() != null ? grade.getStudentCode() : "";
            String studentName = grade.getStudentName() != null ? grade.getStudentName() : "";
            holder.tvStudentLabel.setText(studentCode + " - " + studentName);
            holder.tvStudentLabel.setVisibility(View.VISIBLE);
            holder.layoutAdminGradeActions.setVisibility(View.VISIBLE);
        } else {
            holder.tvStudentLabel.setVisibility(View.GONE);
            holder.layoutAdminGradeActions.setVisibility(View.GONE);
        }

        String subjectCode = grade.getSubjectCode() != null ? grade.getSubjectCode() : "";
        String subjectName = grade.getSubjectName() != null ? grade.getSubjectName() : "";
        holder.tvSubjectTitle.setText(subjectCode.isEmpty() ? subjectName : subjectCode + " - " + subjectName);

        StringBuilder meta = new StringBuilder();
        meta.append(grade.getCredits()).append(" tín chỉ");
        if (grade.getSemesterName() != null && !grade.getSemesterName().isEmpty()) {
            meta.append(" • ").append(grade.getSemesterName());
            if (grade.getAcademicYear() != null && !grade.getAcademicYear().isEmpty()) {
                meta.append(" (").append(grade.getAcademicYear()).append(")");
            }
        }
        holder.tvSubjectMeta.setText(meta.toString());

        holder.tvComponentScores.setText(String.format(
                Locale.US,
                "CC: %.1f  |  GK: %.1f  |  CK: %.1f",
                grade.getAttendanceScore(),
                grade.getMidtermScore(),
                grade.getFinalScore()
        ));

        String letter = grade.getLetterGrade() != null && !grade.getLetterGrade().isEmpty()
                ? grade.getLetterGrade().trim().toUpperCase(Locale.US)
                : Grade.convertToLetterGrade(grade.getTotalScore());

        holder.tvTotalScore.setText(String.format(Locale.US, "%.1f (%s)", grade.getTotalScore(), letter));

        boolean isFail = "F".equalsIgnoreCase(letter)
                || "Học lại".equalsIgnoreCase(grade.getPassStatus())
                || grade.getTotalScore() < 4.0f;

        if (isFail) {
            holder.cardGradeItem.setCardBackgroundColor(COLOR_FAIL_CARD_BG);
            holder.viewStatusIndicator.setBackgroundColor(COLOR_FAIL_PRIMARY);
            holder.tvTotalScore.setTextColor(COLOR_FAIL_PRIMARY);
            holder.tvPassStatus.setText("F - Học lại");
            holder.tvPassStatus.setTextColor(COLOR_FAIL_DARK);
            holder.tvPassStatus.setBackgroundColor(COLOR_FAIL_BADGE_BG);
        } else {
            holder.cardGradeItem.setCardBackgroundColor(COLOR_PASS_CARD_BG);
            holder.viewStatusIndicator.setBackgroundColor(COLOR_PASS_PRIMARY);
            holder.tvTotalScore.setTextColor(COLOR_PASS_PRIMARY);
            holder.tvPassStatus.setText("Đạt");
            holder.tvPassStatus.setTextColor(COLOR_PASS_DARK);
            holder.tvPassStatus.setBackgroundColor(COLOR_PASS_BADGE_BG);
        }

        holder.btnEditGrade.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(grade);
            }
        });

        holder.btnDeleteGrade.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(grade);
            }
        });
    }

    @Override
    public int getItemCount() {
        return gradeList.size();
    }

    public static class GradeViewHolder extends RecyclerView.ViewHolder {
        CardView cardGradeItem;
        View viewStatusIndicator;
        TextView tvStudentLabel;
        TextView tvSubjectTitle;
        TextView tvSubjectMeta;
        TextView tvComponentScores;
        TextView tvTotalScore;
        TextView tvPassStatus;
        LinearLayout layoutAdminGradeActions;
        ImageButton btnEditGrade;
        ImageButton btnDeleteGrade;

        public GradeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardGradeItem = itemView.findViewById(R.id.cardGradeItem);
            viewStatusIndicator = itemView.findViewById(R.id.viewStatusIndicator);
            tvStudentLabel = itemView.findViewById(R.id.tvStudentLabel);
            tvSubjectTitle = itemView.findViewById(R.id.tvSubjectTitle);
            tvSubjectMeta = itemView.findViewById(R.id.tvSubjectMeta);
            tvComponentScores = itemView.findViewById(R.id.tvComponentScores);
            tvTotalScore = itemView.findViewById(R.id.tvTotalScore);
            tvPassStatus = itemView.findViewById(R.id.tvPassStatus);
            layoutAdminGradeActions = itemView.findViewById(R.id.layoutAdminGradeActions);
            btnEditGrade = itemView.findViewById(R.id.btnEditGrade);
            btnDeleteGrade = itemView.findViewById(R.id.btnDeleteGrade);
        }
    }
}

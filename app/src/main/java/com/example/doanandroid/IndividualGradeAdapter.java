package com.example.doanandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class IndividualGradeAdapter extends RecyclerView.Adapter<IndividualGradeAdapter.IndividualGradeViewHolder> {

    private List<BangDiemWithMonHoc> gradeList = new ArrayList<>();
    private OnItemActionListener listener;
    private String userRole; // Thêm biến lưu quyền người dùng

    public interface OnItemActionListener {
        void onEditClick(BangDiemWithMonHoc grade);
        void onDeleteClick(BangDiemWithMonHoc grade);
    }

    public void setOnItemActionListener(OnItemActionListener listener) {
        this.listener = listener;
    }

    // Phương thức để nhận Role từ Activity
    public void setUserRole(String role) {
        this.userRole = role;
    }

    public static class BangDiemWithMonHoc extends BangDiem {
        public String tenMonHoc;
    }

    public void setGrades(List<BangDiemWithMonHoc> grades) {
        this.gradeList = grades;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IndividualGradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_individual_grade, parent, false);
        return new IndividualGradeViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull IndividualGradeViewHolder holder, int position) {
        BangDiemWithMonHoc grade = gradeList.get(position);
        holder.tvSubjectName.setText(grade.tenMonHoc);
        holder.tvGradeDetails.setText(String.format("%s - Năm học %s", grade.hocKy, grade.namHoc));
        holder.tvScore.setText(String.format(Locale.getDefault(), "%.1f", grade.diem));

        // KIỂM TRA QUYỀN: Ẩn nút sửa/xóa nếu là Học sinh
        if ("Học sinh".equalsIgnoreCase(userRole)) {
            holder.btnEditGrade.setVisibility(View.GONE);
            holder.btnDeleteGrade.setVisibility(View.GONE);
        } else {
            holder.btnEditGrade.setVisibility(View.VISIBLE);
            holder.btnDeleteGrade.setVisibility(View.VISIBLE);
            
            holder.btnEditGrade.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(grade);
            });

            holder.btnDeleteGrade.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(grade);
            });
        }
    }

    @Override
    public int getItemCount() {
        return gradeList.size();
    }

    static class IndividualGradeViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjectName, tvGradeDetails, tvScore;
        ImageView btnEditGrade, btnDeleteGrade;

        public IndividualGradeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjectName = itemView.findViewById(R.id.tvSubjectName);
            tvGradeDetails = itemView.findViewById(R.id.tvGradeDetails);
            tvScore = itemView.findViewById(R.id.tvScore);
            btnEditGrade = itemView.findViewById(R.id.btnEditGrade);
            btnDeleteGrade = itemView.findViewById(R.id.btnDeleteGrade);
        }
    }
}

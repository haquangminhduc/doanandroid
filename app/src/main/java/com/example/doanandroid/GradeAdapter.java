package com.example.doanandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GradeAdapter extends RecyclerView.Adapter<GradeAdapter.GradeViewHolder> {

    private List<StudentWithGPA> studentList = new ArrayList<>();
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(StudentWithGPA student);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public static class StudentWithGPA {
        public int id;
        public String name;
        public String className;
        public Double avg;
    }

    public void setStudents(List<StudentWithGPA> students) {
        this.studentList = students;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grade, parent, false);
        return new GradeViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull GradeViewHolder holder, int position) {
        StudentWithGPA student = studentList.get(position);
        holder.tvName.setText(student.name);
        holder.tvClass.setText(student.className);
        if (student.avg != null) {
            holder.tvGPA.setText(String.format(Locale.getDefault(), "%.2f", student.avg));
            holder.tvGPA.setTextColor(student.avg >= 5.0 ? 0xFF4CAF50 : 0xFFF44336);
        } else {
            holder.tvGPA.setText("N/A");
            holder.tvGPA.setTextColor(0xFF757575);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(student);
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    static class GradeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvClass, tvGPA;

        public GradeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvGradeName);
            tvClass = itemView.findViewById(R.id.tvGradeClass);
            tvGPA = itemView.findViewById(R.id.tvGradeGPA);
        }
    }
}

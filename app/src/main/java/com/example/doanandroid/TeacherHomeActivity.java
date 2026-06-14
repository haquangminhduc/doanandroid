package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class TeacherHomeActivity extends AppCompatActivity {

    private String userName;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_home);

        userName = getIntent().getStringExtra("USER_NAME");
        userRole = getIntent().getStringExtra("USER_ROLE");

        TextView tvName = findViewById(R.id.tvTeacherNameHome);
        if (tvName != null) {
            tvName.setText("Giáo viên: " + userName);
        }

        MaterialCardView cardTeacherClasses = findViewById(R.id.cardTeacherClasses);
        MaterialCardView cardTeacherAttendance = findViewById(R.id.cardTeacherAttendance);
        MaterialCardView cardTeacherGrades = findViewById(R.id.cardTeacherGrades);
        MaterialCardView cardTeacherViolations = findViewById(R.id.cardTeacherViolations);
        MaterialCardView cardTeacherLogout = findViewById(R.id.cardTeacherLogout);

        cardTeacherClasses.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClassListActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            startActivity(intent);
        });

        cardTeacherAttendance.setOnClickListener(v -> {
            Intent intent = new Intent(this, AttendanceActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            startActivity(intent);
        });

        cardTeacherGrades.setOnClickListener(v -> {
            // Có thể chuyển đến màn hình chọn lớp để nhập điểm
            Intent intent = new Intent(this, GradeActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            startActivity(intent);
        });

        cardTeacherViolations.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViolationListActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            startActivity(intent);
        });

        cardTeacherLogout.setOnClickListener(v -> {
            finish();
            startActivity(new Intent(this, MainActivity.class));
        });
    }
}

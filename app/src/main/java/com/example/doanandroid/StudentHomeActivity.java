package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;

public class StudentHomeActivity extends AppCompatActivity {

    private String userName;
    private String userRole;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        userName = getIntent().getStringExtra("USER_NAME");
        userRole = getIntent().getStringExtra("USER_ROLE");
        db = AppDatabase.getInstance(this);

        TextView tvName = findViewById(R.id.tvStudentNameHome);
        TextView tvClass = findViewById(R.id.tvStudentClassHome);
        
        tvName.setText(userName);
        
        // Lấy thông tin lớp của học sinh từ DB
        new Thread(() -> {
            HocSinh hs = db.studentDao().getStudentById(1); // Giả định hoặc tìm theo tên
            // Trong thực tế nên tìm theo mã HS liên kết với User
            runOnUiThread(() -> {
                // tvClass.setText("Mã số: " + hs.ma_sv);
            });
        }).start();

        MaterialCardView cardGrades = findViewById(R.id.cardGrades);
        MaterialCardView cardAttendance = findViewById(R.id.cardAttendance);
        MaterialCardView cardViolations = findViewById(R.id.cardViolations);
        MaterialCardView cardInfo = findViewById(R.id.cardInfo);
        MaterialCardView cardLogout = findViewById(R.id.cardLogout);

        cardGrades.setOnClickListener(v -> {
            Intent intent = new Intent(this, GradeActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });

        cardAttendance.setOnClickListener(v -> {
            // Chuyển đến màn hình xem điểm danh cá nhân
            Toast.makeText(this, "Tính năng đang phát triển", Toast.LENGTH_SHORT).show();
        });

        cardViolations.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViolationListActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });

        cardInfo.setOnClickListener(v -> {
            // Chuyển đến StudentDetailActivity nhưng với chế độ xem
            // Cần ID học sinh thực tế
        });

        cardLogout.setOnClickListener(v -> {
            finish();
            startActivity(new Intent(this, MainActivity.class));
        });
    }
}

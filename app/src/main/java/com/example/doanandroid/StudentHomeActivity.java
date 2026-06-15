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
    private int myStudentId = -1;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_home);

        userName = getIntent().getStringExtra("USER_NAME");
        userRole = getIntent().getStringExtra("USER_ROLE");
        db = AppDatabase.getInstance(this);
        sessionManager = new SessionManager(this);

        TextView tvName = findViewById(R.id.tvStudentNameHome);
        TextView tvClass = findViewById(R.id.tvStudentClassHome);

        if (tvName != null) {
            tvName.setText("Xin chào, " + userName);
        }

        // Lấy thông tin chi tiết của học sinh từ database
        new Thread(() -> {
            StudentWithClass me = db.studentDao().getStudentWithClassByMaSV(userName);
            if (me != null) {
                myStudentId = me.id;
                runOnUiThread(() -> {
                    if (tvName != null) tvName.setText("Xin chào: " + me.ho_ten);
                    if (tvClass != null) tvClass.setText("Lớp: " + me.ten_lop);
                });
            }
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
            Toast.makeText(this, "Tính năng xem lịch sử điểm danh đang được cập nhật", Toast.LENGTH_SHORT).show();
        });

        cardViolations.setOnClickListener(v -> {
            Intent intent = new Intent(this, ViolationListActivity.class);
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });

        cardInfo.setOnClickListener(v -> {
            if (myStudentId != -1) {
                Intent intent = new Intent(this, StudentDetailActivity.class);
                intent.putExtra("STUDENT_ID", myStudentId);
                intent.putExtra("USER_ROLE", userRole);
                intent.putExtra("USER_NAME", userName);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Đang tải dữ liệu, vui lòng thử lại sau!", Toast.LENGTH_SHORT).show();
            }
        });

        cardLogout.setOnClickListener(v -> {
            sessionManager.logout();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}

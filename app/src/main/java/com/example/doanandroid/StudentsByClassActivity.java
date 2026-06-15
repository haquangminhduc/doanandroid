package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class StudentsByClassActivity extends AppCompatActivity {
    private AppDatabase db;
    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private String userRole;
    private String userName;
    private int classId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sử dụng layout activity_home nhưng chúng ta sẽ chỉ dùng phần danh sách
        setContentView(R.layout.activity_home); 

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");
        classId = getIntent().getIntExtra("CLASS_ID", -1);

        db = AppDatabase.getInstance(this);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            }
        }

        // Tắt DrawerLayout nếu đang dùng activity_home để tránh crash do thiếu init drawer
        View drawer = findViewById(R.id.drawer_layout);
        if (drawer instanceof androidx.drawerlayout.widget.DrawerLayout) {
            ((androidx.drawerlayout.widget.DrawerLayout) drawer).setDrawerLockMode(androidx.drawerlayout.widget.DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        }

        // Ẩn các thành phần không cần thiết
        View searchLayout = findViewById(R.id.searchEditText);
        if (searchLayout != null) searchLayout.setVisibility(View.GONE);
        
        View btnAdd = findViewById(R.id.btnAddStudent);
        if (btnAdd != null) btnAdd.setVisibility(View.GONE);

        // RecyclerView
        rvStudents = findViewById(R.id.rvStudents);
        if (rvStudents != null) {
            rvStudents.setLayoutManager(new LinearLayoutManager(this));
            adapter = new StudentAdapter();
            rvStudents.setAdapter(adapter);

            loadStudents();

            adapter.setOnItemClickListener(student -> {
                Intent intent = new Intent(this, StudentDetailActivity.class);
                intent.putExtra("STUDENT_ID", student.id);
                intent.putExtra("USER_ROLE", userRole);
                intent.putExtra("USER_NAME", userName);
                startActivity(intent);
            });
        }
    }

    private void loadStudents() {
        new Thread(() -> {
            LopHoc lopHoc = db.classDao().getClassById(classId);
            List<StudentWithClass> students = db.studentDao().getStudentsByClassWithClass(classId);
            runOnUiThread(() -> {
                if (lopHoc != null && getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Lớp: " + lopHoc.ten_lop);
                }
                adapter.setStudents(students);
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

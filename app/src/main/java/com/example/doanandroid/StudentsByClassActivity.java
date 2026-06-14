package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class StudentsByClassActivity extends AppCompatActivity {
    private AppDatabase db;
    private RecyclerView rvStudents;
    private StudentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home); 

        db = AppDatabase.getInstance(this);
        int classId = getIntent().getIntExtra("CLASS_ID", -1);
        
        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                
                // Lấy tên lớp để hiển thị lên tiêu đề
                LopHoc lopHoc = db.classDao().getClassById(classId);
                if (lopHoc != null) {
                    getSupportActionBar().setTitle("Lớp: " + lopHoc.ten_lop);
                } else {
                    getSupportActionBar().setTitle("Học sinh theo lớp");
                }
            }
        }

        // Initialize RecyclerView
        rvStudents = findViewById(R.id.rvStudents);
        if (rvStudents != null) {
            rvStudents.setLayoutManager(new LinearLayoutManager(this));
            adapter = new StudentAdapter();
            rvStudents.setAdapter(adapter);

            // Load students for this class
            List<StudentWithClass> students = db.studentDao().getStudentsByClassWithClass(classId);
            adapter.setStudents(students);

            // Handle item clicks
            adapter.setOnItemClickListener(student -> {
                Intent intent = new Intent(StudentsByClassActivity.this, StudentDetailActivity.class);
                intent.putExtra("STUDENT_ID", student.id);
                startActivity(intent);
            });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
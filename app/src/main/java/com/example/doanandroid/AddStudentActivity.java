package com.example.doanandroid;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class AddStudentActivity extends AppCompatActivity {
    private EditText etStudentId, etFullName, etClass;
    private Button btnSave, btnBack;
    private AppDatabase db;
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        // Nhận thông tin vai trò
        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        db = AppDatabase.getInstance(this);

        etStudentId = findViewById(R.id.etStudentId);
        etFullName = findViewById(R.id.etFullName);
        etClass = findViewById(R.id.etGpa); 
        btnSave = findViewById(R.id.btnSaveStudent);
        btnBack = findViewById(R.id.btnBack);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Thêm Học Sinh Mới");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            if ("Học sinh".equalsIgnoreCase(userRole)) {
                Toast.makeText(this, "Bạn không có quyền thực hiện thao tác này!", Toast.LENGTH_SHORT).show();
                return;
            }

            String msv = etStudentId.getText().toString().trim();
            String name = etFullName.getText().toString().trim();
            String className = etClass.getText().toString().trim();

            if (msv.isEmpty() || name.isEmpty() || className.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            new Thread(() -> {
                try {
                    // 1. Kiểm tra lớp
                    LopHoc existingClass = db.classDao().getClassByName(className);
                    int finalClassId;

                    if (existingClass != null) {
                        finalClassId = existingClass.id;
                    } else {
                        LopHoc newClass = new LopHoc();
                        newClass.ten_lop = className;
                        finalClassId = (int) db.classDao().insertClass(newClass);
                    }

                    // 2. Thêm học sinh
                    HocSinh hs = new HocSinh();
                    hs.ma_sv = msv;
                    hs.ho_ten = name;
                    hs.classId = finalClassId;

                    db.studentDao().insertStudent(hs);
                    
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Thêm học sinh thành công!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();
        });

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }
}

package com.example.doanandroid;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class AddStudentActivity extends AppCompatActivity {
    EditText etStudentId, etFullName, etClass;
    Button btnSave, btnBack;
    // DatabaseHelper dbHelper; // BỎ CÁI NÀY
    AppDatabase db; // DÙNG CÁI NÀY

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        db = AppDatabase.getInstance(this); // Khởi tạo Room

        etStudentId = findViewById(R.id.etStudentId);
        etFullName = findViewById(R.id.etFullName);
        etClass = findViewById(R.id.etGpa); // Đây là ô nhập ID lớp
        btnSave = findViewById(R.id.btnSaveStudent);
        btnBack = findViewById(R.id.btnBack);

        //nútquaylai
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String msv = etStudentId.getText().toString().trim();
            String name = etFullName.getText().toString().trim();
            String className = etClass.getText().toString().trim(); // Bây giờ là tên lớp (VD: 12A4)

            if (msv.isEmpty() || name.isEmpty() || className.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 1. Kiểm tra xem lớp này đã tồn tại trong bảng classes chưa
            LopHoc existingClass = db.classDao().getClassByName(className);
            int finalClassId;

            if (existingClass != null) {
                // Nếu đã có lớp này rồi, lấy ID của nó
                finalClassId = existingClass.id;
            } else {
                // Nếu chưa có lớp này, tự động tạo mới một lớp
                LopHoc newClass = new LopHoc();
                newClass.ten_lop = className;
                finalClassId = (int) db.classDao().insertClass(newClass);
            }

            // 2. Tạo đối tượng học sinh và gán ID lớp vừa tìm được/tạo được
            HocSinh hs = new HocSinh();
            hs.ma_sv = msv;
            hs.ho_ten = name;
            hs.classId = finalClassId;

            try {
                db.studentDao().insertStudent(hs);
                Toast.makeText(this, "Thêm học sinh thành công!", Toast.LENGTH_SHORT).show();
                finish();
            } catch (Exception e) {
                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
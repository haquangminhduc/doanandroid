package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.List;
import java.util.Locale;

public class StudentDetailActivity extends AppCompatActivity {

    private EditText etMsv, etName, etClass;
    private Button btnUpdate, btnDelete, btnBack, btnAddGrade;
    private TextView tvDiemTB, tvHocLuc;

    private AppDatabase db;
    private int studentId;
    private HocSinh currentStudent;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        db = AppDatabase.getInstance(this);
        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        userRole = getIntent().getStringExtra("USER_ROLE");

        // Ánh xạ View
        etMsv = findViewById(R.id.etDetailMsv);
        etName = findViewById(R.id.etDetailName);
        etClass = findViewById(R.id.etDetailClass);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBackDetail);
        tvDiemTB = findViewById(R.id.tvDiemTB);
        tvHocLuc = findViewById(R.id.tvHocLuc);
        btnAddGrade = findViewById(R.id.btnAddGrade);

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Chi Tiết Học Sinh");
            }
        }

        // PHÂN QUYỀN: Nếu là học sinh, ẩn các chức năng chỉnh sửa
        if ("student".equalsIgnoreCase(userRole)) {
            btnUpdate.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
            btnAddGrade.setVisibility(View.GONE);
            etMsv.setEnabled(false);
            etName.setEnabled(false);
            etClass.setEnabled(false);
        }

        if (studentId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID học sinh!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadStudentData();

        btnUpdate.setOnClickListener(v -> {
            if (currentStudent != null) {
                try {
                    currentStudent.ma_sv = etMsv.getText().toString().trim();
                    currentStudent.ho_ten = etName.getText().toString().trim();
                    currentStudent.classId = Integer.parseInt(etClass.getText().toString().trim());

                    new Thread(() -> {
                        db.studentDao().updateStudent(currentStudent);
                        runOnUiThread(() -> {
                            Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }).start();
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Mã lớp phải là số!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (currentStudent != null) {
                new Thread(() -> {
                    db.studentDao().deleteStudent(currentStudent);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Đã xóa học sinh!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                }).start();
            }
        });

        if (btnAddGrade != null) {
            btnAddGrade.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddGradeActivity.class);
                intent.putExtra("STUDENT_ID", studentId);
                startActivity(intent);
            });
        }

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadStudentData() {
        new Thread(() -> {
            currentStudent = db.studentDao().getStudentById(studentId);
            List<BangDiem> dsDiem = db.bangDiemDao().getBangDiemByStudentId(studentId);

            runOnUiThread(() -> {
                if (currentStudent != null) {
                    etMsv.setText(currentStudent.ma_sv);
                    etName.setText(currentStudent.ho_ten);
                    etClass.setText(String.valueOf(currentStudent.classId));

                    if (dsDiem != null && !dsDiem.isEmpty()) {
                        double tong = 0;
                        for (BangDiem b : dsDiem) {
                            tong += b.diem;
                        }
                        double diemTB = tong / dsDiem.size();
                        tvDiemTB.setText(String.format(Locale.getDefault(), "Điểm TB: %.2f", diemTB));
                        tvHocLuc.setText("Học lực: " + xepLoai(diemTB));
                    } else {
                        tvDiemTB.setText("Điểm TB: Chưa có điểm");
                        tvHocLuc.setText("Học lực: N/A");
                    }
                }
            });
        }).start();
    }

    private String xepLoai(double diemTB) {
        if (diemTB >= 8.0) return "Giỏi";
        if (diemTB >= 6.5) return "Khá";
        if (diemTB >= 5.0) return "Trung bình";
        return "Yếu";
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
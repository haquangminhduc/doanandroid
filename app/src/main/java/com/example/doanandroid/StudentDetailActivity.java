package com.example.doanandroid;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentDetailActivity extends AppCompatActivity {

    private EditText etMsv, etName, etClass;
    private Button btnUpdate, btnDelete, btnBack, btnAddGrade;
    private TextView tvDiemTB, tvHocLuc;
    private RecyclerView rvIndividualGrades;
    private IndividualGradeAdapter individualGradeAdapter;

    private AppDatabase db;
    private int studentId;
    private HocSinh currentStudent;
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        db = AppDatabase.getInstance(this);
        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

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

        // Setup RecyclerView cho điểm chi tiết
        rvIndividualGrades = findViewById(R.id.rvIndividualGrades);
        if (rvIndividualGrades != null) {
            rvIndividualGrades.setLayoutManager(new LinearLayoutManager(this));
            individualGradeAdapter = new IndividualGradeAdapter();
            
            // TRUYỀN QUYỀN VÀO ADAPTER ĐỂ ẨN NÚT SỬA/XÓA ĐIỂM
            individualGradeAdapter.setUserRole(userRole);
            
            rvIndividualGrades.setAdapter(individualGradeAdapter);

            individualGradeAdapter.setOnItemActionListener(new IndividualGradeAdapter.OnItemActionListener() {
                @Override
                public void onEditClick(IndividualGradeAdapter.BangDiemWithMonHoc grade) {
                    Intent intent = new Intent(StudentDetailActivity.this, AddGradeActivity.class);
                    intent.putExtra("STUDENT_ID", studentId);
                    intent.putExtra("GRADE_ID_TO_EDIT", grade.id);
                    intent.putExtra("USER_ROLE", userRole);
                    intent.putExtra("USER_NAME", userName);
                    startActivity(intent);
                }

                @Override
                public void onDeleteClick(IndividualGradeAdapter.BangDiemWithMonHoc grade) {
                    new AlertDialog.Builder(StudentDetailActivity.this)
                            .setTitle("Xác nhận xóa")
                            .setMessage("Bạn có chắc chắn muốn xóa điểm môn " + grade.tenMonHoc + " này không?")
                            .setPositiveButton("Xóa", (dialog, which) -> {
                                new Thread(() -> {
                                    db.bangDiemDao().deleteDiem(grade);
                                    runOnUiThread(() -> {
                                        Toast.makeText(StudentDetailActivity.this, "Đã xóa điểm", Toast.LENGTH_SHORT).show();
                                        loadStudentData(); // Tải lại dữ liệu sau khi xóa
                                        loadIndividualGrades();
                                    });
                                }).start();
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                }
            });
        }

        // Toolbar setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Chi Tiết Học Sinh");
            }
        }

        // PHÂN QUYỀN UI: Ẩn các nút thao tác chính
        if ("Học sinh".equalsIgnoreCase(userRole)) {
            if (btnUpdate != null) btnUpdate.setVisibility(View.GONE);
            if (btnDelete != null) btnDelete.setVisibility(View.GONE);
            if (btnAddGrade != null) btnAddGrade.setVisibility(View.GONE);
            if (etMsv != null) etMsv.setEnabled(false);
            if (etName != null) etName.setEnabled(false);
            if (etClass != null) etClass.setEnabled(false);
        } else if ("Giáo viên".equalsIgnoreCase(userRole)) {
            if (btnDelete != null) btnDelete.setVisibility(View.GONE);
        }

        if (studentId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID học sinh!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadStudentData();
        loadIndividualGrades();

        if (btnUpdate != null) {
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
        }

        if (btnDelete != null) {
            btnDelete.setOnClickListener(v -> {
                if (currentStudent != null) {
                    new AlertDialog.Builder(this)
                            .setTitle("Xác nhận xóa học sinh")
                            .setMessage("Bạn có chắc chắn muốn xóa học sinh này không? Mọi dữ liệu liên quan (điểm, điểm danh, vi phạm) cũng sẽ bị xóa.")
                            .setPositiveButton("Xóa", (dialog, which) -> {
                                new Thread(() -> {
                                    db.studentDao().deleteStudent(currentStudent);
                                    runOnUiThread(() -> {
                                        Toast.makeText(StudentDetailActivity.this, "Đã xóa học sinh!", Toast.LENGTH_SHORT).show();
                                        finish();
                                    });
                                }).start();
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                }
            });
        }

        if (btnAddGrade != null) {
            btnAddGrade.setOnClickListener(v -> {
                Intent intent = new Intent(this, AddGradeActivity.class);
                intent.putExtra("STUDENT_ID", studentId);
                intent.putExtra("USER_ROLE", userRole);
                intent.putExtra("USER_NAME", userName);
                startActivity(intent);
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
    }

    private void loadStudentData() {
        new Thread(() -> {
            currentStudent = db.studentDao().getStudentById(studentId);
            runOnUiThread(() -> {
                if (currentStudent != null) {
                    if (etMsv != null) etMsv.setText(currentStudent.ma_sv);
                    if (etName != null) etName.setText(currentStudent.ho_ten);
                    if (etClass != null) etClass.setText(String.valueOf(currentStudent.classId));
                    updateAverageGradeAndRank();
                } else {
                    Toast.makeText(StudentDetailActivity.this, "Không tìm thấy thông tin học sinh", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }).start();
    }
    
    private void updateAverageGradeAndRank() {
        new Thread(() -> {
            Double avg = db.bangDiemDao().getAveragePoint(studentId);
            runOnUiThread(() -> {
                if (tvDiemTB != null) {
                    if (avg != null) {
                        tvDiemTB.setText(String.format(Locale.getDefault(), "Điểm TB: %.2f", avg));
                        if (tvHocLuc != null) tvHocLuc.setText("Học lực: " + xepLoai(avg));
                    } else {
                        tvDiemTB.setText("Điểm TB: Chưa có điểm");
                        if (tvHocLuc != null) tvHocLuc.setText("Học lực: N/A");
                    }
                }
            });
        }).start();
    }

    private void loadIndividualGrades() {
        new Thread(() -> {
            List<IndividualGradeAdapter.BangDiemWithMonHoc> grades = db.bangDiemDao().getGradesWithSubjectByStudent(studentId);
            runOnUiThread(() -> {
                if (individualGradeAdapter != null) {
                    individualGradeAdapter.setGrades(grades);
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
    protected void onResume() {
        super.onResume();
        loadStudentData();
        loadIndividualGrades();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

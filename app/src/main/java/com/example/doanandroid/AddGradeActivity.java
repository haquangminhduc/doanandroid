package com.example.doanandroid;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddGradeActivity extends AppCompatActivity {
    private TextView tvStudentName;
    private LinearLayout containerGrades;
    private Button btnSaveGrade;
    private AutoCompleteTextView spSemester;
    private EditText etYear;
    private AppDatabase db;
    private int studentId;
    private String userRole;
    private String userName;
    private int gradeIdToEdit = -1; 
    private Map<Integer, EditText> subjectScoreMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_grade);

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");
        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        gradeIdToEdit = getIntent().getIntExtra("GRADE_ID_TO_EDIT", -1);

        db = AppDatabase.getInstance(this);

        tvStudentName = findViewById(R.id.tvStudentName);
        containerGrades = findViewById(R.id.containerGrades);
        btnSaveGrade = findViewById(R.id.btnSaveGrade);
        spSemester = findViewById(R.id.spSemester);
        etYear = findViewById(R.id.etYear);

        // PHÂN QUYỀN: Nếu là học sinh, ẩn nút lưu và vô hiệu hóa các trường nhập liệu chính
        if ("Học sinh".equalsIgnoreCase(userRole)) {
            if (btnSaveGrade != null) btnSaveGrade.setVisibility(View.GONE);
            if (spSemester != null) spSemester.setEnabled(false);
            if (etYear != null) etYear.setEnabled(false);
        }

        String[] semesters = {"Học kỳ 1", "Học kỳ 2", "Học kỳ phụ"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, semesters);
        if (spSemester != null) {
            spSemester.setAdapter(adapter);
            spSemester.setText(semesters[0], false);
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            String title = gradeIdToEdit != -1 ? "Chi Tiết Điểm" : "Bảng Điểm Học Sinh";
            if (!"Học sinh".equalsIgnoreCase(userRole)) {
                title = gradeIdToEdit != -1 ? "Chỉnh Sửa Điểm" : "Nhập Điểm Học Sinh";
            }
            getSupportActionBar().setTitle(title);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        if (btnSaveGrade != null) {
            btnSaveGrade.setText(gradeIdToEdit != -1 ? "Cập nhật Điểm" : "Lưu Điểm");
        }

        if (studentId == -1) {
            Toast.makeText(this, "Lỗi: Không tìm thấy ID học sinh!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadStudentInfo();
        loadSubjectRowsAndGrades();

        if (btnSaveGrade != null && !"Học sinh".equalsIgnoreCase(userRole)) {
            btnSaveGrade.setOnClickListener(v -> saveAllGrades());
        }
    }

    private void loadStudentInfo() {
        new Thread(() -> {
            HocSinh hs = db.studentDao().getStudentById(studentId);
            runOnUiThread(() -> {
                if (hs != null && tvStudentName != null) {
                    tvStudentName.setText("Học sinh: " + hs.ho_ten);
                }
            });
        }).start();
    }

    private void loadSubjectRowsAndGrades() {
        new Thread(() -> {
            List<MonHoc> listMonHoc = db.monHocDao().getAllMonHoc();
            BangDiem gradeToPreload = null;
            List<BangDiem> existingGradesForSemesterYear = new ArrayList<>();

            if (gradeIdToEdit != -1) {
                gradeToPreload = db.bangDiemDao().getBangDiemById(gradeIdToEdit);
                if (gradeToPreload != null) {
                    final BangDiem finalGradeToPreload = gradeToPreload;
                    runOnUiThread(() -> {
                        if (spSemester != null) spSemester.setText(finalGradeToPreload.hocKy, false);
                        if (etYear != null) etYear.setText(finalGradeToPreload.namHoc);
                    });
                    existingGradesForSemesterYear = db.bangDiemDao().getBangDiemBySemester(studentId, gradeToPreload.hocKy, gradeToPreload.namHoc);
                }
            } else {
                String defaultSemester = "Học kỳ 1";
                String defaultYear = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
                runOnUiThread(() -> {
                    if (spSemester != null) spSemester.setText(defaultSemester, false);
                    if (etYear != null) etYear.setText(defaultYear);
                });
                existingGradesForSemesterYear = db.bangDiemDao().getBangDiemBySemester(studentId, defaultSemester, defaultYear);
            }
            
            final List<MonHoc> finalListMonHoc = listMonHoc;
            final List<BangDiem> finalExistingGrades = existingGradesForSemesterYear;

            runOnUiThread(() -> {
                if (finalListMonHoc == null || finalListMonHoc.isEmpty()) {
                    Toast.makeText(AddGradeActivity.this, "Chưa có môn học nào trong hệ thống!", Toast.LENGTH_SHORT).show();
                    return;
                }
                displaySubjectRows(finalListMonHoc, finalExistingGrades);
            });
        }).start();
    }

    private void displaySubjectRows(List<MonHoc> listMonHoc, List<BangDiem> existingGrades) {
        LayoutInflater inflater = LayoutInflater.from(this);
        containerGrades.removeAllViews();
        subjectScoreMap.clear();

        Map<Integer, BangDiem> existingGradeMap = new HashMap<>();
        for (BangDiem bd : existingGrades) {
            existingGradeMap.put(bd.monHocId, bd);
        }

        for (MonHoc mon : listMonHoc) {
            View rowView = inflater.inflate(R.layout.item_subject_grade_row, containerGrades, false);
            TextView tvName = rowView.findViewById(R.id.tvSubjectNameRow);
            EditText etScore = rowView.findViewById(R.id.etScoreRow);

            if (tvName != null) tvName.setText(mon.tenMonHoc);
            if (etScore != null) {
                // PHÂN QUYỀN: Vô hiệu hóa EditText nếu là học sinh
                if ("Học sinh".equalsIgnoreCase(userRole)) {
                    etScore.setEnabled(false);
                    etScore.setFocusable(false);
                }
                
                subjectScoreMap.put(mon.id, etScore);
                if (existingGradeMap.containsKey(mon.id)) {
                    etScore.setText(String.valueOf(existingGradeMap.get(mon.id).diem));
                }
            }
            containerGrades.addView(rowView);
        }
    }

    private void saveAllGrades() {
        if ("Học sinh".equalsIgnoreCase(userRole)) {
            Toast.makeText(this, "Bạn không có quyền thực hiện thao tác này!", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String semester = spSemester.getText().toString();
        String year = etYear.getText().toString().trim();

        if (year.isEmpty()) {
            if (etYear != null) etYear.setError("Vui lòng nhập năm học");
            return;
        }

        new Thread(() -> {
            boolean hasError = false;
            int savedCount = 0;

            for (Map.Entry<Integer, EditText> entry : subjectScoreMap.entrySet()) {
                int monId = entry.getKey();
                String scoreStr = entry.getValue().getText().toString().trim();

                if (scoreStr.isEmpty()) continue;

                try {
                    double diemVal = Double.parseDouble(scoreStr);
                    if (diemVal < 0 || diemVal > 10) {
                        hasError = true;
                        runOnUiThread(() -> entry.getValue().setError("Điểm từ 0-10"));
                        continue;
                    }

                    BangDiem bd = new BangDiem();
                    List<BangDiem> existing = db.bangDiemDao().getBangDiemBySemester(studentId, semester, year);
                    for(BangDiem e : existing) {
                        if (e.monHocId == monId) {
                            bd.id = e.id;
                            break;
                        }
                    }

                    bd.hocSinhId = studentId;
                    bd.monHocId = monId;
                    bd.diem = diemVal;
                    bd.hocKy = semester;
                    bd.namHoc = year;

                    db.bangDiemDao().insertOrUpdateDiem(bd);
                    savedCount++;

                } catch (NumberFormatException e) {
                    hasError = true;
                    runOnUiThread(() -> entry.getValue().setError("Lỗi định dạng"));
                }
            }

            final int finalSavedCount = savedCount;
            final boolean finalHasError = hasError;
            runOnUiThread(() -> {
                if (finalHasError) {
                    Toast.makeText(this, "Có lỗi xảy ra hoặc điểm không hợp lệ (0-10)!", Toast.LENGTH_LONG).show();
                } else if (finalSavedCount > 0) {
                    Toast.makeText(this, "Đã lưu " + finalSavedCount + " đầu điểm!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Chưa có điểm nào được nhập hoặc thay đổi!", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}

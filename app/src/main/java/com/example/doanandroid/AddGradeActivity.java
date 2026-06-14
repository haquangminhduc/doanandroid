package com.example.doanandroid;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddGradeActivity extends AppCompatActivity {
    private TextView tvStudentName;
    private LinearLayout containerGrades;
    private Button btnSaveGrade;
    private AutoCompleteTextView spSemester; // Thay đổi từ Spinner sang AutoCompleteTextView
    private EditText etYear;
    private AppDatabase db;
    private int studentId;
    private Map<Integer, EditText> subjectScoreMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_grade);

        db = AppDatabase.getInstance(this);
        studentId = getIntent().getIntExtra("STUDENT_ID", -1);

        tvStudentName = findViewById(R.id.tvStudentName);
        containerGrades = findViewById(R.id.containerGrades);
        btnSaveGrade = findViewById(R.id.btnSaveGrade);
        spSemester = findViewById(R.id.spSemester);
        etYear = findViewById(R.id.etYear);

        // Khởi tạo dữ liệu cho dropdown Học kỳ
        String[] semesters = {"Học kỳ 1", "Học kỳ 2", "Học kỳ phụ"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, semesters);
        spSemester.setAdapter(adapter);
        spSemester.setText(semesters[0], false); // Mặc định chọn HK1

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        HocSinh hs = db.studentDao().getStudentById(studentId);
        if (hs != null) {
            tvStudentName.setText("Học sinh: " + hs.ho_ten);
        } else {
            finish();
            return;
        }

        loadSubjectRows();

        btnSaveGrade.setOnClickListener(v -> saveAllGrades());
    }

    private void loadSubjectRows() {
        List<MonHoc> listMonHoc = db.monHocDao().getAllMonHoc();
        if (listMonHoc == null || listMonHoc.isEmpty()) {
            Toast.makeText(this, "Chưa có môn học nào!", Toast.LENGTH_SHORT).show();
            return;
        }

        LayoutInflater inflater = LayoutInflater.from(this);
        containerGrades.removeAllViews();
        subjectScoreMap.clear();

        for (MonHoc mon : listMonHoc) {
            View rowView = inflater.inflate(R.layout.item_subject_grade_row, containerGrades, false);
            TextView tvName = rowView.findViewById(R.id.tvSubjectNameRow);
            EditText etScore = rowView.findViewById(R.id.etScoreRow);

            tvName.setText(mon.tenMonHoc);
            subjectScoreMap.put(mon.id, etScore);
            containerGrades.addView(rowView);
        }
    }

    private void saveAllGrades() {
        String semester = spSemester.getText().toString(); // Lấy text từ AutoCompleteTextView
        String year = etYear.getText().toString().trim();

        if (year.isEmpty()) {
            etYear.setError("Nhập năm học");
            return;
        }

        boolean hasError = false;
        int savedCount = 0;

        for (Map.Entry<Integer, EditText> entry : subjectScoreMap.entrySet()) {
            int monId = entry.getKey();
            String scoreStr = entry.getValue().getText().toString().trim();

            if (scoreStr.isEmpty()) continue;

            try {
                double diemVal = Double.parseDouble(scoreStr);
                if (diemVal < 0 || diemVal > 10) {
                    entry.getValue().setError("Điểm từ 0-10");
                    hasError = true;
                    continue;
                }

                BangDiem bd = new BangDiem();
                bd.hocSinhId = studentId;
                bd.monHocId = monId;
                bd.diem = diemVal;
                bd.hocKy = semester;
                bd.namHoc = year;

                db.bangDiemDao().insertOrUpdateDiem(bd);
                savedCount++;

            } catch (NumberFormatException e) {
                entry.getValue().setError("Lỗi định dạng");
                hasError = true;
            }
        }

        if (hasError) {
            Toast.makeText(this, "Có lỗi xảy ra ở một số môn!", Toast.LENGTH_SHORT).show();
        } else if (savedCount > 0) {
            Toast.makeText(this, "Đã lưu " + savedCount + " đầu điểm!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Chưa có điểm nào được nhập!", Toast.LENGTH_SHORT).show();
        }
    }
}

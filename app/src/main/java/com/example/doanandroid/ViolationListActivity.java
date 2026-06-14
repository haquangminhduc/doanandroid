package com.example.doanandroid;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.cursoradapter.widget.SimpleCursorAdapter;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ViolationListActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private ListView lvViolations;
    private Spinner spStudents;
    private EditText etContent;
    private RadioButton rbReward;
    private Button btnAddViolation;
    private List<HocSinh> studentList;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_violation_list);

        db = AppDatabase.getInstance(this);
        lvViolations = findViewById(R.id.lvViolations);
        spStudents = findViewById(R.id.spStudents);
        etContent = findViewById(R.id.etContent);
        rbReward = findViewById(R.id.rbReward);
        btnAddViolation = findViewById(R.id.btnAddViolation);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        loadStudentsToSpinner();
        loadViolations();

        btnAddViolation.setOnClickListener(v -> {
            int pos = spStudents.getSelectedItemPosition();
            String content = etContent.getText().toString().trim();
            if (pos != Spinner.INVALID_POSITION && !content.isEmpty()) {
                HocSinh selectedStudent = studentList.get(pos);
                ViPham vp = new ViPham();
                vp.studentId = selectedStudent.id;
                vp.noi_dung = content;
                vp.hinh_thuc = rbReward.isChecked() ? 0 : 1;
                vp.ngay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                
                db.violationDao().insertViolation(vp);
                Toast.makeText(this, "Đã thêm bản ghi", Toast.LENGTH_SHORT).show();
                etContent.setText("");
                loadViolations();
            } else {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadStudentsToSpinner() {
        studentList = db.studentDao().getAllStudents();
        String[] names = new String[studentList.size()];
        for (int i = 0; i < studentList.size(); i++) {
            names[i] = studentList.get(i).ho_ten;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spStudents.setAdapter(adapter);
    }

    private void loadViolations() {
        Cursor cursor = db.violationDao().getAllViolationsCursor();
        SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                cursor,
                new String[]{"ho_ten", "noi_dung"},
                new int[]{android.R.id.text1, android.R.id.text2},
                0
        );
        adapter.setViewBinder((view, cursor1, columnIndex) -> {
            if (view.getId() == android.R.id.text2) {
                int typeIdx = cursor1.getColumnIndex("hinh_thuc");
                int type = cursor1.getInt(typeIdx);
                String content = cursor1.getString(columnIndex);
                String prefix = (type == 0) ? "[Khen thưởng] " : "[Vi phạm] ";
                ((android.widget.TextView) view).setText(prefix + content);
                return true;
            }
            return false;
        });
        lvViolations.setAdapter(adapter);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_students) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        } else if (id == R.id.nav_classes) {
            startActivity(new Intent(this, ClassListActivity.class));
            finish();
        } else if (id == R.id.nav_grades) {
            Toast.makeText(this, "Tính năng điểm số", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_attendance) {
            startActivity(new Intent(this, AttendanceActivity.class));
            finish();
        } else if (id == R.id.nav_violations) {
            // Đã ở ViolationListActivity
        } else if (id == R.id.nav_teachers) {
            startActivity(new Intent(this, TeacherListActivity.class));
            finish();
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportActivity.class));
            finish();
        } else if (id == R.id.nav_logout) {
            Toast.makeText(this, "Đã đăng xuất!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
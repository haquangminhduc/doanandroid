package com.example.doanandroid;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.cursoradapter.widget.SimpleCursorAdapter;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class TeacherListActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private ListView lvTeachers;
    private EditText etTeacherName, etSpecialization;
    private Button btnAddTeacher;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_list);

        db = AppDatabase.getInstance(this);
        lvTeachers = findViewById(R.id.lvTeachers);
        etTeacherName = findViewById(R.id.etTeacherName);
        etSpecialization = findViewById(R.id.etSpecialization);
        btnAddTeacher = findViewById(R.id.btnAddTeacher);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý Giáo viên");
        }

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        loadTeachers();

        btnAddTeacher.setOnClickListener(v -> {
            String name = etTeacherName.getText().toString().trim();
            String spec = etSpecialization.getText().toString().trim();
            if (!name.isEmpty() && !spec.isEmpty()) {
                GiaoVien gv = new GiaoVien();
                gv.ho_ten = name;
                gv.chuyen_mon = spec;
                long result = db.teacherDao().insertTeacher(gv);
                if (result != -1) {
                    Toast.makeText(this, "Thêm giáo viên thành công", Toast.LENGTH_SHORT).show();
                    etTeacherName.setText("");
                    etSpecialization.setText("");
                    loadTeachers();
                }
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadTeachers() {
        Cursor cursor = db.teacherDao().getAllTeachersCursor();
        SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                cursor,
                new String[]{"ho_ten", "chuyen_mon"},
                new int[]{android.R.id.text1, android.R.id.text2},
                0
        );
        lvTeachers.setAdapter(adapter);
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
            startActivity(new Intent(this, ViolationListActivity.class));
            finish();
        } else if (id == R.id.nav_teachers) {
            // Đã ở TeacherListActivity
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
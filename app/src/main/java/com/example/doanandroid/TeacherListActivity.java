package com.example.doanandroid;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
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
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_list);

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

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

        // Kiểm tra Header an toàn
        if (navigationView.getHeaderCount() > 0) {
            View headerView = navigationView.getHeaderView(0);
            TextView tvUserNav = headerView.findViewById(R.id.tvUserNav);
            TextView tvRoleNav = headerView.findViewById(R.id.tvRoleNav);
            if (tvUserNav != null) tvUserNav.setText(userName != null ? userName : "");
            if (tvRoleNav != null) tvRoleNav.setText("Quyền: " + (userRole != null ? userRole : ""));
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        setupMenuByRole(navigationView);
        loadTeachers();

        btnAddTeacher.setOnClickListener(v -> {
            if (!"Quản lý".equalsIgnoreCase(userRole)) {
                Toast.makeText(this, "Chỉ Quản lý mới có quyền thêm giáo viên!", Toast.LENGTH_SHORT).show();
                return;
            }
            String name = etTeacherName.getText().toString().trim();
            String spec = etSpecialization.getText().toString().trim();
            if (!name.isEmpty() && !spec.isEmpty()) {
                new Thread(() -> {
                    GiaoVien gv = new GiaoVien();
                    gv.ho_ten = name;
                    gv.chuyen_mon = spec;
                    long result = db.teacherDao().insertTeacher(gv);
                    runOnUiThread(() -> {
                        if (result != -1) {
                            Toast.makeText(this, "Thêm giáo viên thành công", Toast.LENGTH_SHORT).show();
                            etTeacherName.setText("");
                            etSpecialization.setText("");
                            loadTeachers();
                        }
                    });
                }).start();
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupMenuByRole(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();
        if ("Giáo viên".equalsIgnoreCase(userRole)) {
            MenuItem teacherItem = menu.findItem(R.id.nav_teachers);
            if (teacherItem != null) teacherItem.setVisible(false);
        }
    }

    private void loadTeachers() {
        new Thread(() -> {
            Cursor cursor = db.teacherDao().getAllTeachersCursor();
            runOnUiThread(() -> {
                SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                        this,
                        android.R.layout.simple_list_item_2,
                        cursor,
                        new String[]{"ho_ten", "chuyen_mon"},
                        new int[]{android.R.id.text1, android.R.id.text2},
                        0
                );
                lvTeachers.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;

        if (id == R.id.nav_students) {
            intent = new Intent(this, HomeActivity.class);
        } else if (id == R.id.nav_classes) {
            intent = new Intent(this, ClassListActivity.class);
        } else if (id == R.id.nav_grades) {
            intent = new Intent(this, GradeActivity.class);
        } else if (id == R.id.nav_attendance) {
            intent = new Intent(this, AttendanceActivity.class);
        } else if (id == R.id.nav_violations) {
            intent = new Intent(this, ViolationListActivity.class);
        } else if (id == R.id.nav_teachers) {
            // Đã ở đây
        } else if (id == R.id.nav_reports) {
            intent = new Intent(this, ReportActivity.class);
        } else if (id == R.id.nav_logout) {
            intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        }

        if (intent != null) {
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
            if (id != R.id.nav_logout) finish();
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

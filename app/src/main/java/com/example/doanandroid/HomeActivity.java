package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private AppDatabase db;
    private DrawerLayout drawerLayout;
    private EditText searchEditText;
    private FloatingActionButton btnAddStudent;
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Lấy thông tin vai trò và tên từ Intent
        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Hiển thị tên và vai trò trên Header của Menu
        View headerView = navigationView.getHeaderView(0);
        TextView tvUserNav = headerView.findViewById(R.id.tvUserNav);
        TextView tvRoleNav = headerView.findViewById(R.id.tvRoleNav);
        if (tvUserNav != null) tvUserNav.setText(userName != null ? userName : "User");
        if (tvRoleNav != null) tvRoleNav.setText("Quyền: " + (userRole != null ? userRole : "Guest"));

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        db = AppDatabase.getInstance(this);
        
        rvStudents = findViewById(R.id.rvStudents);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter();
        rvStudents.setAdapter(adapter);

        searchEditText = findViewById(R.id.searchEditText);
        btnAddStudent = findViewById(R.id.btnAddStudent);

        // Phân quyền nút thêm học sinh
        if (btnAddStudent != null) {
            if ("student".equalsIgnoreCase(userRole)) {
                btnAddStudent.setVisibility(View.GONE);
            } else {
                btnAddStudent.setOnClickListener(v -> {
                    startActivity(new Intent(HomeActivity.this, AddStudentActivity.class));
                });
            }
        }

        adapter.setOnItemClickListener(student -> {
            Intent intent = new Intent(HomeActivity.this, StudentDetailActivity.class);
            intent.putExtra("STUDENT_ID", student.id);
            intent.putExtra("USER_ROLE", userRole);
            startActivity(intent);
        });

        setupSearch();
        setupMenuByRole(navigationView);
        displayStudents("");
    }

    private void setupMenuByRole(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();
        if (userRole == null) return;

        if (userRole.equalsIgnoreCase("student")) {
            // Học sinh: Ẩn quản lý lớp, giáo viên, điểm danh
            menu.findItem(R.id.nav_classes).setVisible(false);
            menu.findItem(R.id.nav_teachers).setVisible(false);
            menu.findItem(R.id.nav_attendance).setVisible(false);
            if (searchEditText != null) searchEditText.setVisibility(View.GONE);
        } else if (userRole.equalsIgnoreCase("teacher")) {
            // Giáo viên: Ẩn quản lý giáo viên
            menu.findItem(R.id.nav_teachers).setVisible(false);
        }
    }

    private void setupSearch() {
        if (searchEditText != null && !"student".equalsIgnoreCase(userRole)) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    displayStudents(s.toString().trim());
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_students) {
            // Đã ở Home
        } else if (id == R.id.nav_classes) {
            startActivity(new Intent(this, ClassListActivity.class));
        } else if (id == R.id.nav_grades) {
            startActivity(new Intent(this, GradeActivity.class));
        } else if (id == R.id.nav_attendance) {
            startActivity(new Intent(this, AttendanceActivity.class));
        } else if (id == R.id.nav_violations) {
            startActivity(new Intent(this, ViolationListActivity.class));
        } else if (id == R.id.nav_teachers) {
            startActivity(new Intent(this, TeacherListActivity.class));
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportActivity.class));
        } else if (id == R.id.nav_logout) {
            Intent intent = new Intent(HomeActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void displayStudents(String query) {
        new Thread(() -> {
            List<StudentWithClass> students;
            if ("student".equalsIgnoreCase(userRole)) {
                // Nếu là học sinh, chỉ lấy thông tin của chính mình (lọc theo userName)
                students = db.studentDao().searchStudentsWithClass(userName);
            } else {
                students = query.isEmpty() ? 
                    db.studentDao().getAllStudentsWithClass() : db.studentDao().searchStudentsWithClass(query);
            }
            runOnUiThread(() -> adapter.setStudents(students));
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayStudents(searchEditText != null && !"student".equalsIgnoreCase(userRole) ? searchEditText.getText().toString().trim() : "");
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

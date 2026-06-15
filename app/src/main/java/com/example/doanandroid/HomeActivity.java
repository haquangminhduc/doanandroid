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

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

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

        db = AppDatabase.getInstance(this);
        
        rvStudents = findViewById(R.id.rvStudents);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentAdapter();
        rvStudents.setAdapter(adapter);

        searchEditText = findViewById(R.id.searchEditText);
        btnAddStudent = findViewById(R.id.btnAddStudent);

        // Phân quyền FAB: Chỉ Quản lý mới được thêm học sinh
        if (btnAddStudent != null) {
            if ("Quản lý".equalsIgnoreCase(userRole)) {
                btnAddStudent.setVisibility(View.VISIBLE);
                btnAddStudent.setOnClickListener(v -> {
                    Intent intent = new Intent(this, AddStudentActivity.class);
                    intent.putExtra("USER_ROLE", userRole);
                    intent.putExtra("USER_NAME", userName);
                    startActivity(intent);
                });
            } else {
                btnAddStudent.setVisibility(View.GONE);
            }
        }

        adapter.setOnItemClickListener(student -> {
            Intent intent = new Intent(HomeActivity.this, StudentDetailActivity.class);
            intent.putExtra("STUDENT_ID", student.id);
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });

        setupSearch();
        setupMenuByRole(navigationView);
        displayStudents("");
    }

    private void setupMenuByRole(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();
        if (userRole == null) return;

        if ("Học sinh".equalsIgnoreCase(userRole)) {
            // Học sinh chỉ xem được mục Học sinh (của mình) và Điểm (của mình)
            menu.findItem(R.id.nav_classes).setVisible(false);
            menu.findItem(R.id.nav_teachers).setVisible(false);
            menu.findItem(R.id.nav_attendance).setVisible(false);
            menu.findItem(R.id.nav_reports).setVisible(false);
            if (searchEditText != null) searchEditText.setVisibility(View.GONE);
        } else if ("Giáo viên".equalsIgnoreCase(userRole)) {
            // Giáo viên không được xem danh sách giáo viên khác (tùy chọn)
            menu.findItem(R.id.nav_teachers).setVisible(false);
        }
    }

    private void setupSearch() {
        if (searchEditText != null && !"Học sinh".equalsIgnoreCase(userRole)) {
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
        Intent intent = null;

        if (id == R.id.nav_students) {
            // Đã ở Home
        } else if (id == R.id.nav_classes) {
            intent = new Intent(this, ClassListActivity.class);
        } else if (id == R.id.nav_grades) {
            intent = new Intent(this, GradeActivity.class);
        } else if (id == R.id.nav_attendance) {
            intent = new Intent(this, AttendanceActivity.class);
        } else if (id == R.id.nav_violations) {
            intent = new Intent(this, ViolationListActivity.class);
        } else if (id == R.id.nav_teachers) {
            intent = new Intent(this, TeacherListActivity.class);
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

    private void displayStudents(String query) {
        new Thread(() -> {
            List<StudentWithClass> students = new ArrayList<>();
            if ("Học sinh".equalsIgnoreCase(userRole)) {
                // Học sinh chỉ thấy chính mình
                StudentWithClass me = db.studentDao().getStudentWithClassByMaSV(userName);
                if (me != null) students.add(me);
            } else {
                students = query.isEmpty() ? 
                    db.studentDao().getAllStudentsWithClass() : db.studentDao().searchStudentsWithClass(query);
            }
            final List<StudentWithClass> finalStudents = students;
            runOnUiThread(() -> adapter.setStudents(finalStudents));
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayStudents(searchEditText != null && !"Học sinh".equalsIgnoreCase(userRole) ? searchEditText.getText().toString().trim() : "");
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
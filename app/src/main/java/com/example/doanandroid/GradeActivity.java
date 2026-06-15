package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;

public class GradeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private RecyclerView rvGrades;
    private GradeAdapter adapter;
    private AppDatabase db;
    private DrawerLayout drawerLayout;
    private String userRole;
    private String userName;
    private TextInputEditText etSearchGrade;
    private List<GradeAdapter.StudentWithGPA> fullList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade);

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        db = AppDatabase.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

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

        rvGrades = findViewById(R.id.rvGrades);
        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GradeAdapter();
        rvGrades.setAdapter(adapter);

        etSearchGrade = findViewById(R.id.etSearchGrade);
        if (etSearchGrade != null) {
            if ("Học sinh".equalsIgnoreCase(userRole)) {
                etSearchGrade.setVisibility(View.GONE);
            } else {
                etSearchGrade.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        filter(s.toString());
                    }
                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            }
        }

        adapter.setOnItemClickListener(student -> {
            if ("Học sinh".equalsIgnoreCase(userRole)) {
                // Học sinh click vào chính mình để xem chi tiết điểm các môn
                Intent intent = new Intent(this, StudentDetailActivity.class);
                intent.putExtra("STUDENT_ID", student.id);
                intent.putExtra("USER_ROLE", userRole);
                intent.putExtra("USER_NAME", userName);
                startActivity(intent);
                return;
            }
            Intent intent = new Intent(this, AddGradeActivity.class);
            intent.putExtra("STUDENT_ID", student.id);
            intent.putExtra("USER_ROLE", userRole);
            intent.putExtra("USER_NAME", userName);
            startActivity(intent);
        });

        loadGrades();
    }

    private void filter(String text) {
        List<GradeAdapter.StudentWithGPA> filteredList = new ArrayList<>();
        for (GradeAdapter.StudentWithGPA item : fullList) {
            if (item.name.toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.setStudents(filteredList);
    }

    private void setupMenuByRole(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();
        if ("Học sinh".equalsIgnoreCase(userRole)) {
            menu.findItem(R.id.nav_classes).setVisible(false);
            menu.findItem(R.id.nav_teachers).setVisible(false);
            menu.findItem(R.id.nav_attendance).setVisible(false);
            menu.findItem(R.id.nav_reports).setVisible(false);
        } else if ("Giáo viên".equalsIgnoreCase(userRole)) {
            MenuItem teacherItem = menu.findItem(R.id.nav_teachers);
            if (teacherItem != null) teacherItem.setVisible(false);
        }
    }

    private void loadGrades() {
        new Thread(() -> {
            List<StudentWithClass> students;
            if ("Học sinh".equalsIgnoreCase(userRole)) {
                // Nếu là học sinh, chỉ lấy thông tin của chính mình dựa trên username (ma_sv)
                StudentWithClass me = db.studentDao().getStudentWithClassByMaSV(userName);
                students = new ArrayList<>();
                if (me != null) {
                    students.add(me);
                }
            } else {
                students = db.studentDao().getAllStudentsWithClass();
            }

            List<GradeAdapter.StudentWithGPA> listGPA = new ArrayList<>();
            for (StudentWithClass s : students) {
                GradeAdapter.StudentWithGPA gpa = new GradeAdapter.StudentWithGPA();
                gpa.id = s.id;
                gpa.name = s.ho_ten;
                gpa.className = s.ten_lop;
                gpa.avg = db.bangDiemDao().getAveragePoint(s.id);
                listGPA.add(gpa);
            }
            fullList = listGPA;
            runOnUiThread(() -> adapter.setStudents(listGPA));
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGrades();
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
            // Already here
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

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
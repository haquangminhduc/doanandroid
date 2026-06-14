package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.navigation.NavigationView;
import java.util.ArrayList;
import java.util.List;

public class GradeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private RecyclerView rvGrades;
    private GradeAdapter adapter;
    private AppDatabase db;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grade);

        db = AppDatabase.getInstance(this);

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

        // Setup RecyclerView
        rvGrades = findViewById(R.id.rvGrades);
        rvGrades.setLayoutManager(new LinearLayoutManager(this));
        adapter = new GradeAdapter();
        rvGrades.setAdapter(adapter);

        loadGrades();
    }

    private void loadGrades() {
        new Thread(() -> {
            List<StudentWithClass> students = db.studentDao().getAllStudentsWithClass();
            List<GradeAdapter.StudentWithGPA> listGPA = new ArrayList<>();

            for (StudentWithClass s : students) {
                GradeAdapter.StudentWithGPA gpa = new GradeAdapter.StudentWithGPA();
                gpa.id = s.id;
                gpa.name = s.ho_ten;
                gpa.className = s.ten_lop;
                gpa.avg = db.bangDiemDao().getAveragePoint(s.id);
                listGPA.add(gpa);
            }

            runOnUiThread(() -> adapter.setStudents(listGPA));
        }).start();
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
            // Đang ở đây
        } else if (id == R.id.nav_attendance) {
            startActivity(new Intent(this, AttendanceActivity.class));
            finish();
        } else if (id == R.id.nav_violations) {
            startActivity(new Intent(this, ViolationListActivity.class));
            finish();
        } else if (id == R.id.nav_teachers) {
            startActivity(new Intent(this, TeacherListActivity.class));
            finish();
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportActivity.class));
            finish();
        } else if (id == R.id.nav_logout) {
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

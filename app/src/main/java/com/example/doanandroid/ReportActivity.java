package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class ReportActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private TextView tvTotalStudents, tvTotalClasses, tvTotalTeachers;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        db = AppDatabase.getInstance(this);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalClasses = findViewById(R.id.tvTotalClasses);
        tvTotalTeachers = findViewById(R.id.tvTotalTeachers);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Thống kê");
        }

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        calculateStatistics();
    }

    private void calculateStatistics() {
        int totalStudents = db.studentDao().getAllStudents().size();
        int totalClasses = db.classDao().getAllClasses().size();
        int totalTeachers = db.teacherDao().getAllTeachers().size();

        tvTotalStudents.setText(String.valueOf(totalStudents));
        tvTotalClasses.setText(String.valueOf(totalClasses));
        tvTotalTeachers.setText(String.valueOf(totalTeachers));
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
            startActivity(new Intent(this, TeacherListActivity.class));
            finish();
        } else if (id == R.id.nav_reports) {
            // Đã ở ReportActivity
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
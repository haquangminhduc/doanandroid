package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.util.List;

public class ReportActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private TextView tvTotalStudents, tvTotalClasses, tvTotalTeachers;
    private TextView tvCountGioi, tvCountKha, tvCountTB, tvCountYeu;
    private DrawerLayout drawerLayout;
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        db = AppDatabase.getInstance(this);
        
        // Ánh xạ các view tổng quan
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalClasses = findViewById(R.id.tvTotalClasses);
        tvTotalTeachers = findViewById(R.id.tvTotalTeachers);
        
        // Ánh xạ các view phân loại học lực
        tvCountGioi = findViewById(R.id.tvCountGioi);
        tvCountKha = findViewById(R.id.tvCountKha);
        tvCountTB = findViewById(R.id.tvCountTB);
        tvCountYeu = findViewById(R.id.tvCountYeu);

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Thống kê & Báo cáo");
        }

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        if (navigationView != null) {
            navigationView.setNavigationItemSelectedListener(this);

            // Hiển thị thông tin Header an toàn
            if (navigationView.getHeaderCount() > 0) {
                View headerView = navigationView.getHeaderView(0);
                TextView tvUserNav = headerView.findViewById(R.id.tvUserNav);
                TextView tvRoleNav = headerView.findViewById(R.id.tvRoleNav);
                if (tvUserNav != null) tvUserNav.setText(userName != null ? userName : "");
                if (tvRoleNav != null) tvRoleNav.setText("Quyền: " + (userRole != null ? userRole : ""));
            }
            setupMenuByRole(navigationView);
        }

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        if (drawerLayout != null) {
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();
        }

        calculateStatistics();
    }

    private void setupMenuByRole(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();
        if ("Giáo viên".equalsIgnoreCase(userRole)) {
            MenuItem teacherItem = menu.findItem(R.id.nav_teachers);
            if (teacherItem != null) teacherItem.setVisible(false);
        }
    }

    private void calculateStatistics() {
        new Thread(() -> {
            // Lấy dữ liệu cơ bản
            List<HocSinh> students = db.studentDao().getAllStudents();
            int totalStudents = students.size();
            int totalClasses = db.classDao().getAllClasses().size();
            int totalTeachers = db.teacherDao().getAllTeachers().size();

            // Tính toán phân loại học lực
            int countGioi = 0, countKha = 0, countTB = 0, countYeu = 0;

            for (HocSinh hs : students) {
                Double avg = db.bangDiemDao().getAveragePoint(hs.id);
                if (avg == null) {
                    countYeu++; // Học sinh chưa có điểm tạm xếp vào loại Yếu
                    continue;
                }
                if (avg >= 8.0) countGioi++;
                else if (avg >= 6.5) countKha++;
                else if (avg >= 5.0) countTB++;
                else countYeu++;
            }

            final int fGioi = countGioi, fKha = countKha, fTB = countTB, fYeu = countYeu;

            runOnUiThread(() -> {
                if (tvTotalStudents != null) tvTotalStudents.setText(String.valueOf(totalStudents));
                if (tvTotalClasses != null) tvTotalClasses.setText(String.valueOf(totalClasses));
                if (tvTotalTeachers != null) tvTotalTeachers.setText(String.valueOf(totalTeachers));
                
                if (tvCountGioi != null) tvCountGioi.setText(String.valueOf(fGioi));
                if (tvCountKha != null) tvCountKha.setText(String.valueOf(fKha));
                if (tvCountTB != null) tvCountTB.setText(String.valueOf(fTB));
                if (tvCountYeu != null) tvCountYeu.setText(String.valueOf(fYeu));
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
            intent = new Intent(this, TeacherListActivity.class);
        } else if (id == R.id.nav_reports) {
            // Đang ở đây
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

        if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}

package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private ListView lvAttendance;
    private TextView tvDate;
    private Spinner spClasses;
    private Button btnSaveAttendance;
    private List<HocSinh> studentList = new ArrayList<>();
    private List<Boolean> attendanceStatus = new ArrayList<>();
    private List<LopHoc> classList = new ArrayList<>();
    private String currentDate;
    private AttendanceAdapter adapter;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        db = AppDatabase.getInstance(this);
        lvAttendance = findViewById(R.id.lvAttendance);
        tvDate = findViewById(R.id.tvDate);
        spClasses = findViewById(R.id.spClasses);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);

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

        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        tvDate.setText("Ngày: " + currentDate);

        adapter = new AttendanceAdapter();
        lvAttendance.setAdapter(adapter);

        loadClasses();

        spClasses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                if (position >= 0 && position < classList.size()) {
                    loadStudentsByClass(classList.get(position).id);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {}
        });

        btnSaveAttendance.setOnClickListener(v -> saveAttendance());
    }

    private void loadClasses() {
        classList = db.classDao().getAllClasses();
        List<String> classNames = new ArrayList<>();
        for (LopHoc lh : classList) {
            classNames.add(lh.ten_lop);
        }
        
        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classNames);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spClasses.setAdapter(classAdapter);
    }

    private void loadStudentsByClass(int classId) {
        studentList = db.studentDao().getStudentsByClass(classId);
        attendanceStatus = new ArrayList<>();
        for (HocSinh s : studentList) {
            DiemDanh existing = db.attendanceDao().getAttendanceByStudentAndDate(s.id, currentDate);
            attendanceStatus.add(existing != null && existing.co_mat);
        }
        adapter.notifyDataSetChanged();
    }

    private void saveAttendance() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "Không có học sinh để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        for (int i = 0; i < studentList.size(); i++) {
            int studentId = studentList.get(i).id;
            boolean isPresent = attendanceStatus.get(i);
            
            DiemDanh existing = db.attendanceDao().getAttendanceByStudentAndDate(studentId, currentDate);
            if (existing != null) {
                existing.co_mat = isPresent;
                db.attendanceDao().updateAttendance(existing);
            } else {
                DiemDanh dd = new DiemDanh();
                dd.studentId = studentId;
                dd.ngay = currentDate;
                dd.co_mat = isPresent;
                db.attendanceDao().insertAttendance(dd);
            }
        }
        Toast.makeText(this, "Đã lưu điểm danh cho lớp này", Toast.LENGTH_SHORT).show();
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
            // Đã ở AttendanceActivity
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

    private class AttendanceAdapter extends BaseAdapter {
        @Override
        public int getCount() { return studentList.size(); }
        @Override
        public Object getItem(int i) { return studentList.get(i); }
        @Override
        public long getItemId(int i) { return studentList.get(i).id; }

        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) {
                view = LayoutInflater.from(AttendanceActivity.this).inflate(R.layout.item_attendance, viewGroup, false);
            }
            TextView tvName = view.findViewById(R.id.tvStudentName);
            CheckBox cb = view.findViewById(R.id.cbPresent);

            HocSinh s = studentList.get(i);
            tvName.setText(s.ho_ten);
            
            cb.setOnCheckedChangeListener(null);
            cb.setChecked(attendanceStatus.get(i));
            
            cb.setOnCheckedChangeListener((compoundButton, b) -> attendanceStatus.set(i, b));

            return view;
        }
    }
}
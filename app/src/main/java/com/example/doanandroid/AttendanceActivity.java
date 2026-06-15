package com.example.doanandroid;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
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
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private ListView lvAttendance;
    private TextView tvDate;
    private Spinner spClasses;
    private View btnSelectDate;
    private Button btnSaveAttendance;
    private List<HocSinh> studentList = new ArrayList<>();
    private List<Boolean> attendanceStatus = new ArrayList<>();
    private List<LopHoc> classList = new ArrayList<>();
    private String currentDate;
    private AttendanceAdapter adapter;
    private DrawerLayout drawerLayout;
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        db = AppDatabase.getInstance(this);
        lvAttendance = findViewById(R.id.lvAttendance);
        tvDate = findViewById(R.id.tvDate);
        spClasses = findViewById(R.id.spClasses);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSaveAttendance = findViewById(R.id.btnSaveAttendance);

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

        // Khởi tạo ngày hiện tại
        Calendar calendar = Calendar.getInstance();
        updateDateLabel(calendar);

        adapter = new AttendanceAdapter();
        lvAttendance.setAdapter(adapter);

        loadClasses();

        // Sự kiện chọn ngày
        if (btnSelectDate != null) {
            btnSelectDate.setOnClickListener(v -> showDatePicker(calendar));
        }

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

    private void showDatePicker(Calendar calendar) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, 
            (view, year, month, dayOfMonth) -> {
                calendar.set(Calendar.YEAR, year);
                calendar.set(Calendar.MONTH, month);
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateDateLabel(calendar);
                
                // Tải lại dữ liệu sau khi chọn ngày mới
                int selectedPos = spClasses.getSelectedItemPosition();
                if (selectedPos >= 0 && selectedPos < classList.size()) {
                    loadStudentsByClass(classList.get(selectedPos).id);
                }
            }, 
            calendar.get(Calendar.YEAR), 
            calendar.get(Calendar.MONTH), 
            calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void updateDateLabel(Calendar calendar) {
        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
        if (tvDate != null) {
            tvDate.setText("Ngày: " + currentDate);
        }
    }

    private void setupMenuByRole(NavigationView navigationView) {
        Menu menu = navigationView.getMenu();
        if ("Giáo viên".equalsIgnoreCase(userRole)) {
            MenuItem teacherItem = menu.findItem(R.id.nav_teachers);
            if (teacherItem != null) teacherItem.setVisible(false);
        }
    }

    private void loadClasses() {
        new Thread(() -> {
            classList = db.classDao().getAllClasses();
            List<String> classNames = new ArrayList<>();
            for (LopHoc lh : classList) {
                classNames.add(lh.ten_lop);
            }
            runOnUiThread(() -> {
                ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classNames);
                classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spClasses.setAdapter(classAdapter);
            });
        }).start();
    }

    private void loadStudentsByClass(int classId) {
        new Thread(() -> {
            studentList = db.studentDao().getStudentsByClass(classId);
            attendanceStatus = new ArrayList<>();
            for (HocSinh s : studentList) {
                DiemDanh existing = db.attendanceDao().getAttendanceByStudentAndDate(s.id, currentDate);
                attendanceStatus.add(existing != null && existing.co_mat);
            }
            runOnUiThread(() -> adapter.notifyDataSetChanged());
        }).start();
    }

    private void saveAttendance() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "Không có học sinh để lưu", Toast.LENGTH_SHORT).show();
            return;
        }
        new Thread(() -> {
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
            runOnUiThread(() -> Toast.makeText(this, "Đã lưu điểm danh cho ngày " + currentDate, Toast.LENGTH_SHORT).show());
        }).start();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Intent intent = null;
        if (id == R.id.nav_students) intent = new Intent(this, HomeActivity.class);
        else if (id == R.id.nav_classes) intent = new Intent(this, ClassListActivity.class);
        else if (id == R.id.nav_grades) intent = new Intent(this, GradeActivity.class);
        else if (id == R.id.nav_violations) intent = new Intent(this, ViolationListActivity.class);
        else if (id == R.id.nav_teachers) intent = new Intent(this, TeacherListActivity.class);
        else if (id == R.id.nav_reports) intent = new Intent(this, ReportActivity.class);
        else if (id == R.id.nav_logout) {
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

package com.example.doanandroid;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.Spinner;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ViolationListActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private ListView lvViolations;
    private Spinner spStudents, spClasses;
    private EditText etContent;
    private RadioButton rbReward;
    private Button btnAddViolation;
    private List<HocSinh> studentList = new ArrayList<>();
    private List<LopHoc> classList = new ArrayList<>();
    private DrawerLayout drawerLayout;
    private String userRole;
    private String userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_violation_list);

        userRole = getIntent().getStringExtra("USER_ROLE");
        userName = getIntent().getStringExtra("USER_NAME");

        db = AppDatabase.getInstance(this);
        lvViolations = findViewById(R.id.lvViolations);
        spClasses = findViewById(R.id.spViolationClasses);
        spStudents = findViewById(R.id.spStudents);
        etContent = findViewById(R.id.etContent);
        rbReward = findViewById(R.id.rbReward);
        btnAddViolation = findViewById(R.id.btnAddViolation);

        View inputContainer = findViewById(R.id.inputContainer); // Cần kiểm tra ID này trong XML

        // Phân quyền: Học sinh không được thêm vi phạm và không thấy bộ lọc
        if ("Học sinh".equalsIgnoreCase(userRole)) {
            if (inputContainer != null) inputContainer.setVisibility(View.GONE);
            if (spClasses != null) spClasses.setVisibility(View.GONE);
            if (spStudents != null) spStudents.setVisibility(View.GONE);
            if (btnAddViolation != null) btnAddViolation.setVisibility(View.GONE);
            findViewById(R.id.tvAddViolationTitle).setVisibility(View.GONE);
        }

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Setup Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        // Header Info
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

        if (!"Học sinh".equalsIgnoreCase(userRole)) {
            loadClasses();
        }
        loadViolations();

        spClasses.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < classList.size()) {
                    loadStudentsByClass(classList.get(position).id);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnAddViolation.setOnClickListener(v -> {
            int pos = spStudents.getSelectedItemPosition();
            String content = etContent.getText().toString().trim();
            if (pos != Spinner.INVALID_POSITION && !content.isEmpty()) {
                HocSinh selectedStudent = studentList.get(pos);
                ViPham vp = new ViPham();
                vp.studentId = selectedStudent.id;
                vp.noi_dung = content;
                vp.hinh_thuc = rbReward.isChecked() ? 0 : 1;
                vp.ngay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
                
                new Thread(() -> {
                    db.violationDao().insertViolation(vp);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Đã thêm bản ghi", Toast.LENGTH_SHORT).show();
                        etContent.setText("");
                        loadViolations();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadClasses() {
        new Thread(() -> {
            classList = db.classDao().getAllClasses();
            List<String> names = new ArrayList<>();
            for (LopHoc lh : classList) names.add(lh.ten_lop);
            runOnUiThread(() -> {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spClasses.setAdapter(adapter);
            });
        }).start();
    }

    private void loadStudentsByClass(int classId) {
        new Thread(() -> {
            studentList = db.studentDao().getStudentsByClass(classId);
            List<String> names = new ArrayList<>();
            for (HocSinh hs : studentList) names.add(hs.ho_ten);
            runOnUiThread(() -> {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spStudents.setAdapter(adapter);
            });
        }).start();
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

    private void loadViolations() {
        new Thread(() -> {
            Cursor cursor;
            if ("Học sinh".equalsIgnoreCase(userRole)) {
                // Chỉ lấy vi phạm của chính học sinh đó
                cursor = db.violationDao().getViolationsByMaSVCursor(userName);
            } else {
                cursor = db.violationDao().getAllViolationsCursor();
            }
            
            runOnUiThread(() -> {
                SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                        this,
                        android.R.layout.simple_list_item_2,
                        cursor,
                        new String[]{"ho_ten", "noi_dung"},
                        new int[]{android.R.id.text1, android.R.id.text2},
                        0
                );
                adapter.setViewBinder((view, cursor1, columnIndex) -> {
                    if (view.getId() == android.R.id.text2) {
                        int typeIdx = cursor1.getColumnIndex("hinh_thuc");
                        int type = cursor1.getInt(typeIdx);
                        String content = cursor1.getString(columnIndex);
                        String prefix = (type == 0) ? "[Khen thưởng] " : "[Vi phạm] ";
                        ((android.widget.TextView) view).setText(prefix + content);
                        return true;
                    }
                    return false;
                });
                lvViolations.setAdapter(adapter);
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
            // Đã ở đây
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
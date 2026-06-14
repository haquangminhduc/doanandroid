package com.example.doanandroid;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.cursoradapter.widget.SimpleCursorAdapter;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class ClassListActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private AppDatabase db;
    private ListView lvClasses;
    private EditText etClassName;
    private Button btnAddClass;
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_list);

        db = AppDatabase.getInstance(this);
        lvClasses = findViewById(R.id.lvClasses);
        etClassName = findViewById(R.id.etClassName);
        btnAddClass = findViewById(R.id.btnAddClass);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        loadClasses();

        btnAddClass.setOnClickListener(v -> {
            String name = etClassName.getText().toString().trim();
            if (!name.isEmpty()) {
                LopHoc lopHoc = new LopHoc();
                lopHoc.ten_lop = name;
                long result = db.classDao().insertClass(lopHoc);
                if (result != -1) {
                    Toast.makeText(this, "Thêm lớp thành công", Toast.LENGTH_SHORT).show();
                    etClassName.setText("");
                    loadClasses();
                } else {
                    Toast.makeText(this, "Thêm lớp thất bại", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Vui lòng nhập tên lớp", Toast.LENGTH_SHORT).show();
            }
        });

        lvClasses.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, StudentsByClassActivity.class);
            intent.putExtra("CLASS_ID", (int) id);
            startActivity(intent);
        });
    }

    private void loadClasses() {
        new Thread(() -> {
            Cursor cursor = db.classDao().getAllClassesCursor();
            runOnUiThread(() -> {
                SimpleCursorAdapter adapter = new SimpleCursorAdapter(
                        this,
                        android.R.layout.simple_list_item_1,
                        cursor,
                        new String[]{"ten_lop"},
                        new int[]{android.R.id.text1},
                        0
                );
                lvClasses.setAdapter(adapter);
            });
        }).start();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_students) {
            startActivity(new Intent(this, HomeActivity.class));
            finish();
        } else if (id == R.id.nav_classes) {
            // Đã ở đây
        } else if (id == R.id.nav_grades) {
            startActivity(new Intent(this, GradeActivity.class));
            finish();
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
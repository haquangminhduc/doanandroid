package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText username, password;
    private AutoCompleteTextView roleSelection;
    private Button dangnhap;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Khởi tạo Room Database
        db = AppDatabase.getInstance(this);

        username = findViewById(R.id.username);
        password = findViewById(R.id.ttmatkhau);
        roleSelection = findViewById(R.id.roleSelection);
        dangnhap = findViewById(R.id.dangnhap);

        // Thiết lập danh sách vai trò cho Dropdown
        String[] roles = {"Quản lý", "Giáo viên", "Học sinh"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles);
        roleSelection.setAdapter(adapter);
        roleSelection.setText(roles[0], false); // Mặc định chọn Quản lý

        dangnhap.setOnClickListener(v -> {
            String user = username.getText().toString().trim();
            String pass = password.getText().toString().trim();
            String selectedRole = roleSelection.getText().toString();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show();
            } else {
                // Chạy trên luồng phụ để tránh treo giao diện
                new Thread(() -> {
                    // Sử dụng phương thức loginWithRole
                    User loggedInUser = db.userDao().loginWithRole(user, pass, selectedRole);
                    
                    runOnUiThread(() -> {
                        if (loggedInUser != null) {
                            Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                            
                            Intent intent;
                            // Phân hướng Activity dựa trên vai trò
                            if ("Quản lý".equalsIgnoreCase(loggedInUser.role)) {
                                intent = new Intent(MainActivity.this, HomeActivity.class);
                            } else if ("Giáo viên".equalsIgnoreCase(loggedInUser.role)) {
                                intent = new Intent(MainActivity.this, TeacherHomeActivity.class);
                            } else {
                                intent = new Intent(MainActivity.this, StudentHomeActivity.class);
                            }

                            intent.putExtra("USER_ROLE", loggedInUser.role);
                            intent.putExtra("USER_NAME", loggedInUser.username);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "Sai tài khoản, mật khẩu hoặc vai trò!", Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();
            }
        });
    }
}

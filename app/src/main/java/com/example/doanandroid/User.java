package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String username;
    public String password;
    public String role; // Thêm cột vai trò: admin, teacher, student

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }
}
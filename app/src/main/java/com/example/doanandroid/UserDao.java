package com.example.doanandroid;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    void insertUser(User user);

    @Query("SELECT * FROM users WHERE username = :user AND password = :pass LIMIT 1")
    User login(String user, String pass);

    @Query("SELECT * FROM users WHERE username = :user AND password = :pass AND role = :role LIMIT 1")
    User loginWithRole(String user, String pass, String role);

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();
}
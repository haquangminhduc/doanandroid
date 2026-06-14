package com.example.doanandroid;

import android.database.Cursor;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface TeacherDao {
    @Insert
    long insertTeacher(GiaoVien giaoVien);

    @Update
    void updateTeacher(GiaoVien giaoVien);

    @Delete
    void deleteTeacher(GiaoVien giaoVien);

    @Query("SELECT * FROM teachers")
    List<GiaoVien> getAllTeachers();

    @Query("SELECT id AS _id, ho_ten, chuyen_mon FROM teachers")
    Cursor getAllTeachersCursor();

    @Query("SELECT * FROM teachers WHERE id = :id")
    GiaoVien getTeacherById(int id);
}
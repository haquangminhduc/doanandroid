package com.example.doanandroid;

import android.database.Cursor;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ClassDao {
    @Insert
    long insertClass(LopHoc lopHoc);

    @Update
    void updateClass(LopHoc lopHoc);

    @Delete
    void deleteClass(LopHoc lopHoc);

    @Query("SELECT * FROM classes")
    List<LopHoc> getAllClasses();

    @Query("SELECT id AS _id, ten_lop FROM classes")
    Cursor getAllClassesCursor();

    @Query("SELECT * FROM classes WHERE id = :id LIMIT 1")
    LopHoc getClassById(int id);
    // Thêm vào trong ClassDao.java
    @Query("SELECT * FROM classes WHERE ten_lop = :name LIMIT 1")
    LopHoc getClassByName(String name);
}
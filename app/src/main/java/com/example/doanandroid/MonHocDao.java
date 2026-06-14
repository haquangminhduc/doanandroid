package com.example.doanandroid;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface MonHocDao {
    @Insert
    void insertMonHoc(MonHoc monHoc);

    @Query("SELECT * FROM subjects")
    List<MonHoc> getAllMonHoc();
}
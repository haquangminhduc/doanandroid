package com.example.doanandroid;

import android.database.Cursor;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface ViolationDao {
    @Insert
    long insertViolation(ViPham viPham);

    @Update
    void updateViolation(ViPham viPham);

    @Delete
    void deleteViolation(ViPham viPham);

    @Query("SELECT v.id AS _id, s.ho_ten, v.ngay, v.noi_dung, v.hinh_thuc FROM violations v JOIN students s ON v.studentId = s.id")
    Cursor getAllViolationsCursor();

    @Query("SELECT v.id AS _id, s.ho_ten, v.ngay, v.noi_dung, v.hinh_thuc FROM violations v JOIN students s ON v.studentId = s.id WHERE s.ma_sv = :maSV")
    Cursor getViolationsByMaSVCursor(String maSV);

    @Query("SELECT * FROM violations WHERE studentId = :studentId")
    List<ViPham> getViolationsByStudent(int studentId);
}
package com.example.doanandroid;

import android.database.Cursor;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface AttendanceDao {
    @Insert
    long insertAttendance(DiemDanh diemDanh);

    @Update
    void updateAttendance(DiemDanh diemDanh);

    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND ngay = :date LIMIT 1")
    DiemDanh getAttendanceByStudentAndDate(int studentId, String date);

    @Query("SELECT a.id AS _id, s.ho_ten, a.ngay, a.co_mat FROM attendance a JOIN students s ON a.studentId = s.id")
    Cursor getAllAttendanceCursor();
}
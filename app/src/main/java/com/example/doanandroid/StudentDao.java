package com.example.doanandroid;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface StudentDao {
    @Insert
    void insertStudent(HocSinh hocSinh);

    @Update
    void updateStudent(HocSinh hocSinh);

    @Delete
    void deleteStudent(HocSinh hocSinh);

    @Query("SELECT * FROM students")
    List<HocSinh> getAllStudents();

    @Query("SELECT s.id, s.ma_sv, s.ho_ten, c.ten_lop " +
           "FROM students s " +
           "LEFT JOIN classes c ON s.classId = c.id")
    List<StudentWithClass> getAllStudentsWithClass();

    @Query("SELECT s.id, s.ma_sv, s.ho_ten, c.ten_lop " +
           "FROM students s " +
           "LEFT JOIN classes c ON s.classId = c.id " +
           "WHERE s.ho_ten LIKE '%' || :query || '%' OR s.ma_sv LIKE '%' || :query || '%'")
    List<StudentWithClass> searchStudentsWithClass(String query);

    @Query("SELECT s.id, s.ma_sv, s.ho_ten, c.ten_lop " +
            "FROM students s " +
            "LEFT JOIN classes c ON s.classId = c.id " +
            "WHERE s.ma_sv = :maSV LIMIT 1")
    StudentWithClass getStudentWithClassByMaSV(String maSV);

    @Query("SELECT s.id, s.ma_sv, s.ho_ten, c.ten_lop " +
            "FROM students s " +
            "LEFT JOIN classes c ON s.classId = c.id " +
            "WHERE s.classId = :cId")
    List<StudentWithClass> getStudentsByClassWithClass(int cId);

    @Query("SELECT * FROM students WHERE classId = :cId")
    List<HocSinh> getStudentsByClass(int cId);

    @Query("SELECT * FROM students WHERE id = :sId LIMIT 1")
    HocSinh getStudentById(int sId);

    @Query("SELECT * FROM students WHERE ma_sv = :maSV LIMIT 1")
    HocSinh getStudentByMaSV(String maSV);
}

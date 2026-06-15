package com.example.doanandroid;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import java.util.List;

@Dao
public interface BangDiemDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdateDiem(BangDiem bangDiem);

    @Update
    void updateDiem(BangDiem bangDiem);

    @Delete
    void deleteDiem(BangDiem bangDiem);

    @Query("SELECT * FROM grades WHERE hocSinhId = :hsId")
    List<BangDiem> getBangDiemByStudentId(int hsId);

    @Query("SELECT * FROM grades WHERE hocSinhId = :hsId AND hocKy = :semester AND namHoc = :year")
    List<BangDiem> getBangDiemBySemester(int hsId, String semester, String year);

    @Query("SELECT AVG(diem) FROM grades WHERE hocSinhId = :hsId")
    Double getAveragePoint(int hsId);

    @Query("SELECT AVG(diem) FROM grades WHERE hocSinhId = :hsId AND hocKy = :semester AND namHoc = :year")
    Double getAveragePointBySemester(int hsId, String semester, String year);

    @Query("SELECT g.id, g.hocSinhId, g.monHocId, g.diem, g.hocKy, g.namHoc, mh.tenMonHoc " +
           "FROM grades g JOIN monHoc mh ON g.monHocId = mh.id " +
           "WHERE g.hocSinhId = :hocSinhId ORDER BY g.namHoc DESC, g.hocKy DESC, mh.tenMonHoc ASC")
    List<IndividualGradeAdapter.BangDiemWithMonHoc> getGradesWithSubjectByStudent(int hocSinhId);

    // Phương thức mới để lấy một bản ghi điểm theo ID
    @Query("SELECT * FROM grades WHERE id = :id LIMIT 1")
    BangDiem getBangDiemById(int id);
}

package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "attendance",
        foreignKeys = @ForeignKey(entity = HocSinh.class,
                parentColumns = "id",
                childColumns = "studentId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("studentId")})
public class DiemDanh {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int studentId;
    public String ngay;
    public boolean co_mat; // true: có mặt, false: vắng mặt
    public String ghi_chu;
}

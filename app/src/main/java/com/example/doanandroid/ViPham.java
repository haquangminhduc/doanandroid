package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "violations",
        foreignKeys = @ForeignKey(entity = HocSinh.class,
                parentColumns = "id",
                childColumns = "studentId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("studentId")})
public class ViPham {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int studentId;
    public String ngay;
    public String noi_dung;
    public int hinh_thuc; // 0: Khen thưởng, 1: Vi phạm
    public String ghi_chu;
}

package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "grades",
        foreignKeys = {
                @ForeignKey(entity = HocSinh.class, parentColumns = "id", childColumns = "hocSinhId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = MonHoc.class, parentColumns = "id", childColumns = "monHocId", onDelete = ForeignKey.CASCADE)
        },
        indices = {
                @Index(value = {"hocSinhId", "monHocId", "hocKy", "namHoc"}, unique = true),
                @Index("monHocId")
        }) 
public class BangDiem {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int hocSinhId;
    public int monHocId;
    public double diem;
    public String hocKy; // Ví dụ: "Học kỳ 1"
    public String namHoc; // Ví dụ: "2023-2024"
}

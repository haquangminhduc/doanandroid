package com.example.doanandroid;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "students",
        foreignKeys = @ForeignKey(entity = LopHoc.class,
                parentColumns = "id",
                childColumns = "classId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("classId")}) 
public class HocSinh {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String ma_sv;
    public String ho_ten;

    @ColumnInfo(name = "classId")
    public int classId;
}

package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "classes")
public class LopHoc {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String ten_lop;
}
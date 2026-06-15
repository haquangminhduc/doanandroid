package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "monHoc")
public class MonHoc {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String tenMonHoc;

    public MonHoc(String tenMonHoc) {
        this.tenMonHoc = tenMonHoc;
    }
}
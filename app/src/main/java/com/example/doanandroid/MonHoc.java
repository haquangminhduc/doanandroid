package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects")
public class MonHoc {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String tenMonHoc;

    public MonHoc(String tenMonHoc) {
        this.tenMonHoc = tenMonHoc;
    }
}
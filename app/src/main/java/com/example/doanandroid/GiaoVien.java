package com.example.doanandroid;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "teachers")
public class GiaoVien {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String ma_gv;
    public String ho_ten;
    public String chuyen_mon;
    public String sdt;
}
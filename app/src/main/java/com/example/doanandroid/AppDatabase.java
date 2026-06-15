package com.example.doanandroid;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {LopHoc.class, HocSinh.class, User.class, MonHoc.class, BangDiem.class, GiaoVien.class, DiemDanh.class, ViPham.class}, version = 16, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract StudentDao studentDao();
    public abstract UserDao userDao();
    public abstract ClassDao classDao();
    public abstract MonHocDao monHocDao();
    public abstract BangDiemDao bangDiemDao();
    public abstract TeacherDao teacherDao();
    public abstract AttendanceDao attendanceDao();
    public abstract ViolationDao violationDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "school_db")
                    .createFromAsset("school_db") // Room sẽ đọc file này từ thư mục assets/school_db
                    .fallbackToDestructiveMigration()
                    .allowMainThreadQueries()
                    .build();
        }
        return instance;
    }
}

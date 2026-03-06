package com.example.apkjava;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "absensi_db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_ABSENSI = "absensi";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAMA = "nama_karyawan";
    public static final String COLUMN_CABANG = "cabang";
    public static final String COLUMN_TANGGAL = "tanggal";
    public static final String COLUMN_JAM_MASUK = "jam_masuk";
    public static final String COLUMN_JAM_PULANG = "jam_pulang";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_ABSENSI + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NAMA + " TEXT, " +
                    COLUMN_CABANG + " TEXT, " +
                    COLUMN_TANGGAL + " TEXT, " +
                    COLUMN_JAM_MASUK + " TEXT, " +
                    COLUMN_JAM_PULANG + " TEXT);";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ABSENSI);
        onCreate(db);
    }

    public long insertAbsenMasuk(String nama, String cabang, String tanggal, String jamMasuk) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAMA, nama);
        values.put(COLUMN_CABANG, cabang);
        values.put(COLUMN_TANGGAL, tanggal);
        values.put(COLUMN_JAM_MASUK, jamMasuk);
        return db.insert(TABLE_ABSENSI, null, values);
    }

    public int updateAbsenPulang(String nama, String tanggal, String jamPulang) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_JAM_PULANG, jamPulang);

        return db.update(TABLE_ABSENSI, values, COLUMN_NAMA + " = ? AND " + COLUMN_TANGGAL + " = ?", new String[]{nama, tanggal});
    }

    public Cursor getAllAbsensi(String nama) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_ABSENSI, null, COLUMN_NAMA + " = ?", new String[]{nama}, null, null, COLUMN_ID + " DESC");
    }

    public Cursor getAbsensiByMonthYear(String nama, String month, String year) {
        SQLiteDatabase db = this.getReadableDatabase();
        // Format bulan harus 2 digit (misal: 03 untuk Maret)
        String pattern = year + "-" + month + "-%";
        return db.query(TABLE_ABSENSI, null, COLUMN_NAMA + " = ? AND " + COLUMN_TANGGAL + " LIKE ?", new String[]{nama, pattern}, null, null, COLUMN_ID + " DESC");
    }

    public boolean checkAbsenToday(String nama, String tanggal) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ABSENSI, null, COLUMN_NAMA + " = ? AND " + COLUMN_TANGGAL + " = ?", new String[]{nama, tanggal}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }
}

package com.example.apkjava;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CursorAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class RiwayatActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private String namaKaryawan;
    private TextView tvNamaRiwayat;
    private Spinner spinnerBulan, spinnerTahun;
    private Button btnFilter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat);

        dbHelper = new DatabaseHelper(this);
        namaKaryawan = getIntent().getStringExtra("NAMA");

        tvNamaRiwayat = findViewById(R.id.tvNamaRiwayat);
        spinnerBulan = findViewById(R.id.spinnerBulan);
        spinnerTahun = findViewById(R.id.spinnerTahun);
        btnFilter = findViewById(R.id.btnFilter);
        listView = findViewById(R.id.listViewRiwayat);

        tvNamaRiwayat.setText(namaKaryawan);

        setupSpinners();

        btnFilter.setOnClickListener(v -> loadRiwayatFiltered());

        // Load semua data di awal
        loadRiwayat(dbHelper.getAllAbsensi(namaKaryawan));
    }

    private void setupSpinners() {
        // Setup Bulan menggunakan Nama
        String[] bulanNames = getResources().getStringArray(R.array.bulan_array);
        ArrayAdapter<String> bulanAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, bulanNames);
        bulanAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBulan.setAdapter(bulanAdapter);

        // Setup Tahun
        List<String> tahunList = new ArrayList<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = 0; i < 5; i++) {
            tahunList.add(String.valueOf(currentYear - i));
        }
        ArrayAdapter<String> tahunAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, tahunList);
        tahunAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTahun.setAdapter(tahunAdapter);

        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
        spinnerBulan.setSelection(currentMonth);
    }

    private void loadRiwayatFiltered() {
        int bulanPos = spinnerBulan.getSelectedItemPosition() + 1;
        String bulanStr = String.format("%02d", bulanPos);
        String tahun = spinnerTahun.getSelectedItem().toString();
        
        Cursor cursor = dbHelper.getAbsensiByMonthYear(namaKaryawan, bulanStr, tahun);
        loadRiwayat(cursor);
    }

    private void loadRiwayat(Cursor cursor) {
        CursorAdapter adapter = new CursorAdapter(this, cursor, 0) {
            @Override
            public View newView(android.content.Context context, Cursor cursor, ViewGroup parent) {
                return LayoutInflater.from(context).inflate(R.layout.item_riwayat, parent, false);
            }

            @Override
            public void bindView(View view, android.content.Context context, Cursor cursor) {
                TextView tvTanggal = view.findViewById(R.id.tvTanggal);
                TextView tvCabang = view.findViewById(R.id.tvCabangRiwayat);
                TextView tvMasuk = view.findViewById(R.id.tvJamMasuk);
                TextView tvPulang = view.findViewById(R.id.tvJamPulang);

                String tanggal = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TANGGAL));
                String cabang = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CABANG));
                String masuk = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_JAM_MASUK));
                String pulang = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_JAM_PULANG));

                tvTanggal.setText(tanggal);
                tvCabang.setText(cabang);
                tvMasuk.setText(masuk);
                tvPulang.setText(pulang != null ? pulang : "--:--:--");
            }
        };

        listView.setAdapter(adapter);
    }
}

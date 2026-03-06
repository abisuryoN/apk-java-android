package com.example.apkjava;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView txtNama, txtCabang;
    private MaterialCardView cardMasuk, cardPulang, cardRiwayat;
    private DatabaseHelper dbHelper;
    private String namaKaryawan, cabangKaryawan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        namaKaryawan = getIntent().getStringExtra("NAMA");
        cabangKaryawan = getIntent().getStringExtra("CABANG");

        txtNama = findViewById(R.id.txtNama);
        txtCabang = findViewById(R.id.txtCabang);
        cardMasuk = findViewById(R.id.cardMasuk);
        cardPulang = findViewById(R.id.cardPulang);
        cardRiwayat = findViewById(R.id.cardRiwayat);

        txtNama.setText(namaKaryawan);
        txtCabang.setText(cabangKaryawan);

        cardMasuk.setOnClickListener(v -> {
            String tanggal = getCurrentDate();
            String jamMasuk = getCurrentTime();

            if (dbHelper.checkAbsenToday(namaKaryawan, tanggal)) {
                showCustomToast("Anda sudah absen masuk hari ini", false);
            } else {
                long result = dbHelper.insertAbsenMasuk(namaKaryawan, cabangKaryawan, tanggal, jamMasuk);
                if (result != -1) {
                    showCustomToast("Absen Masuk Berhasil: " + jamMasuk, true);
                }
            }
        });

        cardPulang.setOnClickListener(v -> {
            String tanggal = getCurrentDate();
            String jamPulang = getCurrentTime();

            int rows = dbHelper.updateAbsenPulang(namaKaryawan, tanggal, jamPulang);
            if (rows > 0) {
                showCustomToast("Absen Pulang Berhasil: " + jamPulang, true);
            } else {
                showCustomToast("Silakan absen masuk terlebih dahulu", false);
            }
        });

        cardRiwayat.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RiwayatActivity.class);
            intent.putExtra("NAMA", namaKaryawan);
            startActivity(intent);
        });
    }

    private void showCustomToast(String message, boolean isSuccess) {
        LayoutInflater inflater = getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_toast, findViewById(R.id.custom_toast_container));

        MaterialCardView cardView = layout.findViewById(R.id.custom_toast_container);
        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        if (isSuccess) {
            cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            text.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            text.setTextColor(Color.parseColor("#C62828"));
        }

        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.setGravity(Gravity.TOP | Gravity.FILL_HORIZONTAL, 0, 100);
        toast.show();
    }

    private String getCurrentDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    private String getCurrentTime() {
        return new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
    }
}

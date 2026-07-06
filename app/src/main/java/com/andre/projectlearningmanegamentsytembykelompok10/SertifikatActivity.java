package com.andre.projectlearningmanegamentsytembykelompok10;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Nilai;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivitySertifikatBinding;

import java.util.List;

public class SertifikatActivity extends AppCompatActivity {

    private ActivitySertifikatBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySertifikatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        String name = getIntent().getStringExtra("USER_NAME");
        if (name != null) {
            binding.tvStudentName.setText(name);
        }

        checkEligibility();

        binding.btnDownload.setOnClickListener(v -> {
            Toast.makeText(this, "Mengunduh Sertifikat PDF...", Toast.LENGTH_SHORT).show();
        });

        binding.btnShare.setOnClickListener(v -> {
            Toast.makeText(this, "Membagikan Sertifikat ke Media Sosial...", Toast.LENGTH_SHORT).show();
        });

        binding.ivQrCode.setOnClickListener(v -> {
            Toast.makeText(this, "Verifikasi Sertifikat Berhasil!", Toast.LENGTH_SHORT).show();
        });
    }

    private void checkEligibility() {
        List<Nilai> list = db.appDao().getNilaiBySiswa(1);
        boolean isEligible = false;
        for (Nilai n : list) {
            if (n.score >= 75) {
                isEligible = true;
                break;
            }
        }

        if (!isEligible) {
            binding.cardSertifikat.setAlpha(0.5f);
            binding.btnDownload.setEnabled(false);
            Toast.makeText(this, "Anda belum lulus ujian apapun untuk mendapat sertifikat", Toast.LENGTH_LONG).show();
        }
    }
}
package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import android.widget.Toast;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Materi;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Nilai;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityProfileBinding;

import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        String name = getIntent().getStringExtra("USER_NAME");
        String role = getIntent().getStringExtra("ROLE");

        binding.tvProfileName.setText(name != null ? name : "User");
        binding.tvProfileRole.setText("Role: " + (role != null ? role : "Siswa"));
        binding.tvProfileEmail.setText((name != null ? name.toLowerCase() : "user") + "@lms.com");
        binding.tvUserId.setText("LMS-" + (int)(Math.random() * 90000 + 10000));

        loadStatistics();

        binding.btnEditProfile.setOnClickListener(v -> {
            Toast.makeText(this, "Fitur Edit Profil segera hadir", Toast.LENGTH_SHORT).show();
        });

        binding.btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadStatistics() {
        new Thread(() -> {
            List<Materi> materiList = db.appDao().getAllMateri();
            List<Nilai> nilaiList = db.appDao().getNilaiBySiswa(1);
            
            int totalScore = 0;
            for (Nilai n : nilaiList) {
                totalScore += n.score;
            }
            int avg = nilaiList.isEmpty() ? 0 : totalScore / nilaiList.size();
            
            runOnUiThread(() -> {
                binding.tvStatMateri.setText(String.valueOf(materiList.size()));
                binding.tvStatQuiz.setText(String.valueOf(nilaiList.size()));
                binding.tvStatAvg.setText(String.valueOf(avg));
            });
        }).start();
    }
}
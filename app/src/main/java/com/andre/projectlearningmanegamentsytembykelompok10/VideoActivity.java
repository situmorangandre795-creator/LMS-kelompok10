package com.andre.projectlearningmanegamentsytembykelompok10;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Video;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityVideoBinding;

import java.util.List;

public class VideoActivity extends AppCompatActivity {

    private ActivityVideoBinding binding;
    private AppDatabase db;
    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVideoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        role = getIntent().getStringExtra("ROLE");

        if ("GURU".equals(role)) {
            binding.cardAddVideo.setVisibility(View.VISIBLE);
        }

        binding.btnUploadVideo.setOnClickListener(v -> {
            String title = binding.etVideoTitle.getText().toString().trim();
            String url = binding.etVideoUrl.getText().toString().trim();

            if (!title.isEmpty() && !url.isEmpty()) {
                new Thread(() -> {
                    Video video = new Video(title, url, "", System.currentTimeMillis());
                    db.appDao().insertVideo(video);
                    runOnUiThread(() -> {
                        loadVideos();
                        binding.etVideoTitle.setText("");
                        binding.etVideoUrl.setText("");
                        Toast.makeText(this, "Video berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Judul dan URL wajib diisi", Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvVideos.setLayoutManager(new LinearLayoutManager(this));
        loadVideos();
    }

    private void loadVideos() {
        new Thread(() -> {
            List<Video> videos = db.appDao().getAllVideos();
            runOnUiThread(() -> {
                VideoAdapter adapter = new VideoAdapter(videos);
                binding.rvVideos.setAdapter(adapter);
                if (videos.isEmpty()) {
                    Toast.makeText(this, "Belum ada video tersedia", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
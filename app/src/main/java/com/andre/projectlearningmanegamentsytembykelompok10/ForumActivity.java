package com.andre.projectlearningmanegamentsytembykelompok10;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Forum;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityForumBinding;

import java.util.List;

public class ForumActivity extends AppCompatActivity {

    private ActivityForumBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForumBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        binding.btnPost.setOnClickListener(v -> {
            String topic = binding.etTopic.getText().toString().trim();
            String content = binding.etContent.getText().toString().trim();

            if (!topic.isEmpty() && !content.isEmpty()) {
                new Thread(() -> {
                    Forum post = new Forum(topic, content, 1, System.currentTimeMillis());
                    db.appDao().insertForum(post);
                    runOnUiThread(() -> {
                        loadForums();
                        binding.etTopic.setText("");
                        binding.etContent.setText("");
                        Toast.makeText(this, "Pesan terkirim ke Forum!", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Topik dan isi pesan wajib diisi", Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvForum.setLayoutManager(new LinearLayoutManager(this));
        loadForums();
    }

    private void loadForums() {
        new Thread(() -> {
            List<Forum> forums = db.appDao().getAllForums();
            runOnUiThread(() -> {
                ForumAdapter adapter = new ForumAdapter(forums);
                binding.rvForum.setAdapter(adapter);
                if (forums.isEmpty()) {
                    Toast.makeText(this, "Belum ada diskusi di Forum", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
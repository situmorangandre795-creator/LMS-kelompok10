package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Quiz;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityQuizBinding;

import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private ActivityQuizBinding binding;
    private AppDatabase db;
    private String role;
    private String selectedFilePath = null;

    private final ActivityResultLauncher<Intent> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        selectedFilePath = uri.toString();
                        binding.tvFileName.setText("File: " + uri.getLastPathSegment());
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        role = getIntent().getStringExtra("ROLE");

        if ("GURU".equals(role)) {
            binding.layoutAddQuiz.setVisibility(View.VISIBLE);
        }

        binding.btnPickFile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            filePickerLauncher.launch(intent);
        });

        binding.btnAddQuiz.setOnClickListener(v -> {
            String title = binding.etQuizTitle.getText().toString().trim();
            String timeStr = binding.etTimeLimit.getText().toString().trim();

            if (!title.isEmpty() && !timeStr.isEmpty()) {
                int timeLimit = Integer.parseInt(timeStr);
                String finalTitle = title + (selectedFilePath != null ? " [File Lampiran]" : "");
                new Thread(() -> {
                    Quiz newQuiz = new Quiz(finalTitle, 1, timeLimit); 
                    db.appDao().insertQuiz(newQuiz);
                    runOnUiThread(() -> {
                        loadQuizzes();
                        binding.etQuizTitle.setText("");
                        binding.etTimeLimit.setText("");
                        binding.tvFileName.setText("Tidak ada file dilampirkan");
                        selectedFilePath = null;
                        Toast.makeText(this, "Quiz berhasil dipublikasikan!", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Judul dan Waktu wajib diisi", Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvQuizzes.setLayoutManager(new LinearLayoutManager(this));
        loadQuizzes();
    }

    private void loadQuizzes() {
        new Thread(() -> {
            List<Quiz> quizzes = db.appDao().getAllQuizzes();
            runOnUiThread(() -> {
                QuizAdapter adapter = new QuizAdapter(quizzes);
                binding.rvQuizzes.setAdapter(adapter);
                if (quizzes.isEmpty()) {
                    Toast.makeText(this, "Belum ada kuis tersedia", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
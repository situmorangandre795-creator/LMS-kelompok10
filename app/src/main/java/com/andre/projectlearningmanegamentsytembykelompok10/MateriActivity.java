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
import com.andre.projectlearningmanegamentsytembykelompok10.database.Materi;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityMateriBinding;

import java.util.List;

public class MateriActivity extends AppCompatActivity {

    private ActivityMateriBinding binding;
    private AppDatabase db;
    private String role;
    private String selectedFilePath = "internal://file_path";

    private final ActivityResultLauncher<Intent> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        // Meminta izin permanen (persistable) agar file bisa dibuka kapan saja bahkan setelah HP restart
                        try {
                            final int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;
                            getContentResolver().takePersistableUriPermission(uri, takeFlags);
                        } catch (SecurityException e) {
                            e.printStackTrace();
                        }
                        selectedFilePath = uri.toString();
                        binding.tvFileName.setText("File terpilih: " + uri.getLastPathSegment());
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMateriBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        role = getIntent().getStringExtra("ROLE");

        if ("GURU".equals(role)) {
            binding.cardAddMateri.setVisibility(View.VISIBLE);
        }

        binding.btnPickFile.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            filePickerLauncher.launch(intent);
        });

        binding.btnAddMateri.setOnClickListener(v -> {
            String title = binding.etMateriTitle.getText().toString().trim();
            String mapel = binding.etMapel.getText().toString().trim();
            String desc = binding.etMateriDesc.getText().toString().trim();
            String type = binding.spnMateriType.getSelectedItem().toString();
            String guruName = getIntent().getStringExtra("USER_NAME");

            if (!title.isEmpty() && !mapel.isEmpty()) {
                Materi materi = new Materi(title, mapel, desc, type, selectedFilePath, guruName != null ? guruName : "Guru", System.currentTimeMillis());
                new Thread(() -> {
                    db.appDao().insertMateri(materi);
                    runOnUiThread(() -> {
                        loadMateri();
                        binding.etMateriTitle.setText("");
                        binding.etMapel.setText("");
                        binding.etMateriDesc.setText("");
                        binding.tvFileName.setText("Belum ada file dipilih");
                        selectedFilePath = "internal://file_path";
                        Toast.makeText(this, "Materi/Tugas berhasil diunggah!", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Judul dan Mapel wajib diisi", Toast.LENGTH_SHORT).show();
            }
        });

        binding.rvMateri.setLayoutManager(new LinearLayoutManager(this));
        loadMateri();
    }

    private void loadMateri() {
        new Thread(() -> {
            List<Materi> list = db.appDao().getAllMateri();
            runOnUiThread(() -> {
                MateriAdapter adapter = new MateriAdapter(list);
                binding.rvMateri.setAdapter(adapter);
                if (list.isEmpty()) {
                    Toast.makeText(this, "Belum ada materi/tugas tersedia", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
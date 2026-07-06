package com.andre.projectlearningmanegamentsytembykelompok10;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Nilai;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityNilaiBinding;

import java.util.List;

public class NilaiActivity extends AppCompatActivity {

    private ActivityNilaiBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNilaiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        
        binding.rvNilai.setLayoutManager(new LinearLayoutManager(this));
        loadNilai();
    }

    private void loadNilai() {
        new Thread(() -> {
            List<Nilai> list = db.appDao().getNilaiBySiswa(1);
            runOnUiThread(() -> {
                NilaiAdapter adapter = new NilaiAdapter(list);
                binding.rvNilai.setAdapter(adapter);
                if (list.isEmpty()) {
                    Toast.makeText(this, "Belum ada nilai yang tercatat", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
}
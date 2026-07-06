package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityWelcomeBinding;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityWelcomeBinding binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String userName = getIntent().getStringExtra("USER_NAME");
        String role = getIntent().getStringExtra("ROLE");
        
        binding.tvUserName.setText(userName != null ? userName : "User");

        // Animasi Sederhana
        binding.tvWelcomeMessage.animate().alpha(1f).translationY(0).setDuration(800).start();
        binding.tvUserName.animate().alpha(1f).translationY(0).setDuration(800).setStartDelay(300).start();

        // Pindah ke MainActivity setelah 2.5 detik
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(WelcomeActivity.this, MainActivity.class);
            intent.putExtra("USER_NAME", userName);
            intent.putExtra("ROLE", role);
            startActivity(intent);
            finish();
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, 2500);
    }
}
package com.andre.projectlearningmanegamentsytembykelompok10;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Nilai;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityMainBinding;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // [POIN 1: Inisialisasi UI ViewBinding & Database Room]
        // Menghubungkan layout XML dengan kode Java secara efisien dan menginisialisasi database lokal.
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db = AppDatabase.getInstance(this);
        
        // [POIN 2: Identifikasi Role User (Guru/Siswa) & Session Nama]
        // Mengambil data intent dari login untuk menentukan apakah user adalah GURU atau SISWA.
        String role = getIntent().getStringExtra("ROLE");
        if (role == null) role = "SISWA";
        final String currentRole = role;
        String userName = getIntent().getStringExtra("USER_NAME");
        final String currentName = userName;

        // [POIN 3: Logika Greeting Otomatis Berdasarkan Waktu WIB]
        // Menyesuaikan sapaan (Pagi/Siang/Malam) secara real-time berdasarkan jam pada perangkat.
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting;
        if (hour >= 5 && hour < 12) greeting = "Good Morning,";
        else if (hour >= 12 && hour < 17) greeting = "Good Afternoon,";
        else if (hour >= 17 && hour < 21) greeting = "Good Evening,";
        else greeting = "Good Night,";
        binding.tvGreeting.setText(greeting);
        binding.headerBackground.setBackgroundResource(R.drawable.header_gradient);

        // [POIN 4: Animasi Entrance Profile (Slide & Fade In)]
        // Memberikan efek kemunculan profil yang meluncur halus dari arah kiri saat dashboard terbuka.
        binding.ivHeaderProfile.setAlpha(0f);
        binding.ivHeaderProfile.setTranslationX(-50f);
        binding.tvGreeting.setAlpha(0f);
        binding.tvGreeting.setTranslationX(-30f);
        binding.tvWelcome.setAlpha(0f);
        binding.tvWelcome.setTranslationX(-30f);

        binding.ivHeaderProfile.animate().alpha(1f).translationX(0f).setDuration(800).setStartDelay(300).start();
        binding.tvGreeting.animate().alpha(1f).translationX(0f).setDuration(800).setStartDelay(500).start();
        binding.tvWelcome.animate().alpha(1f).translationX(0f).setDuration(800).setStartDelay(600).start();

        // [POIN 5: Animasi Berdenyut Halus (Pulse) pada Foto Profil]
        // Menambahkan animasi looping yang membuat foto profil seolah-olah berdetak agar UI terlihat dinamis.
        ObjectAnimator profilePulse = ObjectAnimator.ofPropertyValuesHolder(
                binding.ivHeaderProfile,
                PropertyValuesHolder.ofFloat("scaleX", 1f, 1.05f),
                PropertyValuesHolder.ofFloat("scaleY", 1f, 1.05f)
        );
        profilePulse.setDuration(2000);
        profilePulse.setRepeatMode(ValueAnimator.REVERSE);
        profilePulse.setRepeatCount(ValueAnimator.INFINITE);
        profilePulse.setInterpolator(new AccelerateDecelerateInterpolator());
        profilePulse.start();
        
        // [POIN 6: Pengaturan Hak Akses Konten (Guru vs Siswa)]
        // Logika untuk menyembunyikan/menampilkan fitur tertentu (seperti Banner Quiz) sesuai role user.
        if (currentRole.equalsIgnoreCase("GURU")) {
            binding.cardBanner.setVisibility(View.GONE); // Guru tidak butuh banner quiz
            binding.cardProgressContainer.setVisibility(View.GONE); // Guru tidak punya statistik nilai
            binding.tvWelcome.setText(currentName != null ? currentName : "Master");
        } else {
            binding.cardBanner.setVisibility(View.VISIBLE);
            binding.cardProgressContainer.setVisibility(View.VISIBLE);
            binding.tvWelcome.setText(currentName != null ? currentName : "Student");
            loadStudentProgress();

            // [POIN 7: Animasi Banner Floating & Tombol Start Learning Pulse]
            // Efek banner yang mengambang naik-turun dan tombol yang berdenyut untuk menarik perhatian siswa.
            binding.cardBanner.setAlpha(0f);
            binding.cardBanner.setTranslationY(100f);
            binding.cardBanner.animate().alpha(1f).translationY(0f).setDuration(1000).setInterpolator(new AccelerateDecelerateInterpolator()).start();

            ObjectAnimator floatingAnim = ObjectAnimator.ofFloat(binding.cardBanner, "translationY", -15f, 15f);
            floatingAnim.setDuration(2500);
            floatingAnim.setRepeatMode(ValueAnimator.REVERSE);
            floatingAnim.setRepeatCount(ValueAnimator.INFINITE);
            floatingAnim.start();

            ObjectAnimator pulseAnim = ObjectAnimator.ofPropertyValuesHolder(
                    binding.btnStartLearning,
                    PropertyValuesHolder.ofFloat("scaleX", 1f, 1.08f),
                    PropertyValuesHolder.ofFloat("scaleY", 1f, 1.08f)
            );
            pulseAnim.setDuration(1200);
            pulseAnim.setRepeatMode(ValueAnimator.REVERSE);
            pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
            pulseAnim.start();
        }

        // [POIN 8: Navigasi Ikon Menu (Akses Langsung ke Seluruh Fitur)]
        // Menghubungkan tiap kartu menu (Materi, Quiz, Forum, dll) ke Activity tujuan masing-masing.
        binding.cardMateri.setOnClickListener(v -> {
            Intent intent = new Intent(this, MateriActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        binding.cardQuiz.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        binding.cardForum.setOnClickListener(v -> {
            Intent intent = new Intent(this, ForumActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        binding.cardVideo.setOnClickListener(v -> {
            Intent intent = new Intent(this, VideoActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        binding.cardNilai.setOnClickListener(v -> {
            Intent intent = new Intent(this, NilaiActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        binding.cardSertifikat.setOnClickListener(v -> {
            Intent intent = new Intent(this, SertifikatActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        binding.cardNotif.setOnClickListener(v -> {
            Intent intent = new Intent(this, NotifActivity.class);
            intent.putExtra("ROLE", currentRole);
            intent.putExtra("USER_NAME", currentName);
            startActivity(intent);
        });

        // [POIN 9: Manajemen Menu Options & Fitur Logout]
        // Implementasi PopupMenu di pojok kanan atas untuk navigasi cepat dan keluar dari aplikasi.
        binding.ivOptions.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, v);
            popup.getMenu().add("Refresh Dashboard");
            popup.getMenu().add("Logout");
            popup.setOnMenuItemClickListener(item -> {
                String title = item.getTitle().toString();
                if (title.equals("Logout")) {
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                } else {
                    recreate();
                }
                return true;
            });
            popup.show();
        });

        // [POIN 10: Penanganan Tombol Back HP (Auto-Logout)]
        // Memastikan saat user menekan tombol kembali, aplikasi akan mengarahkan balik ke layar Login.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            }
        });

        // [POIN 11: Optimasi Layout Edge-to-Edge (System Bars)]
        // Mengatur padding otomatis agar tampilan dashboard tidak terpotong oleh notch atau navigasi bar HP.
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    // [POIN 12: Lifecycle onResume (Auto-Refresh Data)]
    // Menjamin data statistik selalu terbaru setiap kali user kembali dari mengerjakan kuis atau materi.
    @Override
    protected void onResume() {
        super.onResume();
        String role = getIntent().getStringExtra("ROLE");
        if (role == null || role.equalsIgnoreCase("SISWA")) loadStudentProgress();
    }

    // [POIN 13: Sinkronisasi Data Statistik & Circular Diagram]
    // Mengambil data nilai asli dari database dan menggerakkan diagram lingkaran secara otomatis.
    private void loadStudentProgress() {
        new Thread(() -> {
            List<Nilai> listNilai = db.appDao().getNilaiBySiswa(1);
            int totalScore = 0;
            for (Nilai n : listNilai) totalScore += n.score;
            final int finalScore = totalScore;
            final int completed = listNilai.size();
            
            runOnUiThread(() -> {
                binding.tvTotalScore.setText(String.valueOf(finalScore));
                binding.tvCompletedCourses.setText(String.valueOf(completed));
                
                // Update Progress Lingkaran secara dinamis
                binding.progressScore.setProgress(Math.min(100, (finalScore * 100) / 1000));
                binding.progressCompleted.setProgress(Math.min(100, completed * 10));
                
                if (finalScore > 500) {
                    binding.tvRanking.setText("#3");
                    binding.progressRanking.setProgress(95);
                } else if (finalScore > 0) {
                    binding.tvRanking.setText("#12");
                    binding.progressRanking.setProgress(60);
                } else {
                    binding.tvRanking.setText("-");
                    binding.progressRanking.setProgress(10);
                }
            });
        }).start();
    }
}
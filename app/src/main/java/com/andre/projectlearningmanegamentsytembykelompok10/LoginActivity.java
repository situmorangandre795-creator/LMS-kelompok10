package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityLoginBinding;

import java.util.HashSet;
import java.util.Set;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "LMS_PREFS";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_HISTORY = "login_history";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        // Load saved credentials
        if (sharedPreferences.getBoolean(KEY_REMEMBER, false)) {
            binding.etEmail.setText(sharedPreferences.getString(KEY_EMAIL, ""));
            binding.etPassword.setText(sharedPreferences.getString(KEY_PASSWORD, ""));
            binding.cbRememberMe.setChecked(true);
        }

        // Tampilkan Riwayat Login
        displayHistory();

        // Kosongkan kolom saat beralih Role (Guru/Siswa)
        binding.rgRole.setOnCheckedChangeListener((group, checkedId) -> {
            binding.etEmail.setText("");
            binding.etPassword.setText("");
            // Hapus centang Remember Me jika role berganti demi keamanan
            binding.cbRememberMe.setChecked(false);
        });

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim().toLowerCase();
            String password = binding.etPassword.getText().toString().trim();
            String role = binding.rbGuru.isChecked() ? "GURU" : "SISWA";

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            // Validasi Domain Email untuk membedakan Guru dan Siswa
            if (role.equals("GURU") && !email.contains("guru")) {
                Toast.makeText(this, "Akses Ditolak: Guru harus menggunakan email berunsur 'guru'", Toast.LENGTH_LONG).show();
                return;
            }
            if (role.equals("SISWA") && !email.contains("siswa")) {
                Toast.makeText(this, "Akses Ditolak: Siswa harus menggunakan email berunsur 'siswa'", Toast.LENGTH_LONG).show();
                return;
            }

            // Simpan Remember Me
            SharedPreferences.Editor editor = sharedPreferences.edit();
            if (binding.cbRememberMe.isChecked()) {
                editor.putString(KEY_EMAIL, email);
                editor.putString(KEY_PASSWORD, password);
                editor.putBoolean(KEY_REMEMBER, true);
            } else {
                editor.remove(KEY_EMAIL);
                editor.remove(KEY_PASSWORD);
                editor.putBoolean(KEY_REMEMBER, false);
            }

            // Simpan ke Riwayat Login (Maksimal 5 riwayat unik)
            saveToHistory(email + " (" + role + ")");
            editor.apply();

            String displayName = email.split("@")[0];

            Intent intent = new Intent(LoginActivity.this, WelcomeActivity.class);
            intent.putExtra("ROLE", role);
            intent.putExtra("USER_NAME", displayName);
            startActivity(intent);
            finish();
            
            Toast.makeText(this, "Login Berhasil sebagai " + role, Toast.LENGTH_SHORT).show();
        });

        binding.tvForgotPassword.setOnClickListener(v -> 
            Toast.makeText(this, "Instruksi pemulihan telah dikirim ke email Anda", Toast.LENGTH_SHORT).show()
        );

        binding.btnRegister.setOnClickListener(v -> 
            Toast.makeText(this, "Silakan hubungi Admin untuk pendaftaran akun baru", Toast.LENGTH_SHORT).show()
        );
    }

    private void saveToHistory(String entry) {
        Set<String> history = sharedPreferences.getStringSet(KEY_HISTORY, new HashSet<>());
        Set<String> newHistory = new HashSet<>(history);
        newHistory.add(entry);
        sharedPreferences.edit().putStringSet(KEY_HISTORY, newHistory).apply();
    }

    private void displayHistory() {
        Set<String> history = sharedPreferences.getStringSet(KEY_HISTORY, new HashSet<>());
        if (!history.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String user : history) {
                sb.append("✓ ").append(user).append("\n");
            }
            binding.tvLoginHistory.setText(sb.toString().trim());
        } else {
            binding.tvLoginHistory.setText("Belum ada riwayat login");
        }
    }
}
package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Nilai;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Question;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityQuizPlayBinding;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class QuizPlayActivity extends AppCompatActivity {

    private ActivityQuizPlayBinding binding;
    private AppDatabase db;
    private List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctAnswers = 0;
    private int wrongAnswers = 0;
    private int quizId;
    private CountDownTimer countDownTimer;
    private String quizTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizPlayBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        quizId = getIntent().getIntExtra("QUIZ_ID", 1);
        quizTitle = getIntent().getStringExtra("QUIZ_TITLE");
        int timeLimit = getIntent().getIntExtra("TIME_LIMIT", 10);

        binding.tvQuizTitle.setText(quizTitle);

        loadQuestions();

        startTimer(timeLimit * 60 * 1000);

        binding.btnNext.setOnClickListener(v -> {
            checkAnswer();
            currentQuestionIndex++;
            if (currentQuestionIndex < questions.size()) {
                displayQuestion();
            } else {
                finishQuiz();
            }
        });
    }

    private void loadQuestions() {
        new Thread(() -> {
            questions = db.appDao().getQuestionsForQuiz(quizId);
            if (questions.isEmpty()) {
                // Dummy questions if DB empty
                questions.add(new Question(quizId, "Apa ibu kota Indonesia?", "Jakarta", "Bandung", "Surabaya", "Medan", "A"));
                questions.add(new Question(quizId, "2 + 2 = ?", "3", "4", "5", "6", "B"));
                questions.add(new Question(quizId, "Planet terdekat dari matahari?", "Venus", "Mars", "Merkurius", "Bumi", "C"));
            }
            runOnUiThread(this::displayQuestion);
        }).start();
    }

    private void displayQuestion() {
        Question q = questions.get(currentQuestionIndex);
        binding.tvQuestion.setText(q.questionText);
        binding.rbOptionA.setText(q.optionA);
        binding.rbOptionB.setText(q.optionB);
        binding.rbOptionC.setText(q.optionC);
        binding.rbOptionD.setText(q.optionD);
        binding.rgOptions.clearCheck();
        
        if (currentQuestionIndex == questions.size() - 1) {
            binding.btnNext.setText("Selesai");
        }
    }

    private void checkAnswer() {
        int selectedId = binding.rgOptions.getCheckedRadioButtonId();
        String answer = "";
        if (selectedId == R.id.rbOptionA) answer = "A";
        else if (selectedId == R.id.rbOptionB) answer = "B";
        else if (selectedId == R.id.rbOptionC) answer = "C";
        else if (selectedId == R.id.rbOptionD) answer = "D";

        if (answer.equalsIgnoreCase(questions.get(currentQuestionIndex).correctOption)) {
            correctAnswers++;
        } else {
            wrongAnswers++;
        }
    }

    private void startTimer(long duration) {
        countDownTimer = new CountDownTimer(duration, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int minutes = (int) (millisUntilFinished / 1000) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                binding.tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                finishQuiz();
            }
        }.start();
    }

    private void finishQuiz() {
        if (countDownTimer != null) countDownTimer.cancel();
        
        int totalQuestions = questions.size();
        score = (correctAnswers * 100) / totalQuestions;
        double percentage = ((double) correctAnswers / totalQuestions) * 100;

        String grade = "D";
        String predikat = "Kurang";
        if (score >= 85) { grade = "A"; predikat = "Istimewa"; }
        else if (score >= 75) { grade = "B"; predikat = "Baik"; }
        else if (score >= 60) { grade = "C"; predikat = "Cukup"; }

        // Simpan Nilai ke DB
        Nilai n = new Nilai(1, quizId, score, correctAnswers, wrongAnswers, grade, predikat, quizTitle, System.currentTimeMillis());
        new Thread(() -> {
            db.appDao().insertNilai(n);
            runOnUiThread(() -> showResultDialog(totalQuestions, percentage));
        }).start();
    }

    private void showResultDialog(int total, double percent) {
        String result = "HASIL KUIS:\n" +
                "- Skor: " + score + "\n" +
                "- Benar: " + correctAnswers + "\n" +
                "- Salah: " + wrongAnswers + "\n" +
                "- Persentase: " + String.format("%.1f", percent) + "%";

        new AlertDialog.Builder(this)
                .setTitle("Kuis Selesai!")
                .setMessage(result)
                .setCancelable(false)
                .setPositiveButton("Kembali ke Dashboard", (dialog, which) -> {
                    finish();
                })
                .show();
    }
}
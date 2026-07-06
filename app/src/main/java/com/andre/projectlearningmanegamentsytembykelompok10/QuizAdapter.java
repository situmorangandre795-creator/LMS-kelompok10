package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.andre.projectlearningmanegamentsytembykelompok10.database.Quiz;

import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.ViewHolder> {

    private final List<Quiz> list;

    public QuizAdapter(List<Quiz> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quiz, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Quiz quiz = list.get(position);
        holder.tvTitle.setText(quiz.title);
        holder.tvDetail.setText("Durasi: " + quiz.timeLimitMinutes + " Menit");

        holder.btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), QuizPlayActivity.class);
            intent.putExtra("QUIZ_ID", quiz.id);
            intent.putExtra("QUIZ_TITLE", quiz.title);
            intent.putExtra("TIME_LIMIT", quiz.timeLimitMinutes);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetail;
        View btnStart;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvQuizTitle);
            tvDetail = itemView.findViewById(R.id.tvQuizDetail);
            btnStart = itemView.findViewById(R.id.btnStartQuiz);
        }
    }
}
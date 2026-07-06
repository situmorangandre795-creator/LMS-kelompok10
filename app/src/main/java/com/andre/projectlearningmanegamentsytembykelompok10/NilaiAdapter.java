package com.andre.projectlearningmanegamentsytembykelompok10;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.andre.projectlearningmanegamentsytembykelompok10.database.Nilai;

import java.util.List;

public class NilaiAdapter extends RecyclerView.Adapter<NilaiAdapter.ViewHolder> {

    private final List<Nilai> list;

    public NilaiAdapter(List<Nilai> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nilai, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Nilai nilai = list.get(position);
        holder.tvMapel.setText(nilai.mataPelajaran != null ? nilai.mataPelajaran : "Ujian/Kuis");
        holder.tvType.setText("Predikat: " + nilai.predikat);
        holder.tvScore.setText(String.valueOf(nilai.score));
        holder.tvGrade.setText(nilai.grade);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMapel, tvType, tvScore, tvGrade;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMapel = itemView.findViewById(R.id.tvMapelName);
            tvType = itemView.findViewById(R.id.tvNilaiType);
            tvScore = itemView.findViewById(R.id.tvScore);
            tvGrade = itemView.findViewById(R.id.tvGrade);
        }
    }
}
package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.andre.projectlearningmanegamentsytembykelompok10.database.Materi;

import java.util.List;

public class MateriAdapter extends RecyclerView.Adapter<MateriAdapter.ViewHolder> {

    private final List<Materi> list;

    public MateriAdapter(List<Materi> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_materi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Materi materi = list.get(position);
        holder.tvTitle.setText(materi.title);
        holder.tvMapel.setText(materi.mataPelajaran);
        holder.tvGuru.setText("Oleh: " + materi.guruName);

        boolean isTugas = "Tugas Baru".equalsIgnoreCase(materi.type);

        if (isTugas) {
            holder.ivIcon.setImageResource(R.drawable.ic_notif);
            holder.tvBadgeTugas.setVisibility(View.VISIBLE);
        } else {
            holder.ivIcon.setImageResource(R.drawable.ic_materi);
            holder.tvBadgeTugas.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (isTugas) {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Tugas Diterima")
                        .setMessage("Detail Tugas: " + materi.title + "\nDeskripsi: " + materi.description + "\n\nSilakan kerjakan dan kumpulkan ke Guru: " + materi.guruName)
                        .setPositiveButton("Lihat File", (dialog, which) -> openFile(v.getContext(), materi))
                        .setNegativeButton("Tutup", null)
                        .show();
            } else {
                openFile(v.getContext(), materi);
            }
        });

        holder.btnDownload.setOnClickListener(v -> {
            Toast.makeText(v.getContext(), "Mendownload " + (isTugas ? "Tugas: " : "Materi: ") + materi.title, Toast.LENGTH_SHORT).show();
        });
    }

    private void openFile(Context context, Materi materi) {
        if (materi.contentUrl == null || materi.contentUrl.equals("internal://file_path")) {
            Toast.makeText(context, "File tidak tersedia atau belum diupload", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Uri uri = Uri.parse(materi.contentUrl);
            String mimeType = context.getContentResolver().getType(uri);
            
            // Backup jika sistem tidak mengenali MIME type
            if (mimeType == null) {
                if (materi.contentUrl.toLowerCase().endsWith(".pdf")) mimeType = "application/pdf";
                else if (materi.contentUrl.toLowerCase().endsWith(".doc") || materi.contentUrl.toLowerCase().endsWith(".docx")) mimeType = "application/msword";
                else if (materi.contentUrl.toLowerCase().endsWith(".jpg") || materi.contentUrl.toLowerCase().endsWith(".png")) mimeType = "image/*";
                else mimeType = "*/*";
            }

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mimeType);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            // Periksa apakah ada aplikasi yang bisa menangani intent ini
            if (intent.resolveActivity(context.getPackageManager()) != null) {
                context.startActivity(Intent.createChooser(intent, "Buka dengan..."));
            } else {
                // Jika tidak ada aplikasi pembaca, arahkan user ke Play Store atau beri saran
                new AlertDialog.Builder(context)
                        .setTitle("Aplikasi Tidak Ditemukan")
                        .setMessage("HP kamu belum punya aplikasi untuk membaca file " + materi.type + ". Silakan install Google PDF Viewer atau Office dari Play Store.")
                        .setPositiveButton("Mengerti", null)
                        .show();
            }
            
        } catch (Exception e) {
            Toast.makeText(context, "Terjadi kesalahan saat membuka file. Silakan upload ulang file tersebut.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMapel, tvGuru, tvBadgeTugas;
        ImageView ivIcon;
        View btnDownload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvMateriTitle);
            tvMapel = itemView.findViewById(R.id.tvMateriMapel);
            tvGuru = itemView.findViewById(R.id.tvMateriGuru);
            ivIcon = itemView.findViewById(R.id.ivTypeIcon);
            btnDownload = itemView.findViewById(R.id.btnDownload);
            tvBadgeTugas = itemView.findViewById(R.id.tvBadgeTugas);
        }
    }
}
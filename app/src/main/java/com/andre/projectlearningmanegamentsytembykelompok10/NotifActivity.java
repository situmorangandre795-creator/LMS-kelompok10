package com.andre.projectlearningmanegamentsytembykelompok10;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.andre.projectlearningmanegamentsytembykelompok10.database.AppDatabase;
import com.andre.projectlearningmanegamentsytembykelompok10.database.Materi;
import com.andre.projectlearningmanegamentsytembykelompok10.databinding.ActivityNotifBinding;

import java.util.List;

public class NotifActivity extends AppCompatActivity {

    private ActivityNotifBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotifBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        binding.rvNotif.setLayoutManager(new LinearLayoutManager(this));
        
        loadNotifications();
    }

    private void loadNotifications() {
        new Thread(() -> {
            List<Materi> materiList = db.appDao().getAllMateri();
            runOnUiThread(() -> {
                if (materiList.isEmpty()) {
                    Toast.makeText(this, "Tidak ada notifikasi baru", Toast.LENGTH_SHORT).show();
                } else {
                    NotifAdapter adapter = new NotifAdapter(materiList);
                    binding.rvNotif.setAdapter(adapter);
                }
            });
        }).start();
    }

    private static class NotifAdapter extends RecyclerView.Adapter<NotifAdapter.ViewHolder> {
        private final List<Materi> list;

        public NotifAdapter(List<Materi> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notif, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Materi m = list.get(position);
            holder.tvTitle.setText("Materi Baru Tersedia!");
            holder.tvDesc.setText(m.guruName + " mengunggah: " + m.title);
            holder.tvTime.setText("Baru saja");
        }

        @Override
        public int getItemCount() { return list.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDesc, tvTime;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTitle = itemView.findViewById(R.id.tvNotifTitle);
                tvDesc = itemView.findViewById(R.id.tvNotifDesc);
                tvTime = itemView.findViewById(R.id.tvNotifTime);
            }
        }
    }
}
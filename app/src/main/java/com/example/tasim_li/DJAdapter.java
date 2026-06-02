package com.example.tasim_li;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class DJAdapter extends RecyclerView.Adapter<DJAdapter.DJViewHolder> {

    private List<DJ> djList;
    private OnDJClickListener listener;

    public interface OnDJClickListener {
        void onDJClick(DJ dj);
    }

    public DJAdapter(List<DJ> djList, OnDJClickListener listener) {
        this.djList = djList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DJViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new DJViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DJViewHolder holder, int position) {
        DJ dj = djList.get(position);
        holder.tvName.setText(dj.getName());
        holder.tvGenre.setText(dj.getGenre() + " | " + dj.getLocation());
        
        holder.tvName.setTextColor(android.graphics.Color.WHITE);
        holder.tvGenre.setTextColor(android.graphics.Color.GRAY);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDJClick(dj);
        });
    }

    @Override
    public int getItemCount() {
        return djList.size();
    }

    public void updateList(List<DJ> newList) {
        this.djList = newList;
        notifyDataSetChanged();
    }

    public static class DJViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvGenre;

        public DJViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(android.R.id.text1);
            tvGenre = itemView.findViewById(android.R.id.text2);
        }
    }
}

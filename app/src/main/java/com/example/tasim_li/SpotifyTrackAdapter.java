package com.example.tasim_li;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class SpotifyTrackAdapter extends RecyclerView.Adapter<SpotifyTrackAdapter.TrackViewHolder> {

    private ArrayList<String> tracks;
    private OnTrackClickListener listener;

    // ממשק (Interface) שיאפשר לנו להאזין ללחיצות על שיר מתוך המסך הראשי
    public interface OnTrackClickListener {
        void onTrackClick(String trackName);
    }

    public SpotifyTrackAdapter(ArrayList<String> tracks, OnTrackClickListener listener) {
        this.tracks = tracks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TrackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // משתמשים בעיצוב שורה פשוט ומובנה של אנדרואיד כדי לשמור על יציבות
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new TrackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TrackViewHolder holder, int position) {
        String trackInfo = tracks.get(position);
        holder.tvTrackInfo.setText(trackInfo);
        holder.tvTrackInfo.setTextColor(android.graphics.Color.WHITE); // טקסט לבן שיתאים לרקע הכהה שלנו

        // האזנה ללחיצה על השורה
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTrackClick(trackInfo);
            }
        });
    }

    @Override
    public int getItemCount() {
        return tracks.size();
    }

    public static class TrackViewHolder extends RecyclerView.ViewHolder {
        TextView tvTrackInfo;

        public TrackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTrackInfo = itemView.findViewById(android.R.id.text1);
        }
    }
}
package com.example.tasim_li;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class DjRequestAdapter extends RecyclerView.Adapter<DjRequestAdapter.DjViewHolder> {

    private ArrayList<String> requests;
    private ArrayList<Boolean> checkedStates;

    public DjRequestAdapter(ArrayList<String> requests) {
        this.requests = requests;
        initStates();
    }

    private void initStates() {
        this.checkedStates = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            checkedStates.add(false);
        }
    }

    public void updateList(ArrayList<String> newList) {
        this.requests = new ArrayList<>(newList);
        initStates();
        notifyDataSetChanged();
    }

    public void selectAll(boolean isSelected) {
        for (int i = 0; i < checkedStates.size(); i++) {
            checkedStates.set(i, isSelected);
        }
        notifyDataSetChanged();
    }

    public ArrayList<String> getSelectedRequests() {
        ArrayList<String> selected = new ArrayList<>();
        for (int i = 0; i < requests.size(); i++) {
            if (checkedStates.get(i)) {
                selected.add(requests.get(i));
            }
        }
        return selected;
    }

    @NonNull
    @Override
    public DjViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dj_request, parent, false);
        return new DjViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DjViewHolder holder, int position) {
        String requestText = requests.get(position);
        holder.tvRequestInfo.setText(requestText);

        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(checkedStates.get(position));

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            checkedStates.set(position, isChecked);
        });

        holder.itemView.setOnClickListener(v -> holder.checkBox.toggle());
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public static class DjViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequestInfo;
        CheckBox checkBox;

        public DjViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestInfo = itemView.findViewById(R.id.tv_request_text);
            checkBox = itemView.findViewById(R.id.cb_request_select);
        }
    }
}

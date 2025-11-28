package com.example.mathquiz.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mathquiz.R;
import java.util.List;

/**
 * Adapter for level selection RecyclerView
 */
public class LevelAdapter extends RecyclerView.Adapter<LevelAdapter.LevelViewHolder> {
    private final List<MainHomeActivity.LevelItem> levels;
    private final OnLevelClickListener listener;
    private String selectedDifficulty = "";
    
    public LevelAdapter(List<MainHomeActivity.LevelItem> levels, OnLevelClickListener listener) {
        this.levels = levels;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public LevelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_level, parent, false);
        return new LevelViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull LevelViewHolder holder, int position) {
        MainHomeActivity.LevelItem level = levels.get(position);
        holder.bind(level);
    }
    
    @Override
    public int getItemCount() {
        return levels.size();
    }
    
    public void setSelectedDifficulty(String difficulty) {
        this.selectedDifficulty = difficulty;
        notifyDataSetChanged();
    }
    
    class LevelViewHolder extends RecyclerView.ViewHolder {
        private final CardView cardView;
        private final ImageView ivIcon;
        private final TextView tvTitle;
        private final TextView tvDescription;
        
        public LevelViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (CardView) itemView;
            ivIcon = itemView.findViewById(R.id.ivLevelIcon);
            tvTitle = itemView.findViewById(R.id.tvLevelTitle);
            tvDescription = itemView.findViewById(R.id.tvLevelDescription);
        }
        
        public void bind(MainHomeActivity.LevelItem level) {
            tvTitle.setText(level.getTitle());
            tvDescription.setText(level.getDescription());
            ivIcon.setImageResource(level.getIconRes());
            
            // Highlight selected level
            if (level.getId().equals(selectedDifficulty)) {
                cardView.setCardBackgroundColor(itemView.getContext().getColor(R.color.purple_200));
            } else {
                cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.white));
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLevelClick(level.getId());
                }
            });
        }
    }
    
    public interface OnLevelClickListener {
        void onLevelClick(String difficulty);
    }
}

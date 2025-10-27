package com.example.financialgoalsimulator;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class GoalsAdapter extends RecyclerView.Adapter<GoalsAdapter.GoalViewHolder> {

    private List<Goal> goals;
    private OnGoalClickListener listener;

    public GoalsAdapter(List<Goal> goals, OnGoalClickListener listener) {
        this.goals = goals;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GoalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_goal, parent, false);
        return new GoalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GoalViewHolder holder, int position) {
        Goal g = goals.get(position);
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

        holder.tvTitle.setText(g.getName() + " • " + nf.format(g.getGoalCost()));
        holder.tvSub.setText("Target: " + nf.format(g.getDownPaymentTarget()) + " | Monthly: " + nf.format(g.getMonthlyTarget()));

        // Calculate and set progress
        double progress = 0;
        if (g.getDownPaymentTarget() > 0) {
            progress = (g.getCurrentSaved() / g.getDownPaymentTarget()) * 100;
            progress = Math.min(100, Math.max(0, progress));
        }
        
        if (holder.progressGoal != null) {
            holder.progressGoal.setProgress((int) progress);
        }
        
        if (holder.tvProgress != null) {
            holder.tvProgress.setText(String.format("%.0f%%", progress));
        }

        // Show status indicator if goal is completed
        if (holder.ivStatus != null) {
            if ("COMPLETED".equals(g.getStatus()) || progress >= 100) {
                holder.ivStatus.setVisibility(android.view.View.VISIBLE);
            } else {
                holder.ivStatus.setVisibility(android.view.View.GONE);
            }
        }

        holder.itemView.setOnClickListener(v -> listener.onGoalClick(g));
    }

    @Override
    public int getItemCount() {
        return goals.size();
    }

    public void setGoals(List<Goal> goals) {
        this.goals = goals;
        notifyDataSetChanged();
    }

    static class GoalViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSub, tvProgress;
        android.widget.ImageView ivStatus;
        com.google.android.material.progressindicator.LinearProgressIndicator progressGoal;

        public GoalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSub = itemView.findViewById(R.id.tvSub);
            tvProgress = itemView.findViewById(R.id.tvProgress);
            ivStatus = itemView.findViewById(R.id.ivStatus);
            progressGoal = itemView.findViewById(R.id.progressGoal);
        }
    }

    public interface OnGoalClickListener {
        void onGoalClick(Goal goal);
    }
}

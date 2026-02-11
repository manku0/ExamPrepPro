package com.maya.exampreppro;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class SetAdapter extends RecyclerView.Adapter<SetAdapter.SetViewHolder> {

    private List<String> setList;
    private Map<String, Integer> setQuestionCounts;
    private Context context;
    private String category;
    private String examName;
    private set activity;

    public SetAdapter(List<String> setList, Map<String, Integer> setQuestionCounts, Context context, String category, String examName, set activity) {
        this.setList = setList;
        this.setQuestionCounts = setQuestionCounts;
        this.context = context;
        this.category = category;
        this.examName = examName;
        this.activity = activity;
    }

    @NonNull
    @Override
    public SetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_set, parent, false);
        return new SetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SetViewHolder holder, int position) {
        String setId = setList.get(position);
        holder.tvSetName.setText(setId);
        
        Integer count = setQuestionCounts.get(setId);
        if (count != null) {
            holder.tvQuestionCount.setText(count + " Questions");
        } else {
            holder.tvQuestionCount.setText("0 Questions");
        }

        holder.itemView.setOnClickListener(v -> {
            activity.showInterstitialAd(() -> {
                Intent intent = new Intent(context, TestActivity.class);
                intent.putExtra("CATEGORY", category);
                intent.putExtra("EXAM_NAME", examName);
                intent.putExtra("SET_ID", setId);
                context.startActivity(intent);
            });
        });
    }

    @Override
    public int getItemCount() {
        return setList.size();
    }

    public static class SetViewHolder extends RecyclerView.ViewHolder {
        TextView tvSetName, tvQuestionCount;

        public SetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSetName = itemView.findViewById(R.id.tvSetName);
            tvQuestionCount = itemView.findViewById(R.id.tvQuestionCount);
        }
    }
}

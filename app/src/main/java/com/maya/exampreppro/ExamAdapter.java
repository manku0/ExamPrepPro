package com.maya.exampreppro;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ExamAdapter extends RecyclerView.Adapter<ExamAdapter.ExamViewHolder> {

    private List<ExamInfo> examInfoList;
    private List<ExamInfo> examInfoListFull;
    private Context context;
    private String category;
    private int lastPosition = -1;

    public ExamAdapter(List<ExamInfo> examInfoList, Context context, String category) {
        this.examInfoList = examInfoList;
        this.examInfoListFull = new ArrayList<>(examInfoList);
        this.context = context;
        this.category = category;
    }

    @NonNull
    @Override
    public ExamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exam_info, parent, false);
        return new ExamViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExamViewHolder holder, int position) {
        ExamInfo exam = examInfoList.get(position);
        holder.tvExamName.setText(exam.getName());
        holder.tvExamDetail.setText(exam.getDetail());
        holder.tvTotalQuestions.setText(exam.getTotalQuestions());
        holder.tvCutoff.setText(exam.getLastCutoff());

        setAnimation(holder.itemView, position);

        holder.btnTakeTest.setOnClickListener(v -> {
            Intent intent = new Intent(context, set.class);
            intent.putExtra("CATEGORY", category);
            intent.putExtra("EXAM_NAME", exam.getName());
            context.startActivity(intent);
        });
    }

    private void setAnimation(View viewToAnimate, int position) {
        if (position > lastPosition) {
            Animation animation = AnimationUtils.loadAnimation(context, android.R.anim.slide_in_left);
            animation.setDuration(500);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }

    @Override
    public int getItemCount() {
        return examInfoList.size();
    }

    public void updateList(List<ExamInfo> newList) {
        examInfoList = newList;
        examInfoListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<ExamInfo> filteredList = new ArrayList<>();
        for (ExamInfo item : examInfoListFull) {
            if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        examInfoList = filteredList;
        notifyDataSetChanged();
    }

    public static class ExamViewHolder extends RecyclerView.ViewHolder {
        TextView tvExamName, tvExamDetail, tvTotalQuestions, tvCutoff;
        Button btnTakeTest;

        public ExamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExamName = itemView.findViewById(R.id.tvExamName);
            tvExamDetail = itemView.findViewById(R.id.tvExamDetail);
            tvTotalQuestions = itemView.findViewById(R.id.tvTotalQuestions);
            tvCutoff = itemView.findViewById(R.id.tvCutoff);
            btnTakeTest = itemView.findViewById(R.id.btnTakeTest);
        }
    }
}

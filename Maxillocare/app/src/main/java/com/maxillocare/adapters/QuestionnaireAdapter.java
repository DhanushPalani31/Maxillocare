package com.maxillocare.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.maxillocare.R;
import com.maxillocare.models.Questionnaire;

import java.util.List;

public class QuestionnaireAdapter extends RecyclerView.Adapter<QuestionnaireAdapter.QuestionnaireViewHolder> {

    private List<Questionnaire> questionnaireList;
    private OnQuestionnaireClickListener listener;

    public interface OnQuestionnaireClickListener {
        void onQuestionnaireClick(Questionnaire questionnaire);
    }

    public QuestionnaireAdapter(List<Questionnaire> questionnaireList,
                                OnQuestionnaireClickListener listener) {
        this.questionnaireList = questionnaireList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public QuestionnaireViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_questionnaire, parent, false);
        return new QuestionnaireViewHolder(view);
    }



    @Override
    public void onBindViewHolder(@NonNull QuestionnaireViewHolder holder, int position) {
        Questionnaire questionnaire = questionnaireList.get(position);
        holder.bind(questionnaire, listener);
    }

    @Override
    public int getItemCount() {
        return questionnaireList.size();
    }

    static class QuestionnaireViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvType, tvQuestionCount;

        QuestionnaireViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvType = itemView.findViewById(R.id.tv_type);
            tvQuestionCount = itemView.findViewById(R.id.tv_question_count);
        }

        void bind(Questionnaire questionnaire, OnQuestionnaireClickListener listener) {
            tvTitle.setText(questionnaire.getTitle());
            tvType.setText(questionnaire.getType().replace("_", " ").toUpperCase());
            tvQuestionCount.setText(questionnaire.getQuestions().size() + " questions");

            itemView.setOnClickListener(v -> listener.onQuestionnaireClick(questionnaire));
        }
    }
}
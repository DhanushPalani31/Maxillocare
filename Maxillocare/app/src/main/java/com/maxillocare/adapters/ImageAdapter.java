package com.maxillocare.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.maxillocare.R;
import com.maxillocare.activities.FullScreenImageActivity;
import com.maxillocare.models.HealingImage;

import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ImageViewHolder> {

    private List<HealingImage> imageList;
    private OnImageClickListener listener;

    public interface OnImageClickListener {
        void onDetailClick(HealingImage image);
        void onGenerateAIClick(HealingImage image);
    }

    public ImageAdapter(List<HealingImage> imageList, OnImageClickListener listener) {
        this.imageList = imageList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_healing_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        HealingImage image = imageList.get(position);
        holder.bind(image, listener);
    }

    @Override
    public int getItemCount() {
        return imageList.size();
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {

        TextView tvUploadDate, tvHealingPercentage, tvRemarks;
        Button btnGenerateAI;


        ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUploadDate = itemView.findViewById(R.id.tv_upload_date);
            tvHealingPercentage = itemView.findViewById(R.id.tv_healing_percentage);
            tvRemarks = itemView.findViewById(R.id.tv_remarks);
            btnGenerateAI = itemView.findViewById(R.id.btn_generate_ai);
        }


        void bind(HealingImage image, OnImageClickListener listener) {

            tvUploadDate.setText(image.getUploadDate());

            if (image.isAnalyzed() && image.getHealingPercentage() != null) {
                tvHealingPercentage.setText(String.format("%.1f%%", image.getHealingPercentage()));
                tvRemarks.setText(image.getAiRemarks());
            } else {
                tvHealingPercentage.setText("Not analyzed");
                tvRemarks.setText("");
            }

            itemView.setOnClickListener(v -> {
                Context context = v.getContext();
                Intent intent = new Intent(context, FullScreenImageActivity.class);
                intent.putExtra("image_url", image.getImagePath());
                context.startActivity(intent);
            });


            if (image.isAnalyzed()) {
                btnGenerateAI.setVisibility(View.GONE);
            } else {
                btnGenerateAI.setVisibility(View.VISIBLE);
            }

            tvRemarks.setOnLongClickListener(v -> {
                listener.onDetailClick(image);
                return true;
            });

            btnGenerateAI.setOnClickListener(v -> {
                listener.onGenerateAIClick(image);
            });
        }
    }
}

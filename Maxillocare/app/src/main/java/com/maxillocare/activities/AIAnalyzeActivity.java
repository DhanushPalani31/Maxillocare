package com.maxillocare.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.maxillocare.R;
import com.maxillocare.models.AIAnalysisResult;
import com.maxillocare.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AIAnalyzeActivity extends AppCompatActivity {

    private int imageId;
    private String imageUrl;

    private ImageView ivPreview;
    private ProgressBar progressBar;
    private TextView tvResults;
    private TextView tvLoading;
    private ScrollView resultContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_analyze);

        imageId = getIntent().getIntExtra("image_id", -1);
        imageUrl = getIntent().getStringExtra("image_url");

        if (imageId == -1 || imageUrl == null) {
            Toast.makeText(this, "Invalid image data", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadImagePreview();
        analyzeImage();
    }

    private void initViews() {
        ivPreview = findViewById(R.id.iv_preview_ai);
        progressBar = findViewById(R.id.progress_ai);
        tvLoading = findViewById(R.id.tv_loading_text);
        resultContainer = findViewById(R.id.result_container);
        tvResults = findViewById(R.id.tv_ai_results);

        // Show loader
        progressBar.setVisibility(View.VISIBLE);
        tvLoading.setVisibility(View.VISIBLE);
        resultContainer.setVisibility(View.GONE);
    }


    private void loadImagePreview() {
        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(ivPreview);
    }

    private void analyzeImage() {

        // Start API call
        RetrofitClient.getApiService().analyzeImage(imageId)
                .enqueue(new Callback<AIAnalysisResult>() {
                    @Override
                    public void onResponse(Call<AIAnalysisResult> call, Response<AIAnalysisResult> response) {

                        ivPreview.postDelayed(() -> {

                            progressBar.setVisibility(View.GONE);
                            tvLoading.setVisibility(View.GONE);
                            resultContainer.setVisibility(View.VISIBLE);

                            if (response.isSuccessful() && response.body() != null) {
                                showAIResult(response.body());
                            } else {
                                tvResults.setText("Analysis failed");
                            }

                        }, 3000); // Show loader for 3 seconds
                    }

                    @Override
                    public void onFailure(Call<AIAnalysisResult> call, Throwable t) {
                        ivPreview.postDelayed(() -> {

                            progressBar.setVisibility(View.GONE);
                            tvLoading.setVisibility(View.GONE);
                            resultContainer.setVisibility(View.VISIBLE);
                            tvResults.setText("Error: " + t.getMessage());

                        }, 3000);
                    }
                });
    }


    private void showAIResult(AIAnalysisResult result) {

        String text =
                "AI Analysis Result\n\n" +
                        "Remarks: " + result.getAiRemarks() + "\n\n" +
                        "Fracture Type: " + result.getFractureClassification() + "\n\n" +
                        "Recommended Actions:\n" + result.getRecommendedActions() + "\n";

        tvResults.setText(text);
    }
}

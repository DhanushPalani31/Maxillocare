package com.maxillocare.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.maxillocare.R;
import com.maxillocare.adapters.ImageAdapter;
import com.maxillocare.models.HealingImage;
import com.maxillocare.models.Patient;
import com.maxillocare.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class PatientDetailActivity extends AppCompatActivity
        implements ImageAdapter.OnImageClickListener {

    private TextView tvPatientName, tvCaseType, tvSurgeryDate, tvHealingPercentage, tvMedicalHistory;
    private RecyclerView rvImages;
    private ProgressBar progressBar;

    private ImageAdapter imageAdapter;
    private List<HealingImage> imageList = new ArrayList<>();
    private int patientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_detail);

        patientId = getIntent().getIntExtra("patient_id", -1);

        if (patientId == -1) {
            Toast.makeText(this, "Invalid patient ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        loadPatientData();
        loadPatientImages();
    }

    private void initViews() {
        tvPatientName = findViewById(R.id.tv_patient_name);
        tvCaseType = findViewById(R.id.tv_case_type);
        tvSurgeryDate = findViewById(R.id.tv_surgery_date);
        tvHealingPercentage = findViewById(R.id.tv_healing_percentage);
        tvMedicalHistory = findViewById(R.id.tv_medical_history);

        rvImages = findViewById(R.id.rv_images);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        rvImages.setLayoutManager(new LinearLayoutManager(this));
        imageAdapter = new ImageAdapter(imageList, this);
        rvImages.setAdapter(imageAdapter);
    }

    private void loadPatientData() {
        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().getPatient(patientId)
                .enqueue(new Callback<Patient>() {
                    @Override
                    public void onResponse(Call<Patient> call, Response<Patient> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            updateUI(response.body());
                        } else {
                            Toast.makeText(PatientDetailActivity.this,
                                    "Failed to load patient data", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Patient> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(PatientDetailActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateUI(Patient patient) {
        tvPatientName.setText("Patient ID: " + patient.getId());
        tvCaseType.setText(patient.getCaseType() != null ? patient.getCaseType() : "Not specified");
        tvSurgeryDate.setText(patient.getSurgeryDate() != null ? patient.getSurgeryDate() : "Not set");
        tvHealingPercentage.setText(String.format("%.1f%%", patient.getCurrentHealingPercentage()));
        tvMedicalHistory.setText(patient.getMedicalHistory() != null ?
                patient.getMedicalHistory() : "No medical history recorded");
    }

    private void loadPatientImages() {
        RetrofitClient.getApiService().getPatientImages(patientId)
                .enqueue(new Callback<List<HealingImage>>() {
                    @Override
                    public void onResponse(Call<List<HealingImage>> call,
                                           Response<List<HealingImage>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            imageList.clear();
                            imageList.addAll(response.body());
                            imageAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(PatientDetailActivity.this,
                                    "Failed to load images", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<HealingImage>> call, Throwable t) {
                        Toast.makeText(PatientDetailActivity.this,
                                "Failed to load images", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDetailClick(HealingImage image) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        TextView tv = new TextView(this);
        tv.setPadding(40, 40, 40, 40);
        tv.setTextSize(16);
        tv.setTextIsSelectable(true);
        tv.setText(
                "Image ID: " + image.getId() + "\n" +
                        "Uploaded: " + image.getUploadDate() + "\n" +
                        "Image URL: " + image.getImagePath()
        );

        builder.setView(tv);
        builder.setPositiveButton("Close", null);
        builder.show();
    }

    @Override
    public void onGenerateAIClick(HealingImage image) {
        Intent intent = new Intent(this, AIAnalyzeActivity.class);
        intent.putExtra("image_id", image.getId());
        intent.putExtra("image_url", image.getImagePath());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPatientData();
        loadPatientImages();
    }

}

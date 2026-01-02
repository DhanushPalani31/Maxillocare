package com.maxillocare.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.maxillocare.R;
import com.maxillocare.models.AIAnalysisResult;
import com.maxillocare.models.HealingImage;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.Constants;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class ImageUploadActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private Button btnSelectImage, btnUpload;
    private TextView tvAnalysisResult, tvRemarks;
    private ProgressBar progressBar;
    private LinearLayout llAnalysisResult;
    private TextView tvFractureClassification, tvRecommendedActions;


    private int patientId;
    private Uri selectedImageUri;
    private File imageFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_upload);

        patientId = getIntent().getIntExtra("patient_id", -1);

        if (patientId == -1) {
            Toast.makeText(this, "Error: Patient ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
        checkPermissions();
    }

    private void initViews() {
        ivPreview = findViewById(R.id.iv_preview);
        btnSelectImage = findViewById(R.id.btn_select_image);
        btnUpload = findViewById(R.id.btn_upload);
        tvAnalysisResult = findViewById(R.id.tv_analysis_result);
        //tvHealingPercentage = findViewById(R.id.tv_healing_percentage);
        tvRemarks = findViewById(R.id.tv_remarks);
        progressBar = findViewById(R.id.progress_bar);
        llAnalysisResult = findViewById(R.id.ll_analysis_result);

        btnUpload.setEnabled(false);
        llAnalysisResult.setVisibility(View.GONE);
        tvFractureClassification = findViewById(R.id.tv_fracture_classification);
        tvRecommendedActions = findViewById(R.id.tv_recommended_actions);

    }

    private void setupListeners() {
        btnSelectImage.setOnClickListener(v -> showImagePickerDialog());
        btnUpload.setOnClickListener(v -> uploadImage());
    }

    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_EXTERNAL_STORAGE},
                    Constants.REQUEST_PERMISSION_CAMERA);
        }
    }

    private void showImagePickerDialog() {
        String[] options = {"Take Photo", "Choose from Gallery"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Image");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                openCamera();
            } else {
                openGallery();
            }
        });
        builder.show();
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, Constants.REQUEST_IMAGE_CAPTURE);
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, Constants.REQUEST_IMAGE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == Constants.REQUEST_IMAGE_CAPTURE) {
                Bundle extras = data.getExtras();
                Bitmap imageBitmap = (Bitmap) extras.get("data");
                ivPreview.setImageBitmap(imageBitmap);
                imageFile = saveBitmapToFile(imageBitmap);
                btnUpload.setEnabled(true);

            } else if (requestCode == Constants.REQUEST_IMAGE_PICK) {
                selectedImageUri = data.getData();
                ivPreview.setImageURI(selectedImageUri);
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                    imageFile = saveBitmapToFile(bitmap);
                    btnUpload.setEnabled(true);
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private File saveBitmapToFile(Bitmap bitmap) {
        File file = new File(getCacheDir(), "temp_image_" + System.currentTimeMillis() + ".jpg");
        try {
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
            fos.flush();
            fos.close();
            return file;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void uploadImage() {
        if (imageFile == null) {
            Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), imageFile);
        MultipartBody.Part body = MultipartBody.Part.createFormData("file", imageFile.getName(), requestFile);
        RequestBody patientIdBody = RequestBody.create(MediaType.parse("text/plain"), String.valueOf(patientId));

        RetrofitClient.getApiService().uploadImage(body, patientIdBody)
                .enqueue(new Callback<HealingImage>() {
                    @Override
                    public void onResponse(Call<HealingImage> call, Response<HealingImage> response) {
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            Toast.makeText(ImageUploadActivity.this,
                                    "Image uploaded successfully!",
                                    Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(ImageUploadActivity.this,
                                    "Upload failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<HealingImage> call, Throwable t) {
                        setLoading(false);
                        Toast.makeText(ImageUploadActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void analyzeImage(int imageId) {
        tvAnalysisResult.setText("Analyzing image...");
        llAnalysisResult.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().analyzeImage(imageId).enqueue(new Callback<AIAnalysisResult>() {
            @Override
            public void onResponse(Call<AIAnalysisResult> call, Response<AIAnalysisResult> response) {
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    AIAnalysisResult result = response.body();
                    displayAnalysisResult(result);
                } else {
                    tvAnalysisResult.setText("Analysis failed");
                }
            }

            @Override
            public void onFailure(Call<AIAnalysisResult> call, Throwable t) {
                setLoading(false);
                tvAnalysisResult.setText("Analysis error: " + t.getMessage());
            }
        });
    }

    private void displayAnalysisResult(AIAnalysisResult result) {
        tvAnalysisResult.setText("Analysis Complete!");
        //tvHealingPercentage.setText(String.format("Healing: %.1f%%", result.getHealingPercentage()));
        tvRemarks.setText(result.getAiRemarks());

        tvFractureClassification.setText("Fracture Type: " + result.getFractureClassification());
        tvRecommendedActions.setText("Recommended: " + result.getRecommendedActions());
    }

        private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSelectImage.setEnabled(!loading);
        btnUpload.setEnabled(!loading && imageFile != null);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == Constants.REQUEST_PERMISSION_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
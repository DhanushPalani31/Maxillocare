package com.maxillocare.models;

import com.google.gson.annotations.SerializedName;
import com.maxillocare.utils.Constants;

public class HealingImage {
    private int id;
    @SerializedName("patient_id")
    private int patientId;
    @SerializedName("image_path")
    private String imagePath;
    @SerializedName("upload_date")
    private String uploadDate;
    @SerializedName("healing_percentage")
    private Float healingPercentage;
    @SerializedName("ai_remarks")
    private String aiRemarks;
    private boolean analyzed;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public String getImagePath() {
        return Constants.BASE_URL + imagePath;
    }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getUploadDate() { return uploadDate; }
    public void setUploadDate(String uploadDate) { this.uploadDate = uploadDate; }

    public Float getHealingPercentage() { return healingPercentage; }
    public void setHealingPercentage(Float healingPercentage) {
        this.healingPercentage = healingPercentage;
    }

    public String getAiRemarks() { return aiRemarks; }
    public void setAiRemarks(String aiRemarks) { this.aiRemarks = aiRemarks; }

    public boolean isAnalyzed() { return analyzed; }
    public void setAnalyzed(boolean analyzed) { this.analyzed = analyzed; }
}

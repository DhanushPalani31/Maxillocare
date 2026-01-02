package com.maxillocare.models;

import com.google.gson.annotations.SerializedName;

public class AIAnalysisResult {

    @SerializedName("image_id")
    private int imageId;

    //@SerializedName("healing_percentage")
    //private float healingPercentage;

    @SerializedName("ai_remarks")
    private String aiRemarks;

    @SerializedName("fracture_classification")
    private String fractureClassification;

    @SerializedName("recommended_actions")
    private String recommendedActions;

    @SerializedName("analyzed_at")
    private String analyzedAt;


    // ====== GETTERS ======
    public int getImageId() {
        return imageId;
    }

    //public float getHealingPercentage() {
        //return healingPercentage;
    //}

    public String getAiRemarks() {
        return aiRemarks != null ? aiRemarks : "";
    }

    public String getFractureClassification() {
        return fractureClassification != null ? fractureClassification : "";
    }

    public String getRecommendedActions() {
        return recommendedActions != null ? recommendedActions : "";
    }

    public String getAnalyzedAt() {
        return analyzedAt;
    }

    // ====== SETTERS (optional but safe) ======
    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

//    public void setHealingPercentage(float healingPercentage) {
//        this.healingPercentage = healingPercentage;
//    }

    public void setAiRemarks(String aiRemarks) {
        this.aiRemarks = aiRemarks;
    }

    public void setFractureClassification(String fractureClassification) {
        this.fractureClassification = fractureClassification;
    }

    public void setRecommendedActions(String recommendedActions) {
        this.recommendedActions = recommendedActions;
    }

    public void setAnalyzedAt(String analyzedAt) {
        this.analyzedAt = analyzedAt;
    }
}

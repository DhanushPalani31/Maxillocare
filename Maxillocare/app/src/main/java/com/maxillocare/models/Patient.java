package com.maxillocare.models;

import com.google.gson.annotations.SerializedName;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class Patient {
    private int id;
    @SerializedName("user_id")
    private int userId;
    @SerializedName("case_type")
    private String caseType;
    @SerializedName("surgery_date")
    private String surgeryDate;
    @SerializedName("medical_history")
    private String medicalHistory;
    @SerializedName("doctor_id")
    private int doctorId;
    @SerializedName("current_healing_percentage")
    private float currentHealingPercentage;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCaseType() { return caseType; }
    public void setCaseType(String caseType) { this.caseType = caseType; }

    public String getSurgeryDate() { return surgeryDate; }
    public void setSurgeryDate(String surgeryDate) { this.surgeryDate = surgeryDate; }

    public String getMedicalHistory() { return medicalHistory; }
    public void setMedicalHistory(String medicalHistory) { this.medicalHistory = medicalHistory; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public float getCurrentHealingPercentage() { return currentHealingPercentage; }
    public void setCurrentHealingPercentage(float currentHealingPercentage) {
        this.currentHealingPercentage = currentHealingPercentage;
    }


}
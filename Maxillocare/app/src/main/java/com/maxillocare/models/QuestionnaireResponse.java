package com.maxillocare.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;
import java.util.Map;

public class QuestionnaireResponse {
    private int id;
    @SerializedName("questionnaire_id")
    private int questionnaireId;
    @SerializedName("patient_id")
    private int patientId;
    private List<Map<String, Object>> responses;
    @SerializedName("submitted_at")
    private String submittedAt;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getQuestionnaireId() { return questionnaireId; }
    public void setQuestionnaireId(int questionnaireId) { this.questionnaireId = questionnaireId; }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }

    public List<Map<String, Object>> getResponses() { return responses; }
    public void setResponses(List<Map<String, Object>> responses) { this.responses = responses; }

    public String getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(String submittedAt) { this.submittedAt = submittedAt; }
}

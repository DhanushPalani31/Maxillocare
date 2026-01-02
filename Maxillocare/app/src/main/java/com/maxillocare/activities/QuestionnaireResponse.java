package com.maxillocare.activities;

import java.util.ArrayList;
import com.maxillocare.models.Patient;
//import com.maxillocare.models.QuestionnaireResponse;
import com.maxillocare.models.Questionnaire;

public class QuestionnaireResponse {
    private int patientId;

    public void setQuestionnaireId(int questionnaireId) {
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setResponses(ArrayList<Object> objects) {
    }
}

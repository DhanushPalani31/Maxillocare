package com.maxillocare.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.maxillocare.R;
import com.maxillocare.models.Patient;

import java.util.List;

public class PatientAdapter extends RecyclerView.Adapter<PatientAdapter.PatientViewHolder> {

    private List<Patient> patientList;
    private OnPatientClickListener listener;

    public interface OnPatientClickListener {
        void onPatientClick(Patient patient);
    }

    public PatientAdapter(List<Patient> patientList, OnPatientClickListener listener) {
        this.patientList = patientList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PatientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_patient, parent, false);
        return new PatientViewHolder(view);
    }



    @Override
    public void onBindViewHolder(@NonNull PatientViewHolder holder, int position) {
        Patient patient = patientList.get(position);
        holder.bind(patient, listener);
    }

    @Override
    public int getItemCount() {
        return patientList.size();
    }

    static class PatientViewHolder extends RecyclerView.ViewHolder {
        TextView tvPatientName, tvCaseType, tvHealingPercentage;

        PatientViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPatientName = itemView.findViewById(R.id.tv_patient_name);
            tvCaseType = itemView.findViewById(R.id.tv_case_type);
            tvHealingPercentage = itemView.findViewById(R.id.tv_healing_percentage);
        }

        void bind(Patient patient, OnPatientClickListener listener) {
            tvPatientName.setText("Patient ID: " + patient.getId());
            tvCaseType.setText(patient.getCaseType() != null ? patient.getCaseType() : "Not specified");
            tvHealingPercentage.setText(String.format("%.1f%%", patient.getCurrentHealingPercentage()));

            itemView.setOnClickListener(v -> listener.onPatientClick(patient));
        }
    }
}
package com.maxillocare.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.maxillocare.R;
import com.maxillocare.models.Appointment;

import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.AppointmentViewHolder> {

    private List<Appointment> appointmentList;
    private boolean isDoctor;
    private OnAppointmentActionListener listener;

    public interface OnAppointmentActionListener {
        void onAppointmentClick(Appointment appointment);
        void onApprove(Appointment appointment);
        void onCancel(Appointment appointment);
    }

    public AppointmentAdapter(List<Appointment> appointmentList, boolean isDoctor,
                              OnAppointmentActionListener listener) {
        this.appointmentList = appointmentList;
        this.isDoctor = isDoctor;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointmentList.get(position);
        holder.bind(appointment, isDoctor, listener);
    }

    @Override
    public int getItemCount() {
        return appointmentList.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        TextView tvAppointmentDate, tvStatus, tvNotes;
        Button btnApprove, btnCancel;

        AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAppointmentDate = itemView.findViewById(R.id.tv_appointment_date);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvNotes = itemView.findViewById(R.id.tv_notes);
            btnApprove = itemView.findViewById(R.id.btn_approve);
            btnCancel = itemView.findViewById(R.id.btn_cancel);
        }

        void bind(Appointment appointment, boolean isDoctor, OnAppointmentActionListener listener) {
            tvAppointmentDate.setText(appointment.getAppointmentDate());
            tvStatus.setText("Status: " + appointment.getStatus());
            tvNotes.setText(appointment.getNotes() != null ? appointment.getNotes() : "No notes");

            // Show action buttons only for doctors and pending appointments
            if (isDoctor && "pending".equals(appointment.getStatus())) {
                btnApprove.setVisibility(View.VISIBLE);
                btnCancel.setVisibility(View.VISIBLE);

                btnApprove.setOnClickListener(v -> listener.onApprove(appointment));
                btnCancel.setOnClickListener(v -> listener.onCancel(appointment));
            } else {
                btnApprove.setVisibility(View.GONE);
                btnCancel.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onAppointmentClick(appointment));
        }
    }
}
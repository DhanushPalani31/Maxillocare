package com.maxillocare.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.maxillocare.R;
import com.maxillocare.models.Appointment;
import com.maxillocare.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import android.widget.Toast;

public class AppointmentDetailActivity extends AppCompatActivity {

    private TextView tvAppointmentDate, tvStatus, tvNotes;
    private int appointmentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_detail);

        appointmentId = getIntent().getIntExtra("appointment_id", -1);

        initViews();
        loadAppointmentDetails();
    }

    private void initViews() {
        tvAppointmentDate = findViewById(R.id.tv_appointment_date);
        tvStatus = findViewById(R.id.tv_status);
        tvNotes = findViewById(R.id.tv_notes);
    }

    private void loadAppointmentDetails() {
        RetrofitClient.getApiService().getAppointment(appointmentId)
                .enqueue(new Callback<Appointment>() {
                    @Override
                    public void onResponse(Call<Appointment> call, Response<Appointment> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Appointment appointment = response.body();
                            tvAppointmentDate.setText(appointment.getAppointmentDate());
                            tvStatus.setText("Status: " + appointment.getStatus());
                            tvNotes.setText(appointment.getNotes() != null ?
                                    appointment.getNotes() : "No notes");
                        }
                    }

                    @Override
                    public void onFailure(Call<Appointment> call, Throwable t) {
                        Toast.makeText(AppointmentDetailActivity.this,
                                "Error loading details", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
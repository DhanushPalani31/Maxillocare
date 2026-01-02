package com.maxillocare.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.maxillocare.R;
import com.maxillocare.models.Appointment;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.Calendar;

public class CreateAppointmentActivity extends AppCompatActivity {

    private EditText etAppointmentDate, etNotes;
    private Button btnCreateAppointment;
    private ProgressBar progressBar;
    private SharedPrefsManager prefsManager;
    private String selectedDateTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_appointment);

        prefsManager = SharedPrefsManager.getInstance(this);

        initViews();
        setupDateTimePicker();
        setupCreateButton();
    }

    private void initViews() {
        etAppointmentDate = findViewById(R.id.et_appointment_date);
        etNotes = findViewById(R.id.et_notes);
        btnCreateAppointment = findViewById(R.id.btn_create_appointment);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupDateTimePicker() {
        etAppointmentDate.setFocusable(false);
        etAppointmentDate.setClickable(true);

        etAppointmentDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            // Date picker
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        // Time picker
                        TimePickerDialog timePickerDialog = new TimePickerDialog(
                                this,
                                (timeView, hourOfDay, minute) -> {
                                    selectedDateTime = String.format("%04d-%02d-%02dT%02d:%02d:00",
                                            year, month + 1, dayOfMonth, hourOfDay, minute);
                                    etAppointmentDate.setText(String.format("%02d/%02d/%04d %02d:%02d",
                                            dayOfMonth, month + 1, year, hourOfDay, minute));
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                        );
                        timePickerDialog.show();
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
            datePickerDialog.show();
        });
    }

    private void setupCreateButton() {
        btnCreateAppointment.setOnClickListener(v -> createAppointment());
    }

    private void createAppointment() {
        String notes = etNotes.getText().toString().trim();

        if (selectedDateTime.isEmpty()) {
            Toast.makeText(this, "Please select appointment date and time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int patientId = prefsManager.getPatientId();
        if (patientId == -1) {
            Toast.makeText(this, "Patient profile not found", Toast.LENGTH_SHORT).show();
            return;
        }

        // For simplicity, using a default doctor ID (1)
        // In production, patient should select doctor
        int doctorId = 1;

        Appointment appointment = new Appointment();
        appointment.setPatientId(patientId);
        appointment.setDoctorId(doctorId);
        appointment.setAppointmentDate(selectedDateTime);
        appointment.setNotes(notes);

        progressBar.setVisibility(android.view.View.VISIBLE);
        btnCreateAppointment.setEnabled(false);

        RetrofitClient.getApiService().createAppointment(appointment)
                .enqueue(new Callback<Appointment>() {
                    @Override
                    public void onResponse(Call<Appointment> call, Response<Appointment> response) {
                        progressBar.setVisibility(android.view.View.GONE);
                        btnCreateAppointment.setEnabled(true);

                        if (response.isSuccessful()) {
                            Toast.makeText(CreateAppointmentActivity.this,
                                    "Appointment created successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(CreateAppointmentActivity.this,
                                    "Failed to create appointment", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Appointment> call, Throwable t) {
                        progressBar.setVisibility(android.view.View.GONE);
                        btnCreateAppointment.setEnabled(true);
                        Toast.makeText(CreateAppointmentActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}

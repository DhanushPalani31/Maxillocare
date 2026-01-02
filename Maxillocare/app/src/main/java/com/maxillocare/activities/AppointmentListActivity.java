package com.maxillocare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.maxillocare.R;
import com.maxillocare.adapters.AppointmentAdapter;
import com.maxillocare.models.Appointment;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AppointmentListActivity extends AppCompatActivity {

    private RecyclerView rvAppointments;
    private ProgressBar progressBar;
    private FloatingActionButton fabNewAppointment;
    private AppointmentAdapter appointmentAdapter;
    private List<Appointment> appointmentList = new ArrayList<>();
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment_list);

        prefsManager = SharedPrefsManager.getInstance(this);

        initViews();
        setupRecyclerView();
        loadAppointments();
    }

    private void initViews() {
        rvAppointments = findViewById(R.id.rv_appointments);
        progressBar = findViewById(R.id.progress_bar);
        fabNewAppointment = findViewById(R.id.fab_new_appointment);

        if (prefsManager.isDoctor()) {
            fabNewAppointment.setVisibility(View.GONE);
        } else {
            fabNewAppointment.setVisibility(View.VISIBLE);
            fabNewAppointment.setOnClickListener(v -> {
                Intent intent = new Intent(this, CreateAppointmentActivity.class);
                startActivity(intent);
            });
        }
    }

    private void setupRecyclerView() {
        rvAppointments.setLayoutManager(new LinearLayoutManager(this));
        appointmentAdapter = new AppointmentAdapter(
                appointmentList,
                prefsManager.isDoctor(),
                new AppointmentAdapter.OnAppointmentActionListener() {
                    @Override
                    public void onAppointmentClick(Appointment appointment) {
                        Intent intent = new Intent(AppointmentListActivity.this,
                                AppointmentDetailActivity.class);
                        intent.putExtra("appointment_id", appointment.getId());
                        startActivity(intent);
                    }

                    @Override
                    public void onApprove(Appointment appointment) {
                        updateAppointmentStatus(appointment.getId(), "approved");
                    }

                    @Override
                    public void onCancel(Appointment appointment) {
                        updateAppointmentStatus(appointment.getId(), "cancelled");
                    }
                });

        rvAppointments.setAdapter(appointmentAdapter);
    }

    private void loadAppointments() {
        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().getAppointments().enqueue(new Callback<List<Appointment>>() {
            @Override
            public void onResponse(Call<List<Appointment>> call, Response<List<Appointment>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    appointmentList.clear();
                    appointmentList.addAll(response.body());
                    appointmentAdapter.notifyDataSetChanged();

                    if (appointmentList.isEmpty()) {
                        Toast.makeText(AppointmentListActivity.this,
                                "No appointments found", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(AppointmentListActivity.this,
                            "Failed to load appointments", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Appointment>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AppointmentListActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateAppointmentStatus(int appointmentId, String status) {
        Appointment updateData = new Appointment();
        updateData.setStatus(status);

        RetrofitClient.getApiService().updateAppointment(appointmentId, updateData)
                .enqueue(new Callback<Appointment>() {
                    @Override
                    public void onResponse(Call<Appointment> call, Response<Appointment> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AppointmentListActivity.this,
                                    "Appointment " + status, Toast.LENGTH_SHORT).show();
                            loadAppointments();
                        } else {
                            Toast.makeText(AppointmentListActivity.this,
                                    "Failed to update appointment", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Appointment> call, Throwable t) {
                        Toast.makeText(AppointmentListActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }
}

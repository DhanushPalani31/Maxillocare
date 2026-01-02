package com.maxillocare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.maxillocare.R;
import com.maxillocare.adapters.PatientAdapter;
import com.maxillocare.models.Patient;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class DoctorDashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvTotalPatients, tvTodayAppointments;
    private RecyclerView rvPatients;
    private ProgressBar progressBar;
    private CardView cvViewAllPatients, cvAppointments, cvQuestionnaires, cvMessages, cvProfile;
    private Button btnRefresh;
    private SharedPrefsManager prefsManager;
    private PatientAdapter patientAdapter;
    private List<Patient> patientList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_dashboard);

        prefsManager = SharedPrefsManager.getInstance(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Doctor Dashboard");
        }

        initViews();
        setupRecyclerView();
        loadDashboardData();
        setupClickListeners();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tv_welcome);
        tvTotalPatients = findViewById(R.id.tv_total_patients);
        tvTodayAppointments = findViewById(R.id.tv_today_appointments);
        rvPatients = findViewById(R.id.rv_patients);
        progressBar = findViewById(R.id.progress_bar);
        btnRefresh = findViewById(R.id.btn_refresh);

        cvViewAllPatients = findViewById(R.id.cv_view_all_patients);
        cvAppointments = findViewById(R.id.cv_appointments);
        cvQuestionnaires = findViewById(R.id.cv_questionnaires);
        cvMessages = findViewById(R.id.cv_messages);
        cvProfile = findViewById(R.id.cv_profile);

        tvWelcome.setText("Welcome, Dr. " + prefsManager.getUserName());
    }

    private void setupRecyclerView() {
        rvPatients.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        patientAdapter = new PatientAdapter(patientList, patient -> {
            // Navigate to patient detail
            Intent intent = new Intent(DoctorDashboardActivity.this, PatientDetailActivity.class);
            intent.putExtra("patient_id", patient.getId());
            startActivity(intent);
        });
        rvPatients.setAdapter(patientAdapter);
    }

    private void loadDashboardData() {
        progressBar.setVisibility(View.VISIBLE);
        btnRefresh.setEnabled(false);

        RetrofitClient.getApiService().getAllPatients().enqueue(new Callback<List<Patient>>() {
            @Override
            public void onResponse(Call<List<Patient>> call, Response<List<Patient>> response) {
                progressBar.setVisibility(View.GONE);
                btnRefresh.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    patientList.clear();
                    // Show only first 5 patients in the horizontal list
                    int limit = Math.min(5, response.body().size());
                    patientList.addAll(response.body().subList(0, limit));
                    patientAdapter.notifyDataSetChanged();

                    tvTotalPatients.setText(String.valueOf(response.body().size()));
                } else {
                    Toast.makeText(DoctorDashboardActivity.this,
                            "Failed to load patients", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Patient>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnRefresh.setEnabled(true);
                Toast.makeText(DoctorDashboardActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        // Load appointments count
        RetrofitClient.getApiService().getAppointments().enqueue(new Callback<List<com.maxillocare.models.Appointment>>() {
            @Override
            public void onResponse(Call<List<com.maxillocare.models.Appointment>> call,
                                   Response<List<com.maxillocare.models.Appointment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Count only pending appointments
                    int pendingCount = 0;
                    for (com.maxillocare.models.Appointment apt : response.body()) {
                        if ("pending".equals(apt.getStatus())) {
                            pendingCount++;
                        }
                    }
                    tvTodayAppointments.setText(String.valueOf(pendingCount));
                }
            }

            @Override
            public void onFailure(Call<List<com.maxillocare.models.Appointment>> call, Throwable t) {
                // Handle error silently
            }
        });
    }

    private void setupClickListeners() {
        btnRefresh.setOnClickListener(v -> loadDashboardData());

        cvViewAllPatients.setOnClickListener(v -> {
            Intent intent = new Intent(this, PatientListActivity.class);
            startActivity(intent);
        });

        cvAppointments.setOnClickListener(v -> {
            startActivity(new Intent(this, AppointmentListActivity.class));
        });

        cvQuestionnaires.setOnClickListener(v -> {
            startActivity(new Intent(this, QuestionnaireListActivity.class));
        });

        cvMessages.setOnClickListener(v -> {
            Toast.makeText(this, "Select a patient to message them", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, PatientListActivity.class));
        });

        cvProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        } else if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_refresh) {
            loadDashboardData();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    prefsManager.clearData();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }
}
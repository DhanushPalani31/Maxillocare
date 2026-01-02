package com.maxillocare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.maxillocare.R;
import com.maxillocare.models.Patient;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientDashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvHealingPercentage, tvCaseType, tvUpcomingAppointment;
    private ProgressBar pbHealing, progressBar;
    private CardView cvUploadImage, cvAppointments, cvQuestionnaires, cvMessages, cvProfile;
    private Button btnRefresh;
    private SharedPrefsManager prefsManager;
    private int patientId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        prefsManager = SharedPrefsManager.getInstance(this);

        // Set toolbar title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Patient Dashboard");
        }

        initViews();
        loadPatientProfile();
        setupClickListeners();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tv_welcome);
        //tvHealingPercentage = findViewById(R.id.tv_healing_percentage);
        tvCaseType = findViewById(R.id.tv_case_type);
        tvUpcomingAppointment = findViewById(R.id.tv_upcoming_appointment);
        //pbHealing = findViewById(R.id.pb_healing);
        progressBar = findViewById(R.id.progress_bar);
        btnRefresh = findViewById(R.id.btn_refresh);

        cvUploadImage = findViewById(R.id.cv_upload_image);
        cvAppointments = findViewById(R.id.cv_appointments);
        cvQuestionnaires = findViewById(R.id.cv_questionnaires);
        cvMessages = findViewById(R.id.cv_messages);
        cvProfile = findViewById(R.id.cv_profile);

        tvWelcome.setText("Welcome, " + prefsManager.getUserName());
    }

    private void loadPatientProfile() {
        progressBar.setVisibility(View.VISIBLE);
        btnRefresh.setEnabled(false);

        RetrofitClient.getApiService().getMyProfile().enqueue(new Callback<Patient>() {
            @Override
            public void onResponse(Call<Patient> call, Response<Patient> response) {
                progressBar.setVisibility(View.GONE);
                btnRefresh.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    Patient patient = response.body();
                    patientId = patient.getId();
                    prefsManager.savePatientId(patientId);

                    updateUI(patient);
                } else {
                    // Patient profile doesn't exist, create one
                    createPatientProfile();
                }
            }

            @Override
            public void onFailure(Call<Patient> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnRefresh.setEnabled(true);
                Toast.makeText(PatientDashboardActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createPatientProfile() {
        Patient patient = new Patient();
        patient.setUserId(prefsManager.getUserId());

        RetrofitClient.getApiService().createPatient(patient).enqueue(new Callback<Patient>() {
            @Override
            public void onResponse(Call<Patient> call, Response<Patient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Patient newPatient = response.body();
                    patientId = newPatient.getId();
                    prefsManager.savePatientId(patientId);
                    updateUI(newPatient);
                }
            }

            @Override
            public void onFailure(Call<Patient> call, Throwable t) {
                Toast.makeText(PatientDashboardActivity.this,
                        "Error creating profile: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI(Patient patient) {
        // Update healing percentage (safe - check for null views)
        float healingPercentage = patient.getCurrentHealingPercentage();

        if (tvHealingPercentage != null) {
            tvHealingPercentage.setText(String.format("%.1f%%", healingPercentage));
        }
        if (pbHealing != null) {
            pbHealing.setProgress((int) healingPercentage);
        }

        // Update case type
        String caseType = patient.getCaseType();
        if (caseType != null && !caseType.isEmpty()) {
            tvCaseType.setText("Case: " + caseType);
        } else {
            tvCaseType.setText("Case: Not specified");
            tvCaseType.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }
    }


    private void setupClickListeners() {
        btnRefresh.setOnClickListener(v -> loadPatientProfile());

        cvUploadImage.setOnClickListener(v -> {
            if (patientId != -1) {
                Intent intent = new Intent(this, ImageUploadActivity.class);
                intent.putExtra("patient_id", patientId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Loading profile...", Toast.LENGTH_SHORT).show();
            }
        });

        cvAppointments.setOnClickListener(v -> {
            startActivity(new Intent(this, AppointmentListActivity.class));
        });

        cvQuestionnaires.setOnClickListener(v -> {
            startActivity(new Intent(this, QuestionnaireListActivity.class));
        });

        cvMessages.setOnClickListener(v -> {
            if (patientId != -1) {
                Intent intent = new Intent(this, MessagesActivity.class);
                intent.putExtra("patient_id", patientId);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Loading profile...", Toast.LENGTH_SHORT).show();
            }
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
            loadPatientProfile();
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
        if (patientId != -1) {
            loadPatientProfile();
        }
    }
}

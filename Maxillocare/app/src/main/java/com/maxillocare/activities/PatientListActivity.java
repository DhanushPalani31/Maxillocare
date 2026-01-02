package com.maxillocare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.maxillocare.R;
import com.maxillocare.adapters.PatientAdapter;
import com.maxillocare.models.Patient;
import com.maxillocare.network.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class PatientListActivity extends AppCompatActivity {

    private RecyclerView rvPatients;
    private ProgressBar progressBar;
    private PatientAdapter patientAdapter;
    private List<Patient> patientList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_list);

        initViews();
        setupRecyclerView();
        loadPatients();
    }

    private void initViews() {
        rvPatients = findViewById(R.id.rv_patients);
        progressBar = findViewById(R.id.progress_bar);
    }

    private void setupRecyclerView() {
        rvPatients.setLayoutManager(new LinearLayoutManager(this));
        patientAdapter = new PatientAdapter(patientList, patient -> {
            Intent intent = new Intent(PatientListActivity.this, PatientDetailActivity.class);
            intent.putExtra("patient_id", patient.getId());
            startActivity(intent);
        });
        rvPatients.setAdapter(patientAdapter);
    }

    private void loadPatients() {
        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().getAllPatients().enqueue(new Callback<List<Patient>>() {
            @Override
            public void onResponse(Call<List<Patient>> call, Response<List<Patient>> response) {
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    patientList.clear();
                    patientList.addAll(response.body());
                    patientAdapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(PatientListActivity.this,
                            "Failed to load patients", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Patient>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PatientListActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}

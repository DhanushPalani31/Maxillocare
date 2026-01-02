package com.maxillocare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.maxillocare.R;
import com.maxillocare.adapters.QuestionnaireAdapter;
import com.maxillocare.models.Patient;
import com.maxillocare.models.Questionnaire;
import com.maxillocare.models.QuestionnaireResponse;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class QuestionnaireListActivity extends AppCompatActivity {

    private RecyclerView rvQuestionnaires;
    private ProgressBar progressBar;
    private TextView tvEmptyState, tvEmptyMessage;
    private View emptyStateView;
    private FloatingActionButton fabAdd;
    private SharedPrefsManager prefsManager;
    private QuestionnaireAdapter questionnaireAdapter;
    private List<Questionnaire> questionnaireList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire_list);

        prefsManager = SharedPrefsManager.getInstance(this);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Health Questionnaires");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupRecyclerView();
        loadQuestionnaires();
    }

    private void initViews() {
        rvQuestionnaires = findViewById(R.id.rv_questionnaires);
        progressBar = findViewById(R.id.progress_bar);
        emptyStateView = findViewById(R.id.empty_state_view);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        tvEmptyMessage = findViewById(R.id.tv_empty_message);
        fabAdd = findViewById(R.id.fab_add);

        if (prefsManager.isDoctor()) {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v -> {
                Toast.makeText(this, "Create questionnaire feature coming soon!", Toast.LENGTH_SHORT).show();
            });
        } else {
            fabAdd.setVisibility(View.GONE);
        }
    }

    private void setupRecyclerView() {
        rvQuestionnaires.setLayoutManager(new LinearLayoutManager(this));
        questionnaireAdapter = new QuestionnaireAdapter(questionnaireList, questionnaire -> {

            if (prefsManager.isDoctor()) {
                showPatientSelectDialog(questionnaire);
            } else {
                Intent intent = new Intent(QuestionnaireListActivity.this,
                        QuestionnaireResponseActivity.class);

                intent.putExtra("questionnaire_id", questionnaire.getId());
                intent.putExtra("questionnaire_title", questionnaire.getTitle());
                intent.putExtra("questionnaire_type", questionnaire.getType());

                startActivity(intent);
            }
        });
        rvQuestionnaires.setAdapter(questionnaireAdapter);
    }

    private void loadQuestionnaires() {
        progressBar.setVisibility(View.VISIBLE);
        emptyStateView.setVisibility(View.GONE);
        rvQuestionnaires.setVisibility(View.GONE);

        RetrofitClient.getApiService().getQuestionnaires()
                .enqueue(new Callback<List<Questionnaire>>() {
                    @Override
                    public void onResponse(Call<List<Questionnaire>> call,
                                           Response<List<Questionnaire>> response) {

                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            questionnaireList.clear();
                            questionnaireList.addAll(response.body());
                            questionnaireAdapter.notifyDataSetChanged();

                            if (questionnaireList.isEmpty()) {
                                showEmptyState();
                            } else {
                                rvQuestionnaires.setVisibility(View.VISIBLE);
                            }
                        } else {
                            showEmptyState();
                            Toast.makeText(QuestionnaireListActivity.this,
                                    "Failed to load questionnaires", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Questionnaire>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        showEmptyState();
                        Toast.makeText(QuestionnaireListActivity.this,
                                "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ================================
    // DOCTOR FLOW — SELECT PATIENT
    // ================================
    private void showPatientSelectDialog(Questionnaire questionnaire) {

        RetrofitClient.getApiService().getAllPatients()
                .enqueue(new Callback<List<Patient>>() {
                    @Override
                    public void onResponse(Call<List<Patient>> call, Response<List<Patient>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(QuestionnaireListActivity.this, "Failed to load patients", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        List<Patient> patients = response.body();
                        if (patients.isEmpty()) {
                            Toast.makeText(QuestionnaireListActivity.this, "No patients found", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String[] names = new String[patients.size()];
                        for (int i = 0; i < patients.size(); i++) {
                            names[i] = String.valueOf(patients.get(i).getId());
                        }

                        new AlertDialog.Builder(QuestionnaireListActivity.this)
                                .setTitle("Select Patient")
                                .setItems(names, (dialog, index) -> {

                                    Patient selected = patients.get(index);
                                    fetchPatientResponses(selected.getId(), questionnaire);
                                })
                                .show();
                    }

                    @Override
                    public void onFailure(Call<List<Patient>> call, Throwable t) {
                        Toast.makeText(QuestionnaireListActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // ================================
    // FETCH SELECTED PATIENT RESPONSES
    // ================================
    private void fetchPatientResponses(int patientId, Questionnaire questionnaire) {

        RetrofitClient.getApiService().getPatientResponses(patientId)
                .enqueue(new Callback<List<QuestionnaireResponse>>() {
                    @Override
                    public void onResponse(Call<List<QuestionnaireResponse>> call,
                                           Response<List<QuestionnaireResponse>> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(QuestionnaireListActivity.this, "Failed to fetch responses", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        List<QuestionnaireResponse> responses = response.body();

                        if (responses.isEmpty()) {
                            Toast.makeText(QuestionnaireListActivity.this, "No responses found for this patient", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        showResponseSelectDialog(patientId, questionnaire, responses);
                    }

                    @Override
                    public void onFailure(Call<List<QuestionnaireResponse>> call, Throwable t) {
                        Toast.makeText(QuestionnaireListActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // ================================
    // SELECT A RESPONSE TO VIEW
    // ================================
    private void showResponseSelectDialog(int patientId,
                                          Questionnaire questionnaire,
                                          List<QuestionnaireResponse> responses) {

        String[] listItems = new String[responses.size()];

        for (int i = 0; i < responses.size(); i++) {
            QuestionnaireResponse r = responses.get(i);
            listItems[i] = "Response #" + r.getId() + " • " + r.getSubmittedAt();
        }

        new AlertDialog.Builder(QuestionnaireListActivity.this)
                .setTitle("Select Response to View")
                .setItems(listItems, (dialog, index) -> {

                    QuestionnaireResponse selected = responses.get(index);

                    Intent intent = new Intent(QuestionnaireListActivity.this, QuestionnaireResponseActivity.class);

                    intent.putExtra("response_id", selected.getId());
                    intent.putExtra("patient_id", patientId);
                    intent.putExtra("questionnaire_id", selected.getQuestionnaireId());
                    intent.putExtra("questionnaire_title", questionnaire.getTitle());
                    intent.putExtra("questionnaire_type", questionnaire.getType());
                    intent.putExtra("view_mode", true);

                    startActivity(intent);
                })
                .show();
    }

    private void showEmptyState() {
        emptyStateView.setVisibility(View.VISIBLE);
        rvQuestionnaires.setVisibility(View.GONE);

        if (prefsManager.isDoctor()) {
            tvEmptyState.setText("📋 No Questionnaires Yet");
            tvEmptyMessage.setText("Create questionnaires to collect important health information.\n\nTap the + button to create.");
        } else {
            tvEmptyState.setText("📋 No Forms Available");
            tvEmptyMessage.setText("Your doctor hasn't created any questionnaires yet.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadQuestionnaires();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

package com.maxillocare.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.maxillocare.R;
import com.maxillocare.models.Questionnaire;
import com.maxillocare.models.QuestionnaireResponse;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.*;

public class QuestionnaireResponseActivity extends AppCompatActivity {

    private TextView tvTitle, tvDescription, tvQuestionCount;
    private LinearLayout llQuestions;
    private Button btnSubmit;
    private ProgressBar progressBar;
    private CardView cardHeader;

    private int questionnaireId;
    private String questionnaireType;

    private boolean isDoctor = false;
    private boolean isViewMode = false;

    private int responseId = -1;

    private List<Map<String, Object>> questionsList = new ArrayList<>();
    private List<Map<String, Object>> savedAnswers = new ArrayList<>();

    private SharedPrefsManager prefsManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_questionnaire_response);

        prefsManager = SharedPrefsManager.getInstance(this);
        isDoctor = prefsManager.isDoctor();

        questionnaireId = getIntent().getIntExtra("questionnaire_id", -1);
        questionnaireType = getIntent().getStringExtra("questionnaire_type");
        String title = getIntent().getStringExtra("questionnaire_title");

        isViewMode = getIntent().getBooleanExtra("view_mode", false);
        responseId = getIntent().getIntExtra("response_id", -1);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Health Questionnaire");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();

        tvTitle.setText(title != null ? title : "Questionnaire");
        updateHeader();

        if (isDoctor && isViewMode && responseId != -1) {
            loadDoctorResponse();
        } else {
            loadQuestionnaire();
        }
    }

    private void initViews() {
        tvTitle = findViewById(R.id.tv_title);
        tvDescription = findViewById(R.id.tv_description);
        tvQuestionCount = findViewById(R.id.tv_question_count);
        cardHeader = findViewById(R.id.card_header);
        llQuestions = findViewById(R.id.ll_questions);
        btnSubmit = findViewById(R.id.btn_submit);
        progressBar = findViewById(R.id.progress_bar);

        if (isDoctor && isViewMode) {
            btnSubmit.setVisibility(View.GONE);
        } else {
            btnSubmit.setVisibility(View.VISIBLE);
            btnSubmit.setOnClickListener(v -> submitResponse());
        }
    }

    private void updateHeader() {
        tvDescription.setText("Fill this health questionnaire.");
    }

    // ---------------- PATIENT LOAD ----------------
    private void loadQuestionnaire() {
        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().getQuestionnaire(questionnaireId)
                .enqueue(new Callback<Questionnaire>() {
                    @Override
                    public void onResponse(Call<Questionnaire> call, Response<Questionnaire> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            questionsList = response.body().getQuestions();

                            tvQuestionCount.setText(questionsList.size() + " Questions");

                            displayQuestions(questionsList, null);
                        } else {
                            showError("Failed to load questionnaire");
                        }
                    }

                    @Override
                    public void onFailure(Call<Questionnaire> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        showError(t.getMessage());
                    }
                });
    }

    // ---------------- DOCTOR LOAD ----------------
    private void loadDoctorResponse() {

        progressBar.setVisibility(View.VISIBLE);

        RetrofitClient.getApiService().getResponse(responseId)
                .enqueue(new Callback<QuestionnaireResponse>() {
                    @Override
                    public void onResponse(Call<QuestionnaireResponse> call, Response<QuestionnaireResponse> response) {

                        if (!response.isSuccessful() || response.body() == null) {
                            progressBar.setVisibility(View.GONE);
                            showError("Response not found");
                            return;
                        }

                        QuestionnaireResponse qr = response.body();
                        savedAnswers = qr.getResponses();
                        questionnaireId = qr.getQuestionnaireId();

                        loadQuestionnaireForViewing();
                    }

                    @Override
                    public void onFailure(Call<QuestionnaireResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        showError(t.getMessage());
                    }
                });
    }

    private void loadQuestionnaireForViewing() {

        RetrofitClient.getApiService().getQuestionnaire(questionnaireId)
                .enqueue(new Callback<Questionnaire>() {
                    @Override
                    public void onResponse(Call<Questionnaire> call, Response<Questionnaire> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {

                            questionsList = response.body().getQuestions();
                            displayQuestions(questionsList, savedAnswers);
                        }
                    }

                    @Override
                    public void onFailure(Call<Questionnaire> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        showError(t.getMessage());
                    }
                });
    }


    // ---------------- DISPLAY QUESTIONS ----------------
    private void displayQuestions(List<Map<String, Object>> questions, List<Map<String, Object>> answers) {

        llQuestions.removeAllViews();

        for (int i = 0; i < questions.size(); i++) {

            Map<String, Object> q = questions.get(i);

            int qId = safeDoubleToInt(q.get("id"));

            String qText = (String) q.get("question");
            String qType = (String) q.get("type");

            String saved = "";

            if (answers != null) {
                for (Map<String, Object> a : answers) {
                    int ansId = safeDoubleToInt(a.get("question_id"));
                    if (ansId == qId) {
                        saved = a.get("answer").toString();
                        break;
                    }
                }
            }

            CardView card = new CardView(this);
            card.setContentPadding(20, 20, 20, 20);

            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setTag("container_" + qId);   // MAIN FIX

            TextView tvQ = new TextView(this);
            tvQ.setText((i + 1) + ". " + qText);
            tvQ.setTextSize(16);

            container.addView(tvQ);

            View input = createInput(q, saved);
            input.setTag("answer_" + qId);

            container.addView(input);
            card.addView(container);

            llQuestions.addView(card);
        }

        llQuestions.setVisibility(View.VISIBLE);
    }


    // Safe Int converter
    private int safeDoubleToInt(Object obj) {
        if (obj instanceof Double) return ((Double) obj).intValue();
        if (obj instanceof Integer) return (Integer) obj;
        return 0;
    }


    // ---------------- CREATE INPUT ----------------
    private View createInput(Map<String, Object> question, String saved) {

        if (question.containsKey("options")) {

            List<String> options = (List<String>) question.get("options");

            RadioGroup group = new RadioGroup(this);

            for (String opt : options) {
                RadioButton rb = new RadioButton(this);
                rb.setText(opt);

                if (opt.equals(saved)) rb.setChecked(true);
                if (isDoctor && isViewMode) rb.setEnabled(false);

                group.addView(rb);
            }

            return group;
        }

        EditText et = new EditText(this);
        et.setText(saved);

        if (isDoctor && isViewMode) et.setEnabled(false);

        return et;
    }


    // ---------------- SUBMIT ----------------
    private void submitResponse() {

        List<Map<String, Object>> userAnswers = new ArrayList<>();

        for (Map<String, Object> q : questionsList) {

            int qId = safeDoubleToInt(q.get("id"));

            View input = llQuestions.findViewWithTag("answer_" + qId);

            if (input == null) continue;

            Map<String, Object> map = new HashMap<>();
            map.put("question_id", qId);

            if (input instanceof EditText) {
                map.put("answer", ((EditText) input).getText().toString());
            } else if (input instanceof RadioGroup) {
                RadioGroup rg = (RadioGroup) input;
                int selected = rg.getCheckedRadioButtonId();

                if (selected == -1) {
                    Toast.makeText(this, "Answer all questions", Toast.LENGTH_SHORT).show();
                    return;
                }

                RadioButton rb = findViewById(selected);
                map.put("answer", rb.getText().toString());
            }

            userAnswers.add(map);
        }

        performSubmit(userAnswers);
    }


    private void performSubmit(List<Map<String, Object>> userAnswers) {

        progressBar.setVisibility(View.VISIBLE);

        QuestionnaireResponse data = new QuestionnaireResponse();
        data.setPatientId(prefsManager.getPatientId());
        data.setQuestionnaireId(questionnaireId);
        data.setResponses(userAnswers);

        RetrofitClient.getApiService().submitResponse(questionnaireId, data)
                .enqueue(new Callback<QuestionnaireResponse>() {
                    @Override
                    public void onResponse(Call<QuestionnaireResponse> call, Response<QuestionnaireResponse> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful()) {
                            new AlertDialog.Builder(QuestionnaireResponseActivity.this)
                                    .setTitle("Success")
                                    .setMessage("Responses submitted successfully")
                                    .setPositiveButton("OK", (d, w) -> finish())
                                    .show();
                        }

                    }

                    @Override
                    public void onFailure(Call<QuestionnaireResponse> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(QuestionnaireResponseActivity.this, t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void showError(String msg) {
        new AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(msg)
                .setPositiveButton("OK", (d, w) -> finish())
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}

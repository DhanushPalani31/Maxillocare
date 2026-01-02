package com.maxillocare.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.maxillocare.R;
import com.maxillocare.adapters.MessageAdapter;
import com.maxillocare.models.Message;
import com.maxillocare.models.Patient;
import com.maxillocare.network.RetrofitClient;
import com.maxillocare.utils.SharedPrefsManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;

public class MessagesActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private Button btnSend;
    private ProgressBar progressBar;
    private TextView tvRecipient, tvEmptyState;
    private LinearLayout llEmptyState;
    private MessageAdapter messageAdapter;
    private List<Message> messageList = new ArrayList<>();
    private SharedPrefsManager prefsManager;
    private int patientId;
    private int receiverId;
    private String recipientName = "Doctor";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        prefsManager = SharedPrefsManager.getInstance(this);
        patientId = getIntent().getIntExtra("patient_id", -1);
        receiverId = getIntent().getIntExtra("receiver_id", -1);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Messages");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        initViews();
        setupRecipient();
        setupRecyclerView();
        loadMessages();
        setupSendButton();
    }

    private void initViews() {
        rvMessages = findViewById(R.id.rv_messages);
        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        progressBar = findViewById(R.id.progress_bar);
        tvRecipient = findViewById(R.id.tv_recipient);
        llEmptyState = findViewById(R.id.ll_empty_state);
        tvEmptyState = findViewById(R.id.tv_empty_state);
    }

    private void setupRecipient() {
        if (prefsManager.isPatient()) {
            // Patient messaging their doctor
            loadDoctorInfo();
            tvRecipient.setText("💬 Chatting with: Loading...");
        } else {
            // Doctor messaging a patient
            tvRecipient.setText("💬 Chatting with: Patient #" + patientId);
            receiverId = getPatientUserId();
        }
    }

    private void loadDoctorInfo() {
        // Get patient profile to find their doctor
        RetrofitClient.getApiService().getMyProfile().enqueue(new Callback<Patient>() {
            @Override
            public void onResponse(Call<Patient> call, Response<Patient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Patient patient = response.body();
                    receiverId = patient.getDoctorId();

                    if (receiverId > 0) {
                        tvRecipient.setText("💬 Chatting with: Your Doctor");
                        recipientName = "Your Doctor";
                    } else {
                        tvRecipient.setText("💬 No doctor assigned yet");
                        btnSend.setEnabled(false);
                        tvEmptyState.setText("You don't have a doctor assigned yet. Contact the clinic to get started.");
                    }
                }
            }

            @Override
            public void onFailure(Call<Patient> call, Throwable t) {
                tvRecipient.setText("💬 Error loading doctor info");
            }
        });
    }

    private int getPatientUserId() {
        // In a real app, you'd fetch this from the patient profile
        // For now, we'll use a simplified approach
        return receiverId > 0 ? receiverId : 1;
    }

    private void setupRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvMessages.setLayoutManager(layoutManager);
        messageAdapter = new MessageAdapter(messageList, prefsManager.getUserId());
        rvMessages.setAdapter(messageAdapter);
    }

    private void loadMessages() {
        if (patientId == -1) {
            showEmptyState("Invalid conversation. Please try again.");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        llEmptyState.setVisibility(View.GONE);

        RetrofitClient.getApiService().getConversation(patientId)
                .enqueue(new Callback<List<Message>>() {
                    @Override
                    public void onResponse(Call<List<Message>> call, Response<List<Message>> response) {
                        progressBar.setVisibility(View.GONE);

                        if (response.isSuccessful() && response.body() != null) {
                            messageList.clear();
                            messageList.addAll(response.body());
                            messageAdapter.notifyDataSetChanged();

                            if (messageList.isEmpty()) {
                                showEmptyState("No messages yet. Start the conversation!");
                            } else {
                                llEmptyState.setVisibility(View.GONE);
                                rvMessages.smoothScrollToPosition(messageList.size() - 1);
                            }
                        } else {
                            showEmptyState("Failed to load messages. Please try again.");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Message>> call, Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        showEmptyState("Error: " + t.getMessage());
                    }
                });
    }

    private void showEmptyState(String message) {
        llEmptyState.setVisibility(View.VISIBLE);
        tvEmptyState.setText(message);
    }

    private void setupSendButton() {
        btnSend.setOnClickListener(v -> sendMessage());

        // Enable/disable send button based on text
        etMessage.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnSend.setEnabled(s.toString().trim().length() > 0 && receiverId > 0);
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void sendMessage() {
        String messageText = etMessage.getText().toString().trim();

        if (messageText.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }

        if (receiverId <= 0 || patientId == -1) {
            Toast.makeText(this, "Cannot send message. Invalid recipient.", Toast.LENGTH_SHORT).show();
            return;
        }

        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setPatientId(patientId);
        message.setMessage(messageText);

        btnSend.setEnabled(false);
        etMessage.setEnabled(false);

        RetrofitClient.getApiService().sendMessage(message).enqueue(new Callback<Message>() {
            @Override
            public void onResponse(Call<Message> call, Response<Message> response) {
                btnSend.setEnabled(true);
                etMessage.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    etMessage.setText("");
                    llEmptyState.setVisibility(View.GONE);
                    messageList.add(response.body());
                    messageAdapter.notifyItemInserted(messageList.size() - 1);
                    rvMessages.smoothScrollToPosition(messageList.size() - 1);

                    Toast.makeText(MessagesActivity.this,
                            "Message sent ✓", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MessagesActivity.this,
                            "Failed to send message", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Message> call, Throwable t) {
                btnSend.setEnabled(true);
                etMessage.setEnabled(true);
                Toast.makeText(MessagesActivity.this,
                        "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
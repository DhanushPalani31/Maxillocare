package com.maxillocare.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.maxillocare.R;
import com.maxillocare.utils.SharedPrefsManager;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvRole;
    private Button btnEditProfile;
    private SharedPrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefsManager = SharedPrefsManager.getInstance(this);

        initViews();
        loadProfileData();
    }

    private void initViews() {
        tvName = findViewById(R.id.tv_name);
        tvEmail = findViewById(R.id.tv_email);
        tvRole = findViewById(R.id.tv_role);
        btnEditProfile = findViewById(R.id.btn_edit_profile);
    }

    private void loadProfileData() {
        tvName.setText(prefsManager.getUserName());
        tvEmail.setText(prefsManager.getUserEmail());
        tvRole.setText(prefsManager.getUserRole().toUpperCase());
    }
}
package com.maxillocare.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.maxillocare.R;
import com.maxillocare.utils.SharedPrefsManager;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPrefsManager prefsManager = SharedPrefsManager.getInstance(this);

        new Handler().postDelayed(() -> {
            Intent intent;

            if (prefsManager.isLoggedIn()) {
                // Navigate to appropriate dashboard
                if (prefsManager.isDoctor()) {
                    intent = new Intent(MainActivity.this, DoctorDashboardActivity.class);
                } else {
                    intent = new Intent(MainActivity.this, PatientDashboardActivity.class);
                }
            } else {
                // Navigate to login
                intent = new Intent(MainActivity.this, LoginActivity.class);
            }

            startActivity(intent);
            finish();
        }, SPLASH_DELAY);
    }
}
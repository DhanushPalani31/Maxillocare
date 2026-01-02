package com.maxillocare.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefsManager {
    private static SharedPrefsManager instance;
    private SharedPreferences sharedPreferences;

    private SharedPrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized SharedPrefsManager getInstance(Context context) {
        if (instance == null) {
            instance = new SharedPrefsManager(context.getApplicationContext());
        }
        return instance;
    }

    // Token management
    public void saveToken(String token) {
        sharedPreferences.edit().putString(Constants.KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return sharedPreferences.getString(Constants.KEY_TOKEN, null);
    }

    public boolean isLoggedIn() {
        return getToken() != null;
    }

    // User data
    public void saveUserData(int userId, String email, String name, String role) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(Constants.KEY_USER_ID, userId);
        editor.putString(Constants.KEY_USER_EMAIL, email);
        editor.putString(Constants.KEY_USER_NAME, name);
        editor.putString(Constants.KEY_USER_ROLE, role);
        editor.apply();
    }

    public int getUserId() {
        return sharedPreferences.getInt(Constants.KEY_USER_ID, -1);
    }

    public String getUserEmail() {
        return sharedPreferences.getString(Constants.KEY_USER_EMAIL, "");
    }

    public String getUserName() {
        return sharedPreferences.getString(Constants.KEY_USER_NAME, "");
    }

    public String getUserRole() {
        return sharedPreferences.getString(Constants.KEY_USER_ROLE, "");
    }

    public boolean isDoctor() {
        return Constants.ROLE_DOCTOR.equals(getUserRole());
    }

    public boolean isPatient() {
        return Constants.ROLE_PATIENT.equals(getUserRole());
    }

    // Patient ID (for patient users)
    public void savePatientId(int patientId) {
        sharedPreferences.edit().putInt(Constants.KEY_PATIENT_ID, patientId).apply();
    }

    public int getPatientId() {
        return sharedPreferences.getInt(Constants.KEY_PATIENT_ID, -1);
    }

    // Logout
    public void clearData() {
        sharedPreferences.edit().clear().apply();
    }
}
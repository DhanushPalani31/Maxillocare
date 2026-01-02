package com.maxillocare.utils;

public class Constants {
    // API Configuration
//    public static final String BASE_URL = "https://maxillocare-backend.onrender.com/";//http://10.0.2.2:8000/"; // For Android Emulator
    public static final String BASE_URL = "http://192.168.72.114:8000/";//http://10.0.2.2:8000/"; // For Android Emulator
    // For real device: public static final String BASE_URL = "http://YOUR_IP:8000/";

    // SharedPreferences Keys
    public static final String PREF_NAME = "MaxillocarePrefs";
    public static final String KEY_TOKEN = "auth_token";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";
    public static final String KEY_USER_NAME = "user_name";
    public static final String KEY_USER_ROLE = "user_role";
    public static final String KEY_PATIENT_ID = "patient_id";

    // Request Codes
    public static final int REQUEST_IMAGE_CAPTURE = 1;
    public static final int REQUEST_IMAGE_PICK = 2;
    public static final int REQUEST_PERMISSION_CAMERA = 100;
    public static final int REQUEST_PERMISSION_STORAGE = 101;

    // Appointment Status
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_APPROVED = "approved";
    public static final String STATUS_CANCELLED = "cancelled";

    // User Roles
    public static final String ROLE_DOCTOR = "doctor";
    public static final String ROLE_PATIENT = "patient";

    // Questionnaire Types
    public static final String TYPE_PRE_SURGERY = "pre_surgery";
    public static final String TYPE_POST_SURGERY = "post_surgery";
}
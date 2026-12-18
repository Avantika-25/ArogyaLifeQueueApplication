package com.example.arogyalifequeueapplication.api;

public class ApiConstants {
    public static final String BASE_URL = "http://192.168.1.10:80/mediswift/api/";

    public static final String AUTH_URL         = BASE_URL + "auth.php";
    public static final String EMERGENCY_URL    = BASE_URL + "emergency.php";
    public static final String DOCTOR_URL       = BASE_URL + "doctor.php";
    public static final String AMBULANCE_URL    = BASE_URL + "ambulance.php";
    public static final String LEARNING_URL     = BASE_URL + "learning.php";
    public static final String URL_BED_API     = BASE_URL + "bed_api.php";
    public static final String MEDICAL_CHATBOT_URL     = BASE_URL + "medicalChatBot.php";

    // SharedPreferences keys
    public static final String PREF_NAME          = "MediSwiftPrefs";
    public static final String KEY_ROLE           = "role";          // patient|doctor|hospital
    public static final String KEY_USER_ID        = "user_id";
    public static final String KEY_USER_NAME      = "user_name";
    public static final String KEY_USER_EMAIL     = "user_email";
    public static final String KEY_USER_MOBILE    = "user_mobile";
    public static final String KEY_USER_ADDRESS   = "user_address";
    public static final String KEY_USER_PHOTO     = "user_photo";
    public static final String KEY_IS_LOGGED_IN   = "is_logged_in";
    public static final String KEY_HOSPITAL_LAT = "hospital_lat";
    public static final String KEY_HOSPITAL_LNG = "hospital_lng";
    public static final String KEY_EMERGENCY_NAME   = "emergency_name";
    public static final String KEY_EMERGENCY_MOBILE = "emergency_mobile";
    public static final String KEY_HOSPITAL_ID    = "hospital_id";  // for doctor: their hospital
}

package com.example.arogyalifequeueapplication.utils;

import static com.example.arogyalifequeueapplication.api.ApiConstants.KEY_EMERGENCY_MOBILE;
import static com.example.arogyalifequeueapplication.api.ApiConstants.KEY_EMERGENCY_NAME;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.arogyalifequeueapplication.api.ApiConstants;

public class SessionManager {

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    public SessionManager(Context context) {
        prefs  = context.getSharedPreferences(ApiConstants.PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    // ─────────────────────────────────────────────
    // SAVE LOGIN SESSION
    // ─────────────────────────────────────────────
    public void saveSession(String role, int userId, String name, String email,
                            String mobile, String address, String photo) {

        editor.putBoolean(ApiConstants.KEY_IS_LOGGED_IN, true);
        editor.putString(ApiConstants.KEY_ROLE, role);
        editor.putInt(ApiConstants.KEY_USER_ID, userId);
        editor.putString(ApiConstants.KEY_USER_NAME, name);
        editor.putString(ApiConstants.KEY_USER_EMAIL, email);
        editor.putString(ApiConstants.KEY_USER_MOBILE, mobile);
        editor.putString(ApiConstants.KEY_USER_ADDRESS, address);
        editor.putString(ApiConstants.KEY_USER_PHOTO, photo != null ? photo : "");
        editor.apply();
    }

    // ─────────────────────────────────────────────
    // HOSPITAL ID
    // ─────────────────────────────────────────────
    public void setHospitalId(int hospitalId) {
        editor.putInt(ApiConstants.KEY_HOSPITAL_ID, hospitalId).apply();
    }

    // ─────────────────────────────────────────────
// SAVE HOSPITAL LOCATION
// ─────────────────────────────────────────────
    public void saveHospitalLocation(double latitude, double longitude) {
        editor.putLong(ApiConstants.KEY_HOSPITAL_LAT, Double.doubleToRawLongBits(latitude));
        editor.putLong(ApiConstants.KEY_HOSPITAL_LNG, Double.doubleToRawLongBits(longitude));
        editor.apply();
    }

    public double getHospitalLatitude() {
        return Double.longBitsToDouble(
                prefs.getLong(ApiConstants.KEY_HOSPITAL_LAT, Double.doubleToRawLongBits(0.0))
        );
    }

    public double getHospitalLongitude() {
        return Double.longBitsToDouble(
                prefs.getLong(ApiConstants.KEY_HOSPITAL_LNG, Double.doubleToRawLongBits(0.0))
        );
    }
    public int getHospitalId() {
        return prefs.getInt(ApiConstants.KEY_HOSPITAL_ID, 0);
    }
    // ─────────────────────────────────────────────
// SAVE EMERGENCY CONTACT
// ─────────────────────────────────────────────
    public void saveEmergencyContact(String name, String mobile) {
        editor.putString(KEY_EMERGENCY_NAME, name);
        editor.putString(KEY_EMERGENCY_MOBILE, mobile);
        editor.apply();

    }

    public String getEmergencyContactName() {
        return prefs.getString(KEY_EMERGENCY_NAME, "");
    }

    public String getEmergencyContact() {
        return prefs.getString(KEY_EMERGENCY_MOBILE, "");
    }

    // ─────────────────────────────────────────────
    // UPDATE METHODS (Doctor Profile Needs These)
    // ─────────────────────────────────────────────
    public void updateName(String name) {
        editor.putString(ApiConstants.KEY_USER_NAME, name).apply();
    }

    public void updateEmail(String email) {
        editor.putString(ApiConstants.KEY_USER_EMAIL, email).apply();
    }

    public void updateMobile(String mobile) {
        editor.putString(ApiConstants.KEY_USER_MOBILE, mobile).apply();
    }

    public void updateAddress(String address) {
        editor.putString(ApiConstants.KEY_USER_ADDRESS, address).apply();
    }

    public void updatePhoto(String photo) {
        editor.putString(ApiConstants.KEY_USER_PHOTO, photo != null ? photo : "").apply();
    }

    // ─────────────────────────────────────────────
    // GETTERS
    // ─────────────────────────────────────────────
    public boolean isLoggedIn() {
        return prefs.getBoolean(ApiConstants.KEY_IS_LOGGED_IN, false);
    }

    public String getRole() {
        return prefs.getString(ApiConstants.KEY_ROLE, "");
    }

    public int getUserId() {
        return prefs.getInt(ApiConstants.KEY_USER_ID, 0);
    }

    public String getUserName() {
        return prefs.getString(ApiConstants.KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(ApiConstants.KEY_USER_EMAIL, "");
    }

    public String getUserMobile() {
        return prefs.getString(ApiConstants.KEY_USER_MOBILE, "");
    }

    public String getUserAddress() {
        return prefs.getString(ApiConstants.KEY_USER_ADDRESS, "");
    }

    public String getUserPhoto() {
        return prefs.getString(ApiConstants.KEY_USER_PHOTO, "");
    }

    // ─────────────────────────────────────────────
    // BUILD PHOTO URL (VERY IMPORTANT)
    // ─────────────────────────────────────────────
    public static String buildPhotoUrl(String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) return "";

        String clean = rawPath.startsWith("../") ? rawPath.substring(3) : rawPath;

        String serverRoot = ApiConstants.BASE_URL.replace("api/", "");
        return serverRoot + clean;
    }

    // ─────────────────────────────────────────────
    // LOGOUT
    // ─────────────────────────────────────────────
    public void logout() {
        editor.clear().apply();
    }
}
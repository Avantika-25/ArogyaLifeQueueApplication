package com.example.arogyalifequeueapplication.activities.doctor;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.activities.common.RoleSelectActivity;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class DoctorHomeActivity extends AppCompatActivity {

    SessionManager session;
    LinearLayout llEmergencies;
    Switch switchAvailability;
    TextView tvDoctorName, tvHospital, tvStatus;
    ProgressBar progressBar;
    TextView tvNotifBadge;
    int unreadCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_home);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Doctor Dashboard");

        session             = new SessionManager(this);
        llEmergencies       = findViewById(R.id.llEmergencies);
        switchAvailability  = findViewById(R.id.switchAvailability);
        tvDoctorName        = findViewById(R.id.tvDoctorName);
        tvHospital          = findViewById(R.id.tvHospital);
        tvStatus            = findViewById(R.id.tvStatus);
        progressBar         = findViewById(R.id.progressBar);

        tvDoctorName.setText("Dr. " + session.getUserName());

        // FIX: Load actual availability from server first, THEN attach listener
        // so the toggle does not fire an unwanted API call on startup
        loadDoctorAvailability();

        findViewById(R.id.btnProfile).setOnClickListener(v ->
                startActivity(new Intent(this, DoctorProfileActivity.class)));

        findViewById(R.id.btnNotifications).setOnClickListener(v ->
                showNotificationsDialog());

        loadAssignedEmergencies();
        checkUnreadNotifications();
    }

    /**
     * FIX: Load the doctor's current availability from DB,
     * set the switch state SILENTLY (no listener yet),
     * THEN attach the listener so no spurious API call fires on startup.
     */
    private void loadDoctorAvailability() {
        RequestParams params = new RequestParams();
        params.put("action",    "get_doctor_availability");
        params.put("doctor_id", String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    final boolean available = res.optInt("is_available", 1) == 1;
                    runOnUiThread(() -> {
                        // Set state WITHOUT triggering listener
                        switchAvailability.setOnCheckedChangeListener(null);
                        switchAvailability.setChecked(available);
                        tvStatus.setText(available ? "🟢 Available" : "🔴 Unavailable");
                        // NOW attach listener - any subsequent toggle is user-driven
                        switchAvailability.setOnCheckedChangeListener((btn, isChecked) -> {
                            tvStatus.setText(isChecked ? "🟢 Available" : "🔴 Unavailable");
                            toggleAvailability(isChecked);
                        });
                    });
                } catch (JSONException e) {
                    // Fallback: default to available, attach listener normally
                    runOnUiThread(() -> {
                        switchAvailability.setChecked(true);
                        tvStatus.setText("🟢 Available");
                        switchAvailability.setOnCheckedChangeListener((btn, isChecked) -> {
                            tvStatus.setText(isChecked ? "🟢 Available" : "🔴 Unavailable");
                            toggleAvailability(isChecked);
                        });
                    });
                }
            }
            @Override
            public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                // Network error: still attach listener so UI is functional
                runOnUiThread(() -> {
                    switchAvailability.setChecked(true);
                    tvStatus.setText("🟢 Available");
                    switchAvailability.setOnCheckedChangeListener((btn, isChecked) -> {
                        tvStatus.setText(isChecked ? "🟢 Available" : "🔴 Unavailable");
                        toggleAvailability(isChecked);
                    });
                });
            }
        });
    }

    /** Poll for unread notifications and show badge count */
    private void checkUnreadNotifications() {
        RequestParams params = new RequestParams();
        params.put("action", "get_notifications");
        params.put("type",   "doctor");
        params.put("id",     String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        JSONArray notifs = res.getJSONArray("notifications");
                        unreadCount = 0;
                        for (int i = 0; i < notifs.length(); i++) {
                            if (notifs.getJSONObject(i).getInt("is_read") == 0) unreadCount++;
                        }
                        runOnUiThread(() -> updateNotifBadge());
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }

    private void updateNotifBadge() {
        TextView badge = findViewById(R.id.tvNotifBadge);
        if (unreadCount > 0) {
            badge.setVisibility(View.VISIBLE);
            badge.setText(String.valueOf(unreadCount));
        } else {
            badge.setVisibility(View.GONE);
        }
    }

    /** Show notifications in an inline dialog instead of a separate Activity */
    private void showNotificationsDialog() {
        RequestParams params = new RequestParams();
        params.put("action", "get_notifications");
        params.put("type",   "doctor");
        params.put("id",     String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    JSONArray notifs = res.getJSONArray("notifications");
                    StringBuilder sb = new StringBuilder();
                    if (notifs.length() == 0) {
                        sb.append("No notifications yet.");
                    } else {
                        for (int i = 0; i < notifs.length(); i++) {
                            JSONObject n = notifs.getJSONObject(i);
                            String read = n.getInt("is_read") == 0 ? "🔵 " : "    ";
                            sb.append(read).append(n.getString("title")).append("\n");
                            sb.append("    ").append(n.getString("message")).append("\n\n");
                            // Mark as read
                            RequestParams mp = new RequestParams();
                            mp.put("action", "mark_notification_read");
                            mp.put("id",     String.valueOf(n.getInt("id")));
                            new AsyncHttpClient().post(ApiConstants.LEARNING_URL, mp,
                                    new AsyncHttpResponseHandler() {
                                        @Override public void onSuccess(int ss, Header[] hh, byte[] bb) {}
                                        @Override public void onFailure(int ss, Header[] hh, byte[] bb, Throwable ee) {}
                                    });
                        }
                    }
                    final String msg = sb.toString();
                    runOnUiThread(() -> {
                        new AlertDialog.Builder(DoctorHomeActivity.this)
                                .setTitle("🔔 Notifications")
                                .setMessage(msg)
                                .setPositiveButton("OK", (d, w) -> {
                                    unreadCount = 0;
                                    updateNotifBadge();
                                })
                                .show();
                    });
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                runOnUiThread(() -> Toast.makeText(DoctorHomeActivity.this,
                        "Could not load notifications", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void toggleAvailability(boolean available) {
        RequestParams params = new RequestParams();
        params.put("action",       "doctor_toggle_availability");
        params.put("doctor_id",    String.valueOf(session.getUserId()));
        params.put("is_available", available ? "1" : "0");
        new AsyncHttpClient().post(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override public void onSuccess(int s, Header[] h, byte[] b) {}
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }

    private void loadAssignedEmergencies() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action",    "get_doctor_emergencies");
        params.put("doctor_id", String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray list = res.getJSONArray("emergencies");
                        llEmergencies.removeAllViews();
                        if (list.length() == 0) {
                            TextView tv = new TextView(DoctorHomeActivity.this);
                            tv.setText("No emergencies assigned to you yet.");
                            tv.setTextSize(14);
                            tv.setPadding(8, 16, 8, 0);
                            llEmergencies.addView(tv);
                            return;
                        }
                        for (int i = 0; i < list.length(); i++) {
                            JSONObject e = list.getJSONObject(i);
                            View card = getLayoutInflater().inflate(R.layout.item_emergency_doctor, llEmergencies, false);
                            ((TextView) card.findViewById(R.id.tvPatientName)).setText("Patient: " + e.getString("patient_name"));
                            ((TextView) card.findViewById(R.id.tvHealthIssue)).setText("Issue: " + e.getString("health_issue"));
                            ((TextView) card.findViewById(R.id.tvStatus)).setText("Status: " + e.getString("status").toUpperCase());
                            ((TextView) card.findViewById(R.id.tvMobile)).setText("📞 " + e.getString("patient_mobile"));
                            ((TextView) card.findViewById(R.id.tvHospital)).setText("🏥 " + e.optString("hospital_name", "—"));
                            ((TextView) card.findViewById(R.id.tvTime)).setText(e.getString("created_at").substring(0, 16));
                            llEmergencies.addView(card);
                        }
                    }
                } catch (JSONException ex) { ex.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DoctorHomeActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_patient, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            session.logout();
            Intent intent = new Intent(this, RoleSelectActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAssignedEmergencies();
        checkUnreadNotifications();
    }
}

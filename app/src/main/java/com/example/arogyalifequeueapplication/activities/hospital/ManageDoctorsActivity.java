package com.example.arogyalifequeueapplication.activities.hospital;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class ManageDoctorsActivity extends AppCompatActivity {

    SessionManager session;
    LinearLayout llPending, llApproved;
    ProgressBar progressBar;
    TabHost tabHost;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_doctors);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Manage Doctors");

        session     = new SessionManager(this);
        llPending   = findViewById(R.id.llPending);
        llApproved  = findViewById(R.id.llApproved);
        progressBar = findViewById(R.id.progressBar);

        loadPendingDoctors();
        loadApprovedDoctors();
    }

    private void loadPendingDoctors() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action",      "get_pending_doctors");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));

        new AsyncHttpClient().get(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray doctors = res.getJSONArray("doctors");
                        llPending.removeAllViews();

                        TextView header = new TextView(ManageDoctorsActivity.this);
                        header.setText("⏳ Pending Approval (" + doctors.length() + ")");
                        header.setTextSize(15);
                        header.setTypeface(null, android.graphics.Typeface.BOLD);
                        header.setPadding(0, 8, 0, 12);
                        llPending.addView(header);

                        if (doctors.length() == 0) {
                            TextView tv = new TextView(ManageDoctorsActivity.this);
                            tv.setText("No pending doctor registrations.");
                            tv.setTextSize(13);
                            llPending.addView(tv);
                            return;
                        }

                        for (int i = 0; i < doctors.length(); i++) {
                            renderPendingCard(doctors.getJSONObject(i));
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void renderPendingCard(JSONObject doc) throws JSONException {
        View card = getLayoutInflater().inflate(R.layout.item_doctor_pending, llPending, false);
        int doctorId = doc.getInt("id");

        ((TextView) card.findViewById(R.id.tvDoctorName)).setText("Dr. " + doc.getString("full_name"));
        ((TextView) card.findViewById(R.id.tvSpecialty)).setText("Specialty: " + doc.optString("specialty", "N/A"));
        ((TextView) card.findViewById(R.id.tvMobile)).setText("📞 " + doc.getString("mobile"));
        ((TextView) card.findViewById(R.id.tvEmail)).setText("✉️ " + doc.getString("email"));
        ((TextView) card.findViewById(R.id.tvLicense)).setText("License: " + doc.getString("license_number"));
        ((TextView) card.findViewById(R.id.tvDate)).setText("Applied: " + doc.getString("created_at").substring(0, 10));

        card.findViewById(R.id.btnApprove).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Approve Doctor")
                    .setMessage("Approve Dr. " + doc.optString("full_name") + "?")
                    .setPositiveButton("Approve", (d, w) -> approveDoctor(doctorId))
                    .setNegativeButton("Cancel", null).show();
        });

        card.findViewById(R.id.btnReject).setOnClickListener(v -> {
            View dialogView = getLayoutInflater().inflate(R.layout.dialog_reject_reason, null);
            EditText etReason = dialogView.findViewById(R.id.etReason);
            new AlertDialog.Builder(this)
                    .setTitle("Reject Doctor")
                    .setView(dialogView)
                    .setPositiveButton("Reject", (d, w) -> rejectDoctor(doctorId, etReason.getText().toString().trim()))
                    .setNegativeButton("Cancel", null).show();
        });

        llPending.addView(card);
    }

    private void approveDoctor(int doctorId) {
        RequestParams params = new RequestParams();
        params.put("action",    "approve_doctor");
        params.put("doctor_id", String.valueOf(doctorId));
        new AsyncHttpClient().post(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override public void onSuccess(int s, Header[] h, byte[] b) {
                Toast.makeText(ManageDoctorsActivity.this, "Doctor approved!", Toast.LENGTH_SHORT).show();
                loadPendingDoctors();
                loadApprovedDoctors();
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                Toast.makeText(ManageDoctorsActivity.this, "Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void rejectDoctor(int doctorId, String reason) {
        RequestParams params = new RequestParams();
        params.put("action",    "reject_doctor");
        params.put("doctor_id", String.valueOf(doctorId));
        params.put("reason",    reason);
        new AsyncHttpClient().post(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override public void onSuccess(int s, Header[] h, byte[] b) {
                Toast.makeText(ManageDoctorsActivity.this, "Doctor rejected.", Toast.LENGTH_SHORT).show();
                loadPendingDoctors();
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }

    private void loadApprovedDoctors() {
        RequestParams params = new RequestParams();
        params.put("action",      "get_hospital_doctors");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));
        new AsyncHttpClient().get(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        JSONArray doctors = res.getJSONArray("doctors");
                        llApproved.removeAllViews();

                        TextView header = new TextView(ManageDoctorsActivity.this);
                        header.setText("✅ Approved Doctors (" + doctors.length() + ")");
                        header.setTextSize(15);
                        header.setTypeface(null, android.graphics.Typeface.BOLD);
                        header.setPadding(0, 16, 0, 12);
                        llApproved.addView(header);

                        for (int i = 0; i < doctors.length(); i++) {
                            JSONObject doc = doctors.getJSONObject(i);
                            if (doc.getInt("is_approved") != 1) continue;
                            View card = getLayoutInflater().inflate(R.layout.item_doctor_approved, llApproved, false);
                            ((TextView) card.findViewById(R.id.tvDoctorName)).setText("Dr. " + doc.getString("full_name"));
                            ((TextView) card.findViewById(R.id.tvSpecialty)).setText(doc.optString("specialty", "General"));
                            String avail = doc.getInt("is_available") == 1 ? "🟢 Available" : "🔴 Unavailable";
                            ((TextView) card.findViewById(R.id.tvAvailability)).setText(avail);
                            llApproved.addView(card);
                        }
                    }
                } catch (JSONException ex) { ex.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }
}

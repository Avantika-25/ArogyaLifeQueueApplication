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

public class HospitalEmergencyActivity extends AppCompatActivity {

    SessionManager session;
    LinearLayout llEmergencies;
    ProgressBar progressBar;
    Spinner spinnerStatusFilter;
    String[] statuses = {"pending", "accepted", "in_transit", "resolved", "cancelled"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_emergency);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Emergency Management");

        session = new SessionManager(this);
        llEmergencies = findViewById(R.id.llEmergencies);
        progressBar = findViewById(R.id.progressBar);
        spinnerStatusFilter = findViewById(R.id.spinnerStatusFilter);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatusFilter.setAdapter(adapter);

        spinnerStatusFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                loadEmergencies(statuses[pos]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        loadEmergencies("pending");
    }

    private void loadEmergencies(String status) {

        progressBar.setVisibility(View.VISIBLE);

        RequestParams params = new RequestParams();
        params.put("action", "get_emergencies_hospital");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));
        params.put("status", status);
        new AsyncHttpClient().get(ApiConstants.EMERGENCY_URL, params, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {

                progressBar.setVisibility(View.GONE);

                try {
                    JSONObject res = new JSONObject(new String(responseBody));

                    if (res.getBoolean("success")) {

                        JSONArray list = res.getJSONArray("emergencies");
                        llEmergencies.removeAllViews();

                        if (list.length() == 0) {
                            TextView tv = new TextView(HospitalEmergencyActivity.this);
                            tv.setText("No " + status + " emergencies.");
                            tv.setPadding(10, 20, 10, 10);
                            llEmergencies.addView(tv);
                            return;
                        }

                        for (int i = 0; i < list.length(); i++) {
                            renderEmergencyCard(list.getJSONObject(i));
                        }
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HospitalEmergencyActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderEmergencyCard(JSONObject e) throws JSONException {

        View card = getLayoutInflater().inflate(R.layout.item_emergency_hospital, llEmergencies, false);
        int emergencyId = e.getInt("id");

        ((TextView) card.findViewById(R.id.tvPatientName)).setText("👤 " + e.getString("patient_name"));
        ((TextView) card.findViewById(R.id.tvMobile)).setText("📞 " + e.getString("patient_mobile"));
        ((TextView) card.findViewById(R.id.tvHealthIssue)).setText("🏥 " + e.getString("health_issue"));
        ((TextView) card.findViewById(R.id.tvStatus)).setText("Status: " + e.getString("status").toUpperCase());
        ((TextView) card.findViewById(R.id.tvLocation)).setText("📍 Lat: " +
                e.getString("patient_lat") + ", Lng: " + e.getString("patient_lng"));
        ((TextView) card.findViewById(R.id.tvTime)).setText(e.getString("created_at").substring(0, 16));

        // Ambulance
        String ambulanceInfo = e.optString("vehicle_number", "");
        ((TextView) card.findViewById(R.id.tvAmbulance)).setText(
                ambulanceInfo.isEmpty() ? "🚑 No ambulance assigned" :
                        "🚑 " + ambulanceInfo + " - " + e.optString("driver_name", "")
        );

        // Doctor
        String doctorInfo = e.optString("doctor_name", "");
        ((TextView) card.findViewById(R.id.tvDoctor)).setText(
                doctorInfo.isEmpty() ? "👨‍⚕️ No doctor assigned" :
                        "👨‍⚕️ Dr. " + doctorInfo
        );

        // ================= 🔥 BED STATUS =================
        TextView tvBed = card.findViewById(R.id.tvBed);
        String bedType = e.optString("bed_type", "");

        if (bedType == null || bedType.equals("") || bedType.equals("null")) {
            tvBed.setText("🛏️ Bed: Not Assigned");
        } else {
            tvBed.setText("🛏️ Bed: " + bedType);
        }

        // ================= BUTTONS =================

        if ("pending".equals(e.getString("status"))) {

            card.findViewById(R.id.btnAccept).setVisibility(View.VISIBLE);
            card.findViewById(R.id.btnAccept).setOnClickListener(v ->
                    showUpdateDialog(emergencyId, "accepted"));

            card.findViewById(R.id.btnAssignAmbulance).setVisibility(View.VISIBLE);
            card.findViewById(R.id.btnAssignAmbulance).setOnClickListener(v ->
                    showAssignAmbulanceDialog(emergencyId));
        }

        if ("accepted".equals(e.getString("status"))) {

            // 🔥 SHOW ASSIGN BED BUTTON
            Button btnAssignBed = card.findViewById(R.id.btnAssignBed);
            btnAssignBed.setVisibility(View.VISIBLE);

            btnAssignBed.setOnClickListener(v -> showAssignBedDialog(emergencyId));
        }

        if ("accepted".equals(e.getString("status")) ||
                "in_transit".equals(e.getString("status"))) {

            card.findViewById(R.id.btnResolve).setVisibility(View.VISIBLE);
            card.findViewById(R.id.btnResolve).setOnClickListener(v ->
                    showUpdateDialog(emergencyId, "resolved"));
        }

        llEmergencies.addView(card);
    }


    // ================= ASSIGN BED =================
    private void showAssignBedDialog(int emergencyId) {
        RequestParams params = new RequestParams();
        params.put("action", "get_bed_categories");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));

        new AsyncHttpClient().get(ApiConstants.URL_BED_API, params, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (!res.getBoolean("success")) {
                        Toast.makeText(HospitalEmergencyActivity.this, "Failed to fetch categories", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    JSONArray categories = res.getJSONArray("beds");
                    if (categories.length() == 0) {
                        Toast.makeText(HospitalEmergencyActivity.this, "No bed categories available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Build a list of bed names
                    String[] bedOptions = new String[categories.length()];
                    for (int i = 0; i < categories.length(); i++) {
                        JSONObject o = categories.getJSONObject(i);
                        bedOptions[i] = o.getString("category_name");
                    }

                    // Show dialog
                    new AlertDialog.Builder(HospitalEmergencyActivity.this)
                            .setTitle("Select Bed Type")
                            .setItems(bedOptions, (dialog, which) -> assignBedToEmergency(emergencyId, bedOptions[which]))
                            .setNegativeButton("Cancel", null)
                            .show();

                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(HospitalEmergencyActivity.this, "Error parsing categories", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(HospitalEmergencyActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void assignBedToEmergency(int emergencyId, String bedType) {
        // First, fetch bed categories to find ID
        RequestParams params = new RequestParams();
        params.put("action", "get_bed_categories");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));

        new AsyncHttpClient().get(ApiConstants.URL_BED_API, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    JSONArray categories = res.getJSONArray("beds");
                    int categoryId = -1;
                    for (int i = 0; i < categories.length(); i++) {
                        JSONObject o = categories.getJSONObject(i);
                        if (o.getString("category_name").equals(bedType)) {
                            categoryId = o.getInt("id");
                            break;
                        }
                    }
                    if (categoryId == -1) {
                        Toast.makeText(HospitalEmergencyActivity.this, "Bed category not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Now call BED API assign_bed
                    RequestParams p = new RequestParams();
                    p.put("action", "assign_bed");
                    p.put("hospital_id", session.getHospitalId());
                    p.put("patient_id", emergencyId); // use emergency ID as patient_id for now
                    p.put("category_id", categoryId);

                    new AsyncHttpClient().post(ApiConstants.URL_BED_API, p, new AsyncHttpResponseHandler() {

                        @Override
                        public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                            try {
                                JSONObject r = new JSONObject(new String(responseBody));
                                if (r.getBoolean("success")) {
                                    Toast.makeText(HospitalEmergencyActivity.this,
                                            "Bed Assigned: " + bedType, Toast.LENGTH_SHORT).show();
                                    loadEmergencies(spinnerStatusFilter.getSelectedItem().toString());
                                    refreshBedDashboard();
                                } else {
                                    Toast.makeText(HospitalEmergencyActivity.this, r.getString("message"), Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception ex) { ex.printStackTrace(); }
                        }

                        @Override
                        public void onFailure(int i, Header[] headers, byte[] bytes, Throwable t) {
                            Toast.makeText(HospitalEmergencyActivity.this, "Server error", Toast.LENGTH_SHORT).show();
                        }
                    });

                } catch (Exception e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {}
        });
    }
    private void refreshBedDashboard() {
        RequestParams params = new RequestParams();
        params.put("action", "get_bed_dashboard");
        params.put("hospital_id", session.getHospitalId());

        new AsyncHttpClient().get(ApiConstants.URL_BED_API, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject obj = new JSONObject(new String(responseBody));
                    if (!obj.getBoolean("success")) return;

                    // Notify user (optional)
                    // Toast.makeText(HospitalEmergencyActivity.this, "Dashboard updated", Toast.LENGTH_SHORT).show();

                    // Optionally, if you have a shared dashboard fragment/activity, you can send a broadcast or callback here
                    // For now, it simply reloads emergencies to update bed status
                    loadEmergencies(spinnerStatusFilter.getSelectedItem().toString());

                } catch (Exception e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                // ignore failures silently
            }
        });
    }

    private void showUpdateDialog(int emergencyId, String newStatus) {

        final String statusToSend = newStatus;

        new AlertDialog.Builder(this)
                .setTitle("Update Emergency Status")
                .setMessage("Set status to: " + statusToSend.toUpperCase() + "?")
                .setPositiveButton("Confirm", (d, w) -> {

                    RequestParams params = new RequestParams();
                    params.put("action", "update_emergency_status");
                    params.put("emergency_id", emergencyId);
                    params.put("status", statusToSend);

                    new AsyncHttpClient().post(ApiConstants.EMERGENCY_URL, params, new AsyncHttpResponseHandler() {

                        @Override
                        public void onSuccess(int s, Header[] h, byte[] b) {
                            try {
                                JSONObject res = new JSONObject(new String(b));
                                if(res.getBoolean("success")) {
                                    Toast.makeText(HospitalEmergencyActivity.this,
                                            "Status updated & added to queue",
                                            Toast.LENGTH_SHORT).show();

                                    loadEmergencies(spinnerStatusFilter.getSelectedItem().toString());

                                } else {
                                    Toast.makeText(HospitalEmergencyActivity.this,
                                            res.getString("message"),
                                            Toast.LENGTH_SHORT).show();
                                }
                            } catch(Exception e) {
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                            Toast.makeText(HospitalEmergencyActivity.this,
                                    "Error",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void showAssignAmbulanceDialog(int emergencyId) {

        RequestParams params = new RequestParams();
        params.put("action", "get_ambulances");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));

        new AsyncHttpClient().get(ApiConstants.AMBULANCE_URL, params, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    JSONArray ambs = res.getJSONArray("ambulances");

                    String[] labels = new String[ambs.length()];
                    int[] ids = new int[ambs.length()];
                    int count = 0;

                    for (int i = 0; i < ambs.length(); i++) {
                        JSONObject a = ambs.getJSONObject(i);
                        if (a.getInt("is_available") == 1) {
                            labels[count] = a.getString("vehicle_number") + " - " + a.getString("driver_name");
                            ids[count] = a.getInt("id");
                            count++;
                        }
                    }

                    if (count == 0) {
                        Toast.makeText(HospitalEmergencyActivity.this, "No ambulances available", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    final String[] finalLabels = java.util.Arrays.copyOf(labels, count);
                    final int[] finalIds = java.util.Arrays.copyOf(ids, count);

                    new AlertDialog.Builder(HospitalEmergencyActivity.this)
                            .setTitle("Assign Ambulance")
                            .setItems(finalLabels, (d, which) -> {

                                RequestParams p2 = new RequestParams();
                                p2.put("action", "assign_ambulance");
                                p2.put("emergency_id", String.valueOf(emergencyId));
                                p2.put("ambulance_id", String.valueOf(finalIds[which]));

                                new AsyncHttpClient().post(ApiConstants.EMERGENCY_URL, p2, new AsyncHttpResponseHandler() {

                                    @Override
                                    public void onSuccess(int ss, Header[] hh, byte[] bb) {
                                        Toast.makeText(HospitalEmergencyActivity.this, "Ambulance assigned!", Toast.LENGTH_SHORT).show();
                                        loadEmergencies(spinnerStatusFilter.getSelectedItem().toString());
                                    }

                                    @Override
                                    public void onFailure(int ss, Header[] hh, byte[] bb, Throwable ee) {}
                                });
                            })
                            .setNegativeButton("Cancel", null)
                            .show();

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }

            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }
}
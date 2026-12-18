package com.example.arogyalifequeueapplication.activities.patient;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.google.android.gms.location.*;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;
import java.util.*;

public class PatientEmergencyActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    SessionManager session;
    FusedLocationProviderClient fusedLocationClient;
    Location currentLocation;

    Spinner spinnerHealthIssue;
    Button btnFindHospitals, btnSendSOS;
    Switch switchAmbulance;
    ProgressBar progressBar;
    RecyclerView rvHospitals;
    LinearLayout layoutHospitals;
    TextView tvLocationStatus;

    List<JSONObject> hospitalList = new ArrayList<>();
    int selectedHospitalId = 0;
    String selectedHospitalName = "";

    String[] healthIssues = {"Heart Attack", "Brain Stroke", "Accident/Trauma", "Breathing Problem",
            "Unconscious", "Severe Bleeding", "Fracture", "Allergic Reaction", "Chest Pain", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_emergency);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("🚨 Emergency");

        session              = new SessionManager(this);
        fusedLocationClient  = LocationServices.getFusedLocationProviderClient(this);

        spinnerHealthIssue   = findViewById(R.id.spinnerHealthIssue);
        btnFindHospitals     = findViewById(R.id.btnFindHospitals);
        btnSendSOS           = findViewById(R.id.btnSendSOS);
        switchAmbulance      = findViewById(R.id.switchAmbulance);
        progressBar          = findViewById(R.id.progressBar);
        rvHospitals          = findViewById(R.id.rvHospitals);
        layoutHospitals      = findViewById(R.id.layoutHospitals);
        tvLocationStatus     = findViewById(R.id.tvLocationStatus);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, healthIssues);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerHealthIssue.setAdapter(adapter);

        rvHospitals.setLayoutManager(new LinearLayoutManager(this));

        requestLocationPermission();

        btnFindHospitals.setOnClickListener(v -> fetchNearbyHospitals());
        btnSendSOS.setOnClickListener(v -> {
            if (selectedHospitalId == 0) {
                Toast.makeText(this, "Please select a hospital first", Toast.LENGTH_SHORT).show();
                return;
            }
            confirmSendSOS();
        });
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST);
        } else {
            getLocation();
        }
    }

    private void getLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;
        tvLocationStatus.setText("Getting location...");
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                currentLocation = location;
                tvLocationStatus.setText("📍 Location: " + String.format("%.4f, %.4f",
                        location.getLatitude(), location.getLongitude()));
            } else {
                // Request fresh location
                LocationRequest req = LocationRequest.create()
                        .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                        .setNumUpdates(1);
                fusedLocationClient.requestLocationUpdates(req, new LocationCallback() {
                    @Override
                    public void onLocationResult(@NonNull LocationResult locationResult) {
                        Location loc = locationResult.getLastLocation();
                        if (loc != null) {
                            currentLocation = loc;
                            tvLocationStatus.setText("📍 Location acquired");
                            fusedLocationClient.removeLocationUpdates(this);
                        }
                    }
                }, getMainLooper());
            }
        });
    }

    private void fetchNearbyHospitals() {
        if (currentLocation == null) {
            Toast.makeText(this, "Location not available. Enable GPS.", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        layoutHospitals.setVisibility(View.GONE);

        RequestParams params = new RequestParams();
        params.put("action",       "get_nearby_hospitals");
        params.put("latitude",     String.valueOf(currentLocation.getLatitude()));
        params.put("longitude",    String.valueOf(currentLocation.getLongitude()));
        params.put("health_issue", spinnerHealthIssue.getSelectedItem().toString());
        params.put("radius",       "50");

        new AsyncHttpClient().get(ApiConstants.EMERGENCY_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray hospitals = res.getJSONArray("hospitals");
                        hospitalList.clear();
                        List<String> names = new ArrayList<>();
                        for (int i = 0; i < hospitals.length(); i++) {
                            hospitalList.add(hospitals.getJSONObject(i));
                            JSONObject h = hospitals.getJSONObject(i);
                            String entry = h.getString("hospital_name") + " (" +
                                    String.format("%.1f km", h.getDouble("distance_km")) + ") - " +
                                    "Docs: " + h.getInt("available_doctors") +
                                    " | Amb: " + h.getInt("available_ambulances");
                            names.add(entry);
                        }
                        if (names.isEmpty()) {
                            Toast.makeText(PatientEmergencyActivity.this, "No hospitals found nearby", Toast.LENGTH_LONG).show();
                            return;
                        }
                        layoutHospitals.setVisibility(View.VISIBLE);
                        Spinner spinnerHospitals = findViewById(R.id.spinnerHospitals);
                        ArrayAdapter<String> hadapter = new ArrayAdapter<>(PatientEmergencyActivity.this,
                                android.R.layout.simple_spinner_item, names);
                        hadapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerHospitals.setAdapter(hadapter);
                        spinnerHospitals.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                                try {
                                    selectedHospitalId   = hospitalList.get(pos).getInt("id");
                                    selectedHospitalName = hospitalList.get(pos).getString("hospital_name");
                                } catch (JSONException e) { e.printStackTrace(); }
                            }
                            @Override public void onNothingSelected(AdapterView<?> p) {}
                        });
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PatientEmergencyActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmSendSOS() {
        new AlertDialog.Builder(this)
                .setTitle("⚠️ Confirm Emergency")
                .setMessage("Send SOS to " + selectedHospitalName + "?\nAmbulance: " +
                        (switchAmbulance.isChecked() ? "YES" : "NO"))
                .setPositiveButton("Send SOS", (d, w) -> sendSOS())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendSOS() {
        progressBar.setVisibility(View.VISIBLE);
        btnSendSOS.setEnabled(false);

        RequestParams params = new RequestParams();
        params.put("action",          "send_emergency");
        params.put("patient_id",      String.valueOf(session.getUserId()));
        params.put("health_issue",    spinnerHealthIssue.getSelectedItem().toString());
        params.put("latitude",        String.valueOf(currentLocation.getLatitude()));
        params.put("longitude",       String.valueOf(currentLocation.getLongitude()));
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<android.location.Address> addresses = geocoder.getFromLocation(
                    currentLocation.getLatitude(), currentLocation.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                params.put("address", addresses.get(0).getAddressLine(0));
            } else {
                params.put("address", "Location not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            params.put("address", "Location error");
        }

        params.put("hospital_id",     String.valueOf(selectedHospitalId));
        params.put("need_ambulance",  switchAmbulance.isChecked() ? "1" : "0");

        new AsyncHttpClient().post(ApiConstants.EMERGENCY_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                btnSendSOS.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        new AlertDialog.Builder(PatientEmergencyActivity.this)
                                .setTitle("✅ SOS Sent!")
                                .setMessage("Emergency alert sent to " + selectedHospitalName +
                                        ". Help is on the way!\n\nEmergency ID: #" + res.getInt("emergency_id"))
                                .setPositiveButton("OK", null)
                                .show();
                    } else {
                        Toast.makeText(PatientEmergencyActivity.this, res.getString("message"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                btnSendSOS.setEnabled(true);
                Toast.makeText(PatientEmergencyActivity.this, "Network error", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocation();
        } else {
            Toast.makeText(this, "Location permission required for emergency service", Toast.LENGTH_LONG).show();
        }
    }
}

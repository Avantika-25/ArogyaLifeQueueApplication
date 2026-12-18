package com.example.arogyalifequeueapplication.activities.hospital;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class ManageAmbulancesActivity extends AppCompatActivity {

    private SessionManager session;
    private LinearLayout llAmbulances;
    private ProgressBar progressBar;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_ambulances);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Manage Ambulances");

        session = new SessionManager(this);
        llAmbulances = findViewById(R.id.llAmbulances);
        progressBar = findViewById(R.id.progressBar);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        findViewById(R.id.btnAddAmbulance).setOnClickListener(v -> showAddAmbulanceDialog());
        loadAmbulances();
    }

    private void loadAmbulances() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action", "get_ambulances");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));

        new AsyncHttpClient().get(ApiConstants.AMBULANCE_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray ambs = res.getJSONArray("ambulances");
                        llAmbulances.removeAllViews();
                        if (ambs.length() == 0) {
                            TextView tv = new TextView(ManageAmbulancesActivity.this);
                            tv.setText("No ambulances added yet. Tap '+' to add one.");
                            tv.setTextSize(13);
                            tv.setPadding(0, 20, 0, 0);
                            llAmbulances.addView(tv);
                            return;
                        }
                        for (int i = 0; i < ambs.length(); i++) {
                            renderAmbulanceCard(ambs.getJSONObject(i));
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ManageAmbulancesActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderAmbulanceCard(JSONObject amb) throws JSONException {
        View card = getLayoutInflater().inflate(R.layout.item_ambulance, llAmbulances, false);
        int ambId = amb.getInt("id");

        ((TextView) card.findViewById(R.id.tvVehicle)).setText("🚑 " + amb.getString("vehicle_number"));
        ((TextView) card.findViewById(R.id.tvDriver)).setText("Driver: " + amb.getString("driver_name"));
        ((TextView) card.findViewById(R.id.tvDriverMobile)).setText("📞 " + amb.getString("driver_mobile"));
        String status = amb.getInt("is_available") == 1 ? "🟢 Available" : "🔴 On Call";
        ((TextView) card.findViewById(R.id.tvAvailability)).setText(status);

        card.findViewById(R.id.btnEdit).setOnClickListener(v -> showEditAmbulanceDialog(amb));
        card.findViewById(R.id.btnDelete).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Ambulance")
                    .setMessage("Delete " + amb.optString("vehicle_number") + "?")
                    .setPositiveButton("Delete", (d, w) -> deleteAmbulance(ambId))
                    .setNegativeButton("Cancel", null).show();
        });

        llAmbulances.addView(card);
    }

    private void showAddAmbulanceDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_ambulance_form, null);
        EditText etVehicle = view.findViewById(R.id.etVehicleNumber);
        EditText etDriver  = view.findViewById(R.id.etDriverName);
        EditText etMobile  = view.findViewById(R.id.etDriverMobile);

        new AlertDialog.Builder(this)
                .setTitle("Add Ambulance")
                .setView(view)
                .setPositiveButton("Add", (d, w) -> {
                    String vehicle = etVehicle.getText().toString().trim();
                    String driver = etDriver.getText().toString().trim();
                    String mobile = etMobile.getText().toString().trim();
                    if (vehicle.isEmpty() || driver.isEmpty() || mobile.isEmpty()) {
                        Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // Get GPS and then add ambulance
                    getCurrentLocationAndAddAmbulance(vehicle, driver, mobile);
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void getCurrentLocationAndAddAmbulance(String vehicle, String driver, String mobile) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            double lat = 0.0, lng = 0.0;
            if (location != null) {
                lat = location.getLatitude();
                lng = location.getLongitude();
            }
            Log.d("AMBULANCE_LOC", "LAT=" + lat + " LNG=" + lng);
            addAmbulanceApi(vehicle, driver, mobile, lat, lng);
        });
    }

    private void addAmbulanceApi(String vehicle, String driver, String mobile, double lat, double lng) {
        RequestParams params = new RequestParams();
        params.put("action", "add_ambulance");
        params.put("vehicle_number", vehicle);
        params.put("driver_name", driver);
        params.put("driver_mobile", mobile);
        params.put("hospital_id", String.valueOf(session.getHospitalId()));
        params.put("latitude", lat);
        params.put("longitude", lng);

        new AsyncHttpClient().post(ApiConstants.AMBULANCE_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    Toast.makeText(ManageAmbulancesActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                    if (res.getBoolean("success")) loadAmbulances();
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(ManageAmbulancesActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditAmbulanceDialog(JSONObject amb) {
        View view = getLayoutInflater().inflate(R.layout.dialog_ambulance_form, null);
        EditText etVehicle = view.findViewById(R.id.etVehicleNumber);
        EditText etDriver  = view.findViewById(R.id.etDriverName);
        EditText etMobile  = view.findViewById(R.id.etDriverMobile);
        Switch swAvail = view.findViewById(R.id.swAvailable);

        try {
            etVehicle.setText(amb.getString("vehicle_number"));
            etDriver.setText(amb.getString("driver_name"));
            etMobile.setText(amb.getString("driver_mobile"));
            swAvail.setChecked(amb.getInt("is_available") == 1);
        } catch (JSONException e) { e.printStackTrace(); }

        new AlertDialog.Builder(this)
                .setTitle("Edit Ambulance")
                .setView(view)
                .setPositiveButton("Save", (d, w) -> {
                    try {
                        RequestParams params = new RequestParams();
                        params.put("action", "update_ambulance");
                        params.put("id", String.valueOf(amb.getInt("id")));
                        params.put("vehicle_number", etVehicle.getText().toString().trim());
                        params.put("driver_name", etDriver.getText().toString().trim());
                        params.put("driver_mobile", etMobile.getText().toString().trim());
                        params.put("is_available", swAvail.isChecked() ? "1" : "0");

                        new AsyncHttpClient().post(ApiConstants.AMBULANCE_URL, params, new AsyncHttpResponseHandler() {
                            @Override
                            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                                Toast.makeText(ManageAmbulancesActivity.this, "Updated", Toast.LENGTH_SHORT).show();
                                loadAmbulances();
                            }

                            @Override
                            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {}
                        });
                    } catch (JSONException e) { e.printStackTrace(); }
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void deleteAmbulance(int id) {
        RequestParams params = new RequestParams();
        params.put("action", "delete_ambulance");
        params.put("id", String.valueOf(id));
        new AsyncHttpClient().post(ApiConstants.AMBULANCE_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                Toast.makeText(ManageAmbulancesActivity.this, "Deleted", Toast.LENGTH_SHORT).show();
                loadAmbulances();
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {}
        });
    }
}
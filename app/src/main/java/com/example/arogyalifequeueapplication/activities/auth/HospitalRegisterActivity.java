package com.example.arogyalifequeueapplication.activities.auth;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.google.android.gms.location.*;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;

import org.json.*;
import java.io.*;

public class HospitalRegisterActivity extends AppCompatActivity {

    private static final int LOC_REQ = 1002;

    EditText etHospitalName, etMobile, etEmail, etAddress, etUsername, etPassword, etConfirm, etSpecialties;
    Button btnRegister;
    ImageView ivPhoto;
    Uri selectedImageUri;
    ProgressBar progressBar;
    TextView tvLocation;

    FusedLocationProviderClient fusedLocationClient;
    double currentLat = 0.0, currentLng = 0.0;
    boolean isLocationFetched = false;

    private final ActivityResultLauncher<Intent> imagePicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    ivPhoto.setImageURI(selectedImageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_register);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        ivPhoto        = findViewById(R.id.ivPhoto);
        etHospitalName = findViewById(R.id.etHospitalName);
        etMobile       = findViewById(R.id.etMobile);
        etEmail        = findViewById(R.id.etEmail);
        etAddress      = findViewById(R.id.etAddress);
        etUsername     = findViewById(R.id.etUsername);
        etPassword     = findViewById(R.id.etPassword);
        etConfirm      = findViewById(R.id.etConfirmPassword);
        etSpecialties  = findViewById(R.id.etSpecialties);
        btnRegister    = findViewById(R.id.btnRegister);
        progressBar    = findViewById(R.id.progressBar);
        tvLocation     = findViewById(R.id.tvLocation);

        btnRegister.setEnabled(false); // Disable until location fetched

        ivPhoto.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePicker.launch(i);
        });

        btnRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());

        requestLocation();
    }

    private void requestLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOC_REQ);
        } else {
            getLocation();
        }
    }

    private void getLocation() {

        tvLocation.setText("📍 Fetching location...");

        LocationRequest request = LocationRequest.create()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setInterval(1000)
                .setNumUpdates(1);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) return;

        fusedLocationClient.requestLocationUpdates(request, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    currentLat = location.getLatitude();
                    currentLng = location.getLongitude();
                    isLocationFetched = true;

                    tvLocation.setText("📍 Location: " +
                            String.format("%.5f, %.5f", currentLat, currentLng));

                    btnRegister.setEnabled(true);
                } else {
                    tvLocation.setText("⚠ Unable to fetch location");
                }
                fusedLocationClient.removeLocationUpdates(this);
            }
        }, getMainLooper());
    }

    private void attemptRegister() {

        if (!isLocationFetched) {
            Toast.makeText(this, "Please wait, fetching location...", Toast.LENGTH_SHORT).show();
            return;
        }

        String name       = etHospitalName.getText().toString().trim();
        String mobile     = etMobile.getText().toString().trim();
        String email      = etEmail.getText().toString().trim();
        String address    = etAddress.getText().toString().trim();
        String username   = etUsername.getText().toString().trim();
        String password   = etPassword.getText().toString().trim();
        String confirm    = etConfirm.getText().toString().trim();
        String specialties= etSpecialties.getText().toString().trim();

        if (name.isEmpty() || mobile.isEmpty() || email.isEmpty() ||
                username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        RequestParams params = new RequestParams();
        params.put("action", "hospital_register");
        params.put("hospital_name", name);
        params.put("mobile", mobile);
        params.put("email", email);
        params.put("address", address);
        params.put("username", username);
        params.put("password", password);
        params.put("specialties", specialties);
        params.put("latitude", String.valueOf(currentLat));
        params.put("longitude", String.valueOf(currentLng));

        try {
            if (selectedImageUri != null) {
                InputStream is = getContentResolver().openInputStream(selectedImageUri);
                params.put("profile_photo", is, "photo.jpg", "image/jpeg");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        new AsyncHttpClient().post(ApiConstants.AUTH_URL, params,
                new AsyncHttpResponseHandler() {

                    @Override
                    public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                        progressBar.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);
                        try {
                            JSONObject res = new JSONObject(new String(responseBody));
                            Toast.makeText(HospitalRegisterActivity.this,
                                    res.getString("message"),
                                    Toast.LENGTH_LONG).show();

                            if (res.getBoolean("success")) {
                                finish();
                            }
                        } catch (Exception e) {
                            Toast.makeText(HospitalRegisterActivity.this,
                                    "Response error",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(int statusCode, Header[] headers,
                                          byte[] responseBody, Throwable error) {
                        progressBar.setVisibility(View.GONE);
                        btnRegister.setEnabled(true);
                        Toast.makeText(HospitalRegisterActivity.this,
                                "Network error",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOC_REQ &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocation();
        } else {
            tvLocation.setText("⚠ Location permission denied");
        }
    }
}
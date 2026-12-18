package com.example.arogyalifequeueapplication.activities.patient;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.activities.common.RoleSelectActivity;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import de.hdodenhof.circleimageview.CircleImageView;
import org.json.*;
import java.io.*;

public class PatientProfileActivity extends AppCompatActivity {

    SessionManager session;
    CircleImageView ivPhoto;
    EditText etName, etEmail, etMobile, etAddress;
    EditText etEmergencyName, etEmergencyMobile;
    Button btnUpdateProfile, btnChangePassword, btnLogout;
    ProgressBar progressBar;
    Uri newPhotoUri;

    private final ActivityResultLauncher<Intent> photoPicker = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    newPhotoUri = result.getData().getData();
                    ivPhoto.setImageURI(newPhotoUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_profile);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("My Profile");

        session             = new SessionManager(this);
        ivPhoto             = findViewById(R.id.ivPhoto);
        etName              = findViewById(R.id.etName);
        etEmail             = findViewById(R.id.etEmail);
        etMobile            = findViewById(R.id.etMobile);
        etAddress           = findViewById(R.id.etAddress);
        etEmergencyName     = findViewById(R.id.etEmergencyName);
        etEmergencyMobile   = findViewById(R.id.etEmergencyMobile);
        btnUpdateProfile    = findViewById(R.id.btnUpdateProfile);
        btnChangePassword   = findViewById(R.id.btnChangePassword);
        btnLogout           = findViewById(R.id.btnLogout);
        progressBar         = findViewById(R.id.progressBar);

        ivPhoto.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            photoPicker.launch(i);
        });

        btnUpdateProfile.setOnClickListener(v -> updateProfile());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> {
            session.logout();
            Intent intent = new Intent(this, RoleSelectActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Always fetch fresh data from server
        fetchProfileFromServer();
    }

    /** Fetch latest profile data from DB — fixes stale session issue */
    private void fetchProfileFromServer() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action",     "get_patient_profile");
        params.put("patient_id", String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.AUTH_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONObject p = res.getJSONObject("patient");

                        String name      = p.optString("full_name", "");
                        String email     = p.optString("email", "");
                        String mobile    = p.optString("mobile", "");
                        String address   = p.optString("address", "");
                        String emName    = p.optString("emergency_contact_name", "");
                        String emMobile  = p.optString("emergency_contact", "");
                        String photoPath = p.optString("profile_photo", "");

                        // Populate fields
                        etName.setText(name);
                        etEmail.setText(email);
                        etMobile.setText(mobile);
                        etAddress.setText(address);
                        etEmergencyName.setText(emName);
                        etEmergencyMobile.setText(emMobile);

                        // Update session cache with fresh data
                        session.updateName(name);
                        session.updateEmail(email);
                        session.updateMobile(mobile);
                        session.updateAddress(address);
                        session.saveEmergencyContact(emName, emMobile);
                        session.updatePhoto(photoPath);

                        // Load profile photo
                        loadProfilePhoto(photoPath);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    // Fallback to session data
                    populateFromSession();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                // Fallback to locally cached session data
                populateFromSession();
            }
        });
    }

    /** Fallback: fill fields from locally cached session */
    private void populateFromSession() {
        etName.setText(session.getUserName());
        etEmail.setText(session.getUserEmail());
        etMobile.setText(session.getUserMobile());
        etAddress.setText(session.getUserAddress());
        etEmergencyName.setText(session.getEmergencyContactName());
        etEmergencyMobile.setText(session.getEmergencyContact());
        loadProfilePhoto(session.getUserPhoto());
    }

    /** Load photo using Glide — disable cache so updated photo always shows */
    private void loadProfilePhoto(String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) return;
        String url = SessionManager.buildPhotoUrl(rawPath);
        if (url.isEmpty()) return;
        Glide.with(this)
                .load(url)
                .diskCacheStrategy(DiskCacheStrategy.NONE)   // always reload from server
                .skipMemoryCache(true)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .circleCrop()
                .into(ivPhoto);
    }

    private void updateProfile() {
        String name    = etName.getText().toString().trim();
        String email   = etEmail.getText().toString().trim();
        String mobile  = etMobile.getText().toString().trim();
        String address = etAddress.getText().toString().trim();
        String emName  = etEmergencyName.getText().toString().trim();
        String emMob   = etEmergencyMobile.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUpdateProfile.setEnabled(false);

        // Save emergency contact
        if (!emMob.isEmpty()) {
            RequestParams ep = new RequestParams();
            ep.put("action",                 "update_emergency_contact");
            ep.put("patient_id",             String.valueOf(session.getUserId()));
            ep.put("emergency_contact",      emMob);
            ep.put("emergency_contact_name", emName);
            new AsyncHttpClient().post(ApiConstants.AUTH_URL, ep, new AsyncHttpResponseHandler() {
                @Override public void onSuccess(int s, Header[] h, byte[] b) {
                    session.saveEmergencyContact(emName, emMob);
                }
                @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
            });
        }

        RequestParams params = new RequestParams();
        params.put("action",  "update_profile");
        params.put("role",    "patient");
        params.put("user_id", String.valueOf(session.getUserId()));
        params.put("name",    name);
        params.put("email",   email);
        params.put("mobile",  mobile);
        params.put("address", address);

        try {
            if (newPhotoUri != null) {
                InputStream is = getContentResolver().openInputStream(newPhotoUri);
                params.put("profile_photo", is, "photo.jpg", "image/jpeg");
            }
        } catch (FileNotFoundException e) { e.printStackTrace(); }

        new AsyncHttpClient().post(ApiConstants.AUTH_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                btnUpdateProfile.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    Toast.makeText(PatientProfileActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                    if (res.getBoolean("success")) {
                        session.updateName(name);
                        session.updateEmail(email);
                        session.updateMobile(mobile);
                        session.updateAddress(address);
                        // Cache the new photo path returned by server
                        String newPath = res.optString("photo_path", "");
                        if (!newPath.isEmpty()) {
                            session.updatePhoto(newPath);
                        }
                        newPhotoUri = null; // reset so re-open doesn't re-upload
                        // Refresh from server to show updated photo
                        fetchProfileFromServer();
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                btnUpdateProfile.setEnabled(true);
                Toast.makeText(PatientProfileActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChangePasswordDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText etOld     = view.findViewById(R.id.etOldPassword);
        EditText etNew     = view.findViewById(R.id.etNewPassword);
        EditText etConfirm = view.findViewById(R.id.etConfirmPassword);

        new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setView(view)
                .setPositiveButton("Change", (dialog, which) -> {
                    String oldP = etOld.getText().toString().trim();
                    String newP = etNew.getText().toString().trim();
                    String conf = etConfirm.getText().toString().trim();
                    if (oldP.isEmpty() || newP.isEmpty()) {
                        Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!newP.equals(conf)) {
                        Toast.makeText(this, "Passwords don't match", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RequestParams p = new RequestParams();
                    p.put("action",       "change_password");
                    p.put("role",         "patient");
                    p.put("user_id",      String.valueOf(session.getUserId()));
                    p.put("old_password", oldP);
                    p.put("new_password", newP);
                    new AsyncHttpClient().post(ApiConstants.AUTH_URL, p, new AsyncHttpResponseHandler() {
                        @Override public void onSuccess(int s, Header[] h, byte[] b) {
                            try { Toast.makeText(PatientProfileActivity.this,
                                    new JSONObject(new String(b)).getString("message"), Toast.LENGTH_LONG).show();
                            } catch (JSONException e) { e.printStackTrace(); }
                        }
                        @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                            Toast.makeText(PatientProfileActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

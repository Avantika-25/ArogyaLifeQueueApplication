package com.example.arogyalifequeueapplication.activities.hospital;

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

public class HospitalProfileActivity extends AppCompatActivity {

    SessionManager session;
    CircleImageView ivPhoto;
    EditText etName, etEmail, etMobile, etAddress;
    TextView tvHospitalId;
    Button btnUpdate, btnChangePassword, btnLogout;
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
        setContentView(R.layout.activity_hospital_profile);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Hospital Profile");

        session           = new SessionManager(this);
        ivPhoto           = findViewById(R.id.ivPhoto);
        etName            = findViewById(R.id.etName);
        etEmail           = findViewById(R.id.etEmail);
        etMobile          = findViewById(R.id.etMobile);
        etAddress         = findViewById(R.id.etAddress);
        tvHospitalId      = findViewById(R.id.tvHospitalId);
        btnUpdate         = findViewById(R.id.btnUpdate);
        btnChangePassword = findViewById(R.id.btnChangePassword);
        btnLogout         = findViewById(R.id.btnLogout);
        progressBar       = findViewById(R.id.progressBar);

        tvHospitalId.setText("Hospital ID: " + session.getHospitalId() +
                "\n(Share this ID with doctors when they register)");

        ivPhoto.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            photoPicker.launch(i);
        });

        btnUpdate.setOnClickListener(v -> updateProfile());
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());
        btnLogout.setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, RoleSelectActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });

        fetchProfileFromServer();
    }

    private void fetchProfileFromServer() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action",      "get_hospital_profile");
        params.put("hospital_id", String.valueOf(session.getHospitalId()));

        new AsyncHttpClient().get(ApiConstants.AUTH_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        JSONObject hosp = res.getJSONObject("hospital");
                        String name  = hosp.optString("hospital_name", "");
                        String email = hosp.optString("email", "");
                        String mob   = hosp.optString("mobile", "");
                        String addr  = hosp.optString("address", "");
                        String photo = hosp.optString("profile_photo", "");

                        etName.setText(name);
                        etEmail.setText(email);
                        etMobile.setText(mob);
                        etAddress.setText(addr);

                        session.updateName(name);
                        session.updateEmail(email);
                        session.updateMobile(mob);
                        session.updateAddress(addr);
                        session.updatePhoto(photo);
                        loadProfilePhoto(photo);
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                    populateFromSession();
                }
            }

            @Override
            public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progressBar.setVisibility(View.GONE);
                populateFromSession();
            }
        });
    }

    private void populateFromSession() {
        etName.setText(session.getUserName());
        etEmail.setText(session.getUserEmail());
        etMobile.setText(session.getUserMobile());
        etAddress.setText(session.getUserAddress());
        loadProfilePhoto(session.getUserPhoto());
    }

    private void loadProfilePhoto(String rawPath) {
        if (rawPath == null || rawPath.isEmpty()) return;
        String url = SessionManager.buildPhotoUrl(rawPath);
        if (url.isEmpty()) return;
        Glide.with(this)
                .load(url)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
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

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnUpdate.setEnabled(false);

        RequestParams params = new RequestParams();
        params.put("action",  "update_profile");
        params.put("role",    "hospital");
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
            public void onSuccess(int s, Header[] h, byte[] b) {
                progressBar.setVisibility(View.GONE);
                btnUpdate.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(b));
                    Toast.makeText(HospitalProfileActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                    if (res.getBoolean("success")) {
                        session.updateName(name);
                        session.updateEmail(email);
                        session.updateMobile(mobile);
                        session.updateAddress(address);
                        String newPath = res.optString("photo_path", "");
                        if (!newPath.isEmpty()) session.updatePhoto(newPath);
                        newPhotoUri = null;
                        fetchProfileFromServer();
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progressBar.setVisibility(View.GONE);
                btnUpdate.setEnabled(true);
                Toast.makeText(HospitalProfileActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showChangePasswordDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText etOld = view.findViewById(R.id.etOldPassword);
        EditText etNew = view.findViewById(R.id.etNewPassword);
        EditText etCon = view.findViewById(R.id.etConfirmPassword);
        new AlertDialog.Builder(this)
                .setTitle("Change Password").setView(view)
                .setPositiveButton("Change", (d, w) -> {
                    String op = etOld.getText().toString().trim();
                    String np = etNew.getText().toString().trim();
                    String cp = etCon.getText().toString().trim();
                    if (op.isEmpty() || np.isEmpty() || !np.equals(cp)) {
                        Toast.makeText(this, "Check all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RequestParams p = new RequestParams();
                    p.put("action","change_password"); p.put("role","hospital");
                    p.put("user_id", String.valueOf(session.getUserId()));
                    p.put("old_password", op); p.put("new_password", np);
                    new AsyncHttpClient().post(ApiConstants.AUTH_URL, p, new AsyncHttpResponseHandler() {
                        @Override public void onSuccess(int s2, Header[] h2, byte[] b2) {
                            try { Toast.makeText(HospitalProfileActivity.this,
                                    new JSONObject(new String(b2)).getString("message"), Toast.LENGTH_LONG).show();
                            } catch (JSONException e) { e.printStackTrace(); }
                        }
                        @Override public void onFailure(int s2, Header[] h2, byte[] b2, Throwable e) {}
                    });
                })
                .setNegativeButton("Cancel", null).show();
    }
}

package com.example.arogyalifequeueapplication.activities.auth;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import de.hdodenhof.circleimageview.CircleImageView;
import org.json.*;

import java.io.FileNotFoundException;
import java.io.InputStream;

public class PatientRegisterActivity extends AppCompatActivity {

    EditText etFullName, etMobile, etEmail, etAddress, etUsername, etPassword, etConfirmPassword;
    Button btnRegister;
    CircleImageView ivPhoto;
    Uri selectedImageUri;
    ProgressBar progressBar;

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
        setContentView(R.layout.activity_patient_register);

        ivPhoto          = findViewById(R.id.ivPhoto);
        etFullName       = findViewById(R.id.etFullName);
        etMobile         = findViewById(R.id.etMobile);
        etEmail          = findViewById(R.id.etEmail);
        etAddress        = findViewById(R.id.etAddress);
        etUsername       = findViewById(R.id.etUsername);
        etPassword       = findViewById(R.id.etPassword);
        etConfirmPassword= findViewById(R.id.etConfirmPassword);
        btnRegister      = findViewById(R.id.btnRegister);
        progressBar      = findViewById(R.id.progressBar);

        ivPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePicker.launch(intent);
        });

        btnRegister.setOnClickListener(v -> attemptRegister());

        TextView tvLogin = findViewById(R.id.tvLogin);
        tvLogin.setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        String fullName  = etFullName.getText().toString().trim();
        String mobile    = etMobile.getText().toString().trim();
        String email     = etEmail.getText().toString().trim();
        String address   = etAddress.getText().toString().trim();
        String username  = etUsername.getText().toString().trim();
        String password  = etPassword.getText().toString().trim();
        String confirm   = etConfirmPassword.getText().toString().trim();

        if (fullName.isEmpty() || mobile.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.equals(confirm)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(android.view.View.VISIBLE);
        btnRegister.setEnabled(false);

        RequestParams params = new RequestParams();
        params.put("action",    "patient_register");
        params.put("full_name", fullName);
        params.put("mobile",    mobile);
        params.put("email",     email);
        params.put("address",   address);
        params.put("username",  username);
        params.put("password",  password);

        if (selectedImageUri != null) {
            try {
                InputStream is = getContentResolver().openInputStream(selectedImageUri);
                params.put("profile_photo", is, "profile.jpg", "image/jpeg");
            } catch (FileNotFoundException e) {
                e.printStackTrace();
            }
        }

        AsyncHttpClient client = new AsyncHttpClient();
        client.post(ApiConstants.AUTH_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(android.view.View.GONE);
                btnRegister.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    Toast.makeText(PatientRegisterActivity.this, res.getString("message"), Toast.LENGTH_LONG).show();
                    if (res.getBoolean("success")) {
                        finish();
                    }
                } catch (JSONException e) {
                    Toast.makeText(PatientRegisterActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(android.view.View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(PatientRegisterActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

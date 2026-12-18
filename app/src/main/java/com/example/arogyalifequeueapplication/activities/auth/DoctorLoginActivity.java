package com.example.arogyalifequeueapplication.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.activities.doctor.DoctorHomeActivity;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class DoctorLoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin;
    TextView tvRegister;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText("Doctor Login");
        tvTitle.setTextColor(getResources().getColor(R.color.colorDoctor, null));

        etUsername  = findViewById(R.id.etUsername);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        tvRegister  = findViewById(R.id.tvRegister);
        progressBar = findViewById(R.id.progressBar);

        btnLogin.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                getResources().getColor(R.color.colorDoctor, null)));

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, DoctorRegisterActivity.class)));
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter credentials", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(android.view.View.VISIBLE);
        btnLogin.setEnabled(false);

        RequestParams params = new RequestParams();
        params.put("action",   "doctor_login");
        params.put("username", username);
        params.put("password", password);

        AsyncHttpClient client = new AsyncHttpClient();
        client.post(ApiConstants.AUTH_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(android.view.View.GONE);
                btnLogin.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONObject doctor = res.getJSONObject("doctor");
                        SessionManager session = new SessionManager(DoctorLoginActivity.this);
                        session.saveSession(
                                "doctor",
                                doctor.getInt("id"),
                                doctor.getString("full_name"),
                                doctor.getString("email"),
                                doctor.getString("mobile"),
                                doctor.optString("address", ""),
                                doctor.optString("profile_photo", "")
                        );
                        session.setHospitalId(doctor.optInt("hospital_id", 0));
                        Intent intent = new Intent(DoctorLoginActivity.this, DoctorHomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else {
                        Toast.makeText(DoctorLoginActivity.this, res.getString("message"), Toast.LENGTH_LONG).show();
                    }
                } catch (JSONException e) {
                    Toast.makeText(DoctorLoginActivity.this, "Parse error", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(android.view.View.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(DoctorLoginActivity.this, "Network error", Toast.LENGTH_LONG).show();
            }
        });
    }
}

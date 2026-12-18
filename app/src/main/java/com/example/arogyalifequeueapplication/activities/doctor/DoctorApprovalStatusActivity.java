package com.example.arogyalifequeueapplication.activities.doctor;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

/**
 * Allows a doctor who registered but is pending approval to check their status
 * without needing to be logged in. Accessible from the Doctor Login screen.
 */
public class DoctorApprovalStatusActivity extends AppCompatActivity {

    EditText etUsername;
    Button btnCheck;
    ProgressBar progressBar;
    LinearLayout layoutResult;
    TextView tvStatusIcon, tvStatusTitle, tvStatusMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_approval_status);
        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Check Approval Status");

        etUsername    = findViewById(R.id.etUsername);
        btnCheck      = findViewById(R.id.btnCheck);
        progressBar   = findViewById(R.id.progressBar);
        layoutResult  = findViewById(R.id.layoutResult);
        tvStatusIcon  = findViewById(R.id.tvStatusIcon);
        tvStatusTitle = findViewById(R.id.tvStatusTitle);
        tvStatusMessage = findViewById(R.id.tvStatusMessage);

        btnCheck.setOnClickListener(v -> checkStatus());
    }

    private void checkStatus() {
        String username = etUsername.getText().toString().trim();
        if (username.isEmpty()) {
            Toast.makeText(this, "Enter your username", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnCheck.setEnabled(false);
        layoutResult.setVisibility(View.GONE);

        RequestParams params = new RequestParams();
        params.put("action",   "check_doctor_status");
        params.put("username", username);

        new AsyncHttpClient().get(ApiConstants.DOCTOR_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                btnCheck.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    layoutResult.setVisibility(View.VISIBLE);

                    if (!res.getBoolean("success")) {
                        tvStatusIcon.setText("❓");
                        tvStatusTitle.setText("Username Not Found");
                        tvStatusMessage.setText("No doctor account found with username: " + username +
                                "\n\nPlease check your username or register first.");
                        layoutResult.setBackgroundColor(getResources().getColor(R.color.colorLightGray, null));
                        return;
                    }

                    int approvalStatus = res.getInt("is_approved");
                    String doctorName  = res.optString("full_name", "");
                    String hospitalName= res.optString("hospital_name", "Not assigned");

                    switch (approvalStatus) {
                        case 0: // Pending
                            tvStatusIcon.setText("⏳");
                            tvStatusTitle.setText("Approval Pending");
                            tvStatusMessage.setText(
                                    "Hello Dr. " + doctorName + ",\n\n" +
                                    "Your registration is currently under review by the hospital admin at " + hospitalName + ".\n\n" +
                                    "You will receive a notification here once a decision has been made.\n\n" +
                                    "Please check back later.");
                            layoutResult.setBackgroundColor(0xFFFFF9C4);
                            break;

                        case 1: // Approved
                            tvStatusIcon.setText("✅");
                            tvStatusTitle.setText("Registration Approved!");
                            tvStatusMessage.setText(
                                    "Congratulations Dr. " + doctorName + "!\n\n" +
                                    "Your account has been approved by " + hospitalName + ".\n\n" +
                                    "You can now go back and login with your username and password.");
                            layoutResult.setBackgroundColor(0xFFE8F5E9);
                            break;

                        case 2: // Rejected
                            tvStatusIcon.setText("❌");
                            tvStatusTitle.setText("Registration Rejected");
                            tvStatusMessage.setText(
                                    "Sorry Dr. " + doctorName + ",\n\n" +
                                    "Your registration was rejected by the hospital admin at " + hospitalName + ".\n\n" +
                                    "Please contact the hospital directly for more information, or register again with a different hospital.");
                            layoutResult.setBackgroundColor(0xFFFFEBEE);
                            break;

                        default:
                            tvStatusIcon.setText("❓");
                            tvStatusTitle.setText("Unknown Status");
                            tvStatusMessage.setText("Please contact your hospital admin.");
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(DoctorApprovalStatusActivity.this, "Error reading response", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                btnCheck.setEnabled(true);
                Toast.makeText(DoctorApprovalStatusActivity.this, "Network error. Check connection.", Toast.LENGTH_LONG).show();
            }
        });
    }
}

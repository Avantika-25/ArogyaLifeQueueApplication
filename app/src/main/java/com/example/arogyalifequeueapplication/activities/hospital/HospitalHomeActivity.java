package com.example.arogyalifequeueapplication.activities.hospital;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.activities.common.RoleSelectActivity;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class HospitalHomeActivity extends AppCompatActivity {

    SessionManager session;
    TextView tvHospitalName, tvPendingDoctors, tvActiveEmergencies, tvAmbulances;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_home);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Hospital Admin");

        session           = new SessionManager(this);
        tvHospitalName    = findViewById(R.id.tvHospitalName);
        tvPendingDoctors  = findViewById(R.id.tvPendingDoctors);
        tvActiveEmergencies = findViewById(R.id.tvActiveEmergencies);
        tvAmbulances      = findViewById(R.id.tvAmbulances);

        tvHospitalName.setText(session.getUserName());

        // Navigation cards
        findViewById(R.id.cardEmergencies).setOnClickListener(v ->
                startActivity(new Intent(this, HospitalEmergencyActivity.class)));
        findViewById(R.id.cardQueue).setOnClickListener(v ->
                startActivity(new Intent(this, BedAllocationDashboardActivity.class)));
        findViewById(R.id.cardDoctors).setOnClickListener(v ->
                startActivity(new Intent(this, ManageDoctorsActivity.class)));
        findViewById(R.id.cardAmbulances).setOnClickListener(v ->
                startActivity(new Intent(this, ManageAmbulancesActivity.class)));
        findViewById(R.id.cardLearning).setOnClickListener(v ->
                startActivity(new Intent(this, ManageLearningActivity.class)));
        findViewById(R.id.cardProfile).setOnClickListener(v ->
                startActivity(new Intent(this, HospitalProfileActivity.class)));

        loadStats();
    }

    private void loadStats() {
        int hospitalId = session.getHospitalId();

        // Load pending doctors count
        RequestParams p1 = new RequestParams();
        p1.put("action",      "get_pending_doctors");
        p1.put("hospital_id", String.valueOf(hospitalId));
        new AsyncHttpClient().get(ApiConstants.DOCTOR_URL, p1, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        int cnt = res.getJSONArray("doctors").length();
                        tvPendingDoctors.setText(cnt + " Pending");
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });

        // Load active emergencies count
        RequestParams p2 = new RequestParams();
        p2.put("action",      "get_emergencies_hospital");
        p2.put("hospital_id", String.valueOf(hospitalId));
        p2.put("status",      "pending");
        new AsyncHttpClient().get(ApiConstants.EMERGENCY_URL, p2, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        int cnt = res.getJSONArray("emergencies").length();
                        tvActiveEmergencies.setText(cnt + " Active");
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });

        // Load ambulances count
        RequestParams p3 = new RequestParams();
        p3.put("action",      "get_ambulances");
        p3.put("hospital_id", String.valueOf(hospitalId));
        new AsyncHttpClient().get(ApiConstants.AMBULANCE_URL, p3, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        int cnt = res.getJSONArray("ambulances").length();
                        tvAmbulances.setText(cnt + " Total");
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_patient, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            session.logout();
            Intent intent = new Intent(this, RoleSelectActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}

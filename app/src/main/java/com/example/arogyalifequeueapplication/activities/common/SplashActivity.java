package com.example.arogyalifequeueapplication.activities.common;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.example.arogyalifequeueapplication.activities.patient.PatientHomeActivity;
import com.example.arogyalifequeueapplication.activities.doctor.DoctorHomeActivity;
import com.example.arogyalifequeueapplication.activities.hospital.HospitalHomeActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            Intent intent;
            if (session.isLoggedIn()) {
                String role = session.getRole();
                switch (role) {
                    case "doctor":   intent = new Intent(this, DoctorHomeActivity.class);   break;
                    case "hospital": intent = new Intent(this, HospitalHomeActivity.class); break;
                    default:         intent = new Intent(this, PatientHomeActivity.class);  break;
                }
            } else {
                intent = new Intent(this, RoleSelectActivity.class);
            }
            startActivity(intent);
            finish();
        }, 2000);
    }
}

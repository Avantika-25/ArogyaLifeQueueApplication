package com.example.arogyalifequeueapplication.activities.common;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.activities.auth.PatientLoginActivity;
import com.example.arogyalifequeueapplication.activities.auth.DoctorLoginActivity;
import com.example.arogyalifequeueapplication.activities.auth.HospitalLoginActivity;

public class RoleSelectActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_select);

        Button btnPatient  = findViewById(R.id.btnPatient);
        Button btnDoctor   = findViewById(R.id.btnDoctor);
        Button btnHospital = findViewById(R.id.btnHospital);

        btnPatient.setOnClickListener(v ->
                startActivity(new Intent(this, PatientLoginActivity.class)));

        btnDoctor.setOnClickListener(v ->
                startActivity(new Intent(this, DoctorLoginActivity.class)));

        btnHospital.setOnClickListener(v ->
                startActivity(new Intent(this, HospitalLoginActivity.class)));
    }
}

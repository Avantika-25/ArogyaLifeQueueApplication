package com.example.arogyalifequeueapplication.activities.patient;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class CertificatesActivity extends AppCompatActivity {

    LinearLayout llCerts;
    ProgressBar progressBar;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_certificates);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("🏆 My Certificates");

        session     = new SessionManager(this);
        llCerts     = findViewById(R.id.llCerts);
        progressBar = findViewById(R.id.progressBar);
        loadCertificates();
    }

    private void loadCertificates() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action",     "get_certificates");
        params.put("patient_id", String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray certs = res.getJSONArray("certificates");
                        llCerts.removeAllViews();
                        if (certs.length() == 0) {
                            TextView tv = new TextView(CertificatesActivity.this);
                            tv.setText("No certificates yet. Complete quizzes to earn certificates!");
                            tv.setTextSize(14);
                            tv.setPadding(24, 40, 24, 0);
                            llCerts.addView(tv);
                            return;
                        }
                        for (int i = 0; i < certs.length(); i++) {
                            JSONObject c = certs.getJSONObject(i);
                            View card = getLayoutInflater().inflate(R.layout.item_certificate, llCerts, false);
                            ((TextView) card.findViewById(R.id.tvCertTitle)).setText(c.getString("video_title"));
                            ((TextView) card.findViewById(R.id.tvCertScore)).setText("Score: " + c.getInt("score") + "%");
                            ((TextView) card.findViewById(R.id.tvCertDate)).setText("Issued: " + c.getString("issued_at").substring(0, 10));
                            llCerts.addView(card);
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(CertificatesActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

package com.example.arogyalifequeueapplication.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class PatientLearningActivity extends AppCompatActivity {

    RecyclerView rvVideos;
    ProgressBar progressBar;
    Button btnCertificates;
    SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_learning);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("🎓 Learning Center");

        session         = new SessionManager(this);
        rvVideos        = findViewById(R.id.rvVideos);
        progressBar     = findViewById(R.id.progressBar);
        btnCertificates = findViewById(R.id.btnCertificates);

        rvVideos.setLayoutManager(new LinearLayoutManager(this));

        btnCertificates.setOnClickListener(v ->
                startActivity(new Intent(this, CertificatesActivity.class)));

        loadVideos();
    }

    private void loadVideos() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams("action", "get_videos");
        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray videos = res.getJSONArray("videos");
                        setupVideoList(videos);
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PatientLearningActivity.this, "Failed to load videos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupVideoList(JSONArray videos) {
        // Use a simple ListView-style approach via LinearLayout for simplicity
        LinearLayout llVideos = findViewById(R.id.llVideos);
        llVideos.removeAllViews();
        for (int i = 0; i < videos.length(); i++) {
            try {
                JSONObject v = videos.getJSONObject(i);
                View card = getLayoutInflater().inflate(R.layout.item_video, llVideos, false);
                ((TextView) card.findViewById(R.id.tvVideoTitle)).setText(v.getString("title"));
                ((TextView) card.findViewById(R.id.tvVideoDesc)).setText(v.optString("description", ""));
                final int videoId   = v.getInt("id");
                final String videoUrl = v.optString("video_url", "");
                final String title  = v.getString("title");
                card.findViewById(R.id.btnWatch).setOnClickListener(view -> {
                    // Open video URL in browser/YouTube
                    if (!videoUrl.isEmpty()) {
                        Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(videoUrl));
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "No video URL available", Toast.LENGTH_SHORT).show();
                    }
                });
                card.findViewById(R.id.btnTakeQuiz).setOnClickListener(view -> {
                    Intent intent = new Intent(PatientLearningActivity.this, QuizActivity.class);
                    intent.putExtra("video_id",    videoId);
                    intent.putExtra("video_title", title);
                    startActivity(intent);
                });
                llVideos.addView(card);
            } catch (JSONException e) { e.printStackTrace(); }
        }
    }
}

package com.example.arogyalifequeueapplication.activities.patient;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;

public class ArticleDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_article_detail);

        String title       = getIntent().getStringExtra("title");
        String disease     = getIntent().getStringExtra("disease");
        String causes      = getIntent().getStringExtra("causes");
        String precautions = getIntent().getStringExtra("precautions");
        String prevention  = getIntent().getStringExtra("prevention");
        String videoUrl    = getIntent().getStringExtra("video_url");

        if (getSupportActionBar() != null) getSupportActionBar().setTitle(title);

        ((TextView) findViewById(R.id.tvTitle)).setText(title);
        ((TextView) findViewById(R.id.tvDisease)).setText("Disease: " + disease);
        ((TextView) findViewById(R.id.tvCauses)).setText(causes != null ? causes : "N/A");
        ((TextView) findViewById(R.id.tvPrecautions)).setText(precautions != null ? precautions : "N/A");
        ((TextView) findViewById(R.id.tvPrevention)).setText(prevention != null ? prevention : "N/A");

        Button btnVideo = findViewById(R.id.btnWatchVideo);
        if (videoUrl != null && !videoUrl.isEmpty()) {
            btnVideo.setVisibility(android.view.View.VISIBLE);
            btnVideo.setOnClickListener(v ->
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))));
        } else {
            btnVideo.setVisibility(android.view.View.GONE);
        }
    }
}

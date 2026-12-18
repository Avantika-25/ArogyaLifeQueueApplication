package com.example.arogyalifequeueapplication.activities.patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.activities.common.RoleSelectActivity;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class PatientHomeActivity extends AppCompatActivity {

    SessionManager session;
    TextView tvWelcome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_home);

        session   = new SessionManager(this);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvWelcome.setText("Hello, " + session.getUserName() + " 👋");

        setupBottomNav();
        setupQuickCards();
        loadArticles();
    }

    private void setupBottomNav() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_emergency) {
                startActivity(new Intent(this, PatientEmergencyActivity.class));
                return true;
            }
            if (id == R.id.nav_consult) {
                startActivity(new Intent(this, PatientConsultantActivity.class));
                return true;
            }
            if (id == R.id.nav_learn) {
                startActivity(new Intent(this, PatientLearningActivity.class));
                return true;
            }
            if (id == R.id.nav_profile) {
                startActivity(new Intent(this, PatientProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupQuickCards() {
        // Emergency card
        findViewById(R.id.cardEmergency).setOnClickListener(v ->
                startActivity(new Intent(this, PatientEmergencyActivity.class)));

        // Consultant card
        findViewById(R.id.cardConsult).setOnClickListener(v ->
                startActivity(new Intent(this, PatientConsultantActivity.class)));

        // Learning card
        findViewById(R.id.cardLearn).setOnClickListener(v ->
                startActivity(new Intent(this, PatientLearningActivity.class)));
    }

    private void loadArticles() {
        RequestParams params = new RequestParams("action", "get_articles");
        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray articles = res.getJSONArray("articles");
                        LinearLayout llArticles = findViewById(R.id.llArticles);
                        llArticles.removeAllViews();
                        for (int i = 0; i < Math.min(articles.length(), 3); i++) {
                            JSONObject a = articles.getJSONObject(i);
                            View card = getLayoutInflater().inflate(R.layout.item_article_mini, llArticles, false);
                            ((TextView) card.findViewById(R.id.tvArticleTitle)).setText(a.getString("title"));
                            ((TextView) card.findViewById(R.id.tvDisease)).setText(a.optString("disease", ""));
                            final JSONObject article = a;
                            card.setOnClickListener(v -> {
                                Intent intent = new Intent(PatientHomeActivity.this, ArticleDetailActivity.class);
                                intent.putExtra("title",       article.optString("title"));
                                intent.putExtra("disease",     article.optString("disease"));
                                intent.putExtra("causes",      article.optString("causes"));
                                intent.putExtra("precautions", article.optString("precautions"));
                                intent.putExtra("prevention",  article.optString("prevention"));
                                intent.putExtra("video_url",   article.optString("video_url"));
                                startActivity(intent);
                            });
                            llArticles.addView(card);
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {}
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
}

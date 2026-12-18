package com.example.arogyalifequeueapplication.activities.hospital;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;
import cz.msebera.android.httpclient.Header;
import org.json.*;

public class ManageLearningActivity extends AppCompatActivity {

    SessionManager session;
    LinearLayout llVideos, llArticles;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_learning);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Learning Content");

        session     = new SessionManager(this);
        llVideos    = findViewById(R.id.llVideos);
        llArticles  = findViewById(R.id.llArticles);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.btnAddVideo).setOnClickListener(v -> showAddVideoDialog());
        findViewById(R.id.btnAddArticle).setOnClickListener(v -> showAddArticleDialog());

        loadVideos();
        loadArticles();
    }

    private void loadVideos() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams("action", "get_videos");
        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        JSONArray videos = res.getJSONArray("videos");
                        llVideos.removeAllViews();
                        for (int i = 0; i < videos.length(); i++) {
                            JSONObject v = videos.getJSONObject(i);
                            View card = getLayoutInflater().inflate(R.layout.item_video_admin, llVideos, false);
                            ((TextView) card.findViewById(R.id.tvTitle)).setText(v.getString("title"));
                            ((TextView) card.findViewById(R.id.tvDesc)).setText(v.optString("description",""));
                            ((TextView) card.findViewById(R.id.tvUrl)).setText(v.optString("video_url","No URL"));
                            final int videoId  = v.getInt("id");
                            final String title = v.getString("title");
                            card.findViewById(R.id.btnAddQuiz).setOnClickListener(view ->
                                    showAddQuizDialog(videoId, title));
                            llVideos.addView(card);
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progressBar.setVisibility(View.GONE);
            }
        });
    }

    private void loadArticles() {
        RequestParams params = new RequestParams("action", "get_articles");
        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                try {
                    JSONObject res = new JSONObject(new String(b));
                    if (res.getBoolean("success")) {
                        JSONArray articles = res.getJSONArray("articles");
                        llArticles.removeAllViews();
                        for (int i = 0; i < articles.length(); i++) {
                            JSONObject a = articles.getJSONObject(i);
                            View card = getLayoutInflater().inflate(R.layout.item_article_admin, llArticles, false);
                            ((TextView) card.findViewById(R.id.tvTitle)).setText(a.getString("title"));
                            ((TextView) card.findViewById(R.id.tvDisease)).setText(a.optString("disease",""));
                            llArticles.addView(card);
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }

    private void showAddVideoDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_video, null);
        EditText etTitle = view.findViewById(R.id.etTitle);
        EditText etDesc  = view.findViewById(R.id.etDesc);
        EditText etUrl   = view.findViewById(R.id.etVideoUrl);
        EditText etThumb = view.findViewById(R.id.etThumbnail);

        new AlertDialog.Builder(this)
                .setTitle("Add Learning Video")
                .setView(view)
                .setPositiveButton("Add", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String desc  = etDesc.getText().toString().trim();
                    String url   = etUrl.getText().toString().trim();
                    String thumb = etThumb.getText().toString().trim();
                    if (title.isEmpty() || url.isEmpty()) {
                        Toast.makeText(this, "Title and URL required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RequestParams params = new RequestParams();
                    params.put("action",        "add_video");
                    params.put("title",         title);
                    params.put("description",   desc);
                    params.put("video_url",     url);
                    params.put("thumbnail_url", thumb);
                    params.put("hospital_id",   String.valueOf(session.getHospitalId()));
                    new AsyncHttpClient().post(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
                        @Override public void onSuccess(int s, Header[] h, byte[] b) {
                            try {
                                JSONObject res = new JSONObject(new String(b));
                                Toast.makeText(ManageLearningActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                                if (res.getBoolean("success")) loadVideos();
                            } catch (JSONException ex) { ex.printStackTrace(); }
                        }
                        @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                            Toast.makeText(ManageLearningActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void showAddQuizDialog(int videoId, String videoTitle) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_quiz, null);
        EditText etQuestion = view.findViewById(R.id.etQuestion);
        EditText etOptA = view.findViewById(R.id.etOptionA);
        EditText etOptB = view.findViewById(R.id.etOptionB);
        EditText etOptC = view.findViewById(R.id.etOptionC);
        EditText etOptD = view.findViewById(R.id.etOptionD);
        Spinner spCorrect = view.findViewById(R.id.spCorrect);

        String[] options = {"A","B","C","D"};
        spCorrect.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, options));

        new AlertDialog.Builder(this)
                .setTitle("Add Quiz Question for: " + videoTitle)
                .setView(view)
                .setPositiveButton("Add", (d, w) -> {
                    String question = etQuestion.getText().toString().trim();
                    String optA = etOptA.getText().toString().trim();
                    String optB = etOptB.getText().toString().trim();
                    String optC = etOptC.getText().toString().trim();
                    String optD = etOptD.getText().toString().trim();
                    String correct = spCorrect.getSelectedItem().toString();
                    if (question.isEmpty() || optA.isEmpty() || optB.isEmpty()) {
                        Toast.makeText(this, "Fill at least question, A and B options", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RequestParams params = new RequestParams();
                    params.put("action",         "add_quiz_question");
                    params.put("video_id",       String.valueOf(videoId));
                    params.put("question",       question);
                    params.put("option_a",       optA);
                    params.put("option_b",       optB);
                    params.put("option_c",       optC);
                    params.put("option_d",       optD);
                    params.put("correct_option", correct);
                    new AsyncHttpClient().post(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
                        @Override public void onSuccess(int s, Header[] h, byte[] b) {
                            try {
                                JSONObject res = new JSONObject(new String(b));
                                Toast.makeText(ManageLearningActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                            } catch (JSONException ex) { ex.printStackTrace(); }
                        }
                        @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
                    });
                })
                .setNegativeButton("Cancel", null).show();
    }

    private void showAddArticleDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_article, null);
        EditText etTitle       = view.findViewById(R.id.etTitle);
        EditText etDisease     = view.findViewById(R.id.etDisease);
        EditText etCauses      = view.findViewById(R.id.etCauses);
        EditText etPrecautions = view.findViewById(R.id.etPrecautions);
        EditText etPrevention  = view.findViewById(R.id.etPrevention);
        EditText etVideoUrl    = view.findViewById(R.id.etVideoUrl);

        new AlertDialog.Builder(this)
                .setTitle("Add Health Article")
                .setView(view)
                .setPositiveButton("Add", (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, "Title required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    RequestParams params = new RequestParams();
                    params.put("action",       "add_article");
                    params.put("title",        title);
                    params.put("disease",      etDisease.getText().toString().trim());
                    params.put("causes",       etCauses.getText().toString().trim());
                    params.put("precautions",  etPrecautions.getText().toString().trim());
                    params.put("prevention",   etPrevention.getText().toString().trim());
                    params.put("video_url",    etVideoUrl.getText().toString().trim());
                    params.put("hospital_id",  String.valueOf(session.getHospitalId()));
                    new AsyncHttpClient().post(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
                        @Override public void onSuccess(int s, Header[] h, byte[] b) {
                            try {
                                JSONObject res = new JSONObject(new String(b));
                                Toast.makeText(ManageLearningActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                                if (res.getBoolean("success")) loadArticles();
                            } catch (JSONException ex) { ex.printStackTrace(); }
                        }
                        @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
                    });
                })
                .setNegativeButton("Cancel", null).show();
    }
}

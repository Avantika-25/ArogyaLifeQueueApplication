package com.example.arogyalifequeueapplication.activities.patient;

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
import java.util.*;

public class QuizActivity extends AppCompatActivity {

    int videoId;
    String videoTitle;
    SessionManager session;
    LinearLayout llQuestions;
    Button btnSubmit;
    ProgressBar progressBar;
    JSONArray questionArray;
    // answers map: question_id -> selected option (A/B/C/D)
    Map<Integer, String> answers = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        videoId    = getIntent().getIntExtra("video_id", 0);
        videoTitle = getIntent().getStringExtra("video_title");
        session    = new SessionManager(this);

        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("Quiz: " + videoTitle);

        llQuestions = findViewById(R.id.llQuestions);
        btnSubmit   = findViewById(R.id.btnSubmit);
        progressBar = findViewById(R.id.progressBar);

        btnSubmit.setOnClickListener(v -> submitQuiz());
        loadQuiz();
    }

    private void loadQuiz() {
        progressBar.setVisibility(View.VISIBLE);
        RequestParams params = new RequestParams();
        params.put("action",   "get_quiz");
        params.put("video_id", String.valueOf(videoId));

        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        questionArray = res.getJSONArray("questions");
                        if (questionArray.length() == 0) {
                            Toast.makeText(QuizActivity.this, "No quiz available for this video yet.", Toast.LENGTH_LONG).show();
                            finish();
                            return;
                        }
                        renderQuestions(questionArray);
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(QuizActivity.this, "Failed to load quiz", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderQuestions(JSONArray questions) throws JSONException {
        llQuestions.removeAllViews();
        for (int i = 0; i < questions.length(); i++) {
            JSONObject q = questions.getJSONObject(i);
            final int qId = q.getInt("id");

            View qView = getLayoutInflater().inflate(R.layout.item_quiz_question, llQuestions, false);
            TextView tvQuestion = qView.findViewById(R.id.tvQuestion);
            RadioGroup rgOptions = qView.findViewById(R.id.rgOptions);
            RadioButton rbA = qView.findViewById(R.id.rbA);
            RadioButton rbB = qView.findViewById(R.id.rbB);
            RadioButton rbC = qView.findViewById(R.id.rbC);
            RadioButton rbD = qView.findViewById(R.id.rbD);

            tvQuestion.setText((i + 1) + ". " + q.getString("question"));
            rbA.setText("A. " + q.optString("option_a", ""));
            rbB.setText("B. " + q.optString("option_b", ""));
            rbC.setText("C. " + q.optString("option_c", ""));
            rbD.setText("D. " + q.optString("option_d", ""));

            rgOptions.setOnCheckedChangeListener((group, checkedId) -> {
                String selected = "A";
                if (checkedId == R.id.rbB) selected = "B";
                else if (checkedId == R.id.rbC) selected = "C";
                else if (checkedId == R.id.rbD) selected = "D";
                answers.put(qId, selected);
            });

            llQuestions.addView(qView);
        }
        btnSubmit.setVisibility(View.VISIBLE);
    }

    private void submitQuiz() {
        if (questionArray != null && answers.size() < questionArray.length()) {
            Toast.makeText(this, "Please answer all questions", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);

        // Build answers JSON
        JSONObject answersJson = new JSONObject();
        for (Map.Entry<Integer, String> entry : answers.entrySet()) {
            try { answersJson.put(String.valueOf(entry.getKey()), entry.getValue()); }
            catch (JSONException e) { e.printStackTrace(); }
        }

        RequestParams params = new RequestParams();
        params.put("action",     "submit_quiz");
        params.put("patient_id", String.valueOf(session.getUserId()));
        params.put("video_id",   String.valueOf(videoId));
        params.put("answers",    answersJson.toString());

        new AsyncHttpClient().post(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    int score   = res.optInt("score", 0);
                    boolean pass= res.optBoolean("passed", false);
                    int correct = res.optInt("correct", 0);
                    int total   = res.optInt("total", 0);

                    String title  = pass ? "🎉 Congratulations!" : "😔 Not Passed";
                    String msg = "Score: " + score + "% (" + correct + "/" + total + " correct)\n\n"
                            + (pass ? "You passed! Certificate has been issued. View in 'My Certificates'."
                                    : "You need 70% to pass. Watch the video again and retry.");

                    new AlertDialog.Builder(QuizActivity.this)
                            .setTitle(title)
                            .setMessage(msg)
                            .setPositiveButton("OK", (d, w) -> { if (pass) finish(); })
                            .show();
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                Toast.makeText(QuizActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

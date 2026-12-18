package com.example.arogyalifequeueapplication.activities.patient;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.adapters.ChatAdapter;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.models.ChatMessage;
import com.loopj.android.http.*;

import org.json.JSONObject;
import java.util.*;
import cz.msebera.android.httpclient.Header;

public class PatientConsultantActivity extends AppCompatActivity {

    RecyclerView rvChat;
    EditText etMessage;
    ImageButton btnSend;
    ProgressBar progressBar;

    ChatAdapter adapter;
    List<ChatMessage> messages = new ArrayList<>();

    String role = "patient"; // important

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_consultant);

        
        if (getSupportActionBar() != null)
            getSupportActionBar().setTitle("💬 Medical Consultant");

        rvChat = findViewById(R.id.rvChat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        progressBar = findViewById(R.id.progressChat);

        // setup recycler
        rvChat.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatAdapter(messages);
        rvChat.setAdapter(adapter);

        // welcome message
        addBotMessage("👋 Hello! I'm your AI Medical Assistant.\n\n" +
                "You can ask:\n" +
                "• Symptoms\n• Diseases\n• First aid\n• Health tips\n\n" +
                "Example:\n'fever treatment'\n'chest pain'\n'diabetes diet'");

        btnSend.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String question = etMessage.getText().toString().trim();
        if (question.isEmpty()) return;

        addUserMessage(question);
        etMessage.setText("");

        progressBar.setVisibility(View.VISIBLE);
        btnSend.setEnabled(false);

        RequestParams params = new RequestParams();
        params.put("question", question);
        params.put("role", role);

        new AsyncHttpClient().post(ApiConstants.MEDICAL_CHATBOT_URL, params,
                new JsonHttpResponseHandler() {

                    @Override
                    public void onSuccess(int statusCode, Header[] headers, JSONObject response) {
                        progressBar.setVisibility(View.GONE);
                        btnSend.setEnabled(true);

                        try {
                            String status = response.getString("status");

                            if ("success".equals(status)) {
                                String answer = response.getString("answer");

                                // add medical disclaimer
                                answer += "\n\n⚕️ This is general information only. Consult a doctor for proper diagnosis.";

                                addBotMessage(answer);
                            } else {
                                addBotMessage("⚠️ Something went wrong. Try again.");
                            }

                        } catch (Exception e) {
                            addBotMessage("Error reading response.");
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onFailure(int statusCode, Header[] headers, Throwable throwable, JSONObject errorResponse) {
                        progressBar.setVisibility(View.GONE);
                        btnSend.setEnabled(true);
                        addBotMessage("🌐 Network error. Check your connection.");
                    }
                });
    }

    private void addUserMessage(String msg) {
        messages.add(new ChatMessage(msg, true));
        adapter.notifyItemInserted(messages.size() - 1);
        rvChat.scrollToPosition(messages.size() - 1);
    }

    private void addBotMessage(String msg) {
        messages.add(new ChatMessage(msg, false));
        adapter.notifyItemInserted(messages.size() - 1);
        rvChat.scrollToPosition(messages.size() - 1);
    }
}
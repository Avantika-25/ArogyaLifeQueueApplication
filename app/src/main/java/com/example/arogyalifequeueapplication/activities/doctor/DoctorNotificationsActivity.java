package com.example.arogyalifequeueapplication.activities.doctor;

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

public class DoctorNotificationsActivity extends AppCompatActivity {

    SessionManager session;
    LinearLayout llNotifications;
    ProgressBar progressBar;
    TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doctor_notifications);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("🔔 Notifications");

        session           = new SessionManager(this);
        llNotifications   = findViewById(R.id.llNotifications);
        progressBar       = findViewById(R.id.progressBar);
        tvEmpty           = findViewById(R.id.tvEmpty);

        loadNotifications();
    }

    private void loadNotifications() {
        progressBar.setVisibility(View.VISIBLE);

        RequestParams params = new RequestParams();
        params.put("action", "get_notifications");
        params.put("type",   "doctor");
        params.put("id",     String.valueOf(session.getUserId()));

        new AsyncHttpClient().get(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                progressBar.setVisibility(View.GONE);
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        JSONArray notifs = res.getJSONArray("notifications");
                        llNotifications.removeAllViews();

                        if (notifs.length() == 0) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            return;
                        }
                        tvEmpty.setVisibility(View.GONE);

                        for (int i = 0; i < notifs.length(); i++) {
                            JSONObject n = notifs.getJSONObject(i);
                            renderNotificationCard(n);
                            // Mark as read
                            markRead(n.getInt("id"));
                        }
                    }
                } catch (JSONException e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(DoctorNotificationsActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderNotificationCard(JSONObject n) throws JSONException {
        View card = getLayoutInflater().inflate(R.layout.item_notification, llNotifications, false);

        String title   = n.optString("title", "");
        String message = n.optString("message", "");
        String time    = n.optString("created_at", "").replace("T", " ");
        boolean isRead = n.optInt("is_read", 0) == 1;

        // Pick icon based on title content
        String icon = "🔔";
        int bgColor = R.color.notif_bg_default;
        if (title.toLowerCase().contains("approved")) {
            icon = "✅";
            bgColor = R.color.notif_bg_approved;
        } else if (title.toLowerCase().contains("reject")) {
            icon = "❌";
            bgColor = R.color.notif_bg_rejected;
        } else if (title.toLowerCase().contains("emergency")) {
            icon = "🚨";
            bgColor = R.color.notif_bg_emergency;
        }

        ((TextView) card.findViewById(R.id.tvIcon)).setText(icon);
        ((TextView) card.findViewById(R.id.tvTitle)).setText(title);
        ((TextView) card.findViewById(R.id.tvMessage)).setText(message);
        ((TextView) card.findViewById(R.id.tvTime)).setText(
                time.length() > 16 ? time.substring(0, 16) : time);

        // Dim read notifications slightly
        card.setAlpha(isRead ? 0.75f : 1.0f);

        // Highlight unread with a left accent
        View accent = card.findViewById(R.id.viewAccent);
        if (!isRead) {
            accent.setVisibility(View.VISIBLE);
        } else {
            accent.setVisibility(View.INVISIBLE);
        }

        llNotifications.addView(card);
    }

    private void markRead(int notifId) {
        RequestParams params = new RequestParams();
        params.put("action", "mark_notification_read");
        params.put("id",     String.valueOf(notifId));
        new AsyncHttpClient().post(ApiConstants.LEARNING_URL, params, new AsyncHttpResponseHandler() {
            @Override public void onSuccess(int s, Header[] h, byte[] b) {}
            @Override public void onFailure(int s, Header[] h, byte[] b, Throwable e) {}
        });
    }
}

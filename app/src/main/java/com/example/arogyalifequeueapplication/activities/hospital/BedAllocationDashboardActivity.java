package com.example.arogyalifequeueapplication.activities.hospital;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.arogyalifequeueapplication.R;
import com.example.arogyalifequeueapplication.api.ApiConstants;
import com.example.arogyalifequeueapplication.utils.SessionManager;
import com.loopj.android.http.*;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

public class BedAllocationDashboardActivity extends AppCompatActivity {

    TextView tvTotal, tvAvailable, tvOccupied, tvEmergency;
    RecyclerView rvCategories, rvQueue;
    ProgressBar progress;

    SessionManager session;

    List<BedCategory> categories = new ArrayList<>();
    List<QueuePatient> queue = new ArrayList<>();

    CategoryAdapter categoryAdapter;
    QueueAdapter queueAdapter;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bed_allocation_dashboard);

        session = new SessionManager(this);

        tvTotal = findViewById(R.id.tv_total_beds);
        tvAvailable = findViewById(R.id.tv_available_beds);
        tvOccupied = findViewById(R.id.tv_occupied_beds);
        tvEmergency = findViewById(R.id.tv_emergency_beds);
        progress = findViewById(R.id.progress_bar);

        rvCategories = findViewById(R.id.rv_categories);
        rvQueue = findViewById(R.id.rv_queue);

        rvCategories.setLayoutManager(new LinearLayoutManager(this));
        rvQueue.setLayoutManager(new LinearLayoutManager(this));

        categoryAdapter = new CategoryAdapter(categories);
        queueAdapter = new QueueAdapter(queue, new QueueAdapter.OnPatientActionListener() {
            @Override
            public void onPatientClick(QueuePatient patient) {
                showAssignBedDialog(patient);
            }

            @Override
            public void onCompleteClick(QueuePatient patient) {
                completePatient(patient.id);
            }
        });

        rvCategories.setAdapter(categoryAdapter);
        rvQueue.setAdapter(queueAdapter);

        findViewById(R.id.btn_add_category).setOnClickListener(v -> showAddCategoryDialog());

        // Load dashboard initially
        loadDashboard();

        // Auto-refresh every 30s
        startAutoRefresh();
    }

    private void completePatient(int patientId) {

        RequestParams p = new RequestParams();
        p.put("action", "complete_patient");
        p.put("hospital_id", session.getHospitalId());
        p.put("patient_id", patientId);

        new AsyncHttpClient().post(ApiConstants.URL_BED_API, p, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        Toast.makeText(BedAllocationDashboardActivity.this,
                                "Patient completed, bed released",
                                Toast.LENGTH_SHORT).show();

                        loadDashboard();

                    } else {
                        Toast.makeText(BedAllocationDashboardActivity.this,
                                res.getString("message"),
                                Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(BedAllocationDashboardActivity.this,
                        "Error completing patient",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddCategoryDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText etName = new EditText(this);
        etName.setHint("Category Name (ICU)");

        EditText etTotal = new EditText(this);
        etTotal.setHint("Total Beds");
        etTotal.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        layout.addView(etName);
        layout.addView(etTotal);

        new AlertDialog.Builder(this)
                .setTitle("Add Bed Category")
                .setView(layout)
                .setPositiveButton("Add", (d, w) -> {

                    String name = etName.getText().toString().trim();
                    String total = etTotal.getText().toString().trim();

                    if (name.isEmpty() || total.isEmpty()) {
                        Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    RequestParams p = new RequestParams();
                    p.put("action", "add_category");
                    p.put("hospital_id", session.getHospitalId());
                    p.put("category_name", name);
                    p.put("total_beds", total);

                    new AsyncHttpClient().post(ApiConstants.URL_BED_API, p, new AsyncHttpResponseHandler() {

                        @Override
                        public void onSuccess(int i, Header[] headers, byte[] responseBody) {
                            try {
                                JSONObject res = new JSONObject(new String(responseBody));
                                if (res.getBoolean("success")) {
                                    Toast.makeText(BedAllocationDashboardActivity.this,
                                            "Category Added", Toast.LENGTH_SHORT).show();
                                    loadDashboard();
                                } else {
                                    Toast.makeText(BedAllocationDashboardActivity.this,
                                            res.getString("message"), Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                            Toast.makeText(BedAllocationDashboardActivity.this,
                                    "Server Error", Toast.LENGTH_SHORT).show();
                        }
                    });

                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAssignBedDialog(QueuePatient patient) {
        if (categories.isEmpty()) {
            Toast.makeText(this, "No categories available", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] catNames = new String[categories.size()];
        for (int i = 0; i < categories.size(); i++) {
            BedCategory c = categories.get(i);
            catNames[i] = c.name + " (" + c.available + "/" + c.total + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle("Assign Bed for " + patient.name + " (" + patient.emergency + ")")
                .setItems(catNames, (dialog, which) -> {
                    BedCategory selected = categories.get(which);

                    if (selected.available <= 0) {
                        Toast.makeText(this, "Cannot assign bed: Category full", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    assignBed(patient.id, selected.id);
                })
                .show();
    }

    private void assignBed(int patientId, int categoryId) {
        RequestParams p = new RequestParams();
        p.put("action", "assign_bed");
        p.put("hospital_id", session.getHospitalId());
        p.put("patient_id", patientId);
        p.put("category_id", categoryId);

        new AsyncHttpClient().post(ApiConstants.URL_BED_API, p, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject res = new JSONObject(new String(responseBody));
                    if (res.getBoolean("success")) {
                        Toast.makeText(BedAllocationDashboardActivity.this, "Bed assigned successfully", Toast.LENGTH_SHORT).show();
                        loadDashboard(); // refresh dashboard
                    } else {
                        Toast.makeText(BedAllocationDashboardActivity.this, res.getString("message"), Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(BedAllocationDashboardActivity.this, "Invalid response", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(BedAllocationDashboardActivity.this, "Server error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void loadDashboard() {
        progress.setVisibility(ProgressBar.VISIBLE);

        RequestParams params = new RequestParams();
        params.put("action", "get_bed_dashboard");
        params.put("hospital_id", session.getHospitalId());

        new AsyncHttpClient().get(ApiConstants.URL_BED_API, params, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int s, Header[] h, byte[] b) {
                progress.setVisibility(ProgressBar.GONE);
                try {
                    JSONObject obj = new JSONObject(new String(b));
                    if (!obj.getBoolean("success")) return;

                    JSONObject sum = obj.getJSONObject("summary");
                    tvTotal.setText(sum.getString("total"));
                    tvAvailable.setText(sum.getString("available"));
                    tvOccupied.setText(sum.getString("occupied"));
                    tvEmergency.setText(sum.getString("emergency"));

                    categories.clear();
                    JSONArray beds = obj.getJSONArray("beds");
                    for (int i = 0; i < beds.length(); i++) {
                        JSONObject o = beds.getJSONObject(i);
                        BedCategory c = new BedCategory();
                        c.id = o.getInt("id");
                        c.name = o.getString("category_name");
                        c.total = o.getInt("total_beds");
                        c.available = o.getInt("available_beds");
                        c.color = (c.available == 0) ? Color.RED : Color.parseColor("#2F80ED");
                        categories.add(c);
                    }
                    categoryAdapter.notifyDataSetChanged();

                    queue.clear();
                    JSONArray q = obj.getJSONArray("queue");
                    for (int i = 0; i < q.length(); i++) {
                        JSONObject o = q.getJSONObject(i);
                        QueuePatient qp = new QueuePatient();
                        qp.id = o.getInt("id");
                        qp.name = o.getString("name");
                        qp.emergency = o.getString("priority");
                        qp.status = o.getString("status");
                        queue.add(qp);
                    }

                    loadWaitingTime();
                    queueAdapter.notifyDataSetChanged();

                } catch (Exception e) { e.printStackTrace(); }
            }

            @Override
            public void onFailure(int s, Header[] h, byte[] b, Throwable e) {
                progress.setVisibility(ProgressBar.GONE);
                Toast.makeText(BedAllocationDashboardActivity.this, "Server Error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadWaitingTime() {

        RequestParams params = new RequestParams();
        params.put("action", "get_waiting_time");
        params.put("hospital_id", session.getHospitalId());

        new AsyncHttpClient().get(ApiConstants.URL_BED_API, params, new AsyncHttpResponseHandler() {

            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    JSONObject obj = new JSONObject(new String(responseBody));
                    if (!obj.getBoolean("success")) return;

                    JSONArray arr = obj.getJSONArray("queue");

                    //  CLEAR OLD WAIT TIMES FIRST
                    for (QueuePatient p : queue) {
                        p.waitingTime = 0;
                    }

                    //  DIRECT POSITION-BASED MAPPING (FIXED)
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject o = arr.getJSONObject(i);

                        int id = o.getInt("id");
                        int wait = o.getInt("waiting_time");

                        for (QueuePatient p : queue) {
                            if (p.id == id) {
                                p.waitingTime = wait;
                                break;
                            }
                        }
                    }

                    queueAdapter.notifyDataSetChanged();

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {}
        });
    }
    private void startAutoRefresh() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                loadDashboard();
                handler.postDelayed(this, 30000); // 30 seconds
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
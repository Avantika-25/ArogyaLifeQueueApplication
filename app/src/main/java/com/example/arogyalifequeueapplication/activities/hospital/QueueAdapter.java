package com.example.arogyalifequeueapplication.activities.hospital;

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import com.example.arogyalifequeueapplication.R;

import java.util.List;
import androidx.annotation.NonNull;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.ViewHolder> {

    private final List<QueuePatient> queue;
    private final OnPatientActionListener listener;

    public interface OnPatientActionListener {
        void onPatientClick(QueuePatient patient);
        void onCompleteClick(QueuePatient patient);
    }

    public QueueAdapter(List<QueuePatient> queue, OnPatientActionListener listener) {
        this.queue = queue;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_queue_patient, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QueuePatient p = queue.get(position);

        holder.tvName.setText(p.name + " (" + p.emergency + ")");


        holder.itemView.setOnClickListener(v -> listener.onPatientClick(p));

        holder.tvWaitTime.setText("⏳ Wait: " + p.waitingTime + " mins");


        holder.btnComplete.setOnClickListener(v -> listener.onCompleteClick(p));


        if ("completed".equalsIgnoreCase(p.status)) {
            holder.btnComplete.setVisibility(View.GONE);
        } else {
            holder.btnComplete.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() {
        return queue.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvWaitTime;
        Button btnComplete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_patient_name);
            btnComplete = itemView.findViewById(R.id.btnComplete);
            tvWaitTime = itemView.findViewById(R.id.tv_wait_time);
        }
    }
}
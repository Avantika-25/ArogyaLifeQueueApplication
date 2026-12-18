package com.example.arogyalifequeueapplication.activities.hospital;


import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.arogyalifequeueapplication.R;

import java.util.List;


public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private final List<BedCategory> categories;

    public CategoryAdapter(List<BedCategory> categories) {
        this.categories = categories;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bed_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BedCategory c = categories.get(position);

        holder.tvName.setText(c.name);
        holder.tvAvailable.setText(c.available + "/" + c.total);

        // Highlight full category
        if (c.available == 0) {
            holder.container.setBackgroundColor(Color.parseColor("#EB5757")); // red
            holder.tvAvailable.setTextColor(Color.WHITE);
        } else {
            holder.container.setBackgroundColor(Color.parseColor("#2F80ED")); // blue
            holder.tvAvailable.setTextColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAvailable;
        View container;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            container = itemView.findViewById(R.id.category_layout);
            tvName = itemView.findViewById(R.id.tv_category_name);
            tvAvailable = itemView.findViewById(R.id.tv_category_available);
        }
    }
}
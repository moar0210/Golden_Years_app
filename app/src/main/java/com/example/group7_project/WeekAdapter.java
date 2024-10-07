package com.example.group7_project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.group7_project.R;
import com.example.group7_project.Activity;
import java.util.List;
import android.text.TextUtils;


public class WeekAdapter extends RecyclerView.Adapter<WeekAdapter.DayViewHolder> {
    private List<Activity> activityList;

    public WeekAdapter(List<Activity> activityList) {
        this.activityList = activityList;
    }

    @NonNull
    @Override
    public DayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_day, parent, false);
        return new DayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DayViewHolder holder, int position) {
        Activity activity = activityList.get(position);
        holder.activityName.setText(activity.getName());
        holder.activityDate.setText(activity.getDate());
        holder.activityCategory.setText(activity.getCategory());
        // Update other fields as needed
    }

    @Override
    public int getItemCount() {
        return activityList.size();
    }

    public class DayViewHolder extends RecyclerView.ViewHolder {
        TextView activityName, activityDate, activityCategory;

        public DayViewHolder(@NonNull View itemView) {
            super(itemView);
            activityName = itemView.findViewById(R.id.activity_name);
            activityDate = itemView.findViewById(R.id.activity_date);
            activityCategory = itemView.findViewById(R.id.activity_category);
        }
    }
}


package com.example.group7_project;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleFragment extends Fragment {

    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference activitiesRef;
    private FirebaseAuth auth;
    private FirebaseUser user;

    private Calendar currentWeekCalendar;

    private TextView tvWeekDateRange;
    private Button btnPreviousWeek, btnNextWeek;

    private LinearLayout layoutMonday, layoutTuesday, layoutWednesday, layoutThursday, layoutFriday, layoutSaturday, layoutSunday;

    private static final String TAG = "ScheduleFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule, container, false);

        tvWeekDateRange = view.findViewById(R.id.tv_week_date_range);
        btnPreviousWeek = view.findViewById(R.id.btn_previous_week);
        btnNextWeek = view.findViewById(R.id.btn_next_week);

        layoutMonday = view.findViewById(R.id.layout_monday);
        layoutTuesday = view.findViewById(R.id.layout_tuesday);
        layoutWednesday = view.findViewById(R.id.layout_wednesday);
        layoutThursday = view.findViewById(R.id.layout_thursday);
        layoutFriday = view.findViewById(R.id.layout_friday);
        layoutSaturday = view.findViewById(R.id.layout_saturday);
        layoutSunday = view.findViewById(R.id.layout_sunday);

        firebaseDatabase = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        if (user != null) {
            String userId = user.getUid();
            activitiesRef = firebaseDatabase.getReference().child("activities").child(userId);
        }

        currentWeekCalendar = Calendar.getInstance();
        setWeekDateRange();

        btnPreviousWeek.setOnClickListener(v -> {
            currentWeekCalendar.add(Calendar.WEEK_OF_YEAR, -1);
            setWeekDateRange();
            loadActivities();
        });

        btnNextWeek.setOnClickListener(v -> {
            currentWeekCalendar.add(Calendar.WEEK_OF_YEAR, 1);
            setWeekDateRange();
            loadActivities();
        });

        loadActivities();

        return view;
    }

    private void setWeekDateRange() {
        Calendar startOfWeek = (Calendar) currentWeekCalendar.clone();
        startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        Calendar endOfWeek = (Calendar) startOfWeek.clone();
        endOfWeek.add(Calendar.DAY_OF_WEEK, 6);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM", Locale.getDefault());
        String dateRange = dateFormat.format(startOfWeek.getTime()) + " - " + dateFormat.format(endOfWeek.getTime());
        tvWeekDateRange.setText(dateRange);
    }

    private void loadActivities() {
        if (user == null) {
            Log.e(TAG, "User is not authenticated");
            return;
        }

        activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear previous views
                clearAllDayLayouts();

                for (DataSnapshot activitySnapshot : dataSnapshot.getChildren()) {
                    Activity activity = activitySnapshot.getValue(Activity.class);
                    if (activity != null) {
                        handleActivityRepetitions(activity);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Failed to load activities: " + databaseError.getMessage());
            }
        });
    }

    private void clearAllDayLayouts() {
        // Keep the day label intact and remove all views added after it
        removeActivityViewsFromDayLayout(layoutMonday);
        removeActivityViewsFromDayLayout(layoutTuesday);
        removeActivityViewsFromDayLayout(layoutWednesday);
        removeActivityViewsFromDayLayout(layoutThursday);
        removeActivityViewsFromDayLayout(layoutFriday);
        removeActivityViewsFromDayLayout(layoutSaturday);
        removeActivityViewsFromDayLayout(layoutSunday);
    }

    private void removeActivityViewsFromDayLayout(LinearLayout dayLayout) {
        int childCount = dayLayout.getChildCount();
        // Start removing after the first child (i.e., the day label)
        if (childCount > 1) {
            dayLayout.removeViews(1, childCount - 1);
        }
    }

    private void handleActivityRepetitions(Activity activity) {
        Calendar activityCalendar = Calendar.getInstance();
        activityCalendar.setTimeInMillis(activity.getTimestamp());

        String repetition = activity.getRepetition() != null ? activity.getRepetition().toLowerCase() : "none"; // Get the repetition using the getter method

        Calendar startOfWeek = (Calendar) currentWeekCalendar.clone();
        startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        Calendar endOfWeek = (Calendar) startOfWeek.clone();
        endOfWeek.add(Calendar.DAY_OF_WEEK, 6);

        switch (repetition) {
            case "daily":
                for (Calendar day = (Calendar) startOfWeek.clone(); !day.after(endOfWeek); day.add(Calendar.DAY_OF_MONTH, 1)) {
                    addActivityToDay(activity, day.get(Calendar.DAY_OF_WEEK));
                }
                break;

            case "every other day":
                for (Calendar day = (Calendar) activityCalendar.clone(); !day.after(endOfWeek); day.add(Calendar.DAY_OF_MONTH, 2)) {
                    if (!day.before(startOfWeek)) {
                        addActivityToDay(activity, day.get(Calendar.DAY_OF_WEEK));
                    }
                }
                break;

            default:
                if (isActivityInCurrentWeek(activity)) {
                    addActivityToDay(activity, activityCalendar.get(Calendar.DAY_OF_WEEK));
                }
                break;
        }
    }

    private void addActivityToDay(Activity activity, int dayOfWeek) {
        // Create a TextView for the activity
        TextView activityView = new TextView(getContext());
        activityView.setText("\u2022 " + activity.getName());
        activityView.setPadding(16, 8, 16, 8);

        LinearLayout dayLayout = null;

        // Determine which day's layout to add the activity to
        switch (dayOfWeek) {
            case Calendar.MONDAY:
                dayLayout = layoutMonday;
                break;
            case Calendar.TUESDAY:
                dayLayout = layoutTuesday;
                break;
            case Calendar.WEDNESDAY:
                dayLayout = layoutWednesday;
                break;
            case Calendar.THURSDAY:
                dayLayout = layoutThursday;
                break;
            case Calendar.FRIDAY:
                dayLayout = layoutFriday;
                break;
            case Calendar.SATURDAY:
                dayLayout = layoutSaturday;
                break;
            case Calendar.SUNDAY:
                dayLayout = layoutSunday;
                break;
        }

        if (dayLayout != null) {
            // Add the activity view to the corresponding day layout, without removing existing views
            dayLayout.addView(activityView);
        }
    }

    private boolean isActivityInCurrentWeek(Activity activity) {
        long activityTimestamp = activity.getTimestamp();
        Calendar activityCalendar = Calendar.getInstance();
        activityCalendar.setTimeInMillis(activityTimestamp);

        Calendar startOfWeek = (Calendar) currentWeekCalendar.clone();
        startOfWeek.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        startOfWeek.set(Calendar.HOUR_OF_DAY, 0);
        startOfWeek.set(Calendar.MINUTE, 0);
        startOfWeek.set(Calendar.SECOND, 0);
        startOfWeek.set(Calendar.MILLISECOND, 0);

        Calendar endOfWeek = (Calendar) startOfWeek.clone();
        endOfWeek.add(Calendar.DAY_OF_YEAR, 6);
        endOfWeek.set(Calendar.HOUR_OF_DAY, 23);
        endOfWeek.set(Calendar.MINUTE, 59);
        endOfWeek.set(Calendar.SECOND, 59);
        endOfWeek.set(Calendar.MILLISECOND, 999);

        return !activityCalendar.before(startOfWeek) && !activityCalendar.after(endOfWeek);
    }
}
package com.example.group7_project;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Paint;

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
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Calendar;
import java.util.Locale;

public class ScheduleFragment extends Fragment {

    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference activitiesRef;
    private FirebaseAuth auth;
    private FirebaseUser user;

    private Calendar currentWeekCalendar;

    private TextView tvWeekDateRange;
    private Button btnPreviousWeek, btnNextWeek, btnToday;

    private LinearLayout layoutMonday, layoutTuesday, layoutWednesday, layoutThursday, layoutFriday, layoutSaturday, layoutSunday;

    private static final String TAG = "ScheduleFragment";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_schedule, container, false);

        tvWeekDateRange = view.findViewById(R.id.tv_week_date_range);
        btnPreviousWeek = view.findViewById(R.id.btn_previous_week);
        btnNextWeek = view.findViewById(R.id.btn_next_week);
        btnToday = view.findViewById(R.id.btn_today);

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

        currentWeekCalendar = Calendar.getInstance();  // Force UTC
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

        btnToday.setOnClickListener(v -> {
            currentWeekCalendar = Calendar.getInstance();  // Reset to the current week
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
                clearAllDayLayouts();

                for (DataSnapshot activitySnapshot : dataSnapshot.getChildren()) {
                    Activity activity = activitySnapshot.getValue(Activity.class);
                    String activityKey = activitySnapshot.getKey();

                    if (activity != null) {
                        handleActivityRepetitions(activity, activityKey);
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
        if (childCount > 1) {
            dayLayout.removeViews(1, childCount - 1);
        }
    }

    private void handleActivityRepetitions(Activity activity, String activityKey) {
        // Get the date string (due date) from the activity
        String dueDateString = activity.getDate();  // This is the actual due date (YYYY-MM-DD)

        try {
            // Parse the due date string into a LocalDate object
            LocalDate activityDate = LocalDate.parse(dueDateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            // Handle repetition if the activity repeats daily
            int repetition = activity.getRepetition();

            if (repetition == 1) {
                // Generate daily repetitions for 90 days (3 months)
                for (int i = 0; i < 90; i++) {
                    LocalDate repeatedDate = activityDate.plusDays(i);  // Add days for each repetition

                    // Check if this repeated date is in the current week
                    if (isDateInCurrentWeek(repeatedDate)) {
                        // Show the activity on the correct day of the week
                        addActivityToDay(activity, repeatedDate.getDayOfWeek().getValue(), activityKey);
                    }
                }
            } else {
                // Handle non-repetitive activities
                if (isDateInCurrentWeek(activityDate)) {
                    addActivityToDay(activity, activityDate.getDayOfWeek().getValue(), activityKey);  // Show on the correct day
                }
            }
        } catch (DateTimeParseException e) {
            Log.e(TAG, "Error parsing due date: " + dueDateString, e);
        }
    }

    private void addActivityToDay(Activity activity, int dayOfWeek, String activityKey) {
        // Log the day of the week being calculated
        Log.d(TAG, "Adding activity to day: " + dayOfWeek);

        TextView activityView = new TextView(getContext());
        activityView.setText("\u2022 " + activity.getName());
        activityView.setPadding(16, 8, 16, 8);

        // strikethrough for done activities
        if (activity.isDone()) {
            activityView.setPaintFlags(activityView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        activityView.setOnClickListener(v -> showActivityOptionsDialog(activity, activityKey));

        LinearLayout dayLayout = null;

        // Correctly map the day of the week
        switch (dayOfWeek) {
            case 1:  // 1 = Monday in Java's DayOfWeek
                dayLayout = layoutMonday;
                break;
            case 2:  // 2 = Tuesday
                dayLayout = layoutTuesday;
                break;
            case 3:  // 3 = Wednesday
                dayLayout = layoutWednesday;
                break;
            case 4:  // 4 = Thursday
                dayLayout = layoutThursday;
                break;
            case 5:  // 5 = Friday
                dayLayout = layoutFriday;
                break;
            case 6:  // 6 = Saturday
                dayLayout = layoutSaturday;
                break;
            case 7:  // 7 = Sunday
                dayLayout = layoutSunday;
                break;
            default:
                Log.e(TAG, "Invalid day of the week: " + dayOfWeek);
                break;
        }

        if (dayLayout != null) {
            dayLayout.addView(activityView);
        }
    }

    private void showActivityOptionsDialog(Activity activity, String activityKey) {
        String markOption = activity.isDone() ? "Mark as undone" : "Mark as done";

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Options for " + activity.getName())
                .setItems(new CharSequence[]{markOption, "Remove", "Move to another day"}, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            if (activity.isDone()) {
                                markAsUndone(activityKey);  // Mark as undone
                            } else {
                                markAsDone(activityKey);    // Mark as done
                            }
                            break;
                        case 1: // Handle Remove
                            removeActivity(activityKey);
                            break;
                        case 2: // Handle Move to another day
                            moveActivityToAnotherDay(activity, activityKey);
                            break;
                    }
                })
                .setNegativeButton("Cancel", null)
                .create()
                .show();
    }


    private void markAsDone(String activityKey) {
        activitiesRef.child(activityKey).child("done").setValue(true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Marked as done", Toast.LENGTH_SHORT).show();
                    loadActivities();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to mark as done", Toast.LENGTH_SHORT).show());
    }

    private void markAsUndone(String activityKey) {
        activitiesRef.child(activityKey).child("done").setValue(false)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Marked as undone", Toast.LENGTH_SHORT).show();
                    loadActivities();  // Refresh the page after marking as undone
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to mark as undone", Toast.LENGTH_SHORT).show());
    }

    private void removeActivity(String activityKey) {
        activitiesRef.child(activityKey).removeValue()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Removed", Toast.LENGTH_SHORT).show();
                    loadActivities();
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to remove", Toast.LENGTH_SHORT).show());
    }

    private void moveActivityToAnotherDay(Activity activity, String activityKey) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getActivity(), (view, year1, monthOfYear, dayOfMonth) -> {
            Calendar newDate = Calendar.getInstance();
            newDate.set(year1, monthOfYear, dayOfMonth);

            activitiesRef.child(activityKey).child("date").setValue(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(newDate.getTime()))
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Moved to new date", Toast.LENGTH_SHORT).show();
                        loadActivities();
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to move", Toast.LENGTH_SHORT).show());
        }, year, month, day);

        datePickerDialog.show();
    }

    private boolean isDateInCurrentWeek(LocalDate activityDate) {
        // Get start and end of the current week (from Monday to Sunday)
        LocalDate startOfWeek = currentWeekCalendar.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        // Return true if the activity's due date falls within the current week
        return !activityDate.isBefore(startOfWeek) && !activityDate.isAfter(endOfWeek);
    }
}
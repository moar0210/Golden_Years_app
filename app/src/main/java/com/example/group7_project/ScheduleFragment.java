package com.example.group7_project;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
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
import java.util.HashMap;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import androidx.core.util.Pair;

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

        currentWeekCalendar = Calendar.getInstance();
        setWeekDateRange();
        SharedPreferences preferences = requireContext().getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 18);
        tvWeekDateRange.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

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
            currentWeekCalendar = Calendar.getInstance();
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
        String dueDateString = activity.getDate();
        try {
            LocalDate activityDate = LocalDate.parse(dueDateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            if (isDateInCurrentWeek(activityDate)) {
                addActivityToDay(activity, activityDate.getDayOfWeek().getValue(), activityKey);
            }
        } catch (DateTimeParseException e) {
            Log.e(TAG, "Error parsing due date: " + dueDateString, e);
        }
    }

    private void addActivityToDay(Activity activity, int dayOfWeek, String activityKey) {
        Log.d(TAG, "Adding activity to day: " + dayOfWeek);

        TextView activityView = new TextView(getContext());
        activityView.setText("\u2022 " + activity.getName());
        activityView.setPadding(16, 8, 16, 8);

        SharedPreferences preferences = requireContext().getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 18);
        activityView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(0, 16, 0, 16);
        activityView.setLayoutParams(layoutParams);


        if (activity.isDone()) {
            activityView.setPaintFlags(activityView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }

        activityView.setOnClickListener(v -> showActivityOptionsDialog(activity, activityKey));

        LinearLayout dayLayout = null;

        switch (dayOfWeek) {
            case 1: dayLayout = layoutMonday; break;
            case 2: dayLayout = layoutTuesday; break;
            case 3: dayLayout = layoutWednesday; break;
            case 4: dayLayout = layoutThursday; break;
            case 5: dayLayout = layoutFriday; break;
            case 6: dayLayout = layoutSaturday; break;
            case 7: dayLayout = layoutSunday; break;
            default: Log.e(TAG, "Invalid day of the week: " + dayOfWeek); break;
        }

        if (dayLayout != null) {
            dayLayout.addView(activityView);
        }
    }

    private void showActivityOptionsDialog(Activity activity, String activityKey) {
        String markOption = activity.isDone() ? "Mark as undone" : "Mark as done";

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Options for " + activity.getName())
                .setItems(new CharSequence[]{markOption, "Remove", "Move to another day", "Change Repetition"}, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            if (activity.isDone()) {
                                markAsUndone(activityKey);
                            } else {
                                markAsDone(activityKey);
                            }
                            break;
                        case 1:
                            if (activity.getRepetition() != 0) {
                                showRemoveOptionsDialog(activityKey, activity);
                            } else {
                                removeActivity(activityKey);
                            }
                            break;
                        case 2:
                            moveActivityToAnotherDay(activity, activityKey);
                            break;
                        case 3:
                            changeActivityRepetition(activity);
                            break;
                    }
                })
                .setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.setOnDismissListener(d -> {
            new android.os.Handler().postDelayed(() -> {
                loadActivities();
            }, 2000);
        });

        dialog.show();
    }


    private void showRemoveOptionsDialog(String activityKey, Activity activity) {
        LayoutInflater inflater = LayoutInflater.from(getContext());
        View dialogView = inflater.inflate(R.layout.dialog_remove_options, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setView(dialogView);

        Button buttonThisInstance = dialogView.findViewById(R.id.button_this_instance);
        Button buttonEntireSeries = dialogView.findViewById(R.id.button_entire_series);

        AlertDialog dialog = builder.create();

        buttonThisInstance.setOnClickListener(v -> {
            removeActivity(activityKey);
            dialog.dismiss();
        });

        buttonEntireSeries.setOnClickListener(v -> {
            removeEntireSeries(activity.getCommonId());
            dialog.dismiss();
        });

        ImageView closeButton = dialogView.findViewById(R.id.button_close);
        closeButton.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }


    private void removeEntireSeries(String commonId) {
        activitiesRef.orderByChild("commonId").equalTo(commonId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot activitySnapshot : dataSnapshot.getChildren()) {
                            String key = activitySnapshot.getKey();
                            Activity activity = activitySnapshot.getValue(Activity.class);

                            if (activity != null) {
                                if (activity.isDone()) {
                                    activitiesRef.child(key).child("repetition").setValue(0);
                                } else {
                                    activitiesRef.child(key).removeValue();
                                }
                            }
                        }
                        Toast.makeText(getContext(), "Series instances removed", Toast.LENGTH_SHORT).show();
                        loadActivities();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e(TAG, "Failed to remove series: " + databaseError.getMessage());
                        Toast.makeText(getContext(), "Failed to remove series", Toast.LENGTH_SHORT).show();
                    }
                });
    }




    private void changeActivityRepetition(Activity activity) {
        CharSequence[] repetitionOptions = {"Weekly", "Biweekly", "Monthly", "Daily"};
        int[] repetitionValues = {1, 2, 4, 7};

        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Change Repetition")
                .setItems(repetitionOptions, (dialog, which) -> {
                    int newRepetition = repetitionValues[which];
                    updateRepetitionForCommonId(activity.getCommonId(), newRepetition);
                })
                .setNegativeButton("Cancel", null)
                .create()
                .show();
    }



    private void updateRepetitionForCommonId(String commonId, int newRepetition) {
        activitiesRef.orderByChild("commonId").equalTo(commonId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        List<Pair<String, Activity>> activitiesList = new ArrayList<>();
                        for (DataSnapshot activitySnapshot : dataSnapshot.getChildren()) {
                            String key = activitySnapshot.getKey();
                            Activity activity = activitySnapshot.getValue(Activity.class);
                            activitiesList.add(new Pair<>(key, activity));
                        }

                        regenerateActivities(activitiesList, newRepetition);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e(TAG, "Failed to update repetition: " + databaseError.getMessage());
                        Toast.makeText(getContext(), "Failed to update repetition", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void regenerateActivities(List<Pair<String, Activity>> activitiesList, int newRepetition) {
        LocalDate today = LocalDate.now();

        boolean hasTodayActivity = false;

        for (Pair<String, Activity> pair : activitiesList) {
            String key = pair.first;
            Activity activity = pair.second;
            LocalDate activityDate = LocalDate.parse(activity.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            if (activityDate.isAfter(today)) {
                activitiesRef.child(key).removeValue();
            } else if (activityDate.isBefore(today)) {
                if (activity.isDone()) {
                    activitiesRef.child(key).child("repetition").setValue(newRepetition);
                } else {
                    activitiesRef.child(key).removeValue();
                }
            } else {
                hasTodayActivity = true;
                activitiesRef.child(key).child("repetition").setValue(newRepetition);
            }
        }

        int interval = getRepetitionInterval(newRepetition);

        if (interval == Integer.MAX_VALUE) {
            if (!hasTodayActivity) {
                Activity newActivity = new Activity();
                newActivity.setName(activitiesList.get(0).second.getName());
                newActivity.setDate(today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                newActivity.setRepetition(newRepetition);
                newActivity.setCommonId(activitiesList.get(0).second.getCommonId());
                newActivity.setDone(false);

                activitiesRef.push().setValue(newActivity);
            }

            Toast.makeText(getContext(), "Repetition updated", Toast.LENGTH_SHORT).show();
            loadActivities();
            return;
        }

        LocalDate date = today;

        while (!date.isAfter(today.plusDays(90))) {
            if (date.equals(today) && hasTodayActivity) {
            } else {
                Activity newActivity = new Activity();
                newActivity.setName(activitiesList.get(0).second.getName());
                newActivity.setDate(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
                newActivity.setRepetition(newRepetition);
                newActivity.setCommonId(activitiesList.get(0).second.getCommonId());
                newActivity.setDone(false);

                activitiesRef.push().setValue(newActivity);
            }

            date = date.plusDays(interval);
        }

        Toast.makeText(getContext(), "Repetition updated", Toast.LENGTH_SHORT).show();
        loadActivities();
    }






    private int getRepetitionInterval(int repetitionCode) {
        switch (repetitionCode) {
            case 7: return 1;
            case 1: return 7;
            case 2: return 14;
            case 4: return 30;
            case 0: default: return Integer.MAX_VALUE;
        }
    }

    private boolean isDateInCurrentWeek(LocalDate activityDate) {
        LocalDate startOfWeek = currentWeekCalendar.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().with(DayOfWeek.MONDAY);
        LocalDate endOfWeek = startOfWeek.plusDays(6);

        return !activityDate.isBefore(startOfWeek) && !activityDate.isAfter(endOfWeek);
    }

    private void markAsDone(String activityKey) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("done", true);
        updates.put("timestamp", System.currentTimeMillis());

        activitiesRef.child(activityKey).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Marked as done", Toast.LENGTH_SHORT).show();
                    loadActivities();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to mark as done", Toast.LENGTH_SHORT).show();
                });
    }

    private void markAsUndone(String activityKey) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("done", false);
        updates.put("timestamp", 0L);

        activitiesRef.child(activityKey).updateChildren(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Marked as undone", Toast.LENGTH_SHORT).show();
                    loadActivities();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to mark as undone", Toast.LENGTH_SHORT).show();
                });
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
}

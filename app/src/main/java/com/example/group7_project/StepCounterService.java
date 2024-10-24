package com.example.group7_project;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Binder;
import android.os.IBinder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepCounterService extends Service implements SensorEventListener {

    private final IBinder binder = new LocalBinder();
    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private int stepsTaken = 0;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "step_counter_prefs";
    private static final String KEY_STEPS_TAKEN = "stepsTaken";
    private static final String KEY_LAST_DATE = "lastDate";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public class LocalBinder extends Binder {
        StepCounterService getService() {
            return StepCounterService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        stepsTaken = sharedPreferences.getInt(KEY_STEPS_TAKEN, 0);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            String currentDate = dateFormat.format(new Date());
            String lastDate = sharedPreferences.getString(KEY_LAST_DATE, "");

            if (!currentDate.equals(lastDate)) {
                stepsTaken = 0;
                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString(KEY_LAST_DATE, currentDate);
                editor.putInt(KEY_STEPS_TAKEN, stepsTaken);
                editor.apply();
            } else {
                stepsTaken = (int) event.values[0];

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putInt(KEY_STEPS_TAKEN, stepsTaken);
                editor.apply();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    public int getStepsTaken() {
        return stepsTaken;
    }
}
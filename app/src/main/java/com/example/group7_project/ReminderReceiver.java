package com.example.group7_project;


import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;


import androidx.core.app.NotificationCompat;




public class ReminderReceiver extends BroadcastReceiver {


    private static final String PREFS_NAME = "UserPrefs";
    private static final String MORNING_LOGGED = "morning_logged";
    private static final String EVENING_LOGGED = "evening_logged";


    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String reminderType = intent.getStringExtra("reminder_type");


        //Kontrollera om påminnelsen ska visas om användaren redan loggat


        boolean alreadyLogged = false;
        if("morning".equals(reminderType)) {
            alreadyLogged = prefs.getBoolean(MORNING_LOGGED, false); //kolla om morgon loggad
        }else if ("evening".equals(reminderType)) {
            alreadyLogged = prefs.getBoolean(EVENING_LOGGED, false);
        }


        if (alreadyLogged) {
            return; // Om redan loggat för tiden, avbryt
        }


        //Intent för att öppna MainActivity
        Intent moodIntent = new Intent(context, MoodHandler.class);
        moodIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, moodIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);




        //Skapa en Notification manager
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);


        //Notification channel för android 8,0 och senare
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "reminder_channel",
                    "Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            notificationManager.createNotificationChannel(channel);
        }


        // Bygg notisen baserat på typen av påminnelse (morgon/kväll eller aktivitet)




        NotificationCompat.Builder builder;
        int notificationId;


        if ("recurring_activity".equals(reminderType)) {
            String activityName = intent.getStringExtra("activity_name");


            builder = new NotificationCompat.Builder(context, "reminder_channel")
                    .setSmallIcon(R.drawable.logon) // Lägg till en ikon för appen
                    .setContentTitle("Dags för din aktivitet!")
                    .setContentText("Glöm inte att göra: " + activityName)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true); // Gör så att notisen försvinner när användaren klickar på den


            notificationId = activityName.hashCode();
        } else {
            builder = new NotificationCompat.Builder(context, "reminder_channel")
                    .setSmallIcon(R.drawable.logon) //lägg till en ikon för vår app
                    .setContentTitle(reminderType.equals("morning") ? "God morgon!" : "God kväll!")
                    .setContentText("Hur mår du just nu?")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setContentIntent(pendingIntent)
                    .setAutoCancel(true); // gör så notisen försvinner när användaren klickar på den


            notificationId = reminderType.equals("morning") ? 1 : 2;
        }


        // Visa notisen


        notificationManager.notify(notificationId, builder.build());
    }
}

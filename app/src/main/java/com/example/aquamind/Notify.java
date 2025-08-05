package com.example.aquamind;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build; // Import Build for version check

import androidx.annotation.RequiresApi;

public class Notify extends BroadcastReceiver {

    private static final String CHANNEL_ID = "water_reminder_channel";
    private static final CharSequence CHANNEL_NAME = "Water Reminder";
    private static final String CHANNEL_DESCRIPTION = "Notifications for water intake reminders";

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public void onReceive(Context context, Intent intent) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        // Ensure the notification channel exists for Android Oreo and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            notificationManager.createNotificationChannel(channel);
        }

        // Create an intent to launch MainActivity when the notification is clicked
        Intent notificationIntent = new Intent(context, MainActivity.class);
        notificationIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, notificationIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);


        // Building the notification
        Notification.Builder builder = new Notification.Builder(context, CHANNEL_ID) // Use CHANNEL_ID
                .setSmallIcon(R.drawable.water_bottle)
                .setContentTitle("Drink Water!")
                .setContentText("Click to input water")
                .setContentIntent(pendingIntent) // Set content intent
                .setAutoCancel(true); // Automatically closes the notification when clicked

        notificationManager.notify(1, builder.build()); // Use .build()
    }
}
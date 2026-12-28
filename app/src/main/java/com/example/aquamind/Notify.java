package com.example.aquamind;

import android.Manifest;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import java.time.LocalDateTime;
import java.time.ZoneId;

public final class Notify extends BroadcastReceiver {
    private static final String CHANNEL = "water_reminder_channel";
    private static final int FLAGS = PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE;

    static boolean allowed(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (!manager.areNotificationsEnabled()) return false;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = manager.getNotificationChannel(CHANNEL);
            if (channel != null && channel.getImportance() == NotificationManager.IMPORTANCE_NONE) return false;
        }
        return Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    static LocalDateTime next(LocalDateTime now, int start, int end, int interval) {
        LocalDateTime midnight = now.toLocalDate().atStartOfDay();
        for (int minute = start; minute < end; minute += interval) {
            LocalDateTime candidate = midnight.plusMinutes(minute);
            if (candidate.isAfter(now)) return candidate;
        }
        return midnight.plusDays(1).plusMinutes(start);
    }

    static void schedule(Context context) {
        Profile profile = new Profile(context);
        AlarmManager manager = context.getSystemService(AlarmManager.class);
        PendingIntent alarm = PendingIntent.getBroadcast(context, 0, new Intent(context, Notify.class), FLAGS);
        manager.cancel(alarm);
        if (!profile.enabled() || !allowed(context)) {
            context.getSystemService(NotificationManager.class).cancel(1);
            return;
        }
        LocalDateTime trigger = next(LocalDateTime.now(), profile.start(), profile.end(), profile.interval());
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                trigger.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), alarm);
    }

    @Override public void onReceive(Context context, Intent intent) {
        schedule(context);
        // Boot, time changes and package updates only restore the schedule.
        if (intent.getAction() != null) return;
        remind(context, LocalDateTime.now());
    }

    static void remind(Context context, LocalDateTime now) {
        Profile profile = new Profile(context);
        int minute = now.getHour() * 60 + now.getMinute();
        if (!profile.enabled() || !allowed(context) || minute < profile.start() || minute >= profile.end()) return;
        try (DatabaseHelper db = new DatabaseHelper(context)) {
            if (db.day(now.toLocalDate(), profile.goal()).complete()) return;
        }

        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(new NotificationChannel(CHANNEL,
                    context.getString(R.string.channel), NotificationManager.IMPORTANCE_DEFAULT));
        }
        Intent open = new Intent(context, MainActivity.class).setAction("com.example.aquamind.TODAY");
        PendingIntent tap = PendingIntent.getActivity(context, 0, open, FLAGS);
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.drop)
                .setContentTitle(context.getString(R.string.reminder_title))
                .setContentText(context.getString(R.string.reminder_body))
                .setContentIntent(tap).setAutoCancel(true);
        try {
            manager.notify(1, notification.build());
        } catch (SecurityException ignored) {
            // Permission may have been revoked between the check and notify().
        }
    }
}

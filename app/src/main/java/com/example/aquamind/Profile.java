package com.example.aquamind;

import android.content.Context;
import android.content.SharedPreferences;

final class Profile {
    enum Theme {
        SYSTEM("System"), LIGHT("Light"), DARK("Dark");
        final String label;
        Theme(String label) { this.label = label; }
    }

    final SharedPreferences prefs;
    static final int[] INTERVALS = {30, 60, 90, 120, 180, 240};

    Profile(Context context) {
        // Retain AndroidX PreferenceManager's file and keys on upgrade.
        prefs = context.getSharedPreferences(context.getPackageName() + "_preferences", Context.MODE_PRIVATE);
    }

    int number(String key, int min, int max, int fallback) {
        try {
            int value = Integer.parseInt(prefs.getString(key, ""));
            if (value >= min && value <= max) return value;
        } catch (NumberFormatException | ClassCastException ignored) {
            // Earlier versions allowed arbitrary text in numeric fields.
        }
        return fallback;
    }

    void set(String key, int value) {
        prefs.edit().putString(key, Integer.toString(value)).apply();
    }

    int goal() { return number("goal", 1, 10000, 2000); }
    int serving() { return number("container_size", 1, 5000, 250); }
    int height() { return number("height", 1, 300, 170); }
    int weight() { return number("weight", 1, 600, 70); }
    int start() { return number("wake_up_hour", 0, 23, 8) * 60 + number("wake_up_minute", 0, 59, 0); }
    int end() { return number("end", 0, 1439, 1320); }
    int interval() { return number("interval", 30, 240, 60); }
    boolean enabled() { return prefs.getBoolean("switch", false); }

    Theme theme() {
        String saved = prefs.getString("appearance", null);
        for (Theme option : Theme.values()) {
            if (option.name().equals(saved)) return option;
        }
        return Theme.SYSTEM;
    }

    void setTheme(Theme option) {
        prefs.edit().putString("appearance", option.name()).apply();
    }

    void startAt(int minutes) {
        prefs.edit().putString("wake_up_hour", Integer.toString(minutes / 60))
                .putString("wake_up_minute", Integer.toString(minutes % 60)).apply();
    }

    int estimate() {
        int estimate = weight() * 35 + Math.max(0, height() - 150) * 5;
        return Math.max(1500, Math.min(4000, estimate));
    }
}

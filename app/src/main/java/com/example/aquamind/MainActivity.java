package com.example.aquamind;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.WindowCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.preference.PreferenceManager;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.util.Log;
import android.widget.Toast; // Import Toast for user feedback

import java.sql.Time;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Conversion constant (no longer used for FL_OZ_TO_MILLILITER as all units are internal in ML now)
    // private static final float FL_OZ_TO_MILLILITER = 29.5735f;

    // UI elements
    TextView waterAmountText;
    ProgressBar waterProgressBar;
    ImageButton waterBottle;
    Button weeklyReportButton;
    TextView recommendedGoal;

    // Side menu
    private String[] navigationDrawerItemTitles;
    private DrawerLayout drawerLayout;
    private ListView drawerList;
    ActionBarDrawerToggle drawerToggle;

    // Water logic (containerSize, goal, currentAmount will now be in ML internally)
    float containerSize;
    float goal;
    float incrementCount;
    float currentAmount;

    // Notifications
    private AlarmManager alarmMgr;
    private PendingIntent alarmIntent;

    SharedPreferences pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        pref = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor edit = pref.edit();


        // Get current date for comparison (midnight of current day)
        Calendar currentCal = Calendar.getInstance();
        currentCal.set(Calendar.HOUR_OF_DAY, 0);
        currentCal.set(Calendar.MINUTE, 0);
        currentCal.set(Calendar.SECOND, 0);
        currentCal.set(Calendar.MILLISECOND, 0);
        long currentDayMillis = currentCal.getTimeInMillis();

        // Get stored date (midnight of stored day)
        long storedDayMillis = pref.getLong("last_reset_day_millis", 0);

        // Check if stored date is empty or if it's a new day
        if (storedDayMillis == 0 || currentDayMillis > storedDayMillis) {
            edit.putLong("last_reset_day_millis", currentDayMillis);
            edit.putFloat("current_amount", 0);
            edit.apply();
        }

        // ManageDrawables.setDefaultDayOfWeekColors(this, Color.GRAY, new ImageView[7]);




        // Toolbar and drawer setup
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }


        drawerLayout = findViewById(R.id.drawer_main_layout);
        drawerList = findViewById(R.id.left_drawer);

        navigationDrawerItemTitles = getResources().getStringArray(R.array.navigation_drawer_items_main_array);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, navigationDrawerItemTitles);
        drawerList.setAdapter(adapter);

        // --- THIS IS WHERE SETTINGS IS LAUNCHED ---
        drawerList.setOnItemClickListener((parent, view, position, id) -> {
            switch (position) {
                case 0:
                    // Launch Settings Activity
                    startActivity(new Intent(MainActivity.this, Settings.class));
                    break;
                case 1:
                    startActivity(new Intent(MainActivity.this, MoreInformation.class));
                    break;
            }
        });


        drawerToggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar, R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        // View bindings
        recommendedGoal = findViewById(R.id.recommended_goal);
        waterAmountText = findViewById(R.id.waterAmount);
        waterProgressBar = findViewById(R.id.progressBar);
        waterBottle = findViewById(R.id.WaterBottle);
        weeklyReportButton = findViewById(R.id.weeklyReport);

        // Hydration logic - now reading directly as ML
        containerSize = Float.parseFloat(pref.getString("container_size", "250")); // Default 250ml
        goal = Float.parseFloat(pref.getString("goal", "2000")); // Default 2000ml

        incrementCount = (containerSize / goal) * 100;

        // Get current amount (from preferences, potentially reset by date comparison above)
        currentAmount = pref.getFloat("current_amount", 0);

        waterProgressBar.setProgress((int) ((currentAmount / goal) * 100));

        waterAmountText.setText(String.format(Locale.getDefault(), "%.0f ml / %.0f ml", currentAmount, goal));


        weeklyReportButton.setOnClickListener(view -> {
            DatabaseHelper db = new DatabaseHelper(MainActivity.this);
            int[] completeDays = db.getCompleteDays();
            startActivity(new Intent(MainActivity.this, WeeklyReport.class));
        });

        // Notification setup
        if (pref.getBoolean("switch", false)) {
            addNotification();
        } else {
            cancelNotification();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        pref = PreferenceManager.getDefaultSharedPreferences(this);

        // Parse height and weight, handle missing/invalid data
        int height, weight;
        try {
            height = Integer.parseInt(pref.getString("height", "170")); // Default 170cm
        } catch (NumberFormatException e) {
            height = 170;
            Log.e("MainActivity", "Invalid height preference: " + e.getMessage());
        }
        try {
            weight = Integer.parseInt(pref.getString("weight", "70")); // Default 70kg
        } catch (NumberFormatException e) {
            weight = 70;
            Log.e("MainActivity", "Invalid weight preference: " + e.getMessage());
        }


        calculateAndDisplayRecommendedGoal(height, weight);

        // Also update the displayed current amount and progress bar in onResume
        currentAmount = pref.getFloat("current_amount", 0);
        containerSize = Float.parseFloat(pref.getString("container_size", "250")); // Reload container size as it might have changed
        goal = Float.parseFloat(pref.getString("goal", "2000")); // Reload goal as it might have changed in settings
        waterProgressBar.setProgress((int) ((currentAmount / goal) * 100));

        waterAmountText.setText(String.format(Locale.getDefault(), "%.0f ml / %.0f ml", currentAmount, goal));


        if (pref.getBoolean("switch", false)) {
            addNotification();
        } else {
            cancelNotification();
        }
    }

    public void waterOnClick(android.view.View view) {

        if (currentAmount >= goal) {
            Toast.makeText(this, "Congratulation 🎉 Your Daily Goal Completed", Toast.LENGTH_SHORT).show();
            return; // Stop execution if goal is already met or exceeded
        }


        currentAmount += containerSize;


        float displayAmount = currentAmount;
        if (displayAmount > goal) {
            displayAmount = goal;
        }

        // Recalculate and set progress to maintain accuracy
        waterProgressBar.setProgress((int) ((displayAmount / goal) * 100)); // Use displayAmount for progress bar

        waterAmountText.setText(String.format(Locale.getDefault(), "%.0f ml / %.0f ml", currentAmount, goal)); // Still show actual currentAmount in text

        SharedPreferences.Editor edit = pref.edit();
        edit.putFloat("current_amount", currentAmount);
        edit.apply();

        java.util.Date utilDate = new java.util.Date();
        java.sql.Date date = new java.sql.Date(utilDate.getTime());
        java.sql.Time time = new java.sql.Time(utilDate.getTime());
        DatabaseHelper db = new DatabaseHelper(this);
        db.insertData(time, date, goal, currentAmount, containerSize);
    }

    private void addNotification() {
        alarmMgr = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, Notify.class);

        // Use FLAG_IMMUTABLE as required for API 31+
        alarmIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(System.currentTimeMillis());

        // --- Integrate Wake Up Time & Bedtime ---
        int wakeUpHour = Integer.parseInt(pref.getString("wake_up_hour", "8"));
        int wakeUpMinute = Integer.parseInt(pref.getString("wake_up_minute", "0"));

        calendar.set(Calendar.HOUR_OF_DAY, wakeUpHour);
        calendar.set(Calendar.MINUTE, wakeUpMinute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        long repeatInterval = 1000 * 60 * 30; // 30 minutes
        alarmMgr.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), repeatInterval, alarmIntent);
    }

    private void cancelNotification() {
        if (alarmMgr != null && alarmIntent != null) {
            alarmMgr.cancel(alarmIntent);
        }
    }


    private void calculateAndDisplayRecommendedGoal(int heightCm, int weightKg) {
        // This formula is a simplified example.
        // A common rough estimate for daily water intake is:
        // Weight in kg * 30 to 40 ml (for moderately active adults)

        float recommendedGoalMl = weightKg * 35;


        if (heightCm > 150) {
            recommendedGoalMl += (heightCm - 150) * 5;
        }


        if (recommendedGoalMl < 1500) recommendedGoalMl = 1500;
        if (recommendedGoalMl > 4000) recommendedGoalMl = 4000;


        recommendedGoal.setText(String.format(Locale.getDefault(), "Recommended goal: %.0f ml", recommendedGoalMl));


    }
}







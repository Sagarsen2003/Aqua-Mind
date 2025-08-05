
package com.example.aquamind;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.sql.Date;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "water_database";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_GOAL_PROGRESS = "goal_progress";
    private static final String TABLE_DAILY_INPUT = "daily_input";

    // Date format for storing only date part (YYYY-MM-DD)
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    // Time format for storing only time part (HH:mm:ss)
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());


    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Changed column type from DATE to TEXT for explicit string formatting
        db.execSQL("CREATE TABLE " + TABLE_GOAL_PROGRESS + "(" + " date TEXT PRIMARY KEY," + " goal REAL," + " progress REAL)");
        // Changed column type from DATE/TIME to TEXT for explicit string formatting
        db.execSQL("CREATE TABLE " + TABLE_DAILY_INPUT + "(" + " date TEXT," + " time TEXT," + " amount REAL," + " PRIMARY KEY(date, time)," + " FOREIGN KEY(date) REFERENCES " + TABLE_GOAL_PROGRESS + "(date))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GOAL_PROGRESS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DAILY_INPUT);
        onCreate(db);
    }

    public void insertData(Time time, Date date, float goal, float progress, float amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        String formattedDate = DATE_FORMAT.format(date);
        String formattedTime = TIME_FORMAT.format(time);

        values.put("date", formattedDate);
        values.put("goal", goal);
        values.put("progress", progress);
        db.insertWithOnConflict(TABLE_GOAL_PROGRESS, null, values, SQLiteDatabase.CONFLICT_REPLACE);

        values.clear();
        values.put("date", formattedDate);
        values.put("time", formattedTime);
        values.put("amount", amount);
        db.insert(TABLE_DAILY_INPUT, null, values);
    }


    // New method to fetch all three columns in a single query
    public Map<String, ArrayList<String>> getDailyInputData() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT date, time, amount FROM " + TABLE_DAILY_INPUT + " ORDER BY date DESC", null);

        ArrayList<String> dates = new ArrayList<>();
        ArrayList<String> times = new ArrayList<>();
        ArrayList<String> amounts = new ArrayList<>();

        if (cursor != null) {
            try {
                int dateColIndex = cursor.getColumnIndexOrThrow("date");
                int timeColIndex = cursor.getColumnIndexOrThrow("time");
                int amountColIndex = cursor.getColumnIndexOrThrow("amount");

                if (cursor.moveToFirst()) {
                    do {
                        dates.add(cursor.getString(dateColIndex));
                        times.add(cursor.getString(timeColIndex));
                        amounts.add(String.valueOf(cursor.getFloat(amountColIndex))); // Amounts fetched are now in milliliters (ml)
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }

        Map<String, ArrayList<String>> result = new HashMap<>();
        result.put("date", dates);
        result.put("time", times);
        result.put("amount", amounts);
        return result;
    }




    public ArrayList<String> getDate() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT date FROM daily_input ORDER BY date DESC", null);
        ArrayList<String> array = new ArrayList<>();

        if(cursor != null) {
            try {
                int dateColumnIndex = cursor.getColumnIndexOrThrow("date");
                if(cursor.moveToFirst()) {
                    do {
                        array.add(cursor.getString(dateColumnIndex));
                    } while(cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return array;
    }

    public ArrayList<String> getTime() {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT time FROM daily_input ORDER BY date DESC", null);
        ArrayList<String> array = new ArrayList<>();

        if(cursor != null) {
            try {
                int timeColumnIndex = cursor.getColumnIndexOrThrow("time");
                if(cursor.moveToFirst()) {
                    do {
                        array.add(cursor.getString(timeColumnIndex));
                    } while(cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return array;
    }

    public ArrayList<String> getAmount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT amount FROM daily_input ORDER BY date DESC", null);
        ArrayList<String> array = new ArrayList<>();

        if(cursor != null) {
            try {
                int amountColumnIndex = cursor.getColumnIndexOrThrow("amount");
                if(cursor.moveToFirst()) {
                    do {
                        array.add(String.valueOf(cursor.getFloat(amountColumnIndex))); // Amounts fetched are now in milliliters (ml)
                    } while(cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return array;
    }

    public int[] getCompleteDays() {

        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        c.add(Calendar.DATE, -7);
        String startDateString = DATE_FORMAT.format(c.getTime());

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GOAL_PROGRESS + " WHERE date >= ? ORDER BY date DESC", new String[]{startDateString});

        int[] daysOfWeek = {-1,-1,-1,-1,-1,-1,-1};
        int arrayCounter = 0;

        if(cursor != null) {
            try {
                int dateColIndex = cursor.getColumnIndexOrThrow("date");
                int progressColIndex = cursor.getColumnIndexOrThrow("progress");
                int goalColIndex = cursor.getColumnIndexOrThrow("goal");

                if(cursor.moveToFirst()) {
                    do{
                        java.util.Date recordDate = null;
                        try {
                            recordDate = DATE_FORMAT.parse(cursor.getString(dateColIndex));
                        } catch (java.text.ParseException e) {
                            e.printStackTrace();
                            continue;
                        }

                        if(recordDate != null) {
                            if(cursor.getFloat(progressColIndex) >= cursor.getFloat(goalColIndex)) {
                                Calendar dayCal = Calendar.getInstance();
                                dayCal.setTime(recordDate);
                                daysOfWeek[arrayCounter] = dayCal.get(Calendar.DAY_OF_WEEK);
                                arrayCounter++;
                                if (arrayCounter >= 7) {
                                    break;
                                }
                            }
                        }

                    } while(cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        return daysOfWeek;
    }
}





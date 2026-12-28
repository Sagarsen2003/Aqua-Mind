package com.example.aquamind;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

final class DatabaseHelper extends SQLiteOpenHelper {
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss", java.util.Locale.ROOT);

    record Drink(long id, String time, int amount) {}
    record Day(LocalDate date, int goal, int total, List<Drink> drinks) {
        boolean complete() { return total >= goal; }
        int percent() { return complete() ? 100 : Math.min(99,Math.round(100f * total / goal)); }
    }

    DatabaseHelper(Context context) {
        super(context, "water_database", null, 2);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE goals(date TEXT PRIMARY KEY, goal INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE drinks(id INTEGER PRIMARY KEY AUTOINCREMENT, date TEXT NOT NULL, " +
                "time TEXT NOT NULL, amount INTEGER NOT NULL CHECK(amount > 0))");
        db.execSQL("CREATE INDEX by_day ON drinks(date, time)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onCreate(db);
        db.execSQL("INSERT INTO goals SELECT date, round(goal) FROM goal_progress WHERE goal >= 1");
        db.execSQL("INSERT INTO drinks(date,time,amount) SELECT date,time,round(amount) FROM daily_input " +
                "WHERE amount >= 1 ORDER BY date,time");
        // v1 used a date/time primary key. Multiple taps in a second only updated the daily total.
        db.execSQL("INSERT INTO drinks(date,time,amount) SELECT g.date, '', " +
                "round(g.progress) - coalesce(sum(d.amount),0) AS missing FROM goal_progress g " +
                "LEFT JOIN drinks d ON g.date=d.date GROUP BY g.date HAVING missing > 0");
        // The old SimpleDateFormat used the phone's locale, including localized digits.
        normalizeDates(db);
        db.execSQL("DROP TABLE daily_input");
        db.execSQL("DROP TABLE goal_progress");
    }

    private static String asciiDigits(String value) {
        StringBuilder result = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            int digit = Character.digit(ch, 10);
            result.append(digit < 0 ? ch : (char)('0' + digit));
        }
        return result.toString();
    }

    private static void normalizeDates(SQLiteDatabase db) {
        List<String> dates = new ArrayList<>();
        try (Cursor c = db.rawQuery("SELECT date FROM goals UNION SELECT date FROM drinks",null)) {
            while (c.moveToNext()) dates.add(c.getString(0));
        }
        for (String date : dates) {
            String normalized = asciiDigits(date);
            if (!date.equals(normalized)) {
                db.execSQL("UPDATE OR REPLACE goals SET date=? WHERE date=?", new Object[]{normalized,date});
                db.execSQL("UPDATE drinks SET date=? WHERE date=?", new Object[]{normalized,date});
            }
        }
        try (Cursor c = db.rawQuery("SELECT id,time FROM drinks WHERE time GLOB '*[^0-9:]*'",null)) {
            while (c.moveToNext()) {
                db.execSQL("UPDATE drinks SET time=? WHERE id=?",new Object[]{asciiDigits(c.getString(1)),c.getLong(0)});
            }
        }
    }

    void saveGoal(LocalDate date, int goal) {
        getWritableDatabase().execSQL("INSERT OR REPLACE INTO goals VALUES(?,?)",
                new Object[]{date.toString(), goal});
    }

    void add(LocalDateTime now, int amount, int goal) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            saveGoal(now.toLocalDate(), goal);
            ContentValues values = new ContentValues();
            values.put("date", now.toLocalDate().toString());
            values.put("time", CLOCK.format(now));
            values.put("amount", amount);
            db.insertOrThrow("drinks", null, values);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    void edit(long id, int amount) {
        getWritableDatabase().execSQL("UPDATE drinks SET amount=? WHERE id=?", new Object[]{amount, id});
    }

    void delete(long id) {
        getWritableDatabase().delete("drinks", "id=?", new String[]{Long.toString(id)});
    }

    Day day(LocalDate date, int fallbackGoal) {
        String[] args = {date.toString()};
        int goal = fallbackGoal;
        int total = 0;
        List<Drink> drinks = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT goal FROM goals WHERE date=?", args)) {
            if (c.moveToFirst() && c.getInt(0) > 0) goal = c.getInt(0);
        }
        try (Cursor c = db.rawQuery("SELECT id,time,amount FROM drinks WHERE date=? ORDER BY time DESC,id DESC", args)) {
            while (c.moveToNext()) {
                total += c.getInt(2);
                drinks.add(new Drink(c.getLong(0), c.getString(1), c.getInt(2)));
            }
        }
        return new Day(date, goal, total, drinks);
    }
}

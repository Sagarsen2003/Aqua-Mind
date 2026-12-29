package com.example.aquamind;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.Application;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowAlertDialog;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "en-rUS-w393dp-h850dp-mdpi")
public class TrackerTest {
    private final Application app = RuntimeEnvironment.getApplication();
    private final LocalDateTime noon = LocalDateTime.of(2026,12,28,12,0);

    @Test public void rapidLoggingCorrectionsAndDailyRollover() {
        try (DatabaseHelper db = new DatabaseHelper(app)) {
            LocalDate date = noon.toLocalDate();
            db.add(noon,250,500);
            db.add(noon,325,500);
            DatabaseHelper.Day day = db.day(date,2000);
            assertEquals(575,day.total());
            assertEquals(2,day.drinks().size());
            assertEquals(100,day.percent());
            assertTrue(day.complete());
            assertEquals(0,db.day(date.plusDays(1),2000).total());
            db.edit(day.drinks().get(0).id(),100);
            assertEquals(350,db.day(date,2000).total());
            db.delete(day.drinks().get(1).id());
            assertEquals(100,db.day(date,2000).total());
            db.saveGoal(date,400);
            assertEquals(25,db.day(date,2000).percent());
            db.add(noon.plusDays(1),200,1000);
            assertEquals(400,db.day(date,1000).goal());
        }
    }

    @Test public void upgradesOriginalSchemaWithoutLosingCollapsedTaps() {
        try (SQLiteDatabase old = app.openOrCreateDatabase("water_database",Context.MODE_PRIVATE,null)) {
            old.execSQL("CREATE TABLE goal_progress(date TEXT PRIMARY KEY, goal REAL, progress REAL)");
            old.execSQL("CREATE TABLE daily_input(date TEXT,time TEXT,amount REAL,PRIMARY KEY(date,time))");
            old.execSQL("INSERT INTO goal_progress VALUES('2026-12-28',1800,750)");
            old.execSQL("INSERT INTO daily_input VALUES('2026-12-28','12:00:00',250)");
            old.execSQL("INSERT INTO daily_input VALUES('2026-12-28','12:01:00',250)");
            old.execSQL("INSERT INTO goal_progress VALUES('২০২৬-১২-২৭',2000,350)");
            old.execSQL("INSERT INTO daily_input VALUES('২০২৬-১২-২৭','১২:৩০:০০',350)");
            old.setVersion(1);
        }
        try (DatabaseHelper db = new DatabaseHelper(app)) {
            DatabaseHelper.Day day = db.day(noon.toLocalDate(),2000);
            assertEquals(750,day.total());
            assertEquals(1800,day.goal());
            assertEquals(3,day.drinks().size());
            assertEquals("",day.drinks().get(2).time());
            assertEquals("12:01:00",day.drinks().get(0).time());
            DatabaseHelper.Day prior = db.day(noon.toLocalDate().minusDays(1),1500);
            assertEquals(2000,prior.goal());
            assertEquals("12:30:00",prior.drinks().get(0).time());
        }
    }

    @Test public void legacyPreferencesAndInvalidValues() {
        Profile profile = new Profile(app);
        profile.prefs.edit().putString("goal","bad").putString("weight","0")
                .putString("wake_up_hour","6").putString("wake_up_minute","45").apply();
        assertEquals(2000,profile.goal());
        assertEquals(405,profile.start());
        assertEquals(2550,profile.estimate());
        profile.set("weight",150);
        assertEquals(4000,profile.estimate());
        profile.set("weight",25);
        assertEquals(1500,profile.estimate());
    }

    @Test public void scheduleHonorsWindowAndInterval() {
        assertEquals(noon.plusMinutes(15),Notify.next(noon,495,1320,60));
        assertEquals(noon.plusHours(1),Notify.next(noon,480,1320,60));
        assertEquals(noon.plusDays(1).minusHours(4),Notify.next(noon.withHour(21),480,1320,60));
        assertEquals(noon.minusHours(4),Notify.next(noon.withHour(5),480,1320,60));
    }

    @Test public void alarmRestoredAndCancelled() {
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        Profile profile = new Profile(app);
        profile.prefs.edit().putBoolean("switch",true).apply();
        AlarmManager alarms = app.getSystemService(AlarmManager.class);
        new Notify().onReceive(app,new Intent(Intent.ACTION_BOOT_COMPLETED));
        assertNotNull(shadowOf(alarms).peekNextScheduledAlarm());
        assertEquals(0,app.getSystemService(NotificationManager.class).getActiveNotifications().length);
        profile.prefs.edit().putBoolean("switch",false).apply();
        Notify.schedule(app);
        assertNull(shadowOf(alarms).peekNextScheduledAlarm());
    }

    @Test public void quietHoursAndCompletedGoalsSuppressNotifications() {
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS);
        Profile profile = new Profile(app);
        profile.prefs.edit().putBoolean("switch",true).apply();
        NotificationManager manager = app.getSystemService(NotificationManager.class);
        Notify.remind(app,noon.withHour(22));
        assertEquals(0,manager.getActiveNotifications().length);
        Notify.remind(app,noon);
        assertEquals(1,manager.getActiveNotifications().length);
        manager.cancelAll();
        try (DatabaseHelper db = new DatabaseHelper(app)) {
            db.add(noon,profile.goal(),profile.goal());
        }
        Notify.remind(app,noon.plusHours(1));
        assertEquals(0,manager.getActiveNotifications().length);
    }

    private View find(View view, String label) {
        if (label.equals(view.getContentDescription()) ||
                view instanceof TextView text && label.contentEquals(text.getText())) return view;
        if (view instanceof ViewGroup group) {
            for (int i=0; i<group.getChildCount(); i++) {
                View hit = find(group.getChildAt(i),label);
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private void click(View root,String label) {
        View target = find(root,label);
        assertNotNull(label,target);
        assertTrue(label,target.performClick());
    }

    @Test public void addingCustomAmountAndNavigatingHistory() {
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity activity = controller.get();
            View view = activity.findViewById(android.R.id.content);
            click(view,"Add 250 ml");
            click(view,"Add custom amount");
            shadowOf(android.os.Looper.getMainLooper()).idle();
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            EditText input = (EditText)dialog.getCurrentFocus();
            input.setText("0");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            assertTrue(dialog.isShowing());
            input.setText("425");
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            assertNotNull(find(view,"675"));
            click(view,"History");
            assertNotNull(find(view,"425 ml"));
            click(view,"Previous week");
            assertNotNull(find(view,"No drinks logged"));
            click(view,"Back to today");
            assertNotNull(find(view,"250 ml"));
            click(view,"Settings");
            assertNotNull(find(view,"Water reminders"));
            click(view,"Guide");
            assertNotNull(find(view,"Further reading"));
        }
    }

    @Test public void themeChoiceSurvivesRestartAndPreservesDrinks() {
        Profile profile = new Profile(app);
        assertEquals(Profile.Theme.SYSTEM,profile.theme());
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            View root = controller.get().findViewById(android.R.id.content);
            click(root,"Add 250 ml");
            click(root,"Settings");
            click(root,"Dark theme");
            shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(Profile.Theme.DARK,profile.theme());
        }
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            MainActivity activity = controller.get();
            assertTrue(activity.dark);
            assertEquals(0xff081220,activity.background);
            View root = activity.findViewById(android.R.id.content);
            assertNotNull(find(root,"250"));
            click(root,"Settings");
            assertTrue(find(root,"Dark theme").isSelected());
            click(root,"System theme");
            shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(Profile.Theme.SYSTEM,profile.theme());
        }
    }

    @Test @Config(qualifiers = "+night")
    public void followsSystemNightAndAllowsLightOverride() {
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            assertTrue(controller.get().dark);
            View root = controller.get().findViewById(android.R.id.content);
            click(root,"Settings");
            click(root,"Light theme");
            shadowOf(android.os.Looper.getMainLooper()).idle();
        }
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            assertFalse(controller.get().dark);
            assertEquals(0xfff4f8fc,controller.get().background);
        }
    }

    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void renderPreviews() throws IOException {
        android.widget.ImageView launcher = new android.widget.ImageView(app);
        launcher.setScaleType(android.widget.ImageView.ScaleType.FIT_XY);
        launcher.setImageDrawable(app.getApplicationInfo().loadIcon(app.getPackageManager()));
        assertTrue(launcher.getDrawable() instanceof android.graphics.drawable.AdaptiveIconDrawable);
        capture(launcher,"Aquamind",512,512);
        try (DatabaseHelper db = new DatabaseHelper(app)) {
            LocalDate today = LocalDate.now();
            int[] totals = {2000,1250,1700,2150,950,2000,1500};
            for (int i = 1; i <= 13; i++) {
                LocalDate date = today.minusDays(i);
                int total = totals[date.getDayOfWeek().getValue()-1];
                for (int hour=8; total>0; hour+=3) {
                    int portion = Math.min(total,500);
                    db.add(date.atTime(hour,15),portion,2000);
                    total -= portion;
                }
            }
            db.add(today.atTime(8,0),250,2000);
            db.add(today.atTime(10,30),500,2000);
            db.add(today.atTime(12,15),250,2000);
            db.add(today.atTime(14,20),250,2000);
        }
        renderTheme(Profile.Theme.LIGHT,"");
        renderTheme(Profile.Theme.DARK,"Dark");
    }

    private void renderTheme(Profile.Theme theme, String suffix) throws IOException {
        new Profile(app).setTheme(theme);
        try (var controller = Robolectric.buildActivity(MainActivity.class).setup()) {
            assertEquals(theme == Profile.Theme.DARK,controller.get().dark);
            View root = controller.get().findViewById(android.R.id.content);
            for (String tab : new String[]{"Today","History","Guide","Settings"}) {
                click(root,tab);
                if (tab.equals("History")) click(root,"Previous week");
                capture(root,tab+suffix,393,860);
            }
            capture(root,"SettingsCompact"+suffix,320,640);
            click(root,"Today");
            capture(root,"Compact"+suffix,320,640);
        }
    }

    private void capture(View root,String name,int width,int height) throws IOException {
        root.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.EXACTLY));
        root.layout(0,0,width,height);
        Bitmap bitmap = Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        root.draw(new Canvas(bitmap));
        File dir = new File("build/previews");
        assertTrue(dir.exists() || dir.mkdirs());
        try (FileOutputStream stream = new FileOutputStream(new File(dir,name + ".png"))) {
            assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,stream));
        }
    }
}

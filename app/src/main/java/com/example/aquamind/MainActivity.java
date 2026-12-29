package com.example.aquamind;

import static com.example.aquamind.Artwork.Symbol.*;

import android.Manifest;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.app.TimePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainActivity extends Ui {
    private static final String[] TABS = {"Today","History","Guide","Settings"};
    private static final Artwork.Symbol[] ICONS = {DROP,CHART,BOOK,GEAR};
    private final OnBackPressedCallback back = new OnBackPressedCallback(false) {
        @Override public void handleOnBackPressed() { navigate(0); }
    };
    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                setReminders(granted);
                if (!granted) notificationSettings();
            });
    private DatabaseHelper db;
    private Profile profile;
    private LinearLayout content, tabs;
    private ScrollView scroll;
    private LocalDate today, selected;
    private int tab;
    private Toast feedback;

    private final Runnable rollover = new Runnable() {
        @Override public void run() {
            if (!LocalDate.now().equals(today)) render();
            scroll.postDelayed(this, 1000);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DatabaseHelper(this);
        profile = new Profile(this);
        today = LocalDate.now();
        selected = today;
        if (state != null) {
            tab = state.getInt("tab");
            selected = LocalDate.parse(state.getString("selected",today.toString()));
        }
        getOnBackPressedDispatcher().addCallback(this,back);
        WindowCompat.setDecorFitsSystemWindows(getWindow(),false);
        LinearLayout root = box(false);
        root.setBackgroundColor(background);
        scroll = put(root,new ScrollView(this),FILL,0,1,0);
        scroll.setVerticalScrollBarEnabled(false);
        FrameLayout center = new FrameLayout(this) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                content.getLayoutParams().width = Math.min(dp(600), MeasureSpec.getSize(widthSpec));
                super.onMeasure(widthSpec,heightSpec);
            }
        };
        scroll.addView(center);
        content = box(false);
        center.addView(content,new FrameLayout.LayoutParams(FILL,WRAP,Gravity.CENTER_HORIZONTAL));
        content.setPadding(dp(19),dp(10),dp(19),dp(24));
        tabs = add(root,box(true),0);
        tabs.setBackgroundColor(surface);
        tabs.setElevation(dp(6));
        setContentView(root);
        WindowCompat.getInsetsController(getWindow(),root).setAppearanceLightStatusBars(!dark);
        WindowCompat.getInsetsController(getWindow(),root).setAppearanceLightNavigationBars(!dark);
        ViewCompat.setOnApplyWindowInsetsListener(root,(view,windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            root.setPadding(bars.left,bars.top,bars.right,0);
            tabs.setPadding(0,dp(6),0,dp(7)+bars.bottom);
            return windowInsets;
        });
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        navigate(0);
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        state.putInt("tab",tab);
        state.putString("selected",selected.toString());
        super.onSaveInstanceState(state);
    }

    @Override protected void onResume() {
        super.onResume();
        if (profile.start() >= profile.end()) profile.set("end",1439);
        if (profile.start() >= profile.end()) profile.startAt(480);
        Notify.schedule(this);
        render();
        scroll.postDelayed(rollover,1000);
    }

    @Override protected void onPause() {
        scroll.removeCallbacks(rollover);
        super.onPause();
    }

    @Override protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    private void navigate(int index) {
        tab = index;
        selected = LocalDate.now();
        scroll.scrollTo(0,0);
        render();
    }

    private void render() {
        LocalDate now = LocalDate.now();
        if (selected.equals(today) || selected.isAfter(now)) selected = now;
        today = now;
        back.setEnabled(tab != 0);
        tabs.removeAllViews();
        content.removeAllViews();
        for (int i=0; i<TABS.length; i++) {
            int index = i;
            int color = i == tab ? accent : secondary;
            LinearLayout item = put(tabs,box(false),0,WRAP,1,0);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(54));
            LinearLayout chip = put(item,box(true),56,31,0,0);
            chip.setGravity(Gravity.CENTER);
            if (i == tab) chip.setBackground(shape(highlight,16));
            icon(chip,ICONS[i],color,21);
            put(item,text(TABS[i],12,color,true),WRAP,WRAP,0,3);
            item.setSelected(i == tab);
            tap(item,TABS[i],() -> navigate(index));
        }
        switch (tab) {
            case 1 -> history();
            case 2 -> guide();
            case 3 -> settings();
            default -> home();
        }
    }

    private void message(String value) {
        if (feedback != null) feedback.cancel();
        feedback = Toast.makeText(this,value,Toast.LENGTH_SHORT);
        feedback.show();
    }

    private String date(LocalDate day,String pattern) {
        return day.format(DateTimeFormatter.ofPattern(pattern,Locale.getDefault()));
    }

    private String clock(LocalTime time) {
        String pattern = DateFormat.is24HourFormat(this) ? "HH:mm" : "h:mm a";
        return time.format(DateTimeFormatter.ofPattern(pattern,Locale.getDefault()));
    }

    private void title(String name, String detail) {
        add(content,text(name,30,ink,true),12);
        add(content,text(detail,15,secondary,false),5);
    }

    private void home() {
        DatabaseHelper.Day day = db.day(today,profile.goal());
        LinearLayout header = add(content,box(true),0);
        ImageView logo = put(header,new ImageView(this),36,36,0,0);
        logo.setImageResource(R.mipmap.ic_launcher);
        space(header,10);
        put(header,text("Aquamind",24,ink,true),0,WRAP,1,0);
        LinearLayout bell = put(header,iconButton(BELL,"Reminder settings",() -> navigate(3)),48,48,0,0);
        bell.setBackground(shape(surface,24));
        hero(day);

        LinearLayout quick = add(content,box(true),20);
        put(quick,text("Quick add",20,ink,true),0,WRAP,1,0);
        quick.addView(text("Tap to log",13,secondary,false));
        LinearLayout sizes = add(content,box(true),12);
        int[] amounts = {150,profile.serving(),350,500};
        Artwork.Symbol[] vessels = {SMALL,GLASS,MUG,BOTTLE};
        for (int i=0; i<amounts.length; i++) {
            int amount = amounts[i];
            if (i != 1 && amount == amounts[1]) amount = 250;
            final int portion = amount;
            if (i > 0) space(sizes,8);
            LinearLayout tile = put(sizes,box(false),0,WRAP,1,0);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(shape(surface,17));
            pad(tile,1,12);
            icon(tile,vessels[i],accent,42);
            TextView caption = put(tile,text(portion + " ml",14,ink,true),WRAP,WRAP,0,6);
            caption.setGravity(Gravity.CENTER);
            tap(tile,"Add " + portion + " ml",() -> log(portion));
        }
        button(content,PLUS,"Add custom amount",() -> input("Add water","ml",0,5000,"Add",this::log,null));
        LinearLayout logHeader = add(content,box(true),10);
        put(logHeader,text("Today’s log",20,ink,true),0,WRAP,1,0);
        logHeader.addView(link("View history",() -> navigate(1)));
        entries(day,3);
    }

    private void hero(DatabaseHelper.Day day) {
        FrameLayout hero = put(content,new FrameLayout(this),FILL,WRAP,0,14);
        hero.setBackground(shape(highlight,26));
        hero.setClipToOutline(true);
        hero.addView(new Artwork(this,SEA,accent),new FrameLayout.LayoutParams(FILL,FILL));
        LinearLayout front = box(false);
        hero.addView(front,new FrameLayout.LayoutParams(FILL,WRAP));
        front.setPadding(dp(20),dp(19),dp(20),dp(17));
        front.setMinimumHeight(dp(234));
        LinearLayout dateLine = add(front,box(true),0);
        icon(dateLine,CALENDAR,ink,16);
        space(dateLine,7);
        dateLine.addView(text("Today, " + date(today,"d MMM"),14,ink,true));
        LinearLayout total = add(front,box(true),11);
        total.setGravity(Gravity.BOTTOM);
        TextView amount = text(num(day.total()),42,ink,true);
        total.addView(amount);
        space(total,6);
        TextView unit = text("ml",20,ink,true);
        unit.setPadding(0,0,0,dp(5));
        total.addView(unit);
        LinearLayout target = put(front,box(true),WRAP,WRAP,0,0);
        target.setMinimumHeight(dp(48));
        target.addView(text("of " + ml(day.goal()),15,ink,true));
        space(target,8);
        icon(target,EDIT,accent,15);
        pad(target,0,2);
        tap(target,"Change daily goal, " + ml(day.goal()),this::goalDialog);
        LinearLayout meter = put(front,box(true),WRAP,WRAP,0,0);
        LinearLayout track = put(meter,box(true),96,8,0,0);
        track.setBackground(shape(dark ? 0xff435d88 : 0xbaffffff,5));
        track.setWeightSum(100);
        put(track,new View(this),0,8,day.percent(),0).setBackground(shape(accent,5));
        space(meter,8);
        meter.addView(text(day.percent() + "%",14,accent,true));
        put(front,new View(this),FILL,47,1,0);
        LinearLayout status = add(front,box(true),0);
        icon(status,day.complete() ? CHECK : TARGET,0xffffffff,18);
        space(status,7);
        String remaining = day.complete() ? "Goal reached" : ml(day.goal()-day.total()) + " left";
        put(status,text(remaining,14,0xffffffff,true),0,WRAP,1,0);
        int count = day.drinks().size();
        status.addView(text(count + (count == 1 ? " drink" : " drinks"),14,0xffffffff,true));
    }

    private void log(int amount) {
        LocalDateTime now = LocalDateTime.now();
        db.add(now,amount,profile.goal());
        DatabaseHelper.Day day = db.day(now.toLocalDate(),profile.goal());
        boolean justReached = day.complete() && day.total() - amount < day.goal();
        if (day.complete()) getSystemService(NotificationManager.class).cancel(1);
        render();
        message(justReached ? "Daily goal reached!" : ml(amount) + " added");
    }

    private void entries(DatabaseHelper.Day day, int limit) {
        LinearLayout list = card(content,4);
        if (day.drinks().isEmpty()) {
            LinearLayout empty = add(list,box(true),0);
            pad(empty,18,18);
            icon(empty,WAVE,accent,26);
            space(empty,13);
            LinearLayout copy = put(empty,box(false),0,WRAP,1,0);
            copy.addView(text("No drinks logged",15,ink,true));
            if (day.date().equals(today)) {
                if (tab == 0) add(copy,text("Choose a size above to start.",14,secondary,false),4);
                else empty.addView(link("Add water",() -> navigate(0)));
            }
            return;
        }
        int shown = 0;
        for (DatabaseHelper.Drink drink : day.drinks()) {
            if (shown >= limit) break;
            if (shown++ > 0) divider(list);
            String timestamp = drink.time().isEmpty() ? "Imported total" : clock(LocalTime.parse(drink.time()));
            row(list,DROP,ml(drink.amount()),timestamp,() ->
                    input("Edit drink","ml",drink.amount(),5000,"Save",amount -> {
                        db.edit(drink.id(),amount);
                        render();
                    },() -> {
                        db.delete(drink.id());
                        render();
                    }));
        }
    }

    private void history() {
        title("History","Weekly progress and daily logs");
        LocalDate monday = selected.with(DayOfWeek.MONDAY);
        LinearLayout range = add(content,box(true),12);
        put(range,iconButton(BACK,"Previous week",() -> {
            selected = selected.minusWeeks(1);
            render();
        }),48,48,0,0);
        String dates = date(monday,"d MMM") + " – " + date(monday.plusDays(6),"d MMM yyyy");
        TextView week = put(range,text(dates,16,ink,true),0,WRAP,1,0);
        week.setGravity(Gravity.CENTER);
        LinearLayout next = put(range,iconButton(NEXT,"Next week",() -> {
            selected = selected.plusWeeks(1);
            render();
        }),48,48,0,0);
        if (monday.plusWeeks(1).isAfter(today)) next.setVisibility(View.INVISIBLE);

        LinearLayout chart = card(content,8);
        pad(chart,10,16);
        List<DatabaseHelper.Day> days = new ArrayList<>();
        int total = 0, complete = 0;
        for (int i=0; i<7; i++) {
            DatabaseHelper.Day day = db.day(monday.plusDays(i),profile.goal());
            days.add(day);
            total += day.total();
            if (day.complete()) complete++;
        }
        LinearLayout summary = add(chart,box(true),0);
        pad(summary,8,0);
        put(summary,text(ml(total),24,ink,true),0,WRAP,1,0);
        summary.addView(text(complete + "/7 goals met",14,success,true));
        LinearLayout bars = add(chart,box(true),16);
        for (DatabaseHelper.Day day : days) {
            LocalDate when = day.date();
            boolean active = when.equals(selected);
            LinearLayout column = put(bars,box(false),0,WRAP,1,0);
            column.setGravity(Gravity.CENTER);
            pad(column,0,10);
            if (active) column.setBackground(shape(highlight,16));
            int color = day.complete() ? success : accent;
            icon(column,day.complete() ? CHECK : DROP,day.total()==0 ? secondary : color,14);
            LinearLayout bar = put(column,box(false),16,94,0,8);
            bar.setGravity(Gravity.BOTTOM);
            bar.setBackground(shape(chartTrack,10));
            int height = day.total() == 0 ? 0 : Math.max(3,94 * day.percent() / 100);
            put(bar,new View(this),16,height,0,0).setBackground(shape(color,10));
            put(column,text(date(when,"EEE"),12,active ? accent : secondary,true),WRAP,WRAP,0,9);
            put(column,text(date(when,"d"),15,active ? accent : ink,true),WRAP,WRAP,0,3);
            if (when.isAfter(today)) column.setAlpha(.45f);
            else tap(column,date(when,"d MMMM") + ", " + ml(day.total()) + ", " + day.percent() + "%",() -> {
                selected = when;
                render();
            });
        }
        DatabaseHelper.Day day = days.get(selected.getDayOfWeek().getValue()-1);
        LinearLayout details = add(content,box(true),16);
        put(details,text(date(selected,"EEE, d MMM"),20,ink,true),0,WRAP,1,0);
        if (!selected.equals(today)) details.addView(link("Back to today",() -> navigate(1)));
        String progress = ml(day.total()) + " of " + ml(day.goal()) + "   ·   " + day.percent() + "%";
        add(content,text(progress,14,secondary,false),5);
        space(content,10);
        entries(day,Integer.MAX_VALUE);
    }

    private void guide() {
        title("Hydration guide","Small habits for everyday hydration");
        FrameLayout art = put(content,new FrameLayout(this),FILL,164,0,20);
        art.setBackground(shape(highlight,26));
        art.setClipToOutline(true);
        art.addView(new Artwork(this,SEA,accent),new FrameLayout.LayoutParams(FILL,FILL));
        TextView caption = text("A little,\noften.",26,ink,true);
        pad(caption,20,20);
        art.addView(caption);
        tip(HEART,"Why water matters","Water helps regulate your temperature, cushions your joints and helps your body remove waste.");
        tip(SUN,"Adjust to your day","Heat and exercise can change how much fluid you need. If you have a prescribed fluid limit, follow your care team’s guidance.");
        tip(GLASS,"Make it a habit","Keep a refillable bottle nearby. Try a glass of water with meals or add lemon for a change of flavour.");
        tip(LEAF,"Beyond plain water","Other drinks and foods such as fruit also contribute to your fluid intake. This log counts only what you enter.");
        heading(content,"Further reading",22);
        LinearLayout more = card(content,12);
        row(more,BOOK,"Water and healthier drinks","CDC",() -> read("https://www.cdc.gov/healthy-weight-growth/water-healthy-drinks/index.html"));
        divider(more);
        row(more,BOOK,"Water, drinks and hydration","NHS",() -> read("https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/water-drinks-nutrition/"));
    }

    private void tip(Artwork.Symbol symbol, String title, String body) {
        LinearLayout group = card(content,14);
        pad(group,17,16);
        LinearLayout header = add(group,box(true),0);
        icon(header,symbol,accent,22);
        space(header,10);
        header.addView(text(title,17,ink,true));
        add(group,text(body,15,secondary,false),9).setLineSpacing(dp(3),1);
    }

    private void read(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));
        } catch (ActivityNotFoundException ignored) {
            message("No browser is available.");
        }
    }

    private void appearance() {
        heading(content,"Appearance",22);
        LinearLayout choices = add(content,box(true),10);
        choices.setBackground(shape(surface,19));
        pad(choices,5,5);
        Profile.Theme current = profile.theme();
        for (Profile.Theme option : Profile.Theme.values()) {
            boolean active = current == option;
            LinearLayout item = put(choices,box(true),0,WRAP,1,0);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(48));
            pad(item,2,8);
            item.setSelected(active);
            if (active) item.setBackground(shape(highlight,15));
            int tint = active ? accent : secondary;
            Artwork.Symbol symbol = switch (option) {
                case SYSTEM -> DEVICE;
                case LIGHT -> SUN;
                case DARK -> MOON;
            };
            icon(item,symbol,tint,18);
            space(item,5);
            item.addView(text(option.label,14,tint,true));
            tap(item,option.label + " theme",() -> {
                if (option == profile.theme()) return;
                profile.setTheme(option);
                recreate();
            });
        }
    }

    private void settings() {
        title("Settings","Appearance, goals and reminders");
        appearance();
        heading(content,"Daily target",22);
        LinearLayout goals = card(content,10);
        row(goals,TARGET,"Daily goal",ml(profile.goal()),this::goalDialog);
        divider(goals);
        row(goals,GLASS,"My glass",ml(profile.serving()),() ->
                input("Quick-add glass","ml",profile.serving(),5000,"Save",amount -> {
                    profile.set("container_size",amount);
                    render();
                },null));

        heading(content,"Reminders",22);
        LinearLayout reminders = card(content,10);
        boolean blocked = profile.enabled() && !Notify.allowed(this);
        row(reminders,BELL,"Water reminders",blocked ? "Blocked" : profile.enabled() ? "On" : "Off",
                this::toggleReminders);
        if (blocked) add(reminders,link("Allow notifications in Android settings",this::notificationSettings),0);
        divider(reminders);
        row(reminders,SUN,"Start at",timeLabel(profile.start()),() -> pickTime(true));
        divider(reminders);
        row(reminders,MOON,"Stop at",timeLabel(profile.end()),() -> pickTime(false));
        divider(reminders);
        row(reminders,CLOCK,"Repeat every",profile.interval() + " min",this::pickInterval);
        add(content,text("Reminders pause when you reach your goal. Android may delay them to save battery.",13,secondary,false),10);

        heading(content,"Personal estimate",22);
        LinearLayout personal = card(content,10);
        row(personal,EDIT,"Height",profile.height() + " cm",() -> measurement("Height","height","cm",300,profile.height()));
        divider(personal);
        row(personal,EDIT,"Weight",profile.weight() + " kg",() -> measurement("Weight","weight","kg",600,profile.weight()));
        divider(personal);
        add(personal,link("Use estimate of " + ml(profile.estimate()),() -> saveGoal(profile.estimate())),4);
        add(content,text("This rough estimate uses your height and weight. Individual needs vary. Follow any fluid limits set by your clinician.",13,secondary,false),10);
    }

    private void measurement(String label,String key,String unit,int max,int value) {
        input(label,unit,value,max,"Save",n -> {
            profile.set(key,n);
            render();
        },null);
    }

    private void goalDialog() {
        input("Daily goal","ml",profile.goal(),10000,"Save",this::saveGoal,null);
    }

    private void saveGoal(int amount) {
        db.saveGoal(LocalDate.now(),amount);
        profile.set("goal",amount);
        if (db.day(LocalDate.now(),amount).complete()) getSystemService(NotificationManager.class).cancel(1);
        render();
        message("Daily goal set to " + ml(amount));
    }

    private void toggleReminders() {
        if (profile.enabled()) setReminders(false);
        else if (Notify.allowed(this)) setReminders(true);
        else if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            permission.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else notificationSettings();
    }

    private void notificationSettings() {
        new AlertDialog.Builder(this).setTitle("Notifications are off")
                .setMessage("Allow Aquamind notifications in Android settings to receive water reminders.")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Open settings",(d,i) -> {
                    Intent settings = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName()));
                    startActivity(settings);
                }).show();
    }

    private void setReminders(boolean value) {
        profile.prefs.edit().putBoolean("switch",value).apply();
        updateSchedule();
    }

    private void updateSchedule() {
        Notify.schedule(this);
        render();
    }

    private String timeLabel(int minutes) { return clock(LocalTime.of(minutes/60,minutes%60)); }

    private void pickTime(boolean start) {
        int value = start ? profile.start() : profile.end();
        new TimePickerDialog(this,(view,hour,minute) -> {
            int time = hour * 60 + minute;
            if (start ? time >= profile.end() : time <= profile.start()) {
                message("Start must be earlier than stop on the same day.");
                return;
            }
            if (start) profile.startAt(time);
            else profile.set("end",time);
            updateSchedule();
        },value/60,value%60,DateFormat.is24HourFormat(this)).show();
    }

    private void pickInterval() {
        String[] options = new String[Profile.INTERVALS.length];
        int checked = -1;
        for (int i=0; i<options.length; i++) {
            options[i] = Profile.INTERVALS[i] + " minutes";
            if (Profile.INTERVALS[i] == profile.interval()) checked = i;
        }
        new AlertDialog.Builder(this).setTitle("Repeat every").setSingleChoiceItems(options,checked,(d,i) -> {
            profile.set("interval",Profile.INTERVALS[i]);
            d.dismiss();
            updateSchedule();
        }).setNegativeButton("Cancel",null).show();
    }
}

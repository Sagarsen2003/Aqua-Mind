package com.example.aquamind;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static com.example.aquamind.Artwork.Symbol.*;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.ComponentActivity;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.IntConsumer;

abstract class Ui extends ComponentActivity {
    boolean dark;
    int background, surface, ink, secondary, accent, highlight, border, success, onAccent, chartTrack;
    static final int FILL = MATCH_PARENT, WRAP = WRAP_CONTENT;

    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        Profile.Theme preference = new Profile(base).theme();
        if (preference == Profile.Theme.SYSTEM) return;
        // Override only night mode, leaving locale, density and font scale to Android.
        Configuration config = new Configuration();
        config.uiMode = preference == Profile.Theme.DARK
                ? Configuration.UI_MODE_NIGHT_YES : Configuration.UI_MODE_NIGHT_NO;
        applyOverrideConfiguration(config);
    }

    static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        dark = isDark(this);
        background = getColor(R.color.background);
        surface = getColor(R.color.surface);
        ink = getColor(R.color.ink);
        secondary = getColor(R.color.secondary);
        accent = getColor(R.color.accent);
        highlight = getColor(R.color.highlight);
        border = getColor(R.color.border);
        success = getColor(R.color.success);
        onAccent = getColor(R.color.on_accent);
        chartTrack = getColor(R.color.chart_track);
    }

    int dp(int value) {
        return value <= 0 ? value : Math.round(getResources().getDisplayMetrics().density * value);
    }

    String num(int n) { return NumberFormat.getIntegerInstance(Locale.getDefault()).format(n); }
    String ml(int n) { return num(n) + " ml"; }

    LinearLayout box(boolean horizontal) {
        LinearLayout group = new LinearLayout(this);
        group.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        group.setGravity(horizontal ? Gravity.CENTER_VERTICAL : Gravity.START);
        return group;
    }

    <T extends View> T put(LinearLayout parent, T child, int width, int height, float weight, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(width), dp(height), weight);
        params.topMargin = dp(top);
        parent.addView(child, params);
        return child;
    }

    <T extends View> T add(LinearLayout parent, T child, int top) {
        return put(parent, child, FILL, WRAP, 0, top);
    }

    void space(LinearLayout parent, int size) { put(parent, new View(this), size, size, 0, 0); }
    void pad(View view, int x, int y) { view.setPadding(dp(x), dp(y), dp(x), dp(y)); }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        if (color == surface) drawable.setStroke(dp(1), border);
        return drawable;
    }

    void tap(View view, String label, Runnable action) {
        if (label != null) view.setContentDescription(label);
        view.setFocusable(true);
        view.setOnClickListener(v -> action.run());
        view.setForeground(new RippleDrawable(ColorStateList.valueOf(0x26157dea), null, shape(0xff000000,16)));
    }

    TextView text(String content, int size, int tint, boolean bold) {
        TextView label = new TextView(this);
        label.setText(content);
        label.setTextColor(tint);
        label.setTextSize(size);
        label.setIncludeFontPadding(false);
        label.setTypeface(Typeface.create(bold ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        if (bold && size >= 18) {
            label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setLetterSpacing(-.025f);
        }
        return label;
    }

    TextView heading(LinearLayout parent, String title, int top) {
        return add(parent, text(title,20,ink,true),top);
    }

    TextView link(String label, Runnable action) {
        TextView view = text(label,14,accent,true);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(48));
        pad(view,4,0);
        tap(view,null,action);
        return view;
    }

    Artwork icon(LinearLayout parent, Artwork.Symbol symbol, int color, int size) {
        return put(parent,new Artwork(this,symbol,color),size,size,0,0);
    }

    LinearLayout iconButton(Artwork.Symbol symbol, String label, Runnable action) {
        LinearLayout button = box(true);
        button.setGravity(Gravity.CENTER);
        icon(button,symbol,ink,23);
        tap(button,label,action);
        return button;
    }

    LinearLayout card(LinearLayout parent, int top) {
        LinearLayout group = add(parent,box(false),top);
        group.setBackground(shape(surface,20));
        return group;
    }

    LinearLayout button(LinearLayout parent, Artwork.Symbol symbol, String title, Runnable action) {
        LinearLayout button = add(parent,box(true),14);
        button.setMinimumHeight(dp(54));
        button.setGravity(Gravity.CENTER);
        button.setBackground(shape(accent,17));
        pad(button,10,12);
        icon(button,symbol,onAccent,21);
        space(button,9);
        button.addView(text(title,16,onAccent,true));
        tap(button,title,action);
        return button;
    }

    LinearLayout row(LinearLayout parent, Artwork.Symbol symbol, String label, String value, Runnable action) {
        LinearLayout row = add(parent,box(true),0);
        pad(row,15,14);
        row.setMinimumHeight(dp(60));
        icon(row,symbol,accent,21);
        space(row,12);
        put(row,text(label,15,ink,true),0,WRAP,1,0);
        TextView detail = text(value,14,secondary,false);
        detail.setMaxWidth(dp(120));
        row.addView(detail);
        space(row,4);
        icon(row,NEXT,secondary,17);
        tap(row,label + ", " + value,action);
        return row;
    }

    void divider(LinearLayout parent) {
        View rule = put(parent,new View(this),FILL,1,0,0);
        rule.setBackgroundColor(border);
        ((ViewGroup.MarginLayoutParams)rule.getLayoutParams()).setMargins(dp(15),0,dp(15),0);
    }

    void input(String title, String unit, int current, int max, String positive, IntConsumer save, Runnable remove) {
        EditText field = new EditText(this);
        field.setInputType(InputType.TYPE_CLASS_NUMBER);
        field.setSingleLine(true);
        field.setHint("1–" + max + " " + unit);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(8)});
        if (current > 0) field.setText(String.format(Locale.getDefault(),"%d",current));
        field.selectAll();
        LinearLayout form = box(false);
        pad(form,22,12);
        add(form, field,0);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(title + " (" + unit + ")").setView(form)
                .setPositiveButton(positive,null).setNegativeButton("Cancel",null);
        if (remove != null) dialog.setNeutralButton("Delete",(d,i) ->
                new AlertDialog.Builder(this).setTitle("Delete this drink?")
                        .setMessage("This will remove " + ml(current) + " from the log.")
                        .setNegativeButton("Cancel",null)
                        .setPositiveButton("Delete",(confirm,which) -> remove.run()).show());
        AlertDialog window = dialog.create();
        window.setOnShowListener(d -> window.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            int n;
            try { n = Integer.parseInt(field.getText().toString()); }
            catch (NumberFormatException e) { n = 0; }
            if (n < 1 || n > max) {
                field.setError("Enter a whole number from 1 to " + max);
                return;
            }
            window.dismiss();
            save.accept(n);
        }));
        field.requestFocus();
        window.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        window.show();
    }
}

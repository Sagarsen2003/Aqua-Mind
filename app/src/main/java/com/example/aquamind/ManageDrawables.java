 package com.example.aquamind;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.widget.ImageView; // Import ImageView

import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.graphics.drawable.DrawableCompat;

import java.util.Calendar;

public class ManageDrawables {


    private static final int[] DAY_DRAWABLE_IDS = {
            R.drawable.sunday, R.drawable.monday, R.drawable.tuesday,
            R.drawable.wednesday, R.drawable.thursday, R.drawable.friday, R.drawable.saturday
    };


    public static void setDayOfWeekColors(int[] days, Context context, ImageView[] dayImageViews) {
        if (dayImageViews == null || dayImageViews.length != 7) {
            // Log an error or throw an exception if the ImageView array is not correctly provided

            return;
        }


        for (int dayOfWeekValue : days) {
            if (dayOfWeekValue >= 1 && dayOfWeekValue <= 7) {
                // Adjust to 0-indexed array for DAY_DRAWABLE_IDS (Calendar.SUNDAY=1 becomes index 0)
                int arrayPosition = (dayOfWeekValue == Calendar.SUNDAY) ? 0 : dayOfWeekValue - 1;

                // Gets the drawable
                Drawable unwrappedDrawable = AppCompatResources.getDrawable(context, DAY_DRAWABLE_IDS[arrayPosition]);
                if (unwrappedDrawable != null) {
                    Drawable wrappedDrawable = DrawableCompat.wrap(unwrappedDrawable);
                    // Sets the color to blue
                    DrawableCompat.setTint(wrappedDrawable, Color.BLUE);
                    // Apply the tinted drawable to the corresponding ImageView
                    dayImageViews[arrayPosition].setImageDrawable(wrappedDrawable);
                }
            }
        }
    }


    public static void setDefaultDayOfWeekColors(Context context, int color, ImageView[] dayImageViews) {
        if (dayImageViews == null || dayImageViews.length != 7) {

            return;
        }

        // Loop through all day drawable IDs and apply the default color
        for (int i = 0; i < DAY_DRAWABLE_IDS.length; i++) {
            Drawable unwrappedDrawable = AppCompatResources.getDrawable(context, DAY_DRAWABLE_IDS[i]);
            if (unwrappedDrawable != null) {
                Drawable wrappedDrawable = DrawableCompat.wrap(unwrappedDrawable);
                DrawableCompat.setTint(wrappedDrawable, color);
                dayImageViews[i].setImageDrawable(wrappedDrawable);
            }
        }
    }
}
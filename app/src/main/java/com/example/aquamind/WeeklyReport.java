
package com.example.aquamind;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.graphics.Color; // Import Color
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView; // Import ImageView
import android.widget.ListView;



import java.text.ParseException; // Import ParseException
import java.text.SimpleDateFormat; // Import SimpleDateFormat
import java.util.ArrayList; // Import ArrayList
import java.util.Date; // Import Date
import java.util.Locale; // Import Locale
import java.util.Map; // Import Map



public class WeeklyReport extends AppCompatActivity {

// Array to hold references to the ImageView elements for each day of the week

    ImageView[] dayCircles = new ImageView[7];
    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weekly_report);



        dayCircles[0] = findViewById(R.id.sunday_circle);

        dayCircles[1] = findViewById(R.id.monday_circle);

        dayCircles[2] = findViewById(R.id.tuesday_circle);

        dayCircles[3] = findViewById(R.id.wednesday_circle);

        dayCircles[4] = findViewById(R.id.thursday_circle);

        dayCircles[5] = findViewById(R.id.friday_circle);

        dayCircles[6] = findViewById(R.id.saturday_circle);


// Create list views to hold the daily input data

        ListView dateList = findViewById(R.id.date_data);

        ListView timeList = findViewById(R.id.time_data);

        ListView amountList = findViewById(R.id.amount_data);


        DatabaseHelper db = new DatabaseHelper(this);



// Use the new combined method from DatabaseHelper to fetch all data

        Map<String, ArrayList<String>> allData = db.getDailyInputData();



        ArrayList<String> originalTimes24Hr = allData.get("time");

        ArrayList<String> formattedTimes12Hr = new ArrayList<>();

        SimpleDateFormat parseFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

        SimpleDateFormat displayFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault()); // hh: 12-hour, mm: minute, a: AM/PM



        for (String time24 : originalTimes24Hr) {

            try {

                Date date = parseFormat.parse(time24);

                formattedTimes12Hr.add(displayFormat.format(date));

            } catch (ParseException e) {



                e.printStackTrace();

                formattedTimes12Hr.add(time24 + " (Error)");

            }

        }




        ArrayAdapter<String> dateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, allData.get("date"));

        ArrayAdapter<String> timeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, formattedTimes12Hr); // Use the newly formatted times

        ArrayAdapter<String> amountAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, allData.get("amount"));

        dateList.setAdapter(dateAdapter);

        timeList.setAdapter(timeAdapter);

        amountList.setAdapter(amountAdapter);




// Apply colors here based on current data, passing the ImageView array

        ManageDrawables.setDefaultDayOfWeekColors(this, Color.GRAY, dayCircles); // Set default to gray

        int[] completeDays = db.getCompleteDays(); // Get completion data

        ManageDrawables.setDayOfWeekColors(completeDays, this, dayCircles); // Set colors for completed days

    }



// On click method for the go back button

    public void goBackOnClick(View view) {

        Intent intent = new Intent(WeeklyReport.this, MainActivity.class);

        startActivity(intent);

    }

}









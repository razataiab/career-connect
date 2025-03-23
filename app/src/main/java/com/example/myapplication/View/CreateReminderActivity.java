package com.example.myapplication.View;

import android.Manifest;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import com.example.myapplication.R;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CreateReminderActivity extends AppCompatActivity {

    private Calendar selectedDateTime;
    private TextView textViewDate;
    private TextView textViewTime;
    private Toolbar toolbar;
    private Button buttonSave;
    private EditText editTextLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_reminder);

        // Initialize views using findViewById
        toolbar = findViewById(R.id.toolbar);
        textViewDate = findViewById(R.id.textViewDate);
        textViewTime = findViewById(R.id.textViewTime);
        buttonSave = findViewById(R.id.buttonSave);
        editTextLocation = findViewById(R.id.editTextLocation);

        setSupportActionBar(toolbar);
        selectedDateTime = Calendar.getInstance();

        textViewDate.setOnClickListener(v -> {
            Calendar currentDate = Calendar.getInstance();
            new android.app.DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        selectedDateTime.set(year, month, dayOfMonth);
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
                        textViewDate.setText(sdf.format(selectedDateTime.getTime()));
                    },
                    currentDate.get(Calendar.YEAR),
                    currentDate.get(Calendar.MONTH),
                    currentDate.get(Calendar.DAY_OF_MONTH)).show();
        });

        textViewTime.setOnClickListener(v -> {
            Calendar currentTime = Calendar.getInstance();
            new android.app.TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                        selectedDateTime.set(Calendar.MINUTE, minute);
                        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
                        textViewTime.setText(sdf.format(selectedDateTime.getTime()));
                    },
                    currentTime.get(Calendar.HOUR_OF_DAY),
                    currentTime.get(Calendar.MINUTE),
                    true).show();
        });

        buttonSave.setOnClickListener(v -> saveReminder());
    }

    private void saveReminder() {
        String location = editTextLocation.getText().toString().trim();
        if (textViewDate.getText().toString().equals("Select Date") ||
                textViewTime.getText().toString().equals("Select Time") ||
                location.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_CALENDAR}, 1);
            return;
        }

        ContentResolver cr = getContentResolver();
        ContentValues values = new ContentValues();
        values.put(CalendarContract.Events.DTSTART, selectedDateTime.getTimeInMillis());
        values.put(CalendarContract.Events.DTEND, selectedDateTime.getTimeInMillis() + 60 * 60 * 1000); // 1 hour duration
        values.put(CalendarContract.Events.TITLE, "Event Reminder");
        values.put(CalendarContract.Events.DESCRIPTION, "Location: " + location);
        values.put(CalendarContract.Events.CALENDAR_ID, 1); // Default calendar
        values.put(CalendarContract.Events.EVENT_TIMEZONE, Calendar.getInstance().getTimeZone().getID());

        cr.insert(CalendarContract.Events.CONTENT_URI, values);
        Toast.makeText(this, "Reminder saved to Google Calendar", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            saveReminder();
        }
    }
}
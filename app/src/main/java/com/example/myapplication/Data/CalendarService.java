package com.example.myapplication.Data;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.provider.CalendarContract;
import android.widget.Toast;
import java.util.Calendar;

/**
 * Service class for interacting with the Google Calendar.
 * Provides methods to save reminders to the calendar.
 */
public class CalendarService {
    /**
     * Saves a reminder to the Google Calendar.
     *
     * @param context The application context.
     * @param dateTime The date and time of the reminder.
     * @param location The location of the reminder.
     */
    public static void saveReminderToCalendar(Context context, Calendar dateTime, String location) {
        ContentResolver cr = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(CalendarContract.Events.DTSTART, dateTime.getTimeInMillis());
        values.put(CalendarContract.Events.DTEND, dateTime.getTimeInMillis() + 60 * 60 * 1000); // 1 hour duration
        values.put(CalendarContract.Events.TITLE, "Event Reminder");
        values.put(CalendarContract.Events.DESCRIPTION, "Location: " + location);
        values.put(CalendarContract.Events.CALENDAR_ID, 1); // Default calendar
        values.put(CalendarContract.Events.EVENT_TIMEZONE, Calendar.getInstance().getTimeZone().getID());

        cr.insert(CalendarContract.Events.CONTENT_URI, values);
        Toast.makeText(context, "Reminder saved to Google Calendar", Toast.LENGTH_SHORT).show();
    }
}
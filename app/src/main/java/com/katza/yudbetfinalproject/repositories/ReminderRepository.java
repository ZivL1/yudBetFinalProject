package com.katza.yudbetfinalproject.repositories;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.katza.yudbetfinalproject.receivers.AlbumReminderReceiver;

public class ReminderRepository {
    public boolean canScheduleExactAlarms(Context context){
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.S){
            AlarmManager alarmManager = (AlarmManager) context.getSystemService(context.ALARM_SERVICE);
            return alarmManager!=null && alarmManager.canScheduleExactAlarms();
        }
        return true;
    }

    public boolean scheduleReminder(Context context, long triggerAtMillis, String albumName){
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(context.ALARM_SERVICE);
        if(alarmManager==null){return false;}
        Intent intent = new Intent(context, AlbumReminderReceiver.class);
        intent.putExtra("ALBUM_NAME", albumName);

        int requestCode = (int)(triggerAtMillis/1000);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(context,requestCode,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);

        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        return  true;
    }
}

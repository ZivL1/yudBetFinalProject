package com.katza.yudbetfinalproject.receivers;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.katza.yudbetfinalproject.R;

public class AlbumReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "album_reminder_channel";

    @Override
    public void onReceive(Context context, Intent intent) {
        String albumName = intent.getStringExtra("ALBUM_NAME");
        if(albumName==null||albumName.isEmpty()){
            albumName = "your saved album";
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(context.NOTIFICATION_SERVICE);
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "album reminder", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Reminder to listen to albums");
            notificationManager.createNotificationChannel(channel);
        }
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_recent_history)
                .setContentTitle("Time to listen!")
                .setContentText("Don't forget to listen to "+ albumName)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        int notificationId = (int) System.currentTimeMillis();
        notificationManager.notify(notificationId, builder.build());
    }
}

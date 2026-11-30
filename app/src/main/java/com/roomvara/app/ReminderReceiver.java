package com.roomvara.app;

import android.app.*;
import android.content.*;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL = "roomvara_rent_reminders";
    @Override public void onReceive(Context context, Intent intent) {
        createChannel(context);
        int id = intent.getIntExtra("id", 1);
        int room = intent.getIntExtra("room", 1);
        String message = intent.getStringExtra("message");
        if (message == null || message.trim().isEmpty()) message = "ভাড়া নেওয়ার সময় হয়েছে";
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent content = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL) : new Notification.Builder(context);
        Notification notification = builder.setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Room Vara • রুম " + room)
                .setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message))
                .setAutoCancel(true).setContentIntent(content).build();
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(id, notification);
    }
    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.createNotificationChannel(new NotificationChannel(CHANNEL, "ভাড়া নেওয়ার রিমাইন্ডার", NotificationManager.IMPORTANCE_HIGH));
        }
    }
}

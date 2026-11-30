package com.roomvara.app;

import android.app.*;
import android.content.*;
import android.database.Cursor;

public class ReminderBootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;
        RoomDbHelper helper = new RoomDbHelper(context);
        Cursor c = helper.getReadableDatabase().rawQuery("SELECT id,room,message,trigger_at FROM reminders WHERE trigger_at>?", new String[]{String.valueOf(System.currentTimeMillis())});
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        while (c.moveToNext()) {
            int id=c.getInt(0), room=c.getInt(1); String message=c.getString(2); long at=c.getLong(3);
            Intent alarm = new Intent(context, ReminderReceiver.class).putExtra("id",id).putExtra("room",room).putExtra("message",message);
            PendingIntent pi=PendingIntent.getBroadcast(context,id,alarm,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            if(am!=null) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
        }
        c.close(); helper.close();
    }
    // Opens the same app database without depending on the Activity instance.
    static class RoomDbHelper extends android.database.sqlite.SQLiteOpenHelper {
        RoomDbHelper(Context c){super(c,"roomvara.db",null,2);}
        public void onCreate(android.database.sqlite.SQLiteDatabase db){}
        public void onUpgrade(android.database.sqlite.SQLiteDatabase db,int oldVersion,int newVersion){}
    }
}

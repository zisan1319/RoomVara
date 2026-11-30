package com.roomvara.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Color;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.view.*;
import android.widget.*;
import android.content.SharedPreferences;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.Manifest;
import android.content.pm.PackageManager;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DB db; LinearLayout root, content; int selected=1;
    String month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
    int green=Color.rgb(22,125,103), dark=Color.rgb(24,45,40);
    public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); ReminderReceiver.createChannel(this); if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},501); showLogin();}
    String pinHash(String pin){try{byte[] d=MessageDigest.getInstance("SHA-256").digest(pin.getBytes("UTF-8"));StringBuilder x=new StringBuilder();for(byte v:d)x.append(String.format(Locale.US,"%02x",v));return x.toString();}catch(Exception e){return pin;}}
    void showLogin(){
        base("Room Vara");
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView logo=new ImageView(this); int id=getResources().getIdentifier("roomvara_logo","drawable","com.roomvara.app"); if(id!=0){logo.setImageResource(id);logo.setAdjustViewBounds(true);logo.setMaxHeight(260);add(root,logo);}
        TextView subtitle=text("বাসা ভাড়ার হিসাব ব্যবস্থাপনা",17,true);subtitle.setTextColor(green);subtitle.setGravity(Gravity.CENTER);add(root,subtitle);
        SharedPreferences pref=getSharedPreferences("roomvara_auth",MODE_PRIVATE); boolean configured=pref.contains("pin_hash");
        EditText pin=edit(configured?"আপনার PIN দিন":"নতুন PIN তৈরি করুন (৪-৮ সংখ্যা)","");pin.setInputType( android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);add(root,pin);
        EditText confirm=null;
        if(!configured){confirm=edit("আবার PIN লিখুন","");confirm.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);add(root,confirm);}
        final EditText confirmPin=confirm;
        add(root,button(configured?"লগইন":"PIN সেট করুন",()->{
            String a=val(pin);
            if(a.length()<4||a.length()>8){Toast.makeText(this,"PIN ৪ থেকে ৮ সংখ্যার হতে হবে",Toast.LENGTH_SHORT).show();return;}
            if(configured){if(pinHash(a).equals(pref.getString("pin_hash",""))){showHome();}else Toast.makeText(this,"ভুল PIN",Toast.LENGTH_SHORT).show();}
            else if(!a.matches("[0-9]{4,8}")){Toast.makeText(this,"শুধু ৪-৮টি সংখ্যা ব্যবহার করুন",Toast.LENGTH_SHORT).show();}
            else if(!a.equals(val(confirmPin))){Toast.makeText(this,"দুইটি PIN মেলেনি",Toast.LENGTH_SHORT).show();}
            else {pref.edit().putString("pin_hash",pinHash(a)).apply();Toast.makeText(this,"PIN তৈরি হয়েছে",Toast.LENGTH_SHORT).show();showHome();}
        }));
        add(root,text("আপনার হিসাব এই ফোনেই অফলাইনে সংরক্ষিত থাকবে।",13,false));
    }
    TextView text(String s,int size,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(dark); if(bold)t.setTypeface(null,Typeface.BOLD); t.setPadding(4,8,4,8); return t; }
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(18,12,18,18);return l;}
    void base(String title){ root=column(); root.setBackgroundColor(Color.rgb(247,250,248)); ScrollView sc=new ScrollView(this); sc.addView(root); setContentView(sc); TextView h=text("🏠 "+title,24,true);h.setTextColor(green);root.addView(h); }
    EditText edit(String hint,String val){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setText(val==null?"":val);e.setTextSize(16);return e;}
    void add(LinearLayout l, View v){l.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setOnClickListener(v->r.run());return b;}
    String val(EditText e){return e.getText().toString().trim();}
    double num(String s){try{return Double.parseDouble(s);}catch(Exception e){return 0;}}
    String money(double x){return String.format(Locale.US,"৳ %.2f",x);}
    void showHome(){
        base("Room Vara");
        add(root,text("মাস: "+month,16,true));
        add(root,button("লগআউট",()->showLogin()));
        double rent=0,paid=0,due=0,elec=0,wifi=0;
        for(int i=1;i<=4;i++){Cursor c=db.getRoom(i,month); if(c.moveToFirst()){double r=c.getDouble(2),p=db.paid(i,month),u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5),w=c.getDouble(6);rent+=r;paid+=p;elec+=u;wifi+=w;due+=r+u+w-p;}c.close();}
        add(root,text("মোট ভাড়া: "+money(rent),18,true)); add(root,text("মোট জমা: "+money(paid),16,false));
        add(root,text("বিদ্যুৎ: "+money(elec)+"   Wi-Fi: "+money(wifi),15,false));
        add(root,text("সর্বমোট বকেয়া: "+money(due),19,true));
        add(root,button("মাস পরিবর্তন",()->monthDialog()));
        add(root,button("🔔 ভাড়া নেওয়ার রিমাইন্ডার",()->showReminders()));
        for(int i=1;i<=4;i++){
            final int n=i; Cursor c=db.getRoom(i,month); String name="নাম সেট করা হয়নি"; double r=0,u=0,w=0;
            if(c.moveToFirst()){name=c.getString(1);r=c.getDouble(2);u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5);w=c.getDouble(6);}c.close();
            double p=db.paid(i,month),balance=r+u+w-p;
            TextView card=text("রুম "+i+"  •  "+name+"\nমোট পাওনা "+money(r+u+w)+"   জমা "+money(p)+"\nবাকি "+money(balance),16,true);
            card.setBackgroundColor(Color.WHITE);card.setPadding(14,18,14,18);add(root,card);
            add(root,button("রুম "+i+" এর হিসাব খুলুন",()->showRoom(n)));
        }
        add(root,button("সব পেমেন্টের হিসাব",()->showPayments()));
    }
    void monthDialog(){EditText e=edit("YYYY-MM",month);new AlertDialog.Builder(this).setTitle("মাস লিখুন (যেমন 2026-11)").setView(e).setPositiveButton("ঠিক আছে",(d,w)->{if(val(e).matches("\\d{4}-\\d{2}"))month=val(e);showHome();}).setNegativeButton("বাতিল",null).show();}
    void showRoom(int n){
        selected=n; Cursor c=db.getRoom(n,month);String name="",rent="",prev="0",curr="0",rate="0",wifi="0";
        if(c.moveToFirst()){name=c.getString(1);rent=c.getString(2);prev=c.getString(3);curr=c.getString(4);rate=c.getString(5);wifi=c.getString(6);}c.close();
        base("রুম "+n+" • "+month);
        EditText tenant=edit("ভাড়াটিয়ার নাম",name), r=edit("মাসিক ভাড়া (টাকা)",rent), p=edit("আগের মাসের মিটার রিডিং",prev), now=edit("এই মাসের মিটার রিডিং",curr), unit=edit("প্রতি ইউনিটের দাম (টাকা)",rate), w=edit("Wi-Fi বিল (টাকা)",wifi);
        add(root,text("ভাড়াটিয়ার তথ্য ও মাসিক বিল",17,true)); add(root,tenant);add(root,r);add(root,text("বিদ্যুৎ মিটার",17,true));add(root,p);add(root,now);add(root,unit);add(root,text("Wi-Fi বিল (নিজের মতো লিখুন)",17,true));add(root,w);
        add(root,button("হিসাব সংরক্ষণ করুন",()->{db.saveRoom(n,month,val(tenant),num(val(r)),num(val(p)),num(val(now)),num(val(unit)),num(val(w)));Toast.makeText(this,"সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show();showRoom(n);}));
        double electricity=Math.max(0,num(val(now))-num(val(p)))*num(val(unit));
        double total=num(val(r))+electricity+num(val(w)),paid=db.paid(n,month);
        add(root,text("ব্যবহৃত ইউনিট: "+(Math.max(0,num(val(now))-num(val(p)))),16,false));
        add(root,text("বিদ্যুৎ বিল: "+money(electricity),16,false));
        add(root,text("মোট পাওনা: "+money(total),18,true));
        add(root,text("জমা: "+money(paid)+"   বাকি: "+money(total-paid),18,true));
        add(root,button("ভাড়া / টাকা জমা এন্ট্রি",()->paymentDialog(n)));
        add(root,button("এই রুমের পেমেন্ট ইতিহাস",()->showPayments(n)));
        add(root,button("← মূল পেজ",()->showHome()));
    }
    void paymentDialog(int n){
        EditText amount=edit("কত টাকা দিলেন?", ""),note=edit("নোট (ঐচ্ছিক)","");
        LinearLayout box=column();add(box,amount);add(box,note);
        new AlertDialog.Builder(this).setTitle("রুম "+n+" • টাকা জমা").setView(box).setPositiveButton("জমা সংরক্ষণ",(d,w)->{double a=num(val(amount));if(a>0){db.payment(n,month,a,val(note),new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.getDefault()).format(new Date()));showRoom(n);}else Toast.makeText(this,"সঠিক টাকার পরিমাণ দিন",Toast.LENGTH_SHORT).show();}).setNegativeButton("বাতিল",null).show();
    }

    void showReminders(){
        base("ভাড়া নেওয়ার রিমাইন্ডার");
        add(root,text("নিজের পছন্দমতো তারিখ ও সময়ে ভাড়া নেওয়ার নোটিফিকেশন সেট করুন।",15,false));
        add(root,button("＋ নতুন রিমাইন্ডার",()->newReminder()));
        Cursor c=db.reminders(); boolean any=false;
        while(c.moveToNext()){
            any=true; final int id=c.getInt(0); int room=c.getInt(1); String msg=c.getString(2); long when=c.getLong(3);
            String date=new SimpleDateFormat("dd-MM-yyyy  hh:mm a",Locale.getDefault()).format(new Date(when));
            add(root,text("রুম "+room+" • "+msg+"\nসময়: "+date,16,true));
            add(root,button("রিমাইন্ডার বাতিল করুন",()->{db.deleteReminder(id);cancelReminder(id);showReminders();}));
        }
        c.close(); if(!any)add(root,text("এখনো কোনো রিমাইন্ডার সেট করা হয়নি।",15,false));
        add(root,button("← মূল পেজ",()->showHome()));
    }
    void newReminder(){
        EditText message=edit("যেমন: এই মাসের ঘর ভাড়া নেব", "এই মাসের ঘর ভাড়া নেব");
        Spinner rooms=new Spinner(this); String[] opts={"রুম ১","রুম ২","রুম ৩","রুম ৪"}; rooms.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,opts));
        LinearLayout box=column(); add(box,text("কোন রুমের জন্য?",15,true));add(box,rooms);add(box,text("রিমাইন্ডারের লেখা",15,true));add(box,message);
        new AlertDialog.Builder(this).setTitle("নতুন রিমাইন্ডার").setView(box).setPositiveButton("তারিখ ও সময় বাছুন",(d,w)->{
            Calendar cal=Calendar.getInstance();
            new DatePickerDialog(this,(view,y,mo,day)->{
                cal.set(Calendar.YEAR,y);cal.set(Calendar.MONTH,mo);cal.set(Calendar.DAY_OF_MONTH,day);
                new TimePickerDialog(this,(tv,hour,min)->{
                    cal.set(Calendar.HOUR_OF_DAY,hour);cal.set(Calendar.MINUTE,min);cal.set(Calendar.SECOND,0);cal.set(Calendar.MILLISECOND,0);
                    if(cal.getTimeInMillis()<=System.currentTimeMillis()){Toast.makeText(this,"ভবিষ্যতের তারিখ ও সময় দিন",Toast.LENGTH_LONG).show();return;}
                    int room=rooms.getSelectedItemPosition()+1;String msg=val(message);if(msg.isEmpty())msg="ভাড়া নেওয়ার সময় হয়েছে";
                    long id=db.addReminder(room,msg,cal.getTimeInMillis());scheduleReminder((int)id,room,msg,cal.getTimeInMillis());
                    Toast.makeText(this,"রিমাইন্ডার সেট হয়েছে",Toast.LENGTH_SHORT).show();showReminders();
                },cal.get(Calendar.HOUR_OF_DAY),cal.get(Calendar.MINUTE),false).show();
            },cal.get(Calendar.YEAR),cal.get(Calendar.MONTH),cal.get(Calendar.DAY_OF_MONTH)).show();
        }).setNegativeButton("বাতিল",null).show();
    }
    void scheduleReminder(int id,int room,String message,long at){
        Intent intent=new Intent(this,ReminderReceiver.class);intent.putExtra("id",id);intent.putExtra("room",room);intent.putExtra("message",message);
        PendingIntent pi=PendingIntent.getBroadcast(this,id,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE); if(am!=null)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);
    }
    void cancelReminder(int id){Intent i=new Intent(this,ReminderReceiver.class);PendingIntent pi=PendingIntent.getBroadcast(this,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);AlarmManager am=(AlarmManager)getSystemService(ALARM_SERVICE);if(am!=null)am.cancel(pi);pi.cancel();}

    void showPayments(){showPayments(0);}
    void showPayments(int room){
        base("পেমেন্ট ইতিহাস");
        Cursor c=db.payments(month,room);double sum=0;
        while(c.moveToNext()){String line="রুম "+c.getInt(1)+" • "+money(c.getDouble(3))+"\n"+c.getString(5)+(c.getString(4).isEmpty()?"":" • "+c.getString(4));sum+=c.getDouble(3);add(root,text(line,15,false));}
        c.close();add(root,text("মোট জমা: "+money(sum),18,true));add(root,button("← মূল পেজ",()->showHome()));
    }
    class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"roomvara.db",null,2);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE rooms(room INTEGER, month TEXT, tenant TEXT, rent REAL, prev REAL, curr REAL, rate REAL, wifi REAL, PRIMARY KEY(room,month))");
            d.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, month TEXT, amount REAL, note TEXT, stamp TEXT)");
            d.execSQL("CREATE TABLE reminders(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, message TEXT, trigger_at INTEGER)");
        }
        public void onUpgrade(SQLiteDatabase d,int a,int b){if(a<2)d.execSQL("CREATE TABLE IF NOT EXISTS reminders(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, message TEXT, trigger_at INTEGER)");}
        void saveRoom(int n,String m,String t,double r,double p,double c,double rate,double w){
            SQLiteDatabase d=getWritableDatabase();ContentValues v=new ContentValues();v.put("room",n);v.put("month",m);v.put("tenant",t);v.put("rent",r);v.put("prev",p);v.put("curr",c);v.put("rate",rate);v.put("wifi",w);d.insertWithOnConflict("rooms",null,v,SQLiteDatabase.CONFLICT_REPLACE);
        }
        Cursor getRoom(int n,String m){return getReadableDatabase().rawQuery("SELECT room,tenant,rent,prev,curr,rate,wifi FROM rooms WHERE room=? AND month=?",new String[]{""+n,m});}
        double paid(int n,String m){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM payments WHERE room=? AND month=?",new String[]{""+n,m});c.moveToFirst();double x=c.getDouble(0);c.close();return x;}
        void payment(int n,String m,double a,String note,String stamp){ContentValues v=new ContentValues();v.put("room",n);v.put("month",m);v.put("amount",a);v.put("note",note);v.put("stamp",stamp);getWritableDatabase().insert("payments",null,v);}
        Cursor payments(String m,int room){if(room==0)return getReadableDatabase().rawQuery("SELECT * FROM payments WHERE month=? ORDER BY id DESC",new String[]{m});return getReadableDatabase().rawQuery("SELECT * FROM payments WHERE month=? AND room=? ORDER BY id DESC",new String[]{m,""+room});}
        long addReminder(int room,String message,long at){ContentValues v=new ContentValues();v.put("room",room);v.put("message",message);v.put("trigger_at",at);return getWritableDatabase().insert("reminders",null,v);}
        Cursor reminders(){return getReadableDatabase().rawQuery("SELECT id,room,message,trigger_at FROM reminders ORDER BY trigger_at",null);}
        void deleteReminder(int id){getWritableDatabase().delete("reminders","id=?",new String[]{""+id});}
    }
}
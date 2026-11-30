package com.roomvara.app;

import android.app.*;
import android.print.*;
import android.print.pdf.PrintedPdfDocument;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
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
import java.io.*;
import androidx.core.content.FileProvider;

public class MainActivity extends Activity {
    DB db; LinearLayout root, content; int selected=1;
    static final int REQ_BACKUP=7101, REQ_RESTORE=7102, REQ_TENANT_DOC=7104;
    int pendingDocRoom=1;
    boolean loginScreen=true;
    boolean isBangla(){return getSharedPreferences("roomvara_ui",MODE_PRIVATE).getString("language","bn").equals("bn");}
    void toggleLanguage(){getSharedPreferences("roomvara_ui",MODE_PRIVATE).edit().putString("language",isBangla()?"en":"bn").apply(); if(loginScreen)showLogin();else showHome();}
    String tr(String s){
        if(s==null||isBangla())return s;
        String[][] words={
            {"বাসা ভাড়ার হিসাব ব্যবস্থাপনা","Home Rent Management"},{"আপনার PIN দিন","Enter your PIN"},{"নতুন PIN তৈরি করুন (৪-৮ সংখ্যা)","Create a new PIN (4-8 digits)"},{"আবার PIN লিখুন","Confirm PIN"},{"PIN সেট করুন","Set PIN"},{"লগইন","Login"},{"PIN ৪ থেকে ৮ সংখ্যার হতে হবে","PIN must be 4 to 8 digits"},{"শুধু ৪-৮টি সংখ্যা ব্যবহার করুন","Use 4 to 8 digits only"},{"দুইটি PIN মেলেনি","PINs do not match"},{"PIN তৈরি হয়েছে","PIN created"},{"ভুল PIN","Incorrect PIN"},{"আপনার হিসাব এই ফোনেই অফলাইনে সংরক্ষিত থাকবে।","Your records will be stored offline on this phone."},
            {"সেটিংস ও ডেটা","Settings & Data"},{"অ্যাপের চেহারা","App Appearance"},{"ডার্ক মোড চালু করুন","Enable Dark Mode"},{"Light Mode চালু করুন","Enable Light Mode"},{"ডেটা ব্যাকআপ ও রিস্টোর","Data Backup & Restore"},{"আপনার রুম, পেমেন্ট ও রিমাইন্ডারের ডেটা একটি .db ফাইলে ব্যাকআপ হবে। ফাইলটি ফোনের বাইরে নিরাপদ স্থানে রাখুন।","Your rooms, payments and reminders will be backed up to a .db file. Keep it in a safe place outside your phone."},{"ডেটা ব্যাকআপ / Export","Data Backup / Export"},{"ব্যাকআপ থেকে ডেটা Import / Restore","Import / Restore Backup"},
            {"মাস পরিবর্তন","Change Month"},{"মাস: ","Month: "},{"মোট ভাড়া:","Total Rent:"},{"মোট জমা:","Total Paid:"},{"বিদ্যুৎ:","Electricity:"},{"বকেয়া:","Due:"},{"সর্বমোট বকেয়া:","Total Outstanding:"},{"এ পর্যন্ত মোট ভাড়া জমা:","Total Rent Collected:"},{"History Calendar • আগের মাসের হিসাব","History Calendar • Previous Months"},{"Receipt • PDF / Print","Receipt • PDF / Print"},{"রসিদের ধরন নির্বাচন করুন","Choose Receipt Type"},{"Single Room Receipt — একটি রুমের আলাদা রসিদ","Single Room Receipt — Separate receipt for one room"},{"Combined Receipt — চারটি রুমের একসঙ্গে হিসাব","Combined Receipt — All four rooms together"},{"রুম ১","Room 1"},{"রুম ২","Room 2"},{"রুম ৩","Room 3"},{"রুম ৪","Room 4"},{"Single Room • Save as PDF","Single Room • Save as PDF"},{"Single Room • Print","Single Room • Print"},{"Combined • Save as PDF","Combined • Save as PDF"},{"Combined • Print","Combined • Print"},
            {"ভাড়াটিয়ার তথ্য ও মাসিক বিল","Tenant Information & Monthly Bills"},{"ভাড়াটিয়ার নাম","Tenant Name"},{"মাসিক ভাড়া (টাকা)","Monthly Rent (BDT)"},{"আগের মাসের মিটার রিডিং","Previous Month Meter Reading"},{"এই মাসের মিটার রিডিং","Current Month Meter Reading"},{"প্রতি ইউনিটের দাম (টাকা)","Rate per Unit (BDT)"},{"Wi-Fi বিল (নিজের মতো লিখুন)","Wi-Fi Bill (Enter Amount)"},{"বিদ্যুৎ মিটার","Electricity Meter"},{"Wi-Fi বিল","Wi-Fi Bill"},{"হিসাব সংরক্ষণ করুন","Save Details"},{"ভাড়াটিয়ার স্থায়ী তথ্য (প্রতি রুমে আলাদা)","Tenant Profile (Separate for Each Room)"},{"মোবাইল নম্বর","Mobile Number"},{"NID / পরিচয়পত্র নম্বর (ঐচ্ছিক)","NID / ID Number (Optional)"},{"স্থায়ী ঠিকানা","Permanent Address"},{"অতিরিক্ত তথ্য / নোট","Additional Information / Notes"},{"ভাড়াটিয়ার তথ্য সংরক্ষণ করুন","Save Tenant Information"},{"ভাড়াটিয়ার ডকুমেন্ট","Tenant Documents"},{"NID, চুক্তিপত্র, ছবি বা PDF ফোনে অফলাইনে সংরক্ষণ করতে পারবেন।","You can store NID, agreement, photos or PDFs offline on your phone."},{"＋ ডকুমেন্ট / ফাইল যোগ করুন","＋ Add Document / File"},{"খুলুন","Open"},{"মুছুন","Delete"},{"এখনো কোনো ডকুমেন্ট যোগ করা হয়নি।","No documents added yet."},{"ব্যবহৃত ইউনিট:","Units Used:"},{"বিদ্যুৎ বিল:","Electricity Bill:"},{"মোট পাওনা:","Total Due:"},{"জমা:","Paid:"},{"বাকি:","Remaining:"},{"ভাড়া / টাকা জমা এন্ট্রি","Record Rent Payment"},{"এই রুমের পেমেন্ট ইতিহাস","Payment History for This Room"},{"← মূল পেজ","← Home"},
            {"ভাড়া নেওয়ার রিমাইন্ডার","Rent Reminder"},{"নিজের পছন্দমতো তারিখ ও সময়ে ভাড়া নেওয়ার নোটিফিকেশন সেট করুন।","Set a rent reminder notification for your preferred date and time."},{"＋ নতুন রিমাইন্ডার","＋ New Reminder"},{"রিমাইন্ডার বাতিল করুন","Cancel Reminder"},{"এখনো কোনো রিমাইন্ডার সেট করা হয়নি।","No reminders set yet."},{"কোন রুমের জন্য?","For which room?"},{"রিমাইন্ডারের লেখা","Reminder Message"},{"নতুন রিমাইন্ডার","New Reminder"},{"তারিখ ও সময় বাছুন","Choose Date & Time"},{"বাতিল","Cancel"},{"ভাড়া নেওয়ার সময় হয়েছে","Rent is due"},{"ভবিষ্যতের তারিখ ও সময় দিন","Choose a future date and time"},
            {"পেমেন্ট ইতিহাস","Payment History"},{"মোট জমা","Total Paid"},{"মাস লিখুন (যেমন 2026-11)","Enter month (e.g. 2026-11)"},{"ঠিক আছে","OK"},{"যে মাসের হিসাব দেখতে চান সেই মাসের একটি তারিখ বাছুন","Choose a date in the month you want to view"},{"মাসের মোট ভাড়া:","Monthly Rent Total:"},{"এই মাসের Receipt তৈরি করুন","Create Receipt for This Month"},{"← বর্তমান মাসে ফিরুন","← Back to Current Month"},
            {"রুম ","Room "},{"নাম সেট করা হয়নি","Name not set"},{"মাসিক ভাড়া","Monthly Rent"},{"মোট পাওনা","Total Due"},{"জমা","Paid"},{"বাকি","Due"},{"লগআউট","Logout"},{"⚙ সেটিংস • Dark Mode • Backup / Import","⚙ Settings • Dark Mode • Backup / Import"},{"রুম ","Room "},{"টাকা জমা এন্ট্রি","Payment Entry"},{"কত টাকা দিলেন?","Amount Paid"},{"নোট (ঐচ্ছিক)","Note (Optional)"},{"জমা সংরক্ষণ","Save Payment"},{"সঠিক টাকার পরিমাণ দিন","Enter a valid amount"},{"ভাড়া নেওয়ার রিমাইন্ডার","Rent Reminder"},{"রিমাইন্ডার সেট হয়েছে","Reminder set"},
            {"⚙ সেটিংস • Dark Mode • Backup / Import","⚙ Settings • Dark Mode • Backup / Import"},{"মাস পরিবর্তন","Change Month"},{"রুম ","Room "},{"এর হিসাব খুলুন","Open Account"},{"সব পেমেন্টের হিসাব","All Payment Records"},{"নাম সেট করা হয়নি","Name not set"},{"ভাড়াটিয়ার নাম","Tenant Name"},{"মাসিক ভাড়া (টাকা)","Monthly Rent (BDT)"},{"আগের মাসের মিটার রিডিং","Previous Month Meter Reading"},{"এই মাসের মিটার রিডিং","Current Month Meter Reading"},{"প্রতি ইউনিটের দাম (টাকা)","Rate per Unit (BDT)"},{"Wi-Fi বিল (টাকা)","Wi-Fi Bill (BDT)"},{"রুমের হিসাব","Room Account"},{"মাসের সম্পূর্ণ হিসাব","Full Monthly Summary"},{"মাসের মোট ভাড়া:","Total Monthly Rent:"},{"মোট জমা:","Total Paid:"},{"মোট বকেয়া:","Total Outstanding:"},{"রুম ","Room "},{"এর পেমেন্ট ইতিহাস","Payment History"},{"কত টাকা দিলেন?","Amount Paid"},{"নোট (ঐচ্ছিক)","Note (Optional)"},{"জমা সংরক্ষণ","Save Payment"},{"ভাড়া / টাকা জমা এন্ট্রি","Record Rent Payment"},{"মোট পাওনা","Total Due"},{"ভাড়া নেওয়ার রিমাইন্ডার","Rent Reminder"},{"ভাড়া নেওয়ার সময় হয়েছে","Rent is due"},{"রিমাইন্ডারের লেখা","Reminder Message"},{"তারিখ ও সময় বাছুন","Choose Date & Time"},{"মাস লিখুন","Enter Month"},{"মাস: ","Month: "},{"রুম ","Room "},{"সেটিংস","Settings"},{"মাসিক ভাড়া","Monthly Rent"},{"বিদ্যুৎ বিল","Electricity Bill"},{"পেমেন্টের তারিখ ও সময়","Payment Date & Time"},{"পেমেন্টের তারিখ","Payment Date"},{"ডকুমেন্ট রুম","Document saved to Room"},{"সংরক্ষণ হয়েছে","Saved successfully"},{"সংরক্ষিত হয়েছে","Saved successfully"},{"ডকুমেন্ট যোগ করা যায়নি","Could not add document"},{"ডকুমেন্ট খোলা যায়নি","Could not open document"},{"রিমাইন্ডার বাতিল করুন","Cancel Reminder"},{"এখনো কোনো রিমাইন্ডার সেট করা হয়নি।","No reminders have been set yet."}
        };
        for(String[] pair:words)s=s.replace(pair[0],pair[1]);
        return s;
    }
    boolean darkMode(){return getSharedPreferences("roomvara_ui",MODE_PRIVATE).getBoolean("dark",false);}
    int panelColor(){return darkMode()?Color.rgb(27,43,58):Color.WHITE;}
    int pageColor(){return darkMode()?Color.rgb(10,18,28):Color.rgb(247,250,248);}
    String month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
    int green=Color.rgb(22,125,103), dark=Color.rgb(24,45,40);
    public void onCreate(Bundle b){super.onCreate(b); db=new DB(this); ReminderReceiver.createChannel(this); if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},501); showLogin();}
    String pinHash(String pin){try{byte[] d=MessageDigest.getInstance("SHA-256").digest(pin.getBytes("UTF-8"));StringBuilder x=new StringBuilder();for(byte v:d)x.append(String.format(Locale.US,"%02x",v));return x.toString();}catch(Exception e){return pin;}}
    void showLogin(){
        loginScreen=true;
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
    TextView text(String s,int size,boolean bold){ TextView t=new TextView(this); t.setText(tr(s)); t.setTextSize(size); t.setTextColor(darkMode()?Color.rgb(238,244,248):dark); if(bold)t.setTypeface(null,Typeface.BOLD); t.setPadding(4,8,4,8); return t; }
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(18,12,18,18);return l;}
    void base(String title){ root=column(); root.setBackgroundColor(pageColor()); ScrollView sc=new ScrollView(this); sc.addView(root); setContentView(sc); TextView h=text("🏠 "+title,24,true);h.setTextColor(green);root.addView(h); add(root,button(isBangla()?"🌐 English":"🌐 বাংলা",()->toggleLanguage())); }
    EditText edit(String hint,String val){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(tr(hint));e.setText(val==null?"":val);e.setTextSize(16);if(darkMode()){e.setTextColor(Color.WHITE);e.setHintTextColor(Color.LTGRAY);}return e;}
    void add(LinearLayout l, View v){l.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    Button button(String s,Runnable r){Button b=new Button(this);b.setText(tr(s));b.setTextColor(Color.WHITE);b.setAllCaps(false);if(android.os.Build.VERSION.SDK_INT>=21)b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));b.setPadding(14,10,14,10);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,5,0,7);b.setLayoutParams(lp);b.setOnClickListener(v->r.run());return b;}
    String val(EditText e){return e.getText().toString().trim();}
    double num(String s){try{return Double.parseDouble(s);}catch(Exception e){return 0;}}
    String money(double x){return String.format(Locale.US,"৳ %.2f",x);}
    void showHome(){
        loginScreen=false;
        base("Room Vara");
        add(root,text("MD MOFIZ GAZI • Tetlabo Rupgonj Narayangonj",14,true));
        add(root,text("MD MOFIZ GAZI • Tetlabo Rupgonj Narayangonj",14,true));
        add(root,text("মাস: "+month,16,true));
        add(root,button("⚙ সেটিংস • Dark Mode • Backup / Import",()->showSettings()));
        add(root,button("লগআউট",()->showLogin()));
        double rent=0,paid=0,due=0,elec=0,wifi=0;
        for(int i=1;i<=4;i++){Cursor c=db.getRoom(i,month); if(c.moveToFirst()){double r=c.getDouble(2),p=db.paid(i,month),u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5),w=c.getDouble(6);rent+=r;paid+=p;elec+=u;wifi+=w;due+=r+u+w-p;}c.close();}
        add(root,text("মোট ভাড়া: "+money(rent),18,true)); add(root,text("মোট জমা: "+money(paid),16,false));
        add(root,text("বিদ্যুৎ: "+money(elec)+"   Wi-Fi: "+money(wifi),15,false));
        add(root,text("সর্বমোট বকেয়া: "+money(due),19,true));
        add(root,text("এ পর্যন্ত মোট ভাড়া জমা: "+money(db.totalPaid()),18,true));
        add(root,button("📅 History Calendar • আগের মাসের হিসাব",()->showHistory()));
        add(root,button("🧾 Receipt • PDF / Print",()->showReceiptOptions()));
        add(root,button("মাস পরিবর্তন",()->monthDialog()));
        add(root,button("🔔 ভাড়া নেওয়ার রিমাইন্ডার",()->showReminders()));
        for(int i=1;i<=4;i++){
            final int n=i; Cursor c=db.getRoom(i,month); String name="নাম সেট করা হয়নি"; double r=0,u=0,w=0;
            if(c.moveToFirst()){name=c.getString(1);r=c.getDouble(2);u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5);w=c.getDouble(6);}c.close();
            double p=db.paid(i,month),balance=r+u+w-p;
            TextView card=text("রুম "+i+"  •  "+name+"\nমোট পাওনা "+money(r+u+w)+"   জমা "+money(p)+"\nবাকি "+money(balance),16,true);
            card.setBackgroundColor(panelColor());card.setPadding(14,18,14,18);add(root,card);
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
        add(root,text("ভাড়াটিয়ার স্থায়ী তথ্য (প্রতি রুমে আলাদা)",18,true));
        Cursor prof=db.getTenantProfile(n); String phone="",nid="",address="",note="";
        if(prof.moveToFirst()){phone=prof.getString(1);nid=prof.getString(2);address=prof.getString(3);note=prof.getString(4);}prof.close();
        EditText tenantPhone=edit("মোবাইল নম্বর",phone), tenantNid=edit("NID / পরিচয়পত্র নম্বর (ঐচ্ছিক)",nid), tenantAddress=edit("স্থায়ী ঠিকানা",address), tenantNote=edit("অতিরিক্ত তথ্য / নোট",note);
        add(root,tenantPhone);add(root,tenantNid);add(root,tenantAddress);add(root,tenantNote);
        add(root,button("ভাড়াটিয়ার তথ্য সংরক্ষণ করুন",()->{db.saveTenantProfile(n,val(tenantPhone),val(tenantNid),val(tenantAddress),val(tenantNote));Toast.makeText(this,"ভাড়াটিয়ার তথ্য সংরক্ষিত হয়েছে",Toast.LENGTH_SHORT).show();showRoom(n);}));
        add(root,text("ভাড়াটিয়ার ডকুমেন্ট",18,true));
        add(root,text("NID, চুক্তিপত্র, ছবি বা PDF ফোনে অফলাইনে সংরক্ষণ করতে পারবেন।",13,false));
        add(root,button("＋ ডকুমেন্ট / ফাইল যোগ করুন",()->chooseTenantDocument(n)));
        Cursor docs=db.tenantDocs(n); boolean hasDocs=false;
        while(docs.moveToNext()){hasDocs=true; final int docId=docs.getInt(0); final String docTitle=docs.getString(2); final String docPath=docs.getString(3); final String docMime=docs.getString(4); final String added=docs.getString(5);
            add(root,text("📎 "+docTitle+"\nযোগ করা হয়েছে: "+added,15,true));
            LinearLayout docActions=new LinearLayout(this);docActions.setOrientation(0);
            Button openDoc=button("খুলুন",()->openTenantDocument(docPath,docMime)); Button deleteDoc=button("মুছুন",()->new AlertDialog.Builder(this).setTitle("ডকুমেন্ট মুছবেন?").setMessage(docTitle).setPositiveButton("মুছুন",(dd,ww)->{db.deleteTenantDoc(docId);File f=new File(docPath);if(f.exists())f.delete();showRoom(n);}).setNegativeButton("বাতিল",null).show());
            docActions.addView(openDoc,new LinearLayout.LayoutParams(0,-2,1));docActions.addView(deleteDoc,new LinearLayout.LayoutParams(0,-2,1));add(root,docActions);
        }
        docs.close();if(!hasDocs)add(root,text("এখনো কোনো ডকুমেন্ট যোগ করা হয়নি।",14,false));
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


    void showHistory(){
        Calendar now=Calendar.getInstance();
        DatePickerDialog picker=new DatePickerDialog(this,(view,y,mo,day)->{
            String chosen=String.format(Locale.US,"%04d-%02d",y,mo+1);
            showHistoryMonth(chosen);
        },now.get(Calendar.YEAR),now.get(Calendar.MONTH),1);
        picker.setTitle("যে মাসের হিসাব দেখতে চান সেই মাসের একটি তারিখ বাছুন");
        picker.show();
    }
    void showHistoryMonth(String chosen){
        base("History • "+chosen);
        double rent=0,paid=0,electric=0,wifi=0,due=0;
        add(root,text("📅 "+chosen+" মাসের সম্পূর্ণ হিসাব",19,true));
        for(int i=1;i<=4;i++){
            Cursor c=db.getRoom(i,chosen);String tenant="নাম সেট করা হয়নি";double r=0,units=0,rate=0,w=0,prev=0,curr=0;
            if(c.moveToFirst()){tenant=c.getString(1);r=c.getDouble(2);prev=c.getDouble(3);curr=c.getDouble(4);rate=c.getDouble(5);w=c.getDouble(6);}c.close();
            double u=Math.max(0,curr-prev)*rate, p=db.paid(i,chosen), total=r+u+w, bal=total-p;
            rent+=r;electric+=u;wifi+=w;paid+=p;due+=bal;
            add(root,text("রুম "+i+" • "+tenant+"\nভাড়া: "+money(r)+" | বিদ্যুৎ: "+money(u)+" | Wi-Fi: "+money(w)+"\nমোট: "+money(total)+" | জমা: "+money(p)+" | বাকি: "+money(bal),15,true));
            final int room=i;add(root,button("রুম "+i+" এর পেমেন্ট ইতিহাস",()->showPaymentsForMonth(room,chosen)));
        }
        add(root,text("মাসের মোট ভাড়া: "+money(rent),16,true));
        add(root,text("বিদ্যুৎ: "+money(electric)+" • Wi-Fi: "+money(wifi),15,false));
        add(root,text("মোট জমা: "+money(paid)+" • মোট বকেয়া: "+money(due),18,true));
        add(root,button("এই মাসের Receipt তৈরি করুন",()->{month=chosen;showReceiptOptions();}));
        add(root,button("← বর্তমান মাসে ফিরুন",()->showHome()));
    }
    void showPaymentsForMonth(int room,String chosen){
        base("রুম "+room+" • "+chosen+" পেমেন্ট");
        Cursor c=db.payments(chosen,room);double sum=0;
        while(c.moveToNext()){sum+=c.getDouble(3);add(root,text(money(c.getDouble(3))+"\n"+c.getString(5)+(c.getString(4).isEmpty()?"":" • "+c.getString(4)),15,false));}
        c.close();add(root,text("মোট জমা: "+money(sum),18,true));
        add(root,button("← ইতিহাসে ফিরুন",()->showHistoryMonth(chosen)));
    }
    void showReceiptOptions(){
        base("Receipt • PDF / Print");
        add(root,text("রসিদের ধরন নির্বাচন করুন",18,true));
        add(root,text("Single Room Receipt — একটি রুমের আলাদা রসিদ",16,true));
        Spinner roomPick=new Spinner(this);
        roomPick.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{tr("রুম ১"),tr("রুম ২"),tr("রুম ৩"),tr("রুম ৪")}));
        add(root,roomPick);
        add(root,button("Single Room • Save as PDF",()->saveReceiptPdf(buildReceiptPdf(roomPick.getSelectedItemPosition()+1,false))));
        add(root,button("Single Room • Print",()->printReceipt(buildReceiptPdf(roomPick.getSelectedItemPosition()+1,false),"Room Vara - Room "+(roomPick.getSelectedItemPosition()+1))));
        add(root,text("Combined Receipt — চারটি রুমের একসঙ্গে হিসাব",16,true));
        add(root,button("Combined • Save as PDF",()->saveReceiptPdf(buildReceiptPdf(0,true))));
        add(root,button("Combined • Print",()->printReceipt(buildReceiptPdf(0,true),"Room Vara - Combined Receipt")));
        add(root,text("রসিদে মালিকের তথ্য ও bKash, Nagad, অতিরিক্ত Nagad এবং Upay নম্বর থাকবে।",13,false));
        add(root,button("← মূল পেজ",()->showHome()));
    }
    byte[] buildReceiptPdf(int room,boolean combined){
        android.graphics.pdf.PdfDocument doc=new android.graphics.pdf.PdfDocument();
        android.graphics.Paint paint=new android.graphics.Paint(3);paint.setColor(Color.BLACK);paint.setTextSize(12);
        android.graphics.Paint title=new android.graphics.Paint(3);title.setColor(Color.rgb(18,105,75));title.setTextSize(20);title.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        android.graphics.Paint bold=new android.graphics.Paint(3);bold.setColor(Color.BLACK);bold.setTextSize(13);bold.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        android.graphics.pdf.PdfDocument.PageInfo info=new android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,1).create();
        android.graphics.pdf.PdfDocument.Page page=doc.startPage(info);android.graphics.Canvas canvas=page.getCanvas();int y=48;
        canvas.drawText("ROOM VARA",40,y,title);y+=24;canvas.drawText(combined?"Combined Rent Receipt":"Single Room Rent Receipt",40,y,bold);y+=26;
        canvas.drawText("Month: "+month+"     Date: "+new SimpleDateFormat("dd-MM-yyyy hh:mm a",Locale.getDefault()).format(new Date()),40,y,paint);y+=30;
        if(combined){
            double tr=0,te=0,tw=0,tp=0,td=0;
            canvas.drawText("Room | Tenant | Rent | Electricity | Wi-Fi | Paid | Due",40,y,bold);y+=22;
            for(int i=1;i<=4;i++){
                Cursor c=db.getRoom(i,month);String tenant="Not set";double r=0,u=0,w=0;
                if(c.moveToFirst()){tenant=c.getString(1);r=c.getDouble(2);u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5);w=c.getDouble(6);}c.close();
                double p=db.paid(i,month),d=r+u+w-p;tr+=r;te+=u;tw+=w;tp+=p;td+=d;
                String line="Room "+i+" | "+tenant+" | "+fmt(r)+" | "+fmt(u)+" | "+fmt(w)+" | "+fmt(p)+" | "+fmt(d);
                y=drawWrapped(canvas,line,40,y,paint,510,18);
            }
            y+=14;canvas.drawText("Total Rent: "+money(tr)+"   Electricity: "+money(te),40,y,bold);y+=22;
            canvas.drawText("Wi-Fi: "+money(tw)+"   Total Paid: "+money(tp)+"   Total Due: "+money(td),40,y,bold);y+=28;
        }else{
            Cursor c=db.getRoom(room,month);String tenant="Not set";double r=0,prev=0,curr=0,rate=0,w=0;
            if(c.moveToFirst()){tenant=c.getString(1);r=c.getDouble(2);prev=c.getDouble(3);curr=c.getDouble(4);rate=c.getDouble(5);w=c.getDouble(6);}c.close();
            double units=Math.max(0,curr-prev),electric=units*rate,paid=db.paid(room,month),total=r+electric+w;
            String[] lines={"Tenant: "+tenant,"Room: "+room,"Monthly Rent: "+money(r),"Previous Meter: "+fmt(prev),"Current Meter: "+fmt(curr),"Used Units: "+fmt(units),"Unit Rate: "+money(rate),"Electricity Bill: "+money(electric),"Wi-Fi Bill: "+money(w),"Total Due: "+money(total),"Paid Amount: "+money(paid),"Remaining Due: "+money(total-paid)};
            for(String line:lines){canvas.drawText(line,40,y,paint);y+=23;}
            y+=12;
        }
        canvas.drawText("Payment Methods",40,y,bold);y+=22;
        String[] pay={"bKash: 01785711060","Nagad: 01785711060","Nagad (Additional): 01754286934","Upay: 01785711060"};
        for(String line:pay){canvas.drawText(line,40,y,paint);y+=20;}
        y+=12;canvas.drawText("Owner: MD MOFIZ GAZI",40,y,bold);y+=21;
        canvas.drawText("Address: Tetlabo Rupgonj Narayangonj",40,y,paint);y+=25;
        canvas.drawText("Thank you for your payment.",40,y,title);
        doc.finishPage(page);
        ByteArrayOutputStream out=new ByteArrayOutputStream();
        try{doc.writeTo(out);}catch(Exception e){Toast.makeText(this,"PDF তৈরি করা যায়নি: "+e.getMessage(),Toast.LENGTH_LONG).show();}
        doc.close();return out.toByteArray();
    }
    String fmt(double x){return String.format(Locale.US,"%.2f",x);}
    int drawWrapped(android.graphics.Canvas canvas,String text,int x,int y,android.graphics.Paint p,int maxWidth,int lineHeight){
        StringBuilder line=new StringBuilder();for(String word:text.split(" ")){String test=line.length()==0?word:line+" "+word;if(p.measureText(test)>maxWidth){canvas.drawText(line.toString(),x,y,p);y+=lineHeight;line=new StringBuilder(word);}else{line.setLength(0);line.append(test);}}
        if(line.length()>0){canvas.drawText(line.toString(),x,y,p);y+=lineHeight;}return y;
    }
    byte[] pendingPdf;
    void saveReceiptPdf(byte[] bytes){
        pendingPdf=bytes;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/pdf");
        i.putExtra(Intent.EXTRA_TITLE,"RoomVara_Receipt_"+month+".pdf");startActivityForResult(i,7103);
    }
    void printReceipt(byte[] bytes,String jobName){
        try{
            PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
            pm.print(jobName,new ReceiptPrintAdapter(bytes),new PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).setResolution(new PrintAttributes.Resolution("roomvara","Room Vara",300,300)).setMinMargins(PrintAttributes.Margins.NO_MARGINS).build());
        }catch(Exception e){Toast.makeText(this,"Print চালু করা যায়নি: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    class ReceiptPrintAdapter extends PrintDocumentAdapter{
        final byte[] data;ReceiptPrintAdapter(byte[] b){data=b;}
        public void onLayout(PrintAttributes oldA,PrintAttributes newA,CancellationSignal cancel,LayoutResultCallback cb,Bundle extras){
            if(cancel.isCanceled()){cb.onLayoutCancelled();return;}
            PrintDocumentInfo info=new PrintDocumentInfo.Builder("RoomVara_Receipt.pdf").setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build();
            cb.onLayoutFinished(info,true);
        }
        public void onWrite(PageRange[] pages,ParcelFileDescriptor dest,CancellationSignal cancel,WriteResultCallback cb){
            try(FileOutputStream out=new FileOutputStream(dest.getFileDescriptor())){out.write(data);out.flush();cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});}
            catch(Exception e){cb.onWriteFailed(e.getMessage());}
        }
    }

    void showSettings(){
        base("সেটিংস ও ডেটা");
        boolean dark=darkMode();
        add(root,text("অ্যাপের চেহারা",18,true));
        add(root,button((dark?"☀ Light Mode চালু করুন":"🌙 Dark Mode চালু করুন"),()->{
            getSharedPreferences("roomvara_ui",MODE_PRIVATE).edit().putBoolean("dark",!darkMode()).apply();showSettings();
        }));
        add(root,text("ডেটা ব্যাকআপ ও রিস্টোর",18,true));
        add(root,text("আপনার রুম, পেমেন্ট ও রিমাইন্ডারের ডেটা একটি .db ফাইলে ব্যাকআপ হবে। ফাইলটি ফোনের বাইরে নিরাপদ স্থানে রাখুন।",14,false));
        add(root,button("⬇ ডেটা ব্যাকআপ / Export",()->createBackup()));
        add(root,button("⬆ ব্যাকআপ থেকে ডেটা Import / Restore",()->chooseRestore()));
        add(root,button("← মূল পেজ",()->showHome()));
    }
    void createBackup(){
        try{
            SQLiteDatabase live=db.getWritableDatabase();
            Cursor checkpoint=live.rawQuery("PRAGMA wal_checkpoint(FULL)",null);checkpoint.close();
            Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("application/octet-stream");i.putExtra(Intent.EXTRA_TITLE,"RoomVara_Backup_"+new SimpleDateFormat("yyyyMMdd_HHmm",Locale.US).format(new Date())+".db");
            startActivityForResult(i,REQ_BACKUP);
        }catch(Exception e){Toast.makeText(this,"Backup শুরু করা যায়নি: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    void chooseRestore(){
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
        startActivityForResult(i,REQ_RESTORE);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode!=RESULT_OK||data==null||data.getData()==null)return;
        android.net.Uri uri=data.getData();
        if(requestCode==7103){
            try(OutputStream out=getContentResolver().openOutputStream(uri,"w")){if(out==null)throw new IOException("ফাইল খোলা যায়নি");out.write(pendingPdf);out.flush();Toast.makeText(this,"PDF রসিদ সংরক্ষিত হয়েছে",Toast.LENGTH_LONG).show();}
            catch(Exception e){Toast.makeText(this,"PDF সংরক্ষণ ব্যর্থ: "+e.getMessage(),Toast.LENGTH_LONG).show();}
        }else if(requestCode==REQ_TENANT_DOC){
            File copied=null;
            try{
                String displayName="Tenant_Document"; String mime=getContentResolver().getType(uri); if(mime==null)mime="application/octet-stream";
                android.database.Cursor meta=getContentResolver().query(uri,null,null,null,null);
                if(meta!=null){int nameCol=meta.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);if(meta.moveToFirst()&&nameCol>=0)displayName=meta.getString(nameCol);meta.close();}
                String safe=displayName.replaceAll("[^a-zA-Z0-9._-]","_"); if(safe.length()>90)safe=safe.substring(safe.length()-90);
                File dir=new File(getFilesDir(),"tenant_docs/room_"+pendingDocRoom);if(!dir.exists()&&!dir.mkdirs())throw new IOException("ডকুমেন্ট ফোল্ডার তৈরি হয়নি");
                String unique=System.currentTimeMillis()+"_"+safe;copied=new File(dir,unique);
                try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(copied)){if(in==null)throw new IOException("ফাইল পড়া যায়নি");byte[] buf=new byte[8192];int count;while((count=in.read(buf))>0)out.write(buf,0,count);}
                String stamp=new SimpleDateFormat("dd-MM-yyyy HH:mm",Locale.getDefault()).format(new Date());db.addTenantDoc(pendingDocRoom,displayName,copied.getAbsolutePath(),mime,stamp);
                Toast.makeText(this,"ডকুমেন্ট রুম "+pendingDocRoom+"-এ সংরক্ষিত হয়েছে",Toast.LENGTH_LONG).show();showRoom(pendingDocRoom);
            }catch(Exception e){if(copied!=null)copied.delete();Toast.makeText(this,"ডকুমেন্ট যোগ করা যায়নি: "+e.getMessage(),Toast.LENGTH_LONG).show();showRoom(pendingDocRoom);}
        }else if(requestCode==REQ_BACKUP){
            try(InputStream in=new FileInputStream(getDatabasePath("roomvara.db"));OutputStream out=getContentResolver().openOutputStream(uri,"w")){
                if(out==null)throw new IOException("ফাইল খোলা যায়নি");byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);out.flush();
                Toast.makeText(this,"Backup সফলভাবে সংরক্ষিত হয়েছে",Toast.LENGTH_LONG).show();
            }catch(Exception e){Toast.makeText(this,"Backup ব্যর্থ: "+e.getMessage(),Toast.LENGTH_LONG).show();}
        }else if(requestCode==REQ_RESTORE){
            File tmp=new File(getCacheDir(),"roomvara_restore.tmp");
            try(InputStream in=getContentResolver().openInputStream(uri);OutputStream out=new FileOutputStream(tmp)){
                if(in==null)throw new IOException("ফাইল পড়া যায়নি");byte[] buf=new byte[8192];int n;while((n=in.read(buf))>0)out.write(buf,0,n);
                byte[] header=new byte[16];try(InputStream check=new FileInputStream(tmp)){if(check.read(header)!=16||!new String(header,"US-ASCII").startsWith("SQLite format 3"))throw new IOException("এটি Room Vara-এর বৈধ SQLite backup নয়");}
                db.close();File target=getDatabasePath("roomvara.db");File parent=target.getParentFile();if(parent!=null)parent.mkdirs();
                File wal=new File(target.getPath()+"-wal"),shm=new File(target.getPath()+"-shm");if(wal.exists())wal.delete();if(shm.exists())shm.delete();
                if(target.exists()&&!target.delete())throw new IOException("পুরোনো ডেটাবেস প্রতিস্থাপন করা যায়নি");
                if(!tmp.renameTo(target)){try(InputStream src=new FileInputStream(tmp);OutputStream dst=new FileOutputStream(target)){byte[] b=new byte[8192];int k;while((k=src.read(b))>0)dst.write(b,0,k);}}
                db=new DB(this);db.getWritableDatabase();Toast.makeText(this,"ডেটা Restore সফল হয়েছে",Toast.LENGTH_LONG).show();showHome();
            }catch(Exception e){tmp.delete();db=new DB(this);Toast.makeText(this,"Restore ব্যর্থ: "+e.getMessage(),Toast.LENGTH_LONG).show();showSettings();}
        }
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
        Spinner rooms=new Spinner(this); String[] opts={tr("রুম ১"),tr("রুম ২"),tr("রুম ৩"),tr("রুম ৪")}; rooms.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,opts));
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

    void chooseTenantDocument(int room){
        pendingDocRoom=room;
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
        i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"application/pdf","image/*","application/msword","application/vnd.openxmlformats-officedocument.wordprocessingml.document","application/octet-stream"});
        startActivityForResult(i,REQ_TENANT_DOC);
    }
    void openTenantDocument(String path,String mime){
        try{File f=new File(path);if(!f.exists())throw new IOException("ফাইলটি পাওয়া যাচ্ছে না");
            android.net.Uri uri=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",f);
            Intent view=new Intent(Intent.ACTION_VIEW);view.setDataAndType(uri,mime==null||mime.isEmpty()?"*/*":mime);view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(view,"ডকুমেন্ট খুলুন"));
        }catch(Exception e){Toast.makeText(this,"ডকুমেন্ট খোলা যায়নি: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }

    void showPayments(){showPayments(0);}
    void showPayments(int room){
        base("পেমেন্ট ইতিহাস");
        Cursor c=db.payments(month,room);double sum=0;
        while(c.moveToNext()){String line="রুম "+c.getInt(1)+" • "+money(c.getDouble(3))+"\n"+c.getString(5)+(c.getString(4).isEmpty()?"":" • "+c.getString(4));sum+=c.getDouble(3);add(root,text(line,15,false));}
        c.close();add(root,text("মোট জমা: "+money(sum),18,true));add(root,button("← মূল পেজ",()->showHome()));
    }
    class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"roomvara.db",null,3);}
        public void onCreate(SQLiteDatabase d){
            d.execSQL("CREATE TABLE rooms(room INTEGER, month TEXT, tenant TEXT, rent REAL, prev REAL, curr REAL, rate REAL, wifi REAL, PRIMARY KEY(room,month))");
            d.execSQL("CREATE TABLE payments(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, month TEXT, amount REAL, note TEXT, stamp TEXT)");
            d.execSQL("CREATE TABLE reminders(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, message TEXT, trigger_at INTEGER)");
            d.execSQL("CREATE TABLE tenant_profiles(room INTEGER PRIMARY KEY, phone TEXT, nid TEXT, address TEXT, note TEXT)");
            d.execSQL("CREATE TABLE tenant_docs(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, title TEXT, path TEXT, mime TEXT, added_at TEXT)");
        }
        public void onUpgrade(SQLiteDatabase d,int a,int b){
            if(a<2)d.execSQL("CREATE TABLE IF NOT EXISTS reminders(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, message TEXT, trigger_at INTEGER)");
            if(a<3){d.execSQL("CREATE TABLE IF NOT EXISTS tenant_profiles(room INTEGER PRIMARY KEY, phone TEXT, nid TEXT, address TEXT, note TEXT)");d.execSQL("CREATE TABLE IF NOT EXISTS tenant_docs(id INTEGER PRIMARY KEY AUTOINCREMENT, room INTEGER, title TEXT, path TEXT, mime TEXT, added_at TEXT)");}
        }
        void saveRoom(int n,String m,String t,double r,double p,double c,double rate,double w){
            SQLiteDatabase d=getWritableDatabase();ContentValues v=new ContentValues();v.put("room",n);v.put("month",m);v.put("tenant",t);v.put("rent",r);v.put("prev",p);v.put("curr",c);v.put("rate",rate);v.put("wifi",w);d.insertWithOnConflict("rooms",null,v,SQLiteDatabase.CONFLICT_REPLACE);
        }
        Cursor getRoom(int n,String m){return getReadableDatabase().rawQuery("SELECT room,tenant,rent,prev,curr,rate,wifi FROM rooms WHERE room=? AND month=?",new String[]{""+n,m});}
        double totalPaid(){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM payments",null);c.moveToFirst();double x=c.getDouble(0);c.close();return x;}
        double paid(int n,String m){Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(amount),0) FROM payments WHERE room=? AND month=?",new String[]{""+n,m});c.moveToFirst();double x=c.getDouble(0);c.close();return x;}
        void payment(int n,String m,double a,String note,String stamp){ContentValues v=new ContentValues();v.put("room",n);v.put("month",m);v.put("amount",a);v.put("note",note);v.put("stamp",stamp);getWritableDatabase().insert("payments",null,v);}
        Cursor payments(String m,int room){if(room==0)return getReadableDatabase().rawQuery("SELECT * FROM payments WHERE month=? ORDER BY id DESC",new String[]{m});return getReadableDatabase().rawQuery("SELECT * FROM payments WHERE month=? AND room=? ORDER BY id DESC",new String[]{m,""+room});}
        Cursor getTenantProfile(int room){return getReadableDatabase().rawQuery("SELECT room,phone,nid,address,note FROM tenant_profiles WHERE room=?",new String[]{String.valueOf(room)});}
        void saveTenantProfile(int room,String phone,String nid,String address,String note){ContentValues v=new ContentValues();v.put("room",room);v.put("phone",phone);v.put("nid",nid);v.put("address",address);v.put("note",note);getWritableDatabase().insertWithOnConflict("tenant_profiles",null,v,SQLiteDatabase.CONFLICT_REPLACE);}
        long addTenantDoc(int room,String title,String path,String mime,String addedAt){ContentValues v=new ContentValues();v.put("room",room);v.put("title",title);v.put("path",path);v.put("mime",mime);v.put("added_at",addedAt);return getWritableDatabase().insert("tenant_docs",null,v);}
        Cursor tenantDocs(int room){return getReadableDatabase().rawQuery("SELECT id,room,title,path,mime,added_at FROM tenant_docs WHERE room=? ORDER BY id DESC",new String[]{String.valueOf(room)});}
        void deleteTenantDoc(int id){getWritableDatabase().delete("tenant_docs","id=?",new String[]{String.valueOf(id)});}
        long addReminder(int room,String message,long at){ContentValues v=new ContentValues();v.put("room",room);v.put("message",message);v.put("trigger_at",at);return getWritableDatabase().insert("reminders",null,v);}
        Cursor reminders(){return getReadableDatabase().rawQuery("SELECT id,room,message,trigger_at FROM reminders ORDER BY trigger_at",null);}
        void deleteReminder(int id){getWritableDatabase().delete("reminders","id=?",new String[]{""+id});}
    }
}
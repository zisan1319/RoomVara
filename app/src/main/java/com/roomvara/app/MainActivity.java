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
        String[][] extra={{"History (Calendar)","History (Calendar)"},{"Settings","Settings"},{"Single Room Receipt","Single Room Receipt"},{"Combined Receipt","Combined Receipt"},{"Save as PDF","Save as PDF"},{"Print Receipt","Print Receipt"},{"Share Receipt","Share Receipt"},{"Backup Data","Backup Data"},{"Restore Data","Restore Data"},{"Payment Numbers","Payment Numbers"},{"Dark Mode","Dark Mode"},{"Light Mode","Light Mode"},{"About App","About App"},{"Home","Home"}};
        for(String[] pair:words)s=s.replace(pair[0],pair[1]);
        if(!isBangla())for(String[] pair:extra)s=s.replace(pair[0],pair[1]);
        return s;
    }
    SharedPreferences uiPrefs(){return getSharedPreferences("roomvara_ui",MODE_PRIVATE);}
    boolean darkMode(){return uiPrefs().getBoolean("dark",false);}
    float uiScale(){return uiPrefs().getInt("ui_scale",100)/100f;}
    int uiColumns(){return Math.max(1,Math.min(4,uiPrefs().getInt("ui_columns",2)));}
    int uiAccent(){String c=uiPrefs().getString("ui_color","green"); if("blue".equals(c))return Color.rgb(25,105,190); if("purple".equals(c))return Color.rgb(112,72,175); if("orange".equals(c))return Color.rgb(210,112,25); if("teal".equals(c))return Color.rgb(0,135,130); return Color.rgb(0,135,65);}
    int uiAccentDark(){return Color.rgb((int)(Color.red(uiAccent())*.58),(int)(Color.green(uiAccent())*.58),(int)(Color.blue(uiAccent())*.58));}
    Typeface uiTypeface(boolean bold){String f=uiPrefs().getString("ui_font","sans"); int style=bold?Typeface.BOLD:Typeface.NORMAL; String family="sans-serif"; if("serif".equals(f))family="serif"; else if("mono".equals(f))family="monospace"; else if("rounded".equals(f))family="sans-serif-rounded"; return Typeface.create(family,style);}
    int uiTextGravity(){String a=uiPrefs().getString("ui_align","left");return "center".equals(a)?Gravity.CENTER:"right".equals(a)?Gravity.RIGHT:Gravity.LEFT;}
    int panelColor(){return darkMode()?Color.rgb(27,43,58):Color.WHITE;}
    int pageColor(){return darkMode()?Color.rgb(10,18,28):Color.rgb(247,250,248);}
    String month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
    int green=Color.rgb(22,125,103), dark=Color.rgb(24,45,40);
    public void onCreate(Bundle b){super.onCreate(b); SharedPreferences themePrefs=getSharedPreferences("roomvara_ui",MODE_PRIVATE); if(themePrefs.getInt("reference_theme_version",0)<2){themePrefs.edit().putBoolean("dark",false).putInt("reference_theme_version",2).apply();} db=new DB(this); ReminderReceiver.createChannel(this); if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},501); showLogin();}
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
    TextView text(String s,int size,boolean bold){ TextView t=new TextView(this); t.setText(tr(s)); t.setTextSize(size*uiScale()); t.setTextColor(darkMode()?Color.rgb(238,244,248):dark); t.setTypeface(uiTypeface(bold)); t.setGravity(uiTextGravity()); t.setPadding(4,8,4,8); return t; }
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(18,12,18,18);return l;}
    void base(String title){
        root=column();root.setPadding(14,10,14,18);root.setBackgroundColor(pageColor());
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(pageColor());
        LinearLayout top=new LinearLayout(this);top.setGravity(Gravity.CENTER_VERTICAL);top.setPadding(14,10,14,10);top.setBackground(shape(new int[]{uiAccent(),uiAccentDark()},18,1));
        TextView brand=heroText("🏠 Room Vara",21,true,Color.WHITE);top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView lang=heroText(isBangla()?"🌐 EN":"🌐 বাংলা",13,true,Color.WHITE);lang.setGravity(Gravity.CENTER);lang.setOnClickListener(v->toggleLanguage());top.addView(lang);add(page,top);
        TextView h=text(title,20,true);h.setTextColor(darkMode()?Color.WHITE:Color.rgb(0,92,42));h.setPadding(4,14,4,8);add(root,h);
        ScrollView sc=new ScrollView(this);sc.setFillViewport(false);sc.addView(root);page.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        if(!loginScreen) page.addView(makeBottomNav(activeTab(title)),new LinearLayout.LayoutParams(-1,dp(70)));
        setContentView(page);
    }
    int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
    String activeTab(String title){
        if(title==null)return "";
        if(title.toLowerCase(Locale.US).contains("history")||title.contains("ইতিহাস")||title.contains("পেমেন্ট ইতিহাস"))return "History";
        if(title.toLowerCase(Locale.US).contains("reminder")||title.contains("রিমাইন্ডার"))return "Reminder";
        if(title.toLowerCase(Locale.US).contains("setting")||title.contains("সেটিংস"))return "Menu";
        if(title.toLowerCase(Locale.US).contains("receipt")||title.contains("রসিদ")||title.toLowerCase(Locale.US).contains("add"))return "Add";
        if(title.contains("রুম")||title.toLowerCase(Locale.US).contains("room"))return "Add";
        return "";
    }
    LinearLayout makeBottomNav(String active){
        LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(5),dp(4),dp(5),dp(4));nav.setBackground(shape(new int[]{Color.rgb(3,13,24),Color.rgb(12,28,39)},dp(18),0));
        String[] icons={"⌂","▦","＋","♟","☰"};String[] labels={"Home","History","Add","Reminder","Menu"};
        Runnable[] actions={()->showHome(),()->showHistory(),()->showAdd(),()->showReminders(),()->showSettings()};
        for(int i=0;i<labels.length;i++){
            final int index=i;boolean selected=labels[i].equals(active);
            LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.VERTICAL);item.setGravity(Gravity.CENTER);item.setClickable(true);item.setFocusable(true);
            if(i==2){
                TextView plus=heroText("＋",30,true,Color.WHITE);plus.setGravity(Gravity.CENTER);plus.setPadding(0,0,0,dp(2));plus.setBackground(shape(new int[]{Color.rgb(0,205,75),Color.rgb(0,125,45)},dp(40),0));
                LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(52),dp(52));pp.bottomMargin=dp(1);item.addView(plus,pp);
            }else{
                TextView icon=heroText(icons[i],25,true,selected?Color.rgb(20,235,105):Color.WHITE);icon.setGravity(Gravity.CENTER);icon.setPadding(0,0,0,0);item.addView(icon,new LinearLayout.LayoutParams(-1,dp(32)));
                TextView label=heroText(tr(labels[i]),11,true,selected?Color.rgb(20,235,105):Color.WHITE);label.setGravity(Gravity.CENTER);label.setPadding(0,0,0,0);item.addView(label,new LinearLayout.LayoutParams(-1,dp(22)));
            }
            item.setOnClickListener(v->actions[index].run());LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(0,-1,1);ip.setMargins(dp(2),0,dp(2),0);nav.addView(item,ip);
        }
        return nav;
    }
    EditText edit(String hint,String val){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(tr(hint));e.setText(val==null?"":val);e.setTextSize(16*uiScale());e.setTypeface(uiTypeface(false));if(darkMode()){e.setTextColor(Color.WHITE);e.setHintTextColor(Color.LTGRAY);}return e;}
    void add(LinearLayout l, View v){l.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    Button button(String s,Runnable r){Button b=new Button(this);b.setText(tr(s));b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setTextSize(15*uiScale());b.setTypeface(uiTypeface(true));b.setMinHeight(54);b.setBackground(shape(new int[]{uiAccent(),uiAccentDark()},13,0));b.setPadding(14,10,14,10);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,6,0,8);b.setLayoutParams(lp);b.setOnClickListener(v->r.run());return b;}
    Button featureButton(String label,Runnable action){
        Button b=button(label,action);b.setTextSize(14*uiScale());b.setMinHeight(dp(48));b.setBackground(shape(new int[]{uiAccent(),uiAccentDark()},dp(14),0));return b;
    }
    LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(12,10,12,10);c.setBackground(shape(new int[]{panelColor(),panelColor()},16,1));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,5,0,8);c.setLayoutParams(lp);return c;}
    TextView section(String value){TextView t=heroText(value,17,true,darkMode()?Color.WHITE:Color.rgb(0,65,35));t.setPadding(8,10,8,7);return t;}
    String val(EditText e){return e.getText().toString().trim();}
    double num(String s){try{return Double.parseDouble(s);}catch(Exception e){return 0;}}
    String money(double x){return String.format(Locale.US,"৳ %.2f",x);}
    android.graphics.drawable.GradientDrawable shape(int[] colors,int radius,int stroke){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,colors);
        d.setCornerRadius(radius); if(stroke>0)d.setStroke(2,Color.rgb(115,235,155)); return d;
    }
    TextView heroText(String value,int size,boolean bold,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size*uiScale());t.setTextColor(color);t.setTypeface(uiTypeface(bold));t.setGravity(uiTextGravity());t.setPadding(12,8,12,8);return t;}
    ImageView referenceImage(String resourceName,int heightDp){
        ImageView image=new ImageView(this);int id=getResources().getIdentifier(resourceName,"drawable",getPackageName());
        if(id!=0)image.setImageResource(id);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(shape(new int[]{Color.WHITE,Color.WHITE},14,0));image.setClipToOutline(true);
        image.setLayoutParams(new LinearLayout.LayoutParams(dp(86),dp(heightDp)));return image;
    }
    void showHome(){
        loginScreen=false;
        root=column();root.setPadding(dp(10),dp(8),dp(10),dp(12));root.setBackgroundColor(pageColor());
        LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setBackgroundColor(pageColor());
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);scroll.addView(root);page.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        page.addView(makeBottomNav("Home"),new LinearLayout.LayoutParams(-1,dp(70)));setContentView(page);

        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setPadding(dp(8),dp(5),dp(8),dp(5));
        header.setBackground(shape(new int[]{uiAccent(),dark},dp(17),1));
        int logoId=getResources().getIdentifier("roomvara_logo","drawable",getPackageName());if(logoId!=0){ImageView logoView=new ImageView(this);logoView.setImageResource(logoId);logoView.setScaleType(ImageView.ScaleType.FIT_CENTER);LinearLayout.LayoutParams lip=new LinearLayout.LayoutParams(dp(38),dp(38));lip.rightMargin=dp(5);header.addView(logoView,lip);}TextView brand=heroText("Room Vara",22,true,Color.WHITE);header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView moon=heroText("☾   ⚙",21,true,Color.WHITE);moon.setOnClickListener(v->showSettings());header.addView(moon);add(root,header);

        LinearLayout owner=card();owner.setPadding(dp(7),dp(7),dp(7),dp(7));owner.setBackground(shape(new int[]{Color.rgb(0,145,45),Color.rgb(0,58,26)},dp(18),1));
        LinearLayout ownerRow=new LinearLayout(this);ownerRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView house=referenceImage("roomvara_house",dp(80));LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(dp(112),dp(78));hp.rightMargin=dp(9);ownerRow.addView(house,hp);
        TextView ownerInfo=heroText("MD MOFIZ GAZI\nTetlabo Rupgonj\nNarayanganj",14,true,Color.WHITE);ownerRow.addView(ownerInfo,new LinearLayout.LayoutParams(0,-2,1));owner.addView(ownerRow);add(root,owner);
        TextView monthLabel=heroText("মাস: "+month,13,true,Color.rgb(0,75,38));add(root,monthLabel);

        double rent=0,paid=0,due=0,elec=0,wifi=0;
        for(int i=1;i<=4;i++){Cursor c=db.getRoom(i,month);if(c.moveToFirst()){double r=c.getDouble(2),p=db.paid(i,month),u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5),w=c.getDouble(6);rent+=r;paid+=p;elec+=u;wifi+=w;due+=r+u+w-p;}c.close();}
        TextView balance=heroText("💰  Total Balance\n৳ "+String.format(Locale.US,"%,.2f",db.totalPaid()),25,true,Color.WHITE);
        balance.setGravity(Gravity.CENTER);balance.setBackground(shape(new int[]{Color.rgb(0,195,54),Color.rgb(0,92,29)},dp(19),1));add(root,balance);
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(0);
        TextView dueBox=heroText("❗ Due This Month\n৳ "+String.format(Locale.US,"%,.0f",due),14,true,Color.WHITE);dueBox.setGravity(Gravity.CENTER);dueBox.setBackground(shape(new int[]{Color.rgb(125,20,20),Color.rgb(65,8,8)},dp(14),0));stats.addView(dueBox,new LinearLayout.LayoutParams(0,-2,1));
        TextView paidBox=heroText("✅ Paid This Month\n৳ "+String.format(Locale.US,"%,.0f",paid),14,true,Color.WHITE);paidBox.setGravity(Gravity.CENTER);paidBox.setBackground(shape(new int[]{Color.rgb(0,155,45),Color.rgb(0,80,24)},dp(14),0));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,-2,1);sp.leftMargin=dp(5);stats.addView(paidBox,sp);add(root,stats);
        LinearLayout row=null; int columns=uiColumns();
        for(int i=1;i<=4;i++){
            if((i-1)%columns==0){row=new LinearLayout(this);row.setOrientation(0);add(root,row);}
            final int n=i;Cursor c=db.getRoom(i,month);String name="নাম সেট করা হয়নি";double r=0,u=0,w=0;
            if(c.moveToFirst()){name=c.getString(1);r=c.getDouble(2);u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5);w=c.getDouble(6);}c.close();
            double p=db.paid(i,month),bal=r+u+w-p;
            LinearLayout tile=new LinearLayout(this);tile.setOrientation(1);tile.setPadding(dp(6),dp(6),dp(6),dp(6));tile.setBackground(shape(new int[]{Color.WHITE,Color.rgb(239,249,242)},dp(15),1));
            LinearLayout tileTop=new LinearLayout(this);tileTop.setGravity(Gravity.CENTER_VERTICAL);
            ImageView roomPhoto=referenceImage("roomvara_room",dp(68));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(dp(68),dp(65));rp.rightMargin=dp(5);tileTop.addView(roomPhoto,rp);
            TextView room=heroText("রুম "+i+"\n"+name+"\n৳ "+String.format(Locale.US,"%,.0f",r),12,true,Color.rgb(0,65,35));tileTop.addView(room,new LinearLayout.LayoutParams(0,-2,1));tile.addView(tileTop);
            TextView status=heroText(bal<=0?"Paid":"Due: "+String.format(Locale.US,"%,.0f",bal),12,true,bal<=0?Color.rgb(0,120,30):Color.RED);status.setGravity(Gravity.CENTER);tile.addView(status);
            TextView open=heroText("Open Account  ›",12,true,Color.WHITE);open.setGravity(Gravity.CENTER);open.setBackground(shape(new int[]{Color.rgb(0,155,48),Color.rgb(0,90,30)},dp(12),0));tile.addView(open);
            tile.setOnClickListener(v->showRoom(n));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1);cp.setMargins(dp(3),dp(5),dp(3),dp(5));row.addView(tile,cp);
            if(i==4 && columns>1 && 4%columns!=0){for(int empty=4%columns;empty<columns;empty++)row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}
        }
        TextView banner=heroText("স্মার্ট ভাড়ার হিসাব, এখন আরও সহজ!",15,true,Color.WHITE);banner.setGravity(Gravity.CENTER);banner.setBackground(shape(new int[]{Color.rgb(0,145,45),Color.rgb(0,55,20)},dp(16),1));add(root,banner);
        LinearLayout quick=new LinearLayout(this);quick.setOrientation(0);
        Button history=featureButton("📅 History",()->showHistory());Button receipt=featureButton("🧾 Receipt",()->showReceiptOptions());
        quick.addView(history,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams q=new LinearLayout.LayoutParams(0,-2,1);q.leftMargin=dp(5);quick.addView(receipt,q);add(root,quick);
        LinearLayout totals=card();totals.addView(section("📊 মাসিক সারাংশ"));
        totals.addView(text("মোট ভাড়া: "+money(rent)+"\nমোট জমা: "+money(paid)+"\nবিদ্যুৎ: "+money(elec)+"   Wi-Fi: "+money(wifi)+"\nসর্বমোট বকেয়া: "+money(due),15,true));add(root,totals);
    }

    void showAdd(){
        base("Add • Room");
        TextView intro=heroText("＋  রুম নির্বাচন করুন",19,true,Color.rgb(0,75,35));add(root,intro);
        for(int i=1;i<=4;i++){
            final int room=i;Cursor c=db.getRoom(i,month);String tenant="নাম সেট করা হয়নি";double rent=0;
            if(c.moveToFirst()){tenant=c.getString(1);rent=c.getDouble(2);}c.close();
            LinearLayout tile=card();tile.setOrientation(0);tile.setGravity(Gravity.CENTER_VERTICAL);
            ImageView photo=referenceImage("roomvara_room",dp(76));LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(88),dp(72));pp.rightMargin=dp(9);tile.addView(photo,pp);
            LinearLayout info=new LinearLayout(this);info.setOrientation(1);TextView name=heroText("রুম "+room+" • "+tenant,15,true,Color.rgb(0,65,35));info.addView(name);info.addView(text("মাসিক ভাড়া: "+money(rent),13,false));tile.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            Button edit=featureButton("Open  ›",()->showRoom(room));tile.addView(edit,new LinearLayout.LayoutParams(dp(100),-2));add(root,tile);
        }
        add(root,featureButton("🧾  Receipts • PDF / Print / Share",()->showReceiptOptions()));
    }

    void monthDialog(){EditText e=edit("YYYY-MM",month);new AlertDialog.Builder(this).setTitle("মাস লিখুন (যেমন 2026-11)").setView(e).setPositiveButton("ঠিক আছে",(d,w)->{if(val(e).matches("\\d{4}-\\d{2}"))month=val(e);showHome();}).setNegativeButton("বাতিল",null).show();}
    void showRoom(int n){
        selected=n; Cursor c=db.getRoom(n,month);String name="",rent="",prev="0",curr="0",rate="0",wifi="0";
        if(c.moveToFirst()){name=c.getString(1);rent=c.getString(2);prev=c.getString(3);curr=c.getString(4);rate=c.getString(5);wifi=c.getString(6);}c.close();
        base("রুম "+n+" • "+month);
        EditText tenant=edit("ভাড়াটিয়ার নাম",name), r=edit("মাসিক ভাড়া (টাকা)",rent), p=edit("আগের মাসের মিটার রিডিং",prev), now=edit("এই মাসের মিটার রিডিং",curr), unit=edit("প্রতি ইউনিটের দাম (টাকা)",rate), w=edit("Wi-Fi বিল (টাকা)",wifi);
        LinearLayout details=card();details.addView(section("🛏 রুম "+n+" • "+month));details.addView(text("👤 "+(name.isEmpty()?"নাম সেট করা হয়নি":name)+"\n💰 মাসিক ভাড়া: "+money(num(rent)),15,true));details.addView(section("ভাড়াটিয়ার তথ্য ও মাসিক বিল"));details.addView(tenant);details.addView(r);details.addView(section("⚡ বিদ্যুৎ মিটার"));details.addView(p);details.addView(now);details.addView(unit);details.addView(section("📶 Wi-Fi বিল"));details.addView(w);add(root,details);
        add(root,button("হিসাব সংরক্ষণ করুন",()->{db.saveRoom(n,month,val(tenant),num(val(r)),num(val(p)),num(val(now)),num(val(unit)),num(val(w)));Toast.makeText(this,"সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show();showRoom(n);}));
        LinearLayout profileCard=card();profileCard.addView(section("👤 ভাড়াটিয়ার স্থায়ী তথ্য"));
        Cursor prof=db.getTenantProfile(n); String phone="",nid="",address="",note="";
        if(prof.moveToFirst()){phone=prof.getString(1);nid=prof.getString(2);address=prof.getString(3);note=prof.getString(4);}prof.close();
        EditText tenantPhone=edit("মোবাইল নম্বর",phone), tenantNid=edit("NID / পরিচয়পত্র নম্বর (ঐচ্ছিক)",nid), tenantAddress=edit("স্থায়ী ঠিকানা",address), tenantNote=edit("অতিরিক্ত তথ্য / নোট",note);
        profileCard.addView(tenantPhone);profileCard.addView(tenantNid);profileCard.addView(tenantAddress);profileCard.addView(tenantNote);profileCard.addView(button("ভাড়াটিয়ার তথ্য সংরক্ষণ করুন",()->{db.saveTenantProfile(n,val(tenantPhone),val(tenantNid),val(tenantAddress),val(tenantNote));Toast.makeText(this,"ভাড়াটিয়ার তথ্য সংরক্ষিত হয়েছে",Toast.LENGTH_SHORT).show();showRoom(n);}));add(root,profileCard);
        LinearLayout docsCard=card();docsCard.addView(section("📁 ভাড়াটিয়ার ডকুমেন্ট"));docsCard.addView(text("NID, চুক্তিপত্র, ছবি বা PDF ফোনে অফলাইনে সংরক্ষণ করতে পারবেন।",13,false));docsCard.addView(button("＋ ডকুমেন্ট / ফাইল যোগ করুন",()->chooseTenantDocument(n)));add(root,docsCard);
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
        LinearLayout totals=card();totals.addView(section("বিলের বিবরণ"));totals.addView(text("ব্যবহৃত ইউনিট: "+(Math.max(0,num(val(now))-num(val(p)))),15,false));totals.addView(text("বিদ্যুৎ বিল: "+money(electricity),15,false));totals.addView(text("Wi-Fi বিল: "+money(num(val(w))),15,false));TextView totalView=text("মোট পাওনা: "+money(total),20,true);totalView.setBackground(shape(new int[]{Color.rgb(190,255,160),Color.rgb(135,235,115)},12,0));totalView.setTextColor(Color.rgb(0,65,25));totals.addView(totalView);totals.addView(text("জমা: "+money(paid)+"   বাকি: "+money(total-paid),17,true));add(root,totals);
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
        Calendar cal=Calendar.getInstance();try{cal.set(Integer.parseInt(month.substring(0,4)),Integer.parseInt(month.substring(5,7))-1,1);}catch(Exception ignored){}
        final int yy=cal.get(Calendar.YEAR), mm=cal.get(Calendar.MONTH);
        base("History (Calendar)");
        LinearLayout monthBar=new LinearLayout(this);monthBar.setGravity(Gravity.CENTER);monthBar.setBackground(shape(new int[]{Color.rgb(0,145,60),Color.rgb(0,80,35)},14,0));
        TextView prev=heroText("‹",30,true,Color.WHITE), label=heroText(new SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(cal.getTime()),18,true,Color.WHITE), next=heroText("›",30,true,Color.WHITE);prev.setGravity(Gravity.CENTER);label.setGravity(Gravity.CENTER);next.setGravity(Gravity.CENTER);
        monthBar.addView(prev,new LinearLayout.LayoutParams(52,58));monthBar.addView(label,new LinearLayout.LayoutParams(0,58,1));monthBar.addView(next,new LinearLayout.LayoutParams(52,58));add(root,monthBar);
        prev.setOnClickListener(v->{Calendar x=Calendar.getInstance();x.set(yy,mm,1);x.add(Calendar.MONTH,-1);month=String.format(Locale.US,"%04d-%02d",x.get(Calendar.YEAR),x.get(Calendar.MONTH)+1);showHistory();});
        next.setOnClickListener(v->{Calendar x=Calendar.getInstance();x.set(yy,mm,1);x.add(Calendar.MONTH,1);month=String.format(Locale.US,"%04d-%02d",x.get(Calendar.YEAR),x.get(Calendar.MONTH)+1);showHistory();});
        GridLayout grid=new GridLayout(this);grid.setColumnCount(7);grid.setPadding(4,12,4,12);String[] days={"Sun","Mon","Tue","Wed","Thu","Fri","Sat"};for(String d:days){TextView t=heroText(d,12,true,Color.rgb(20,70,50));t.setGravity(Gravity.CENTER);GridLayout.LayoutParams hp=new GridLayout.LayoutParams();hp.width=0;hp.height=42;hp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);grid.addView(t,hp);}
        Calendar first=Calendar.getInstance();first.set(yy,mm,1);int offset=first.get(Calendar.DAY_OF_WEEK)-1;int count=first.getActualMaximum(Calendar.DAY_OF_MONTH);
        for(int i=0;i<offset;i++){TextView blank=heroText("",13,false,Color.GRAY);GridLayout.LayoutParams bp=new GridLayout.LayoutParams();bp.width=0;bp.height=46;bp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);grid.addView(blank,bp);}
        for(int day=1;day<=count;day++){final int d=day;TextView t=heroText(String.valueOf(day),15,true,Color.rgb(20,35,45));t.setGravity(Gravity.CENTER);t.setBackground(shape(new int[]{Color.WHITE,Color.rgb(242,248,244)},24,0));GridLayout.LayoutParams gl=new GridLayout.LayoutParams();gl.width=0;gl.height=46;gl.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);gl.setMargins(2,2,2,2);grid.addView(t,gl);t.setOnClickListener(v->showHistoryMonth(String.format(Locale.US,"%04d-%02d",yy,mm+1)));}
        LinearLayout calCard=card();calCard.addView(grid);add(root,calCard);
        String selectedMonth=String.format(Locale.US,"%04d-%02d",yy,mm+1);
        add(root,featureButton("📊 "+new SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(cal.getTime())+" Summary",()->showHistoryMonth(selectedMonth)));
        double totalRent=0,totalElectric=0,totalWifi=0,totalPaid=0,totalDue=0;
        for(int room=1;room<=4;room++){Cursor rc=db.getRoom(room,selectedMonth);double rr=0,uu=0,ww=0;if(rc.moveToFirst()){rr=rc.getDouble(2);uu=Math.max(0,rc.getDouble(4)-rc.getDouble(3))*rc.getDouble(5);ww=rc.getDouble(6);}rc.close();double pp=db.paid(room,selectedMonth);totalRent+=rr;totalElectric+=uu;totalWifi+=ww;totalPaid+=pp;totalDue+=rr+uu+ww-pp;}
        LinearLayout summary=card();summary.addView(section("📊 "+new SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(cal.getTime())+" Summary"));
        summary.addView(text("🏠 Total Rent (4 Rooms)     "+money(totalRent)+"\n⚡ Total Electricity          "+money(totalElectric)+"\n📶 Total Wi-Fi                 "+money(totalWifi),14,true));
        TextView dueTotal=heroText("Total Due     "+money(totalDue),17,true,Color.WHITE);dueTotal.setGravity(Gravity.CENTER);dueTotal.setBackground(shape(new int[]{Color.rgb(0,155,55),Color.rgb(0,82,30)},dp(14),0));summary.addView(dueTotal);add(root,summary);
        LinearLayout recent=card();recent.addView(section("Recent Payments"));Cursor payments=db.payments(selectedMonth,0);int shown=0;
        while(payments.moveToNext()&&shown<5){recent.addView(text("🟢  রুম "+payments.getInt(1)+"    "+money(payments.getDouble(3))+"\n"+payments.getString(5),13,true));shown++;}
        payments.close();if(shown==0)recent.addView(text("এই মাসে কোনো পেমেন্ট নেই",13,false));add(root,recent);
        add(root,featureButton("← বর্তমান মাসে ফিরুন",()->{month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());showHome();}));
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
            LinearLayout roomCard=card();roomCard.addView(section("🏠 রুম "+i+" • "+tenant));roomCard.addView(text("ভাড়া: "+money(r)+" | বিদ্যুৎ: "+money(u)+" | Wi-Fi: "+money(w)+"\nমোট: "+money(total)+" | জমা: "+money(p)+" | বাকি: "+money(bal),15,true));final int room=i;roomCard.addView(button("রুম "+i+" এর পেমেন্ট ইতিহাস",()->showPaymentsForMonth(room,chosen)));add(root,roomCard);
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
        base("Receipt • PDF / Print / Share");
        Button receiptLanguage=featureButton(isBangla()?"🌐 English Receipt":"🌐 বাংলা রসিদ",()->{uiPrefs().edit().putString("language",isBangla()?"en":"bn").apply();showReceiptOptions();});
        add(root,receiptLanguage);
        LinearLayout single=card();single.setPadding(dp(14),dp(12),dp(14),dp(12));
        TextView receiptHead=heroText(isBangla()?"🏠  Room Vara\nভাড়া রসিদ":"🏠  Room Vara\nRent Receipt",22,true,Color.rgb(0,110,48));receiptHead.setGravity(Gravity.CENTER);single.addView(receiptHead);
        TextView receiptNo=heroText((isBangla()?"রসিদ নং: RV-":"Receipt No: RV-")+month.replace("-","")+"-001",11,true,Color.WHITE);receiptNo.setGravity(Gravity.CENTER);receiptNo.setBackground(shape(new int[]{Color.rgb(0,145,55),Color.rgb(0,90,35)},dp(10),0));single.addView(receiptNo);
        Spinner roomPick=new Spinner(this);roomPick.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{tr("রুম ১"),tr("রুম ২"),tr("রুম ৩"),tr("রুম ৪")}));single.addView(roomPick);
        TextView receiptDetails=heroText("",14,true,Color.rgb(20,45,35));receiptDetails.setPadding(dp(8),dp(12),dp(8),dp(12));receiptDetails.setBackground(shape(new int[]{Color.WHITE,Color.rgb(246,251,247)},dp(10),1));single.addView(receiptDetails);
        Runnable refresh=()->{int room=roomPick.getSelectedItemPosition()+1;Cursor c=db.getRoom(room,month);String tenant=isBangla()?"নাম সেট করা হয়নি":"Not set";double rent=0,prev=0,curr=0,rate=0,wifi=0;if(c.moveToFirst()){tenant=c.getString(1);rent=c.getDouble(2);prev=c.getDouble(3);curr=c.getDouble(4);rate=c.getDouble(5);wifi=c.getDouble(6);}c.close();double units=Math.max(0,curr-prev),electric=units*rate,paid=db.paid(room,month),total=rent+electric+wifi;String details=isBangla()?"রুম নম্বর       :  "+room+"\nভাড়াটিয়ার নাম :  "+tenant+"\nমাসিক ভাড়া    :  "+money(rent)+"\nবিদ্যুৎ বিল      :  "+money(electric)+"\nওয়াই-ফাই বিল  :  "+money(wifi)+"\nমোট পাওনা     :  "+money(total)+"\nজমা               :  "+money(paid)+"\nবাকি              :  "+money(total-paid)+"\n\nমালিক: MD MOFIZ GAZI\nঠিকানা: Tetlabo Rupgonj, Narayanganj":"Room No.       :  "+room+"\nTenant Name  :  "+tenant+"\nMonthly Rent :  "+money(rent)+"\nElectricity      :  "+money(electric)+"\nWi-Fi                :  "+money(wifi)+"\nTotal Due        :  "+money(total)+"\nPaid Amount  :  "+money(paid)+"\nRemaining Due:  "+money(total-paid)+"\n\nOwner: MD MOFIZ GAZI\nAddress: Tetlabo Rupgonj, Narayanganj";receiptDetails.setText(details);};
        roomPick.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){refresh.run();}public void onNothingSelected(android.widget.AdapterView<?> p){}});
        refresh.run();single.addView(text(isBangla()?"আপনার পেমেন্টের জন্য ধন্যবাদ!":"Thank you for your payment!",14,true));
        LinearLayout actions=new LinearLayout(this);actions.setOrientation(0);
        Button pdf=featureButton("📄 PDF",()->saveReceiptPdf(buildReceiptPdf(roomPick.getSelectedItemPosition()+1,false)));
        Button print=featureButton("🖨 Print",()->printReceipt(buildReceiptPdf(roomPick.getSelectedItemPosition()+1,false),"Room Vara - Room "+(roomPick.getSelectedItemPosition()+1)));
        Button share=featureButton("↗ Share",()->shareReceipt(buildReceiptPdf(roomPick.getSelectedItemPosition()+1,false)));
        actions.addView(pdf,new LinearLayout.LayoutParams(0,-2,1));LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(0,-2,1);ap.leftMargin=dp(4);actions.addView(print,ap);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1);bp.leftMargin=dp(4);actions.addView(share,bp);single.addView(actions);add(root,single);
        LinearLayout all=card();all.addView(section(isBangla()?"🏠 সম্মিলিত রসিদ • ৪টি রুম":"🏠 Combined Receipt • 4 Rooms"));
        all.addView(featureButton(isBangla()?"📄 সম্মিলিত PDF সংরক্ষণ":"📄 Save Combined PDF",()->saveReceiptPdf(buildReceiptPdf(0,true))));
        all.addView(featureButton(isBangla()?"🖨 সম্মিলিত রসিদ প্রিন্ট":"🖨 Print Combined Receipt",()->printReceipt(buildReceiptPdf(0,true),"Room Vara - Combined Receipt")));
        all.addView(featureButton(isBangla()?"📤 সম্মিলিত রসিদ শেয়ার":"📤 Share Combined Receipt",()->shareReceipt(buildReceiptPdf(0,true))));add(root,all);
    }

    void shareReceipt(byte[] bytes){
        try{File dir=new File(getCacheDir(),"shared");if(!dir.exists())dir.mkdirs();File f=new File(dir,"RoomVara_Receipt_"+month+".pdf");try(FileOutputStream out=new FileOutputStream(f)){out.write(bytes);out.flush();}
            android.net.Uri uri=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",f);Intent send=new Intent(Intent.ACTION_SEND);send.setType("application/pdf");send.putExtra(Intent.EXTRA_STREAM,uri);send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(send,"Share Receipt"));
        }catch(Exception e){Toast.makeText(this,"Share করা যায়নি: "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    byte[] buildReceiptPdf(int room,boolean combined){
        android.graphics.pdf.PdfDocument doc=new android.graphics.pdf.PdfDocument();
        android.graphics.Paint paint=new android.graphics.Paint(3);paint.setColor(Color.BLACK);paint.setTextSize(12);
        android.graphics.Paint title=new android.graphics.Paint(3);title.setColor(Color.rgb(18,105,75));title.setTextSize(20);title.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        android.graphics.Paint bold=new android.graphics.Paint(3);bold.setColor(Color.BLACK);bold.setTextSize(13);bold.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        android.graphics.pdf.PdfDocument.PageInfo info=new android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,1).create();
        android.graphics.pdf.PdfDocument.Page page=doc.startPage(info);android.graphics.Canvas canvas=page.getCanvas();int y=48;
        canvas.drawText("ROOM VARA",40,y,title);y+=24;canvas.drawText(combined?(isBangla()?"সম্মিলিত ভাড়া রসিদ":"Combined Rent Receipt"):(isBangla()?"একক রুমের ভাড়া রসিদ":"Single Room Rent Receipt"),40,y,bold);y+=26;
        canvas.drawText((isBangla()?"মাস: ":"Month: ")+month+"     "+(isBangla()?"তারিখ: ":"Date: ")+new SimpleDateFormat("dd-MM-yyyy hh:mm a",Locale.getDefault()).format(new Date()),40,y,paint);y+=30;
        if(combined){
            double tr=0,te=0,tw=0,tp=0,td=0;
            canvas.drawText(isBangla()?"রুম | ভাড়াটিয়া | ভাড়া | বিদ্যুৎ | Wi-Fi | জমা | বাকি":"Room | Tenant | Rent | Electricity | Wi-Fi | Paid | Due",40,y,bold);y+=22;
            for(int i=1;i<=4;i++){
                Cursor c=db.getRoom(i,month);String tenant="Not set";double r=0,u=0,w=0;
                if(c.moveToFirst()){tenant=c.getString(1);r=c.getDouble(2);u=Math.max(0,c.getDouble(4)-c.getDouble(3))*c.getDouble(5);w=c.getDouble(6);}c.close();
                double p=db.paid(i,month),d=r+u+w-p;tr+=r;te+=u;tw+=w;tp+=p;td+=d;
                String line=(isBangla()?"রুম ":"Room ")+i+" | "+tenant+" | "+fmt(r)+" | "+fmt(u)+" | "+fmt(w)+" | "+fmt(p)+" | "+fmt(d);
                y=drawWrapped(canvas,line,40,y,paint,510,18);
            }
            y+=14;canvas.drawText((isBangla()?"মোট ভাড়া: ":"Total Rent: ")+money(tr)+"   "+(isBangla()?"বিদ্যুৎ: ":"Electricity: ")+money(te),40,y,bold);y+=22;
            canvas.drawText("Wi-Fi: "+money(tw)+"   "+(isBangla()?"মোট জমা: ":"Total Paid: ")+money(tp)+"   "+(isBangla()?"মোট বাকি: ":"Total Due: ")+money(td),40,y,bold);y+=28;
        }else{
            Cursor c=db.getRoom(room,month);String tenant="Not set";double r=0,prev=0,curr=0,rate=0,w=0;
            if(c.moveToFirst()){tenant=c.getString(1);r=c.getDouble(2);prev=c.getDouble(3);curr=c.getDouble(4);rate=c.getDouble(5);w=c.getDouble(6);}c.close();
            double units=Math.max(0,curr-prev),electric=units*rate,paid=db.paid(room,month),total=r+electric+w;
            String[] lines=isBangla()?new String[]{"ভাড়াটিয়া: "+tenant,"রুম: "+room,"মাসিক ভাড়া: "+money(r),"আগের মিটার: "+fmt(prev),"বর্তমান মিটার: "+fmt(curr),"ব্যবহৃত ইউনিট: "+fmt(units),"প্রতি ইউনিট: "+money(rate),"বিদ্যুৎ বিল: "+money(electric),"ওয়াই-ফাই বিল: "+money(w),"মোট পাওনা: "+money(total),"জমা: "+money(paid),"বাকি: "+money(total-paid)}:new String[]{"Tenant: "+tenant,"Room: "+room,"Monthly Rent: "+money(r),"Previous Meter: "+fmt(prev),"Current Meter: "+fmt(curr),"Used Units: "+fmt(units),"Unit Rate: "+money(rate),"Electricity Bill: "+money(electric),"Wi-Fi Bill: "+money(w),"Total Due: "+money(total),"Paid Amount: "+money(paid),"Remaining Due: "+money(total-paid)};
            for(String line:lines){canvas.drawText(line,40,y,paint);y+=23;}
            y+=12;
        }
        canvas.drawText(isBangla()?"পেমেন্টের মাধ্যম":"Payment Methods",40,y,bold);y+=22;
        SharedPreferences prefs=getSharedPreferences("roomvara_ui",MODE_PRIVATE);String[] pay={"bKash: "+prefs.getString("bkash","01785711060"),"Nagad: "+prefs.getString("nagad","01785711060"),(isBangla()?"নগদ (অতিরিক্ত): ":"Nagad (Additional): ")+prefs.getString("nagad2","01754286934"),"Upay: "+prefs.getString("upay","01785711060")};
        for(String line:pay){canvas.drawText(line,40,y,paint);y+=20;}
        y+=12;canvas.drawText((isBangla()?"মালিক: ":"Owner: ")+"MD MOFIZ GAZI",40,y,bold);y+=21;
        canvas.drawText((isBangla()?"ঠিকানা: ":"Address: ")+"Tetlabo Rupgonj Narayangonj",40,y,paint);y+=25;
        canvas.drawText(isBangla()?"আপনার পেমেন্টের জন্য ধন্যবাদ।":"Thank you for your payment.",40,y,title);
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

    void addAppearanceCustomization(){
        LinearLayout custom=card();
        custom.addView(section("🎨 UI Customization / চেহারা নিজের মতো সাজান"));
        custom.addView(text("UI Size / আকার",14,true));
        TextView scaleLabel=text("বর্তমান আকার: "+Math.round(uiScale()*100)+"%",13,false);custom.addView(scaleLabel);
        SeekBar scale=new SeekBar(this);scale.setMax(60);scale.setProgress(Math.round((uiScale()-0.7f)*100));custom.addView(scale);
        scale.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int v,boolean u){scaleLabel.setText("বর্তমান আকার: "+(70+v)+"%");}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){uiPrefs().edit().putInt("ui_scale",70+b.getProgress()).apply();showSettings();}});
        custom.addView(text("Theme Color / রঙ",14,true));
        String[] colors={"Green / সবুজ","Blue / নীল","Purple / বেগুনি","Orange / কমলা","Teal / টিল"};String[] colorKeys={"green","blue","purple","orange","teal"};
        custom.addView(button("রঙ নির্বাচন করুন: "+uiPrefs().getString("ui_color","green"),()->new AlertDialog.Builder(this).setTitle("Theme Color").setSingleChoiceItems(colors,Arrays.asList(colorKeys).indexOf(uiPrefs().getString("ui_color","green")),(d,w)->{uiPrefs().edit().putString("ui_color",colorKeys[w]).apply();d.dismiss();showSettings();}).setNegativeButton("Cancel",null).show()));
        custom.addView(text("Font / ফন্ট",14,true));
        String[] fonts={"Sans-serif (Default)","Serif","Monospace","Rounded"};String[] fontKeys={"sans","serif","mono","rounded"};
        custom.addView(button("ফন্ট নির্বাচন করুন: "+uiPrefs().getString("ui_font","sans"),()->new AlertDialog.Builder(this).setTitle("Font Style").setSingleChoiceItems(fonts,Arrays.asList(fontKeys).indexOf(uiPrefs().getString("ui_font","sans")),(d,w)->{uiPrefs().edit().putString("ui_font",fontKeys[w]).apply();d.dismiss();showSettings();}).setNegativeButton("Cancel",null).show()));
        custom.addView(text("Room Columns / কলাম সংখ্যা",14,true));
        String[] cols={"1 Column","2 Columns","3 Columns","4 Columns"};
        custom.addView(button("কলাম: "+uiColumns(),()->new AlertDialog.Builder(this).setTitle("Room Layout").setSingleChoiceItems(cols,uiColumns()-1,(d,w)->{uiPrefs().edit().putInt("ui_columns",w+1).apply();d.dismiss();showSettings();}).setNegativeButton("Cancel",null).show()));
        custom.addView(text("Text Alignment / লেখার অবস্থান",14,true));
        String[] aligns={"Left / বামে","Center / মাঝে","Right / ডানে"};String[] alignKeys={"left","center","right"};
        custom.addView(button("Alignment: "+uiPrefs().getString("ui_align","left"),()->new AlertDialog.Builder(this).setTitle("Text Alignment").setSingleChoiceItems(aligns,Arrays.asList(alignKeys).indexOf(uiPrefs().getString("ui_align","left")),(d,w)->{uiPrefs().edit().putString("ui_align",alignKeys[w]).apply();d.dismiss();showSettings();}).setNegativeButton("Cancel",null).show()));
        custom.addView(button("Reset UI Customization",()->new AlertDialog.Builder(this).setTitle("Reset Appearance?").setMessage("সব UI customization default হবে।").setPositiveButton("Reset",(d,w)->{uiPrefs().edit().remove("ui_scale").remove("ui_color").remove("ui_font").remove("ui_columns").remove("ui_align").apply();showSettings();}).setNegativeButton("Cancel",null).show()));
        add(root,custom);
    }

    void showSettings(){
        base("Settings");
        addAppearanceCustomization();
        LinearLayout appearance=card();appearance.addView(section("🌙 Dark Mode"));appearance.addView(text("Switch between light and dark theme",13,false));appearance.addView(button(darkMode()?"☀ Light Mode চালু করুন":"🌙 Dark Mode চালু করুন",()->{getSharedPreferences("roomvara_ui",MODE_PRIVATE).edit().putBoolean("dark",!darkMode()).apply();showSettings();}));add(root,appearance);
        LinearLayout backup=card();backup.addView(section("☁ Backup Data"));backup.addView(text("Save your rooms, tenants, payments and reminders",13,false));backup.addView(button("⬇ Backup Data / Export",()->createBackup()));backup.addView(button("⬆ Restore Data / Import",()->chooseRestore()));add(root,backup);
        LinearLayout pay=card();pay.addView(section("💳 Payment Numbers"));String[] labels={"bKash","Nagad","Nagad (Additional)","Upay"};String[] keys={"bkash","nagad","nagad2","upay"};String[] defaults={"01785711060","01785711060","01754286934","01785711060"};for(int i=0;i<labels.length;i++){final String key=keys[i];EditText e=edit(labels[i],getSharedPreferences("roomvara_ui",MODE_PRIVATE).getString(key,defaults[i]));pay.addView(e);pay.addView(button("Save "+labels[i],()->{getSharedPreferences("roomvara_ui",MODE_PRIVATE).edit().putString(key,val(e)).apply();Toast.makeText(this,"নম্বর সংরক্ষণ হয়েছে",Toast.LENGTH_SHORT).show();}));}add(root,pay);
        LinearLayout about=card();about.addView(section("ℹ About App"));about.addView(text("Room Vara – Smart Room Rent Manager",14,true));about.addView(button("ℹ About App / অ্যাপ পরিচিতি",()->showAboutApp()));add(root,about);
        add(root,button("← Home",()->showHome()));
    }
    void showAboutApp(){
        String version="1.6";
        try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){}
        new AlertDialog.Builder(this)
            .setTitle("🏠 Room Vara")
            .setMessage("Smart Room Rent Manager\n\nVersion "+version+"\nBengali & English Support\n\nBuild by ZISAN")
            .setPositiveButton("OK",(dialog,which)->{})
            .show();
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
package com.dailypolltracker.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.content.SharedPreferences;
import java.util.*;

public class MainActivity extends Activity {
    private final String[] names = {
        "Junaid Hanif","Manan poly bag","Mudassir Inspection","Nabeel","Rana Mubeen 2",
        "Rehan Dogar","Sajid ILA","Salman Doger","Shahid Tape T","Shameer Inspection",
        "Sohail Dc","Wajeeh","Rao Waqar","Sheraaz Sb","Waqar Inspection","Waseem Insp",
        "Adil Aziz","Adeel Thread 2","Ali Raiwend D","Arshad Inspection","Azeem Inspection",
        "Faizan","Imran St E","Irfan inspection","Danish awan","faiz anulhaq776655",
        "Ibrahim Al Qasim","Kashif Balouch","Naeem Abid","Rajpoot","Shahzad","Sohail Ahmed",
        "Zaid Qadri","Member 34","Member 35","Zeeshan Lable","Shahbaz ali","Zubair Sultan",
        "Abdul Qadeer","Alhamdulillah","Ali Hassan","ayyan collection","Abdul Salam"
    };
    private final int blue=Color.rgb(24,92,190), green=Color.rgb(22,145,95), red=Color.rgb(190,55,55);
    private SharedPreferences prefs;
    private LinearLayout page;
    private String currentName="";
    private boolean admin=false;

    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(17,65,145));prefs=getSharedPreferences("poll_demo",0);login();}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(12,9,12,9);return t;}
    private EditText input(String hint){EditText e=new EditText(this);e.setSingleLine();e.setHint(hint);page.addView(e);return e;}
    private Button btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setOnClickListener(v->r.run());return b;}
    private void base(String title){page=new LinearLayout(this);page.setOrientation(1);page.setPadding(16,12,16,16);page.setBackgroundColor(Color.WHITE);setContentView(page);TextView h=text(title,23,blue);h.setGravity(Gravity.CENTER);page.addView(h);}
    private void login(){base("Daily Poll Tracker");page.addView(text("Member code se login karein",16,Color.DKGRAY));EditText code=input("Admin ya member code");page.addView(btn("Login",()->{
        String c=code.getText().toString().trim();
        if(c.equalsIgnoreCase("ADMIN-2026")){admin=true;currentName="Admin";home();}
        else if(c.matches("(?i)DPT-\\d{3}")){int n=Integer.parseInt(c.substring(4))-1;if(n>=0&&n<names.length){admin=false;currentName=names[n];home();}else code.setError("Invalid member code");}
        else code.setError("Code sahi nahi hai");
    }));
    page.addView(text("Demo codes: Admin = ADMIN-2026; Member 1 = DPT-001 ... Member 43 = DPT-043",12,Color.GRAY));
    page.addView(text("Note: demo login only; secure shared accounts are added with Firebase backend.",12,red));
    }
    private String poll(){return prefs.getString("poll_title","Aaj ka Poll: Durood Pak");}
    private Set<String> votes(){return new HashSet<>(prefs.getStringSet("votes",new HashSet<>()));}
    private void home(){base("Daily Poll Tracker");page.addView(text("Assalam-o-Alaikum, "+currentName,16,Color.DKGRAY));
        page.addView(text("43 Members     •     "+votes().size()+" Done     •     "+(43-votes().size())+" Pending",16,blue));
        page.addView(text(poll(),20,Color.BLACK));
        if(admin)page.addView(btn("+ Create New Poll",()->createPoll()));
        if(!admin)page.addView(btn("Submit Vote / Done",()->{Set<String>s=votes();s.add(currentName);prefs.edit().putStringSet("votes",s).apply();home();}));
        page.addView(btn("Members Status",()->status()));
        page.addView(btn("Reports / History",()->report()));
        if(admin)page.addView(btn("Member Codes List",()->codes()));
        page.addView(btn("Logout",()->login()));
        page.addView(text("V1 DEMO • Votes are stored only on this phone until shared backend is connected.",12,red));
    }
    private void createPoll(){base("Create Poll (Admin)");EditText title=input("Poll question / title");page.addView(btn("Publish Poll",()->{String v=title.getText().toString().trim();if(v.isEmpty()){title.setError("Poll title required");return;}prefs.edit().putString("poll_title",v).putStringSet("votes",new HashSet<>()).apply();home();}));}
    private void status(){base("Members Status");Set<String>s=votes();for(String n:names){TextView t=text((s.contains(n)?"✓ DONE   ":"✕ PENDING   ")+n,15,s.contains(n)?green:red);page.addView(t);}page.addView(btn("Back",()->home()));}
    private void report(){base("Poll Report");int done=votes().size();page.addView(text("Poll: "+poll(),18,Color.BLACK));page.addView(text("Total: 43",16,blue));page.addView(text("Done: "+done,16,green));page.addView(text("Pending: "+(43-done),16,red));page.addView(btn("View Pending Members",()->{base("Pending Members");Set<String>s=votes();for(String n:names)if(!s.contains(n))page.addView(text("✕ "+n,15,red));page.addView(btn("Back",()->home()));}));page.addView(btn("Back",()->home()));}
    private void codes(){base("Member Codes");for(int i=0;i<names.length;i++)page.addView(text(String.format(Locale.US,"DPT-%03d  •  %s",i+1,names[i]),14,Color.DKGRAY));page.addView(btn("Back",()->home()));}
}

package com.kumar777.admin;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {
    private static final String API="https://daftehymhbvwecxdhyhj.supabase.co/functions/v1/kumar777-admin";
    private static final String KEY="sb_publishable_03JXpjQ6xhbDKSGYTSAIAA_-5pmm71f";
    private final int bg=Color.rgb(4,8,24), panel=Color.rgb(13,22,43), white=Color.rgb(242,244,255), muted=Color.rgb(166,177,207);
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private String token="";
    private JSONArray records=new JSONArray();
    interface Done { void onDone(JSONObject data); }

    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(18),dp(20),dp(18),dp(28));l.setBackgroundColor(bg);return l;}
    LinearLayout card(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(16),dp(15),dp(16),dp(15));l.setBackground(shape(panel,18));return l;}
    void gap(LinearLayout l,int h){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    EditText input(String hint,boolean pass){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(16);e.setHint(hint);e.setHintTextColor(muted);e.setTextColor(white);e.setPadding(dp(13),dp(9),dp(13),dp(9));e.setBackground(shape(Color.rgb(24,35,61),12));if(pass)e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);return e;}
    Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextColor(white);b.setAllCaps(false);b.setTextSize(14);b.setBackground(shape(Color.rgb(104,61,220),13));return b;}
    JSONObject body(String action){JSONObject j=new JSONObject();try{j.put("action",action);if(!token.isEmpty())j.put("token",token);}catch(Exception e){}return j;}
    String err(JSONObject j){return j.optString("error","Request failed. Try again.");}

    void api(JSONObject data,Done done){
        worker.execute(()->{JSONObject result=new JSONObject();HttpURLConnection c=null;
            try{
                c=(HttpURLConnection)new URL(API).openConnection();c.setRequestMethod("POST");c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setDoOutput(true);
                c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("apikey",KEY);c.setRequestProperty("Authorization","Bearer "+KEY);
                OutputStream o=c.getOutputStream();o.write(data.toString().getBytes("UTF-8"));o.close();
                int code=c.getResponseCode();InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();
                BufferedReader r=new BufferedReader(new InputStreamReader(in,"UTF-8"));StringBuilder s=new StringBuilder();String line;while((line=r.readLine())!=null)s.append(line);r.close();result=new JSONObject(s.toString());
            }catch(Exception e){try{result.put("error","Internet connection check karke dobara try karein.");}catch(Exception x){}}
            finally{if(c!=null)c.disconnect();}
            JSONObject answer=result;runOnUiThread(()->done.onDone(answer));
        });
    }

    void login(String message){
        LinearLayout root=col();root.setGravity(Gravity.CENTER_VERTICAL);LinearLayout p=card();
        p.addView(text("KUMAR 777  •  CONTROL CENTER",12,Color.rgb(174,133,255),true));gap(p,13);
        p.addView(text("Admin Login",29,white,true));gap(p,5);p.addView(text("Sign in to view survey records",14,muted,false));gap(p,22);
        p.addView(text("USERNAME",12,muted,true));gap(p,5);EditText user=input("Username",false);user.setText("admin");p.addView(user);gap(p,13);
        p.addView(text("PASSWORD",12,muted,true));gap(p,5);EditText pass=input("Password",true);p.addView(pass);gap(p,15);
        TextView msg=text(message==null?"Default password: 1234 • Change it in Settings":message,13,message==null?muted:Color.rgb(255,120,130),false);p.addView(msg);gap(p,12);
        Button go=btn("Login");p.addView(go);go.setOnClickListener(v->{go.setEnabled(false);msg.setText("Checking login…");JSONObject j=new JSONObject();try{j.put("action","login");j.put("username",user.getText().toString().trim());j.put("password",pass.getText().toString());}catch(Exception e){}
            api(j,d->{go.setEnabled(true);if(d.has("token")){token=d.optString("token");prefs.edit().putString("session",token).apply();dashboard();}else msg.setText(err(d));});});
        root.addView(p);setContentView(root);
    }

    void dashboard(){
        LinearLayout wait=col();wait.addView(text("KUMAR 777",13,Color.rgb(174,133,255),true));gap(wait,18);wait.addView(text("Loading live survey data…",21,white,true));setContentView(wait);
        api(body("dashboard"),d->{if(d.has("error")){token="";prefs.edit().remove("session").apply();login(err(d));return;}records=d.optJSONArray("entries");if(records==null)records=new JSONArray();render(d.optInt("total",0));});
    }

    void render(int totalCount){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);LinearLayout root=col();scroll.addView(root);
        LinearLayout hero=card();GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(125,36,220),Color.rgb(0,164,238)});g.setCornerRadius(dp(22));hero.setBackground(g);
        hero.addView(text("KUMAR 777  •  CONTROL CENTER",12,white,true));gap(hero,11);hero.addView(text("Admin Dashboard",28,white,true));gap(hero,4);hero.addView(text("Live survey submissions",14,white,false));root.addView(hero);gap(root,13);
        LinearLayout actions=new LinearLayout(this);actions.setOrientation(0);Button refresh=btn("Refresh"),settings=btn("Settings"),logout=btn("Logout");
        actions.addView(refresh,new LinearLayout.LayoutParams(0,dp(48),1));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.leftMargin=dp(7);actions.addView(settings,lp);LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(0,dp(48),1);lp2.leftMargin=dp(7);actions.addView(logout,lp2);root.addView(actions);
        refresh.setOnClickListener(v->dashboard());settings.setOnClickListener(v->settings());logout.setOnClickListener(v->{JSONObject j=body("logout");api(j,d->{token="";prefs.edit().remove("session").apply();login(null);});});gap(root,15);
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(0);
        LinearLayout total=card();stats.addView(total,new LinearLayout.LayoutParams(0,dp(112),1));total.addView(text("TOTAL ENTRIES",12,muted,true));gap(total,6);total.addView(text(String.valueOf(totalCount),34,Color.rgb(0,235,126),true));total.addView(text("All submissions",11,muted,false));
        LinearLayout recent=card();LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(112),1);rp.leftMargin=dp(9);stats.addView(recent,rp);recent.addView(text("RECENT LOADED",12,muted,true));gap(recent,6);recent.addView(text(String.valueOf(records.length()),34,Color.rgb(82,190,255),true));recent.addView(text("Latest 100 records",11,muted,false));root.addView(stats);gap(root,22);
        root.addView(text("Recent Submissions",22,white,true));gap(root,4);root.addView(text("Name, mobile number and submission time",13,muted,false));gap(root,12);
        if(records.length()==0){LinearLayout empty=card();empty.setGravity(Gravity.CENTER);empty.addView(text("No survey entries yet",18,white,true));gap(empty,6);empty.addView(text("New survey submissions will appear here.",12,muted,false));root.addView(empty);}
        for(int i=0;i<records.length();i++){
            JSONObject item=records.optJSONObject(i);if(item==null)continue;LinearLayout row=card();
            row.addView(text(item.optString("name","—"),18,white,true));gap(row,8);row.addView(text("MOBILE NUMBER",10,muted,true));gap(row,3);
            row.addView(text(item.optString("mobile_number","—"),20,Color.rgb(82,202,255),true));gap(row,8);
            String id=item.optString("id","");row.addView(text("Entry #"+(i+1)+"   •   "+date(item.optString("created_at","")),12,muted,false));
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(-1,-2);ep.bottomMargin=dp(10);root.addView(row,ep);
        }
        TextView foot=text("Kumar 777 Admin • Secure session",12,muted,false);foot.setGravity(Gravity.CENTER);gap(root,12);root.addView(foot);setContentView(scroll);
    }

    String date(String value){try{String s=value.replace("T"," ").substring(0,19);Date d=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.US).parse(s);return new SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(d);}catch(Exception e){return value;}}
    void settings(){
        LinearLayout root=col();root.addView(text("Settings",28,white,true));gap(root,5);root.addView(text("Change Admin password",14,muted,false));gap(root,17);
        LinearLayout p=card();p.addView(text("CURRENT PASSWORD",12,muted,true));gap(p,5);EditText old=input("Current password",true);p.addView(old);gap(p,13);
        p.addView(text("NEW PASSWORD",12,muted,true));gap(p,5);EditText next=input("At least 8 characters",true);p.addView(next);gap(p,13);
        p.addView(text("CONFIRM PASSWORD",12,muted,true));gap(p,5);EditText confirm=input("Confirm new password",true);p.addView(confirm);gap(p,12);
        TextView msg=text("",13,Color.rgb(255,120,130),false);p.addView(msg);gap(p,8);Button save=btn("Update Password");p.addView(save);
        save.setOnClickListener(v->{String n=next.getText().toString();if(n.length()<8){msg.setText("Password must be at least 8 characters.");return;}if(!n.equals(confirm.getText().toString())){msg.setText("Passwords do not match.");return;}
            JSONObject j=body("change_password");try{j.put("currentPassword",old.getText().toString());j.put("newPassword",n);}catch(Exception e){}save.setEnabled(false);msg.setText("Updating…");
            api(j,d->{save.setEnabled(true);if(d.optBoolean("success")){token="";prefs.edit().remove("session").apply();login("Password updated. Login with your new password.");}else msg.setText(err(d));});});
        root.addView(p);gap(root,13);Button back=btn("Back to Dashboard");root.addView(back);back.setOnClickListener(v->dashboard());setContentView(root);
    }

    @Override public void onCreate(Bundle state){super.onCreate(state);prefs=getSharedPreferences("kumar777_admin",MODE_PRIVATE);token=prefs.getString("session","");getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);if(token.isEmpty())login(null);else dashboard();}
}
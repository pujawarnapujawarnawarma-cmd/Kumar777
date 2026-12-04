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
    private final Map<String,JSONArray> smsCache=new HashMap<>();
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
        loadDashboard(true,null);
    }
    void loadDashboard(boolean firstLoad,Button refresh){
        if(refresh!=null){refresh.setEnabled(false);refresh.setText("↻  Updating…");}
        api(body("dashboard"),d->{
            if(refresh!=null){refresh.setEnabled(true);refresh.setText("↻  Refresh");}
            if(d.has("error")){if(firstLoad){token="";prefs.edit().remove("session").apply();login(err(d));}else Toast.makeText(this,err(d),Toast.LENGTH_SHORT).show();return;}
            records=d.optJSONArray("entries");if(records==null)records=new JSONArray();render(d.optInt("total",0));
        });
    }

    void render(int totalCount){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
        LinearLayout root=col();scroll.addView(root);
        LinearLayout hero=card();GradientDrawable grad=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(100,25,210),Color.rgb(0,120,235)});grad.setCornerRadius(dp(22));hero.setBackground(grad);
        hero.addView(text("♛  KUMAR 777",27,white,true));gap(hero,5);hero.addView(text("ADMIN DASHBOARD",13,white,true));gap(hero,8);hero.addView(text("● ONLINE   •   Supabase Connected",14,Color.rgb(60,255,150),true));root.addView(hero);gap(root,13);
        LinearLayout actions=new LinearLayout(this);actions.setOrientation(0);actions.setGravity(Gravity.CENTER_VERTICAL);
        Button refresh=btn("↻  Refresh");refresh.setTextSize(14);refresh.setBackground(shape(Color.rgb(22,112,190),14));
        Button settings=btn("⚙");settings.setTextSize(21);settings.setBackground(shape(Color.rgb(104,61,220),14));
        actions.addView(refresh,new LinearLayout.LayoutParams(0,dp(44),1));
        LinearLayout.LayoutParams settingsParams=new LinearLayout.LayoutParams(dp(48),dp(44));settingsParams.leftMargin=dp(9);actions.addView(settings,settingsParams);root.addView(actions);
        refresh.setOnClickListener(v->loadDashboard(false,refresh));settings.setOnClickListener(v->settings());gap(root,12);
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(0);LinearLayout total=card();total.setBackground(shape(Color.rgb(8,35,110),18));stats.addView(total,new LinearLayout.LayoutParams(0,dp(108),1));total.addView(text("TOTAL ENTRIES",12,muted,true));gap(total,5);total.addView(text(String.valueOf(totalCount),34,Color.YELLOW,true));
        LinearLayout connected=card();connected.setBackground(shape(Color.rgb(5,70,60),18));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(108),1);cp.leftMargin=dp(9);stats.addView(connected,cp);connected.addView(text("DATABASE",12,muted,true));gap(connected,5);connected.addView(text("Connected ✓",21,Color.GREEN,true));root.addView(stats);gap(root,18);
        if(records.length()==0){LinearLayout empty=card();empty.addView(text("No data yet",18,white,true));root.addView(empty);}
        LinearLayout entries=new LinearLayout(this);entries.setOrientation(1);root.addView(entries,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout pair=null;
        for(int i=0;i<records.length();i++){
            final JSONObject item=records.optJSONObject(i);if(item==null)continue;final int number=Math.max(1,totalCount-i);final String entryId=item.optString("id","");
            if((i%2)==0){pair=new LinearLayout(this);pair.setOrientation(0);entries.addView(pair,new LinearLayout.LayoutParams(-1,-2));}
            LinearLayout row=card();row.setPadding(dp(7),dp(7),dp(7),dp(7));
            GradientDrawable outline=shape(Color.rgb(10,16,45),18);outline.setStroke(dp(2),i%2==0?Color.CYAN:Color.rgb(145,90,255));row.setBackground(outline);
            LinearLayout topLine=new LinearLayout(this);topLine.setOrientation(0);topLine.setGravity(Gravity.CENTER_VERTICAL);
            TextView heading=text("DATA",9,muted,true);topLine.addView(heading,new LinearLayout.LayoutParams(0,-2,1f));
            TextView numberTag=text("#"+number,9,white,true);numberTag.setGravity(Gravity.CENTER);numberTag.setPadding(dp(7),dp(3),dp(7),dp(3));numberTag.setBackground(shape(Color.rgb(12,57,145),12));topLine.addView(numberTag);row.addView(topLine);gap(row,5);
            row.addView(text("NAME",9,muted,true));TextView nameValue=text(item.optString("name","—"),12,white,true);nameValue.setSingleLine(true);nameValue.setEllipsize(android.text.TextUtils.TruncateAt.END);row.addView(nameValue);gap(row,4);
            row.addView(text("MOBILE",9,muted,true));TextView mobileValue=text(item.optString("mobile_number","—"),12,Color.rgb(80,205,255),true);mobileValue.setSingleLine(true);mobileValue.setEllipsize(android.text.TextUtils.TruncateAt.END);row.addView(mobileValue);gap(row,5);
            row.addView(text("DATE & TIME",8,muted,true));TextView dateTimeValue=text(date(item.optString("created_at","")),9,white,false);dateTimeValue.setSingleLine(true);dateTimeValue.setEllipsize(android.text.TextUtils.TruncateAt.END);row.addView(dateTimeValue);gap(row,6);
            Button del=new Button(this);del.setText("DELETE");del.setTextColor(white);del.setTextSize(8);del.setAllCaps(false);del.setMinHeight(0);del.setMinimumHeight(0);del.setPadding(0,0,0,0);del.setBackground(shape(Color.rgb(185,35,55),8));row.addView(del,new LinearLayout.LayoutParams(-1,dp(16)));
            del.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("Delete DATA "+number).setMessage("Are you sure?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(dialog,which)->{
                JSONObject req=body("delete_entry");try{req.put("id",entryId);}catch(Exception ignored){}del.setEnabled(false);
                api(req,result->{if(result.optBoolean("success"))dashboard();else{del.setEnabled(true);Toast.makeText(this,err(result),Toast.LENGTH_LONG).show();}});
            }).show());
            row.setOnClickListener(v->userDetails(item,number));
            int cardWidthDp=(int)(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density)-44;int squareDp=Math.max(118,cardWidthDp/2);
            LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(squareDp),1f);ep.leftMargin=(i%2==0)?0:dp(4);ep.rightMargin=(i%2==0)?dp(4):0;ep.bottomMargin=dp(8);pair.addView(row,ep);
            if(i==records.length()-1 && records.length()%2==1){View blank=new View(this);pair.addView(blank,new LinearLayout.LayoutParams(0,1,1f));}
        }
        TextView footer=text("KUMAR 777  •  SECURE ADMIN",11,muted,true);footer.setGravity(Gravity.CENTER);root.addView(footer);setContentView(scroll);
    }
    void userDetails(JSONObject item,int number){
        LinearLayout root=col();
        LinearLayout header=card();
        GradientDrawable hb=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{Color.rgb(91,35,190),Color.rgb(35,80,190)});hb.setCornerRadius(dp(18));header.setBackground(hb);
        header.addView(text("USER OPTIONS  •  DATA #"+number,18,white,true));gap(header,10);
        header.addView(text("Name : "+item.optString("name","—"),16,white,true));gap(header,5);
        header.addView(text("Mobile : "+item.optString("mobile_number","—"),15,white,true));gap(header,5);
        header.addView(text("Timing : "+date(item.optString("created_at","")),13,white,false));
        root.addView(header);gap(root,14);
        LinearLayout tabs=new LinearLayout(this);tabs.setOrientation(0);tabs.setGravity(Gravity.CENTER);
        String[] labels={"SMS","DATA","STORAGE","CHECK ONLINE"};int[] colors={Color.rgb(0,105,225),Color.rgb(104,45,220),Color.rgb(225,115,0),Color.rgb(0,155,75)};
        LinearLayout content=card();content.setBackground(shape(Color.rgb(16,24,52),18));
        for(int i=0;i<labels.length;i++){final String option=labels[i];Button tab=new Button(this);tab.setText(labels[i]);tab.setAllCaps(false);tab.setTextSize(10);tab.setMinWidth(0);tab.setMinimumWidth(0);tab.setPadding(dp(2),0,dp(2),0);tab.setTextColor(white);tab.setBackground(shape(colors[i],12));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,dp(62),1f);if(i>0)tp.leftMargin=dp(4);tabs.addView(tab,tp);tab.setOnClickListener(v->{for(int k=0;k<tabs.getChildCount();k++)tabs.getChildAt(k).setAlpha(0.72f);tab.setAlpha(1f);showUserOption(content,item,option);});tab.setAlpha(i==1?1f:0.82f);}
        root.addView(tabs);gap(root,12);root.addView(content,new LinearLayout.LayoutParams(-1,-2));showUserOption(content,item,"DATA");gap(root,15);
        Button back=btn("←  Back to Dashboard");root.addView(back,new LinearLayout.LayoutParams(-1,dp(48)));back.setOnClickListener(v->dashboard());ScrollView pageScroll=new ScrollView(this);pageScroll.setFillViewport(true);pageScroll.setBackgroundColor(bg);pageScroll.addView(root,new ScrollView.LayoutParams(-1,-2));setContentView(pageScroll);
    }
    void addSmsCards(LinearLayout results,JSONArray messages){
        results.removeAllViews();
        for(int i=0;i<messages.length();i++){
            JSONObject sms=messages.optJSONObject(i);if(sms==null)continue;
            LinearLayout bubble=card();bubble.setBackground(shape(Color.rgb(25,37,68),12));
            bubble.addView(text(sms.optString("sender","Unknown sender"),13,Color.rgb(100,190,255),true));gap(bubble,4);
            bubble.addView(text(sms.optString("message_body",""),14,white,false));gap(bubble,5);
            bubble.addView(text(date(sms.optString("received_at","")),11,muted,false));
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=dp(8);results.addView(bubble,bp);
        }
    }
    void showUserOption(LinearLayout content,JSONObject item,String option){
        content.removeAllViews();
        if("DATA".equals(option)){content.addView(text("DATA DETAILS",18,Color.rgb(174,133,255),true));gap(content,17);
            content.addView(text("NAME",11,muted,true));gap(content,4);content.addView(text(item.optString("name","—"),18,white,true));gap(content,14);
            content.addView(text("MOBILE NUMBER",11,muted,true));gap(content,4);content.addView(text(item.optString("mobile_number","—"),18,Color.rgb(80,205,255),true));gap(content,14);
            content.addView(text("TIMING  •  SUBMITTED AT",11,muted,true));gap(content,4);content.addView(text(date(item.optString("created_at","")),16,white,true));
        }else if("SMS".equals(option)){
            content.addView(text("SMS INBOX",18,Color.rgb(100,170,255),true));gap(content,8);
            content.addView(text("Mobile: "+item.optString("mobile_number","—"),14,white,true));gap(content,10);
            content.addView(text("How many recent SMS do you want?",13,muted,false));gap(content,5);
            EditText amount=input("Enter count (1–100)",false);amount.setInputType(InputType.TYPE_CLASS_NUMBER);content.addView(amount);gap(content,9);
            TextView status=text("Only SMS already synced with permission and user consent will appear.",12,muted,false);content.addView(status);gap(content,9);
            Button get=btn("GET SMS");content.addView(get,new LinearLayout.LayoutParams(-1,dp(46)));
            ScrollView smsScroll=new ScrollView(this);smsScroll.setFillViewport(true);smsScroll.setVerticalScrollBarEnabled(true);smsScroll.setNestedScrollingEnabled(true);LinearLayout results=new LinearLayout(this);results.setOrientation(1);results.setPadding(0,0,dp(4),dp(12));smsScroll.addView(results,new ScrollView.LayoutParams(-1,-2));LinearLayout.LayoutParams smsScrollParams=new LinearLayout.LayoutParams(-1,dp(480));smsScrollParams.topMargin=dp(8);content.addView(smsScroll,smsScrollParams);
            String cacheKey=item.optString("id","");JSONArray cachedMessages=smsCache.get(cacheKey);
            if(cachedMessages!=null){status.setText(cachedMessages.length()+" SMS loaded (saved on this screen)");addSmsCards(results,cachedMessages);}
            get.setOnClickListener(v->{
                String raw=amount.getText().toString().trim();int count;
                try{count=Integer.parseInt(raw);}catch(Exception ex){amount.setError("Enter a number from 1 to 100");return;}
                if(count<1||count>100){amount.setError("Enter a number from 1 to 100");return;}
                get.setEnabled(false);get.setText("Loading SMS…");status.setText("Fetching from Supabase…");
                JSONObject request=body("get_sms");try{request.put("submissionId",item.optString("id",""));request.put("count",count);}catch(Exception ignored){}
                api(request,response->{
                    get.setEnabled(true);get.setText("GET SMS");results.removeAllViews();
                    if(response.has("error")){status.setText(err(response));return;}
                    JSONArray messages=response.optJSONArray("messages");
                    int found=messages==null?0:messages.length();status.setText(found+" SMS loaded from Supabase");
                    if(messages==null)messages=new JSONArray();
                    smsCache.put(cacheKey,messages);
                    if(found==0){results.addView(text("No SMS synced for this user yet.",13,muted,false));return;}
                    addSmsCards(results,messages);
                });
            });
        }else if("STORAGE".equals(option)){content.addView(text("STORAGE DETAILS",18,Color.rgb(255,165,60),true));gap(content,10);content.addView(text("This survey entry is saved in the connected Supabase database.",15,white,false));gap(content,10);content.addView(text("Record ID: "+item.optString("id","—"),12,muted,false));
        }else{content.addView(text("CHECK ONLINE",18,Color.rgb(70,220,130),true));gap(content,10);content.addView(text("Live online status is not currently tracked by the user app.",15,white,false));}
    }
    String dateOnly(String value){try{return new SimpleDateFormat("dd MMM yyyy",Locale.getDefault()).format(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss",Locale.US).parse(value.substring(0,19)));}catch(Exception e){return value;}}
    String timeOnly(String value){try{return new SimpleDateFormat("hh:mm a",Locale.getDefault()).format(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss",Locale.US).parse(value.substring(0,19)));}catch(Exception e){return "";}}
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
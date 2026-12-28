package com.dualspacelite;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static class AppItem {
        String label, packageName; android.graphics.drawable.Drawable icon;
        AppItem(String l, String p, android.graphics.drawable.Drawable i) { label=l; packageName=p; icon=i; }
    }
    private final List<AppItem> apps = new ArrayList<>();
    private LinearLayout list;
    private EditText search;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(20,28,20,12);
        root.setBackgroundColor(0xFFF5F6FA);
        TextView title = new TextView(this); title.setText("Dual Space Lite"); title.setTextSize(25);
        title.setTextColor(0xFF172554); title.setTypeface(Typeface.DEFAULT, Typeface.BOLD); root.addView(title);
        TextView sub = new TextView(this); sub.setText("Your installed apps, in one place"); sub.setTextSize(14);
        sub.setTextColor(0xFF64748B); sub.setPadding(0,4,0,16); root.addView(sub);
        search = new EditText(this); search.setSingleLine(true); search.setHint("Search apps"); root.addView(search);
        ScrollView scroll = new ScrollView(this); list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(0,12,0,0); scroll.addView(list);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView note = new TextView(this);
        note.setText("Apps open normally. Separate cloned app data and accounts are not provided.");
        note.setTextSize(12); note.setTextColor(0xFF64748B); note.setPadding(0,10,0,4); root.addView(note);
        setContentView(root); loadApps();
        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { render(s.toString()); }
            public void afterTextChanged(android.text.Editable e) {}
        });
    }
    private void loadApps() {
        Intent query = new Intent(Intent.ACTION_MAIN); query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<android.content.pm.ResolveInfo> found = getPackageManager().queryIntentActivities(query,PackageManager.MATCH_ALL);
        for (android.content.pm.ResolveInfo info : found) {
            String pkg=info.activityInfo.packageName;
            if (!pkg.equals(getPackageName())) apps.add(new AppItem(info.loadLabel(getPackageManager()).toString(),pkg,info.loadIcon(getPackageManager())));
        }
        Collections.sort(apps,(a,b)->a.label.compareToIgnoreCase(b.label)); render("");
    }
    private void render(String filter) {
        list.removeAllViews(); int count=0;
        for (AppItem app:apps) {
            if (!app.label.toLowerCase(Locale.ROOT).contains(filter.toLowerCase(Locale.ROOT))) continue;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(14,12,14,12); row.setBackgroundColor(0xFFFFFFFF);
            ImageView icon=new ImageView(this); icon.setImageDrawable(app.icon);
            row.addView(icon,new LinearLayout.LayoutParams(48,48));
            TextView label=new TextView(this); label.setText(app.label); label.setTextSize(16);
            label.setTextColor(0xFF1E293B); label.setPadding(14,0,8,0);
            row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
            Button open=new Button(this); open.setText("Open");
            open.setOnClickListener(v->{ Intent launch=getPackageManager().getLaunchIntentForPackage(app.packageName);
                if(launch!=null) startActivity(launch); else Toast.makeText(this,"App cannot be opened",Toast.LENGTH_SHORT).show(); });
            row.addView(open); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=8;
            list.addView(row,lp); count++;
        }
        if(count==0) { TextView empty=new TextView(this); empty.setText("No apps found"); empty.setPadding(8,20,8,20); list.addView(empty); }
    }
}

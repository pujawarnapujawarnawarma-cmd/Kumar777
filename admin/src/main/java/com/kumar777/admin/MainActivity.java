package com.kumar777.admin;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(4, 8, 24), panel = Color.rgb(13, 22, 43);
    private final int white = Color.rgb(242, 244, 255), muted = Color.rgb(166, 177, 207);
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(16), dp(16), dp(16)); l.setBackground(shape(panel, 20)); return l;
    }
    private void gap(LinearLayout root, int h) { View v = new View(this); root.addView(v, new LinearLayout.LayoutParams(1, dp(h))); }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(bg);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(18), dp(20), dp(18), dp(28));
        scroll.addView(root);
        LinearLayout hero = card();
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.rgb(125, 36, 220), Color.rgb(0, 164, 238)}); gradient.setCornerRadius(dp(22)); hero.setBackground(gradient);
        hero.addView(label("KUMAR 777  •  CONTROL CENTER", 12, white, true));
        gap(hero, 12); hero.addView(label("Admin Dashboard", 27, white, true));
        gap(hero, 5); hero.addView(label("Live survey submissions overview", 14, white, false));
        root.addView(hero); gap(root, 16);

        LinearLayout stats = new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout total = card(); total.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1));
        total.addView(label("TOTAL ENTRIES", 12, muted, true)); gap(total, 8); total.addView(label("0", 34, Color.rgb(0, 235, 126), true)); gap(total, 4); total.addView(label("All submissions", 12, muted, false));
        LinearLayout status = card(); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, -1, 1); sp.leftMargin = dp(12); status.setLayoutParams(sp);
        status.addView(label("STATUS", 12, muted, true)); gap(status, 12); status.addView(label("● NOT CONNECTED", 16, Color.rgb(255, 190, 70), true)); gap(status, 5); status.addView(label("Backend not set up yet", 12, muted, false));
        stats.addView(total); stats.addView(status); root.addView(stats); gap(root, 26);

        TextView recent = label("▏ Recent Submissions", 21, white, true); root.addView(recent); gap(root, 5);
        root.addView(label("Newest entries appear first", 13, muted, false)); gap(root, 14);
        LinearLayout empty = card(); empty.setGravity(Gravity.CENTER);
        TextView icon = label("◷", 42, Color.rgb(150, 95, 255), true); icon.setGravity(Gravity.CENTER); empty.addView(icon, new LinearLayout.LayoutParams(-1, -2));
        gap(empty, 8); TextView heading = label("No submissions yet", 18, white, true); heading.setGravity(Gravity.CENTER); empty.addView(heading);
        gap(empty, 6); TextView note = label("Connect a secure database to show survey entries here.", 13, muted, false); note.setGravity(Gravity.CENTER); empty.addView(note);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, dp(190)); ep.topMargin = dp(4); root.addView(empty, ep);
        gap(root, 20);
        TextView foot = label("Kumar 777 Admin • Preview", 12, muted, false); foot.setGravity(Gravity.CENTER); root.addView(foot);
        setContentView(scroll);
    }
}
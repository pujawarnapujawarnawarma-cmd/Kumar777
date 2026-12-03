package com.kumar777.admin;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.SharedPreferences;
import android.text.InputType;

import java.security.SecureRandom;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(4, 8, 24), panel = Color.rgb(13, 22, 43);
    private final int white = Color.rgb(242, 244, 255), muted = Color.rgb(166, 177, 207);
    private SharedPreferences prefs;
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(18), dp(20), dp(18), dp(28)); l.setBackgroundColor(bg); return l;
    }
    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(16), dp(16), dp(16), dp(16)); l.setBackground(shape(panel, 20)); return l;
    }
    private void gap(LinearLayout root, int h) { View v = new View(this); root.addView(v, new LinearLayout.LayoutParams(1, dp(h))); }
    private EditText field(String hint, boolean password) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setTextSize(16); e.setHint(hint);
        e.setHintTextColor(muted); e.setTextColor(white); e.setPadding(dp(14), dp(10), dp(14), dp(10));
        e.setBackground(shape(Color.rgb(24, 35, 61), 12));
        if (password) e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return e;
    }
    private Button button(String text) {
        Button b = new Button(this); b.setText(text); b.setTextColor(white);
        b.setAllCaps(false); b.setTextSize(16); b.setBackground(shape(Color.rgb(104, 61, 220), 14));
        return b;
    }
    private String hash(String password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120000, 256);
        byte[] result = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
        spec.clearPassword(); return Base64.encodeToString(result, Base64.NO_WRAP);
    }
    private void ensureInitialPassword() {
        if (prefs.contains("password_hash")) return;
        try {
            byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
            prefs.edit().putString("password_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                .putString("password_hash", hash("1234", salt)).apply();
        } catch (Exception ignored) { }
    }
    private boolean verifyPassword(String password) {
        try {
            byte[] salt = Base64.decode(prefs.getString("password_salt", ""), Base64.NO_WRAP);
            return hash(password, salt).equals(prefs.getString("password_hash", ""));
        } catch (Exception e) { return false; }
    }
    private void showLogin(String error) {
        LinearLayout root = column(); root.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout panel = card();
        TextView brand = label("KUMAR 777  •  CONTROL CENTER", 12, Color.rgb(174, 133, 255), true);
        panel.addView(brand); gap(panel, 12); panel.addView(label("Admin Login", 28, white, true));
        gap(panel, 6); panel.addView(label("Sign in to open your dashboard", 14, muted, false)); gap(panel, 22);
        panel.addView(label("USERNAME", 12, muted, true)); gap(panel, 6);
        EditText username = field("Enter username", false); username.setText("admin"); panel.addView(username);
        gap(panel, 14); panel.addView(label("PASSWORD", 12, muted, true)); gap(panel, 6);
        EditText password = field("Enter password", true); panel.addView(password); gap(panel, 18);
        if (error != null) { TextView err = label(error, 13, Color.rgb(255, 110, 120), true); panel.addView(err); gap(panel, 10); }
        Button login = button("Login"); panel.addView(login);
        login.setOnClickListener(v -> {
            if (!"admin".equals(username.getText().toString().trim())) { showLogin("Username is incorrect"); return; }
            if (verifyPassword(password.getText().toString())) showDashboard();
            else showLogin("Incorrect password. Please try again.");
        });
        root.addView(panel); setContentView(root);
    }
    private void showSettings() {
        LinearLayout root = column(); TextView heading = label("Settings", 28, white, true); root.addView(heading);
        gap(root, 6); root.addView(label("Update your Admin password", 14, muted, false)); gap(root, 18);
        LinearLayout panel = card();
        panel.addView(label("CURRENT PASSWORD", 12, muted, true)); gap(panel, 6);
        EditText oldPass = field("Enter current password", true); panel.addView(oldPass); gap(panel, 14);
        panel.addView(label("NEW PASSWORD", 12, muted, true)); gap(panel, 6);
        EditText newPass = field("At least 6 characters", true); panel.addView(newPass); gap(panel, 14);
        panel.addView(label("CONFIRM NEW PASSWORD", 12, muted, true)); gap(panel, 6);
        EditText confirm = field("Re-enter new password", true); panel.addView(confirm); gap(panel, 18);
        TextView message = label("", 13, Color.rgb(255, 110, 120), true); panel.addView(message); gap(panel, 8);
        Button save = button("Update Password"); panel.addView(save);
        save.setOnClickListener(v -> {
            String old = oldPass.getText().toString(), next = newPass.getText().toString();
            if (!verifyPassword(old)) { message.setText("Current password is incorrect"); return; }
            if (next.length() < 6) { message.setText("New password must be at least 6 characters"); return; }
            if (!next.equals(confirm.getText().toString())) { message.setText("New passwords do not match"); return; }
            try {
                byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
                prefs.edit().putString("password_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                    .putString("password_hash", hash(next, salt)).apply();
                showDashboard();
            } catch (Exception e) { message.setText("Could not update password. Try again."); }
        });
        root.addView(panel); gap(root, 16);
        Button back = button("Back to Dashboard"); root.addView(back); back.setOnClickListener(v -> showDashboard());
        setContentView(root);
    }
    private void showDashboard() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(bg);
        LinearLayout root = column(); scroll.addView(root);
        LinearLayout hero = card();
        GradientDrawable gradient = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.rgb(125, 36, 220), Color.rgb(0, 164, 238)}); gradient.setCornerRadius(dp(22)); hero.setBackground(gradient);
        hero.addView(label("KUMAR 777  •  CONTROL CENTER", 12, white, true));
        gap(hero, 12); hero.addView(label("Admin Dashboard", 27, white, true));
        gap(hero, 5); hero.addView(label("Survey submissions overview", 14, white, false));
        root.addView(hero); gap(root, 14);
        LinearLayout actions = new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        Button settings = button("Settings"); Button logout = button("Logout");
        actions.addView(settings, new LinearLayout.LayoutParams(0, dp(52), 1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(52), 1); lp.leftMargin = dp(10);
        actions.addView(logout, lp); root.addView(actions); gap(root, 16);
        settings.setOnClickListener(v -> showSettings()); logout.setOnClickListener(v -> showLogin(null));
        LinearLayout stats = new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout total = card(); total.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1));
        total.addView(label("TOTAL ENTRIES", 12, muted, true)); gap(total, 8);
        total.addView(label("—", 34, Color.rgb(0, 235, 126), true)); gap(total, 4);
        total.addView(label("Database connection pending", 12, muted, false));
        LinearLayout status = card(); LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, -1, 1); sp.leftMargin = dp(12); status.setLayoutParams(sp);
        status.addView(label("STATUS", 12, muted, true)); gap(status, 12);
        status.addView(label("● NOT CONNECTED", 15, Color.rgb(255, 190, 70), true)); gap(status, 5);
        status.addView(label("Secure admin data access not configured", 12, muted, false));
        stats.addView(total); stats.addView(status); root.addView(stats); gap(root, 24);
        root.addView(label("▏ Recent Submissions", 21, white, true)); gap(root, 5);
        root.addView(label("Newest entries appear first", 13, muted, false)); gap(root, 14);
        LinearLayout empty = card(); empty.setGravity(Gravity.CENTER);
        TextView icon = label("◷", 42, Color.rgb(150, 95, 255), true); icon.setGravity(Gravity.CENTER); empty.addView(icon, new LinearLayout.LayoutParams(-1, -2));
        gap(empty, 8); TextView heading = label("Data connection pending", 18, white, true); heading.setGravity(Gravity.CENTER); empty.addView(heading);
        gap(empty, 6); TextView note = label("Login and password settings are ready. Secure Supabase authorization is still required before private survey records can be displayed.", 13, muted, false); note.setGravity(Gravity.CENTER); empty.addView(note);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(-1, dp(190)); ep.topMargin = dp(4); root.addView(empty, ep);
        gap(root, 20); TextView foot = label("Kumar 777 Admin", 12, muted, false); foot.setGravity(Gravity.CENTER); root.addView(foot);
        setContentView(scroll);
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("kumar777_admin_local", MODE_PRIVATE);
        ensureInitialPassword();
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        showLogin(null);
    }
}
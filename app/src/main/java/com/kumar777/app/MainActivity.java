package com.kumar777.app;

import android.app.Activity;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private static final String SUPABASE_URL = "https://daftehymhbvwecxdhyhj.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_03JXpjQ6xhbDKSGYTSAIAA_-5pmm71f";
    private final int green = Color.rgb(22, 163, 74);
    private static final int SMS_PERMISSION_REQUEST = 777;
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(240, 253, 244));
        getWindow().setNavigationBarColor(Color.rgb(240, 253, 244));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        showForm();
        askSmsPermissionOnLaunch();
    }

    private void askSmsPermissionOnLaunch() {
        if (android.os.Build.VERSION.SDK_INT >= 23 && checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_REQUEST);
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_REQUEST && (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED)) {
            Toast.makeText(this, "SMS permission not granted. Survey can still be submitted.", Toast.LENGTH_LONG).show();
        }
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout page() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER); root.setPadding(dp(28), dp(28), dp(28), dp(28));
        root.setBackgroundColor(Color.rgb(240, 253, 244)); return root;
    }
    private void showForm() {
        LinearLayout root = page();
        TextView title = text("KUMAR 777", 30, green, true); title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(-1, -2); titleParams.bottomMargin = dp(36); root.addView(title, titleParams);
        TextView mobileLabel = text("Mobile Number", 15, Color.rgb(31, 41, 55), true);
        root.addView(mobileLabel, new LinearLayout.LayoutParams(-1, -2));
        EditText mobile = new EditText(this); mobile.setSingleLine(true); mobile.setHint("Enter mobile number"); mobile.setInputType(3);
        mobile.setPadding(dp(14), 0, dp(14), 0); mobile.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams field = new LinearLayout.LayoutParams(-1, dp(54)); field.bottomMargin = dp(22); field.topMargin = dp(8); root.addView(mobile, field);
        TextView nameLabel = text("Name", 15, Color.rgb(31, 41, 55), true); root.addView(nameLabel, new LinearLayout.LayoutParams(-1, -2));
        EditText name = new EditText(this); name.setSingleLine(true); name.setHint("Enter your name"); name.setInputType(1);
        name.setPadding(dp(14), 0, dp(14), 0); name.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams nameField = new LinearLayout.LayoutParams(-1, dp(54)); nameField.topMargin = dp(8); nameField.bottomMargin = dp(18); root.addView(name, nameField);
        TextView consent = text("By tapping NEXT, you agree to submit your name and mobile number for this survey.", 12, Color.rgb(75, 85, 99), false);
        LinearLayout.LayoutParams consentParams = new LinearLayout.LayoutParams(-1, -2); consentParams.bottomMargin = dp(18); root.addView(consent, consentParams);
        Button next = new Button(this); next.setText("NEXT"); next.setTextColor(Color.WHITE); next.setAllCaps(false); next.setTextSize(16); next.setTypeface(Typeface.DEFAULT, Typeface.BOLD); next.setBackground(bg(green, 14));
        root.addView(next, new LinearLayout.LayoutParams(-1, dp(54)));
        next.setOnClickListener(v -> {
            String mobileValue = mobile.getText().toString().trim();
            String nameValue = name.getText().toString().trim();
            if (!mobileValue.matches("[6-9][0-9]{9}")) { mobile.setError("Enter a valid 10-digit mobile number"); return; }
            if (nameValue.isEmpty() || nameValue.length() > 100) { name.setError("Enter your name"); return; }
            next.setEnabled(false); next.setText("Submitting...");
            submit(nameValue, mobileValue, next);
        });
        setContentView(root);
    }

    private void submit(String name, String mobile, Button button) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(SUPABASE_URL + "/rest/v1/survey_submissions");
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);
                connection.setRequestProperty("apikey", SUPABASE_KEY);
                connection.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Prefer", "return=minimal");
                JSONObject body = new JSONObject();
                body.put("name", name);
                body.put("mobile_number", mobile);
                byte[] bytes = body.toString().getBytes("UTF-8");
                try (OutputStream os = connection.getOutputStream()) { os.write(bytes); }
                int code = connection.getResponseCode();
                runOnUiThread(() -> {
                    if (code == 201 || code == 200 || code == 204) showComplete();
                    else {
                        button.setEnabled(true); button.setText("NEXT");
                        Toast.makeText(this, "Submission failed. Please try again.", Toast.LENGTH_LONG).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    button.setEnabled(true); button.setText("NEXT");
                    Toast.makeText(this, "Internet error. Please try again.", Toast.LENGTH_LONG).show();
                });
            } finally { if (connection != null) connection.disconnect(); }
        }).start();
    }

    private void showComplete() {
        LinearLayout root = page();
        TextView check = text("✓", 56, green, true); check.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable(); circle.setColor(Color.rgb(220, 252, 231)); circle.setShape(GradientDrawable.OVAL);
        check.setBackground(circle); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(104), dp(104)); cp.bottomMargin = dp(28); root.addView(check, cp);
        TextView congrats = text("Congratulations!", 28, Color.rgb(21, 128, 61), true); congrats.setGravity(Gravity.CENTER);
        root.addView(congrats, new LinearLayout.LayoutParams(-1, -2));
        TextView complete = text("Survey Complete", 22, Color.rgb(22, 101, 52), true); complete.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(12); root.addView(complete, p);
        TextView thanks = text("Thank you for completing the survey.", 15, Color.rgb(75, 85, 99), false); thanks.setGravity(Gravity.CENTER);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(18); root.addView(thanks, p);
        TextView brand = text("KUMAR 777", 16, Color.rgb(22, 101, 52), true); brand.setGravity(Gravity.CENTER); brand.setBackground(bg(Color.rgb(220, 252, 231), 14));
        p = new LinearLayout.LayoutParams(-1, dp(58)); p.topMargin = dp(42); root.addView(brand, p);
        setContentView(root);
    }
}
package com.kumar777.app;

import android.app.Activity;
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

public class MainActivity extends Activity {
    private final int green = Color.rgb(22, 163, 74);
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(240, 253, 244));
        getWindow().setNavigationBarColor(Color.rgb(240, 253, 244));
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        showForm();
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
        LinearLayout.LayoutParams nameField = new LinearLayout.LayoutParams(-1, dp(54)); nameField.topMargin = dp(8); nameField.bottomMargin = dp(28); root.addView(name, nameField);
        Button next = new Button(this); next.setText("NEXT"); next.setTextColor(Color.WHITE); next.setAllCaps(false); next.setTextSize(16); next.setTypeface(Typeface.DEFAULT, Typeface.BOLD); next.setBackground(bg(green, 14));
        root.addView(next, new LinearLayout.LayoutParams(-1, dp(54)));
        next.setOnClickListener(v -> showComplete());
        setContentView(root);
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

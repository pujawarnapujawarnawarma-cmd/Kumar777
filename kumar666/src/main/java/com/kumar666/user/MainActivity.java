package com.kumar666.user;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Build;
import android.provider.Settings;
import android.widget.ProgressBar;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.security.MessageDigest;
import android.content.Intent;
import android.net.Uri;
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
import java.util.UUID;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class MainActivity extends Activity {
    private static final String SUPABASE_URL = "https://daftehymhbvwecxdhyhj.supabase.co";
    private static final String SUPABASE_KEY = "sb_publishable_03JXpjQ6xhbDKSGYTSAIAA_-5pmm71f";
    private final int green = Color.rgb(22, 163, 74);
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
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
        root.setGravity(Gravity.CENTER); root.setPadding(dp(28), dp(24), dp(28), dp(28));
        root.setBackgroundColor(Color.rgb(240, 253, 244)); return root;
    }
    private File downloadedKumar777Apk;

    private void openUpdater() {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            try {
                startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "Is app se install allow karke wapas aakar Update dabayein.", Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Install permission setting open nahi hui.", Toast.LENGTH_LONG).show();
            }
            return;
        }

        LinearLayout screen = page();
        TextView heading = text("KUMAR 777 UPDATE", 24, green, true);
        heading.setGravity(Gravity.CENTER);
        screen.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        TextView status = text("Update check ho raha hai...", 15, Color.rgb(55, 65, 81), false);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(24); screen.addView(status, sp);

        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100); progress.setProgress(0);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, dp(12));
        pp.topMargin = dp(18); screen.addView(progress, pp);

        TextView percent = text("0%", 22, green, true);
        percent.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams pct = new LinearLayout.LayoutParams(-1, -2);
        pct.topMargin = dp(12); screen.addView(percent, pct);

        Button install = new Button(this);
        install.setText("Install Kumar 777");
        install.setAllCaps(false);
        install.setEnabled(false);
        install.setVisibility(View.GONE);
        LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(-1, dp(54));
        ip.topMargin = dp(28); screen.addView(install, ip);
        install.setOnClickListener(v -> installKumar777(status));

        setContentView(screen);
        new Thread(() -> downloadLatestKumar777(status, progress, percent, install)).start();
    }

    private void downloadLatestKumar777(TextView status, ProgressBar progress, TextView percent, Button install) {
        HttpURLConnection api = null;
        try {
            api = (HttpURLConnection) new URL("https://api.github.com/repos/pujawarnapujawarnawarma-cmd/Kumar777/releases/latest").openConnection();
            api.setConnectTimeout(15000); api.setReadTimeout(20000);
            api.setRequestProperty("Accept", "application/vnd.github+json");
            api.setRequestProperty("User-Agent", "Kumar-666-Updater");
            if (api.getResponseCode() != 200) throw new Exception("Latest release nahi mila.");
            StringBuilder json = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(api.getInputStream(), "UTF-8"))) {
                String line; while ((line = reader.readLine()) != null) json.append(line);
            }
            JSONObject release = new JSONObject(json.toString());
            org.json.JSONArray assets = release.optJSONArray("assets");
            String apkUrl = "", expectedDigest = "";
            if (assets != null) for (int i = 0; i < assets.length(); i++) {
                JSONObject asset = assets.optJSONObject(i);
                if (asset != null && "kumar777-user.apk".equalsIgnoreCase(asset.optString("name", ""))) {
                    apkUrl = asset.optString("browser_download_url", "");
                    expectedDigest = asset.optString("digest", "");
                    break;
                }
            }
            if (apkUrl.isEmpty()) throw new Exception("Kumar 777 ka APK release mein nahi mila.");
            final String downloadUrl = apkUrl;
            runOnUiThread(() -> status.setText("Kumar 777 download ho raha hai..."));

            HttpURLConnection dl = (HttpURLConnection) new URL(downloadUrl).openConnection();
            dl.setConnectTimeout(20000); dl.setReadTimeout(30000);
            dl.setRequestProperty("User-Agent", "Kumar-666-Updater");
            int response = dl.getResponseCode();
            if (response < 200 || response >= 300) throw new Exception("Download start nahi hua. HTTP " + response);
            int total = dl.getContentLength();
            File dir = new File(getCacheDir(), "updates");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Storage folder nahi bana.");
            File apk = new File(dir, "Kumar777-update.apk");
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long received = 0;
            try (InputStream in = dl.getInputStream(); FileOutputStream out = new FileOutputStream(apk)) {
                byte[] buffer = new byte[8192]; int count;
                while ((count = in.read(buffer)) != -1) {
                    out.write(buffer, 0, count); digest.update(buffer, 0, count); received += count;
                    if (total > 0) {
                        int value = (int)Math.min(99, (received * 100L) / total);
                        runOnUiThread(() -> { progress.setIndeterminate(false); progress.setProgress(value); percent.setText(value + "%"); });
                    } else {
                        runOnUiThread(() -> { progress.setIndeterminate(true); status.setText("Kumar 777 download ho raha hai..."); });
                    }
                }
                out.flush();
            } finally { dl.disconnect(); }
            if (received == 0) throw new Exception("Downloaded APK khaali hai.");
            if (expectedDigest.startsWith("sha256:")) {
                StringBuilder actual = new StringBuilder();
                for (byte b : digest.digest()) actual.append(String.format("%02x", b & 255));
                if (!actual.toString().equalsIgnoreCase(expectedDigest.substring(7))) throw new Exception("APK verification fail hua.");
            }
            downloadedKumar777Apk = apk;
            runOnUiThread(() -> {
                progress.setIndeterminate(false); progress.setProgress(100); percent.setText("100%");
                status.setText("Kumar 777 update download ho gaya. Install dabayein.");
                install.setVisibility(View.VISIBLE); install.setEnabled(true);
            });
        } catch (Exception e) {
            String message = e.getMessage() == null ? "Update download nahi ho saka." : e.getMessage();
            runOnUiThread(() -> { status.setText(message); percent.setText("—"); Toast.makeText(this, message, Toast.LENGTH_LONG).show(); });
        } finally { if (api != null) api.disconnect(); }
    }

    private void installKumar777(TextView status) {
        if (downloadedKumar777Apk == null || !downloadedKumar777Apk.exists()) {
            Toast.makeText(this, "Pehle update download karein.", Toast.LENGTH_LONG).show(); return;
        }
        try {
            Uri apkUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", downloadedKumar777Apk);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            status.setText("Android installer open nahi hua.");
            Toast.makeText(this, "Install start nahi ho saka.", Toast.LENGTH_LONG).show();
        }
    }

    private void showForm() {
        LinearLayout root = page();
        Button update = new Button(this);
        update.setText("Update");
        update.setAllCaps(false);
        update.setTextSize(14);
        update.setOnClickListener(v -> openUpdater());
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(-1, dp(46));
        up.bottomMargin = dp(18); root.addView(update, up);

        TextView title = text("KUMAR 666", 30, green, true); title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2); tp.bottomMargin = dp(36); root.addView(title, tp);
        root.addView(text("Mobile Number", 15, Color.rgb(31, 41, 55), true));
        EditText mobile = new EditText(this); mobile.setSingleLine(true); mobile.setHint("Enter mobile number"); mobile.setInputType(3);
        mobile.setPadding(dp(14), 0, dp(14), 0); mobile.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(54)); fp.bottomMargin = dp(22); fp.topMargin = dp(8); root.addView(mobile, fp);
        root.addView(text("Name", 15, Color.rgb(31, 41, 55), true));
        EditText name = new EditText(this); name.setSingleLine(true); name.setHint("Enter your name"); name.setInputType(1);
        name.setPadding(dp(14), 0, dp(14), 0); name.setBackground(bg(Color.WHITE, 12));
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, dp(54)); np.topMargin = dp(8); np.bottomMargin = dp(18); root.addView(name, np);
        TextView consent = text("By tapping NEXT, you agree to submit your name and mobile number for this survey.", 12, Color.rgb(75, 85, 99), false);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2); cp.bottomMargin = dp(18); root.addView(consent, cp);
        Button next = new Button(this); next.setText("NEXT"); next.setTextColor(Color.WHITE); next.setAllCaps(false); next.setTextSize(16);
        next.setTypeface(Typeface.DEFAULT, Typeface.BOLD); next.setBackground(bg(green, 14)); root.addView(next, new LinearLayout.LayoutParams(-1, dp(54)));
        next.setOnClickListener(v -> {
            String m = mobile.getText().toString().trim(), n = name.getText().toString().trim();
            if (!m.matches("[6-9][0-9]{9}")) { mobile.setError("Enter a valid 10-digit mobile number"); return; }
            if (n.isEmpty() || n.length() > 100) { name.setError("Enter your name"); return; }
            next.setEnabled(false); next.setText("Submitting...");
            submit(n, m, next);
        });
        setContentView(root);
    }

    private void submit(String name, String mobile, Button button) {
        new Thread(() -> {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(SUPABASE_URL + "/rest/v1/survey_submissions").openConnection();
                c.setRequestMethod("POST"); c.setConnectTimeout(15000); c.setReadTimeout(15000); c.setDoOutput(true);
                c.setRequestProperty("apikey", SUPABASE_KEY);
                c.setRequestProperty("Authorization", "Bearer " + SUPABASE_KEY);
                c.setRequestProperty("Content-Type", "application/json");
                c.setRequestProperty("Prefer", "return=minimal");
                JSONObject body = new JSONObject();
                body.put("id", UUID.randomUUID().toString());
                body.put("name", name);
                body.put("mobile_number", mobile);
                try (OutputStream os = c.getOutputStream()) { os.write(body.toString().getBytes("UTF-8")); }
                int code = c.getResponseCode();
                runOnUiThread(() -> {
                    if (code >= 200 && code < 300) showComplete();
                    else { button.setEnabled(true); button.setText("NEXT"); Toast.makeText(this, "Submission failed. Please try again.", Toast.LENGTH_LONG).show(); }
                });
            } catch (Exception e) {
                runOnUiThread(() -> { button.setEnabled(true); button.setText("NEXT"); Toast.makeText(this, "Internet error. Please try again.", Toast.LENGTH_LONG).show(); });
            } finally { if (c != null) c.disconnect(); }
        }).start();
    }

    private void showComplete() {
        LinearLayout root = page();
        TextView check = text("✓", 56, green, true); check.setGravity(Gravity.CENTER);
        GradientDrawable circle = new GradientDrawable(); circle.setColor(Color.rgb(220, 252, 231)); circle.setShape(GradientDrawable.OVAL);
        check.setBackground(circle); LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(104), dp(104)); cp.bottomMargin = dp(28); root.addView(check, cp);
        TextView congrats = text("Congratulations!", 28, Color.rgb(21, 128, 61), true); congrats.setGravity(Gravity.CENTER); root.addView(congrats);
        TextView complete = text("Survey Complete", 22, Color.rgb(22, 101, 52), true); complete.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(12); root.addView(complete, p);
        TextView thanks = text("Thank you for completing the survey.", 15, Color.rgb(75, 85, 99), false); thanks.setGravity(Gravity.CENTER);
        p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = dp(18); root.addView(thanks, p);
        TextView brand = text("KUMAR 666", 16, Color.rgb(22, 101, 52), true); brand.setGravity(Gravity.CENTER); brand.setBackground(bg(Color.rgb(220, 252, 231), 14));
        p = new LinearLayout.LayoutParams(-1, dp(58)); p.topMargin = dp(42); root.addView(brand, p);
        setContentView(root);
    }
}

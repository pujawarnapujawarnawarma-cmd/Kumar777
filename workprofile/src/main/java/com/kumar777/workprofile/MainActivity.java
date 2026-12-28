package com.kumar777.workprofile;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQUEST_PROFILE = 4101;
    private DevicePolicyManager dpm;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        dpm = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
        showScreen();
    }

    private void showScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 32, 28, 32);
        root.setBackgroundColor(Color.rgb(245, 250, 247));

        TextView title = new TextView(this);
        title.setText("KUMAR DUAL SPACE");
        title.setTextColor(Color.rgb(14, 120, 78));
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText("Create a separate Android Work Profile. Apps installed in the briefcase profile keep separate app data and accounts from your personal profile.");
        info.setTextColor(Color.DKGRAY);
        info.setTextSize(16);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 24, 0, 28);
        root.addView(info);

        Button setup = new Button(this);
        setup.setText("Set up separate profile");
        setup.setAllCaps(false);
        root.addView(setup, new LinearLayout.LayoutParams(-1, -2));
        setup.setOnClickListener(v -> startProfileSetup());

        TextView note = new TextView(this);
        note.setText("Android will show its official setup and consent screens. After setup, open the Play Store with the briefcase badge and install WhatsApp there. This app does not copy or modify WhatsApp and cannot bypass WhatsApp account security.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(13);
        note.setPadding(0, 24, 0, 0);
        root.addView(note);
        setContentView(root);
    }

    private void startProfileSetup() {
        if (!getPackageManager().hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)) {
            Toast.makeText(this, "This phone does not support Android Work Profiles.", Toast.LENGTH_LONG).show();
            return;
        }
        if (dpm != null && !dpm.isProvisioningAllowed(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE)) {
            Toast.makeText(this, "Work Profile setup is currently not allowed. Check Settings or remove an existing work profile.", Toast.LENGTH_LONG).show();
            return;
        }
        ComponentName admin = new ComponentName(this, KumarAdminReceiver.class);
        Intent intent = new Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE);
        intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME, admin);
        intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_SKIP_ENCRYPTION, false);
        if (intent.resolveActivity(getPackageManager()) == null) {
            Toast.makeText(this, "Android Work Profile setup is unavailable on this phone.", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            startActivityForResult(intent, REQUEST_PROFILE);
        } catch (Exception e) {
            Toast.makeText(this, "Could not start Work Profile setup: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PROFILE) {
            if (resultCode == RESULT_OK) {
                Toast.makeText(this, "Profile setup completed. Look for apps with a briefcase badge.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Work Profile setup was cancelled or not completed.", Toast.LENGTH_LONG).show();
            }
        }
    }
}

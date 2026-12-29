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
        showHome();
    }

    private LinearLayout page() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 32, 28, 32);
        root.setBackgroundColor(Color.rgb(245, 250, 247));
        return root;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextColor(color);
        view.setTextSize(size);
        view.setGravity(Gravity.CENTER);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        return b;
    }

    private void showHome() {
        LinearLayout root = page();
        root.addView(text("KUMAR DUAL SPACE", 25, Color.rgb(14, 120, 78), true));
        TextView info = text("Create a separate Android Work Profile. Apps installed with the briefcase badge keep their app data separate from your personal profile.", 16, Color.DKGRAY, false);
        info.setPadding(0, 24, 0, 24);
        root.addView(info);
        Button setup = button("Set up separate profile");
        root.addView(setup, new LinearLayout.LayoutParams(-1, -2));
        setup.setOnClickListener(v -> startProfileSetup());
        Button guide = button("WhatsApp linked-device steps");
        root.addView(guide, new LinearLayout.LayoutParams(-1, -2));
        guide.setOnClickListener(v -> showLinkedDeviceGuide());
        TextView note = text("Android controls profile creation. This helper does not copy WhatsApp data or bypass account security.", 13, Color.GRAY, false);
        note.setPadding(0, 22, 0, 0);
        root.addView(note);
        setContentView(root);
    }

    private void showLinkedDeviceGuide() {
        LinearLayout root = page();
        root.addView(text("LINK WHATSAPP AS A COMPANION", 21, Color.rgb(14, 120, 78), true));
        TextView steps = text(
            "1. Create the Work Profile using the button on the previous screen.\n\n" +
            "2. Open the Play Store with the briefcase badge and install the official WhatsApp app.\n\n" +
            "3. Open WhatsApp in the Work Profile. On its welcome screen, open the menu and choose “Link as companion device” to show the QR code.\n\n" +
            "4. On your main phone WhatsApp, open Settings → Linked devices → Link a device, then scan that QR code.\n\n" +
            "Important: this links the SAME WhatsApp account as a companion. It does not create a second independent account or move/copy private session data.",
            15, Color.DKGRAY, false);
        steps.setGravity(Gravity.START);
        steps.setPadding(0, 22, 0, 22);
        root.addView(steps);
        Button back = button("Back");
        root.addView(back, new LinearLayout.LayoutParams(-1, -2));
        back.setOnClickListener(v -> showHome());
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
                Toast.makeText(this, "Profile setup completed. Install WhatsApp from the briefcase Play Store.", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Work Profile setup was cancelled or not completed.", Toast.LENGTH_LONG).show();
            }
        }
    }
}

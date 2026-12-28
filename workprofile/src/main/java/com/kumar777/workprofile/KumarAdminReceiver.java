package com.kumar777.workprofile;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class KumarAdminReceiver extends DeviceAdminReceiver {
    @Override
    public void onProfileProvisioningComplete(Context context, Intent intent) {
        super.onProfileProvisioningComplete(context, intent);
        DevicePolicyManager dpm =
                (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if (dpm != null) {
            dpm.setProfileName(getWho(context), "Kumar Dual Space");
            dpm.setProfileEnabled(getWho(context));
        }
        Toast.makeText(context, "Work Profile is ready. Install apps from the briefcase Play Store.",
                Toast.LENGTH_LONG).show();
    }
}

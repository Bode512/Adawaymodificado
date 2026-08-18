package org.adaway.helper;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

import org.adaway.R;
import org.adaway.broadcast.AdAwayDeviceAdminReceiver;

/**
 * Helper class to manage device administrator functionality.
 *
 * @author Bruce BUJON (bruce.bujon(at)gmail(dot)com)
 */
public class DeviceAdminHelper {
    private static final ComponentName DEVICE_ADMIN_COMPONENT = new ComponentName(
            "org.adaway",
            "org.adaway.broadcast.AdAwayDeviceAdminReceiver"
    );

    /**
     * Check if device admin is enabled.
     *
     * @param context The application context.
     * @return {@code true} if device admin is enabled, {@code false} otherwise.
     */
    public static boolean isDeviceAdminEnabled(Context context) {
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        return dpm != null && dpm.isAdminActive(DEVICE_ADMIN_COMPONENT);
    }

    /**
     * Show device admin activation dialog.
     *
     * @param context The application context.
     */
    public static void showDeviceAdminDialog(Context context) {
        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, DEVICE_ADMIN_COMPONENT);
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, context.getString(R.string.device_admin_description));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    /**
     * Disable device admin.
     *
     * @param context The application context.
     */
    public static void disableDeviceAdmin(Context context) {
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        if (dpm != null && dpm.isAdminActive(DEVICE_ADMIN_COMPONENT)) {
            dpm.removeActiveAdmin(DEVICE_ADMIN_COMPONENT);
        }
    }
}

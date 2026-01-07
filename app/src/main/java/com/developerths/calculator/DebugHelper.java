package com.developerths.calculator;

import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.util.Log;
import java.util.HashSet;
import java.util.Set;

/**
 * Temporary helper class for debugging App Lock issues
 * Add this to your project temporarily to debug
 */
public class DebugHelper {

    private static final String TAG = "AppLockDebug";
    private static final String PREFS_NAME = "VaultPrefs";

    public static void printDebugInfo(Context context) {
        Log.d(TAG, "╔════════════════════════════════════════╗");
        Log.d(TAG, "║        APP LOCK DEBUG INFO            ║");
        Log.d(TAG, "╚════════════════════════════════════════╝");

        // 1. Check SharedPreferences
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        String pin = prefs.getString("pinHash", null);
        Log.d(TAG, "");
        Log.d(TAG, "1. PIN Status:");
        Log.d(TAG, "   PIN exists: " + (pin != null && !pin.isEmpty()));
        Log.d(TAG, "   PIN value: " + (pin != null ? pin : "NULL"));

        Set<String> lockedApps = prefs.getStringSet("locked_apps", new HashSet<>());
        Log.d(TAG, "");
        Log.d(TAG, "2. Locked Apps:");
        Log.d(TAG, "   Total count: " + (lockedApps != null ? lockedApps.size() : 0));
        if (lockedApps != null && !lockedApps.isEmpty()) {
            for (String pkg : lockedApps) {
                Log.d(TAG, "   • " + pkg);
            }
        } else {
            Log.d(TAG, "   (No apps locked)");
        }

        Set<String> sessionApps = prefs.getStringSet("unlocked_apps_session", new HashSet<>());
        Log.d(TAG, "");
        Log.d(TAG, "3. Unlocked Session:");
        Log.d(TAG, "   Count: " + (sessionApps != null ? sessionApps.size() : 0));
        if (sessionApps != null && !sessionApps.isEmpty()) {
            for (String pkg : sessionApps) {
                Log.d(TAG, "   • " + pkg);
            }
        }

        // 2. Check Accessibility Service
        boolean isAccessibilityEnabled = isAccessibilityServiceEnabled(context);
        Log.d(TAG, "");
        Log.d(TAG, "4. Accessibility Service:");
        Log.d(TAG, "   Enabled: " + isAccessibilityEnabled);
        if (!isAccessibilityEnabled) {
            Log.d(TAG, "   ⚠️  SERVICE NOT ENABLED - Lock won't work!");
        }

        Log.d(TAG, "");
        Log.d(TAG, "╚════════════════════════════════════════╝");
    }

    private static boolean isAccessibilityServiceEnabled(Context context) {
        int accessibilityEnabled = 0;
        final String service = context.getPackageName() + "/" +
                "com.developerths.calculator.services.AppLockService";

        try {
            accessibilityEnabled = Settings.Secure.getInt(
                    context.getContentResolver(),
                    Settings.Secure.ACCESSIBILITY_ENABLED
            );
        } catch (Settings.SettingNotFoundException e) {
            return false;
        }

        if (accessibilityEnabled == 1) {
            String settingValue = Settings.Secure.getString(
                    context.getContentResolver(),
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            );
            if (settingValue != null) {
                return settingValue.contains(service);
            }
        }
        return false;
    }

    /**
     * Call this method to manually test if a package is locked
     */
    public static boolean isAppLocked(Context context, String packageName) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> lockedApps = prefs.getStringSet("locked_apps", new HashSet<>());
        boolean isLocked = lockedApps != null && lockedApps.contains(packageName);

        Log.d(TAG, "Manual check - Is " + packageName + " locked? " + isLocked);
        return isLocked;
    }

    /**
     * Manually lock an app for testing
     */
    public static void lockAppManually(Context context, String packageName, String appName) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Set<String> lockedApps = new HashSet<>(prefs.getStringSet("locked_apps", new HashSet<>()));
        lockedApps.add(packageName);
        boolean success = prefs.edit().putStringSet("locked_apps", lockedApps).commit();

        Log.d(TAG, "Manually locked " + appName + " (" + packageName + ")");
        Log.d(TAG, "Success: " + success);
        Log.d(TAG, "Total locked apps: " + lockedApps.size());
    }
}
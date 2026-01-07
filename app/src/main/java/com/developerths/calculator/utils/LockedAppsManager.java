// LockedAppsManager.java
package com.developerths.calculator.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

public class LockedAppsManager {

    private static final String PREFS_NAME = "app_lock_prefs";
    private static final String KEY_LOCKED_APPS = "locked_apps";

    private final SharedPreferences prefs;

    public LockedAppsManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Add an app to the locked list
     */
    public void lockApp(String packageName) {
        Set<String> lockedApps = new HashSet<>(getLockedApps());
        lockedApps.add(packageName);
        saveLockedApps(lockedApps);
    }

    /**
     * Remove an app from the locked list
     */
    public void unlockApp(String packageName) {
        Set<String> lockedApps = new HashSet<>(getLockedApps());
        lockedApps.remove(packageName);
        saveLockedApps(lockedApps);
    }

    /**
     * Toggle lock status of an app
     */
    public void toggleAppLock(String packageName) {
        if (isAppLocked(packageName)) {
            unlockApp(packageName);
        } else {
            lockApp(packageName);
        }
    }

    /**
     * Check if an app is locked
     */
    public boolean isAppLocked(String packageName) {
        return getLockedApps().contains(packageName);
    }

    /**
     * Get all locked apps
     */
    public Set<String> getLockedApps() {
        Set<String> lockedApps = prefs.getStringSet(KEY_LOCKED_APPS, null);
        return lockedApps != null ? new HashSet<>(lockedApps) : new HashSet<>();
    }

    /**
     * Save locked apps to preferences
     */
    private void saveLockedApps(Set<String> apps) {
        prefs.edit()
                .putStringSet(KEY_LOCKED_APPS, apps)
                .apply();
    }

    /**
     * Clear all locked apps
     */
    public void clearAll() {
        prefs.edit()
                .remove(KEY_LOCKED_APPS)
                .apply();
    }

    /**
     * Get count of locked apps
     */
    public int getLockedAppsCount() {
        return getLockedApps().size();
    }

    /**
     * Lock multiple apps at once
     */
    public void lockApps(Set<String> packageNames) {
        Set<String> lockedApps = new HashSet<>(getLockedApps());
        lockedApps.addAll(packageNames);
        saveLockedApps(lockedApps);
    }

    /**
     * Unlock multiple apps at once
     */
    public void unlockApps(Set<String> packageNames) {
        Set<String> lockedApps = new HashSet<>(getLockedApps());
        lockedApps.removeAll(packageNames);
        saveLockedApps(lockedApps);
    }
}
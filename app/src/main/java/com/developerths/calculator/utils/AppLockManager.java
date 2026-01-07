package com.developerths.calculator.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Improved AppLockManager with better state management
 */
public class AppLockManager {
    private static final String TAG = "AppLockManager";
    private static final String PREFS_NAME = "app_lock_prefs";
    private static final String KEY_MASTER_PIN = "master_pin";
    private static final String KEY_LOCKED_APPS = "locked_apps";
    private static final String KEY_SESSION_TIMEOUT = "session_timeout";
    private static final long DEFAULT_SESSION_TIMEOUT = 6000; // 30 seconds
    private static final long SESSION_DISABLED = -1; // Special value to disable session

    private static volatile AppLockManager instance;
    private final SharedPreferences prefs;
    private final ConcurrentHashMap<String, Long> unlockedApps; // packageName -> unlock timestamp

    // Critical: Track if lock screen is currently being shown
    public final AtomicBoolean isLockScreenShown = new AtomicBoolean(false);

    // Track which app is currently being locked
    private volatile String currentlyLockedPackage = null;

    private AppLockManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        unlockedApps = new ConcurrentHashMap<>();
    }

    public static AppLockManager getInstance(Context context) {
        if (instance == null) {
            synchronized (AppLockManager.class) {
                if (instance == null) {
                    instance = new AppLockManager(context);
                }
            }
        }
        return instance;
    }

    // ============ PIN Management ============

    public boolean setMasterPin(String pin) {
        if (pin == null || pin.length() != 4) {
            Log.e(TAG, "Invalid PIN length");
            return false;
        }

        boolean success = prefs.edit().putString(KEY_MASTER_PIN, pin).commit();
        Log.d(TAG, "Set master PIN: " + (success ? "SUCCESS" : "FAILED"));
        return success;
    }

    public String getMasterPin() {
        String pin = prefs.getString(KEY_MASTER_PIN, null);
        Log.d(TAG, "Get master PIN: " + (pin != null ? "EXISTS" : "NULL"));
        return pin;
    }

    public boolean hasMasterPin() {
        return getMasterPin() != null;
    }

    public boolean verifyPin(String enteredPin) {
        String masterPin = getMasterPin();
        if (masterPin == null) {
            Log.e(TAG, "No master PIN set!");
            return false;
        }

        boolean isCorrect = masterPin.equals(enteredPin);
        Log.d(TAG, "PIN verification: " + (isCorrect ? "✓ CORRECT" : "✗ INCORRECT"));
        return isCorrect;
    }

    // ============ Locked Apps Management ============

    public boolean lockApp(String packageName) {
        Set<String> lockedApps = getLockedApps();
        lockedApps.add(packageName);
        boolean success = prefs.edit().putStringSet(KEY_LOCKED_APPS, lockedApps).commit();

        if (success) {
            // Remove from unlocked session
            unlockedApps.remove(packageName);
            Log.d(TAG, "Locked app: " + packageName);
        }

        return success;
    }

    public boolean unlockApp(String packageName) {
        Set<String> lockedApps = getLockedApps();
        lockedApps.remove(packageName);
        boolean success = prefs.edit().putStringSet(KEY_LOCKED_APPS, lockedApps).commit();

        if (success) {
            // Remove from unlocked session
            unlockedApps.remove(packageName);
            Log.d(TAG, "Unlocked app (removed from locked list): " + packageName);
        }

        return success;
    }

    public Set<String> getLockedApps() {
        Set<String> apps = prefs.getStringSet(KEY_LOCKED_APPS, new HashSet<>());
        // Create a new HashSet to avoid modifying the original
        return new HashSet<>(apps);
    }

    public boolean isAppLocked(String packageName) {
        return getLockedApps().contains(packageName);
    }

    // ============ Session Management ============

    public void unlockAppInSession(String packageName) {
        long sessionTimeout = getSessionTimeout();
        unlockedApps.put(packageName, System.currentTimeMillis());

        if (sessionTimeout == SESSION_DISABLED) {
            Log.d(TAG, "App unlocked in session: " + packageName + " (session timeout DISABLED - will ask for PIN every time)");
        } else {
            Log.d(TAG, "App unlocked in session: " + packageName + " (expires in " + (sessionTimeout/1000) + "s)");
        }
    }

    public boolean isAppUnlockedInSession(String packageName) {
        long sessionTimeout = getSessionTimeout();

        // If session is disabled, always return false (always lock)
        if (sessionTimeout == SESSION_DISABLED) {
            Log.d(TAG, "Session timeout disabled - always requiring PIN");
            return false;
        }

        Long unlockTime = unlockedApps.get(packageName);
        if (unlockTime == null) {
            Log.d(TAG, "App not in unlocked session: " + packageName);
            return false;
        }

        // Check if session has expired
        long elapsed = System.currentTimeMillis() - unlockTime;
        if (elapsed > sessionTimeout) {
            unlockedApps.remove(packageName);
            Log.d(TAG, "Session expired for: " + packageName + " (was unlocked " + (elapsed/1000) + "s ago)");
            return false;
        }

        long remainingSeconds = (sessionTimeout - elapsed) / 1000;
        Log.d(TAG, "App still unlocked in session: " + packageName + " (" + remainingSeconds + "s remaining)");
        return true;
    }

    public void clearSession() {
        unlockedApps.clear();
        Log.d(TAG, "All sessions cleared");
    }

    public void clearSessionForApp(String packageName) {
        unlockedApps.remove(packageName);
        Log.d(TAG, "Session cleared for: " + packageName);
    }

    // ============ Session Timeout Settings ============

    /**
     * Set session timeout in milliseconds
     * @param timeoutMs Timeout in milliseconds, or SESSION_DISABLED (-1) to always require PIN
     */
    public void setSessionTimeout(long timeoutMs) {
        timeoutMs=-1;
        prefs.edit().putLong(KEY_SESSION_TIMEOUT, timeoutMs).apply();
        Log.d(TAG, "Session timeout set to: " + (timeoutMs == SESSION_DISABLED ? "DISABLED (always require PIN)" : (timeoutMs/1000) + " seconds"));
    }

    /**
     * Get current session timeout
     * @return Timeout in milliseconds, or SESSION_DISABLED if disabled
     */
    public long getSessionTimeout() {
        return prefs.getLong(KEY_SESSION_TIMEOUT, DEFAULT_SESSION_TIMEOUT);
    }

    /**
     * Disable session timeout - always require PIN
     */
    public void disableSessionTimeout() {
        setSessionTimeout(SESSION_DISABLED);
    }

    /**
     * Enable session timeout with default duration (30 seconds)
     */
    public void enableSessionTimeout() {
        setSessionTimeout(DEFAULT_SESSION_TIMEOUT);
    }

    /**
     * Check if session timeout is disabled
     */
    public boolean isSessionTimeoutDisabled() {
        return getSessionTimeout() == SESSION_DISABLED;
    }

    // ============ Lock Screen State Management ============

    public void setLockScreenShown(boolean shown) {
        isLockScreenShown.set(shown);
        Log.d(TAG, "Lock screen shown: " + shown);
    }

    public boolean isLockScreenCurrentlyShown() {
        return isLockScreenShown.get();
    }

    public void setCurrentlyLockedPackage(String packageName) {
        currentlyLockedPackage = packageName;
        Log.d(TAG, "Currently locked package: " + packageName);
    }

    public String getCurrentlyLockedPackage() {
        return currentlyLockedPackage;
    }

    public void clearCurrentlyLockedPackage() {
        currentlyLockedPackage = null;
        Log.d(TAG, "Cleared currently locked package");
    }

    // ============ Main Logic ============

    public boolean shouldShowLockScreen(String packageName) {
        // Don't show if lock screen is already shown
        if (isLockScreenShown.get()) {
            Log.d(TAG, "Lock screen already shown - skipping");
            return false;
        }

        // Check if app is in locked list
        if (!isAppLocked(packageName)) {
            Log.d(TAG, "App not in locked list: " + packageName);
            return false;
        }

        // Check if app is unlocked in current session
        if (isAppUnlockedInSession(packageName)) {
            Log.d(TAG, "App unlocked in session: " + packageName);
            return false;
        }

        Log.d(TAG, "Should show lock screen: YES for " + packageName);
        return true;
    }

    // ============ Debug ============

    public void printDebugInfo() {
        Log.d(TAG, "═══════════════ DEBUG INFO ═══════════════");
        Log.d(TAG, "Master PIN exists: " + hasMasterPin());
        if (hasMasterPin()) {
            Log.d(TAG, "Master PIN value: '" + getMasterPin() + "'");
        }
        Log.d(TAG, "Locked apps count: " + getLockedApps().size());
        Log.d(TAG, "Locked apps: " + getLockedApps());
        Log.d(TAG, "Lock screen shown: " + isLockScreenShown.get());
        Log.d(TAG, "Currently locked package: " + currentlyLockedPackage);

        long sessionTimeout = getSessionTimeout();
        if (sessionTimeout == SESSION_DISABLED) {
            Log.d(TAG, "Session timeout: DISABLED (always require PIN)");
        } else {
            Log.d(TAG, "Session timeout: " + (sessionTimeout/1000) + " seconds");
        }

        Log.d(TAG, "Unlocked in session: " + unlockedApps.keySet());
        Log.d(TAG, "═══════════════════════════════════════════");
    }
}
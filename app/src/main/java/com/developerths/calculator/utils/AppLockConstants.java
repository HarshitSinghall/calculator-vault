package com.developerths.calculator.utils;

/**
 * Centralized constants for App Lock feature
 * Use these constants throughout the app to avoid mismatched SharedPreferences
 */
public class AppLockConstants {

    // SharedPreferences name
    public static final String PREFS_NAME = "VaultPrefs";

    // Keys
    public static final String KEY_MASTER_PIN = "pinHash";
    public static final String KEY_LOCKED_APPS = "locked_apps";
    public static final String KEY_UNLOCKED_APPS_SESSION = "unlocked_apps_session";

    // Private constructor to prevent instantiation
    private AppLockConstants() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}
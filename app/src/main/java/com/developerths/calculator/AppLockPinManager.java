package com.developerths.calculator;

import android.content.Context;
import android.content.SharedPreferences;
import java.security.MessageDigest;

public class AppLockPinManager {

    private static final String PREFS_NAME = "AppLockPinPrefs";
    private static final String KEY_PIN_HASH = "appLockPinHash";
    private static final String KEY_PIN_SET = "isAppLockPinSet";
    private static AppLockPinManager instance;
    private SharedPreferences sharedPreferences;

    private AppLockPinManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized AppLockPinManager getInstance(Context context) {
        if (instance == null) {
            instance = new AppLockPinManager(context.getApplicationContext());
        }
        return instance;
    }

    // Check if PIN is set
    public boolean isPinSet() {
        return sharedPreferences.getBoolean(KEY_PIN_SET, false);
    }

    // Save PIN
    public void savePin(String pin) {
        try {
            String pinHash = hashPin(pin);
            sharedPreferences.edit()
                    .putString(KEY_PIN_HASH, pinHash)
                    .putBoolean(KEY_PIN_SET, true)
                    .apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Verify PIN
    public boolean verifyPin(String pin) {
        try {
            String enteredHash = hashPin(pin);
            String storedHash = sharedPreferences.getString(KEY_PIN_HASH, "");
            return enteredHash.equals(storedHash);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Hash PIN using SHA-256
    private String hashPin(String pin) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(pin.getBytes("UTF-8"));
        return android.util.Base64.encodeToString(hash, android.util.Base64.DEFAULT);
    }

    // Clear PIN (for reset)
    public void clearPin() {
        sharedPreferences.edit()
                .remove(KEY_PIN_HASH)
                .putBoolean(KEY_PIN_SET, false)
                .apply();
    }
}
package com.developerths.calculator.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import java.util.Locale;

public class LocaleHelper {

    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_LANGUAGE = "selectedLanguage";
    private static final String DEFAULT_LANGUAGE = "en";

    /**
     * Set the app language
     */
    public static Context setLocale(Context context, String languageCode) {
        persist(context, languageCode);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResources(context, languageCode);
        }

        return updateResourcesLegacy(context, languageCode);
    }

    /**
     * Get saved language, or default
     */
    public static String getLanguage(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE);
    }

    /**
     * Save language preference
     */
    private static void persist(Context context, String languageCode) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply();
    }

    /**
     * Update resources for Android N and above
     */
    private static Context updateResources(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Configuration configuration = context.getResources().getConfiguration();
        configuration.setLocale(locale);
        configuration.setLayoutDirection(locale);

        return context.createConfigurationContext(configuration);
    }

    /**
     * Update resources for Android versions below N
     */
    private static Context updateResourcesLegacy(Context context, String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        configuration.locale = locale;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale);
        }

        resources.updateConfiguration(configuration, resources.getDisplayMetrics());

        return context;
    }

    /**
     * Apply saved language on app start
     */
    public static Context onAttach(Context context) {
        String languageCode = getLanguage(context);
        return setLocale(context, languageCode);
    }

    /**
     * Check if language is RTL (Right-to-Left)
     */
    public static boolean isRTL(String languageCode) {
        return languageCode.equals("ar") ||
                languageCode.equals("fa") ||
                languageCode.equals("he") ||
                languageCode.equals("ur");
    }
}
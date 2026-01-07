package com.developerths.calculator.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.developerths.calculator.R;

public class ThemeManager {

    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_THEME = "selectedTheme";
    private static final String DEFAULT_THEME = "theme_blue";

    // Theme IDs
    public static final String THEME_BLUE = "Blue";
    public static final String THEME_DARK = "Dark";
    public static final String THEME_PURPLE = "Purple";
    public static final String THEME_GREEN = "Green";
    public static final String THEME_ORANGE = "Orange";
    public static final String THEME_RED = "Red";
    public static final String THEME_PINK = "Pink";
    public static final String THEME_TEAL = "Teal";
    public static final String THEME_GOLD = "Gold";
    public static final String THEME_OCEAN = "Ocean";

    /**
     * Apply saved theme to activity
     */
    public static void applyTheme(Context context) {
        String themeId = getSavedTheme(context);
        int themeResId = getThemeResId(themeId);
        context.setTheme(themeResId);
    }

    /**
     * Get saved theme ID
     */
    public static String getSavedTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_THEME, DEFAULT_THEME);
    }

    /**
     * Save theme preference
     */
    public static void saveTheme(Context context, String themeId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_THEME, themeId).apply();
    }

    /**
     * Get theme resource ID from theme ID
     */
    public static int getThemeResId(String themeId) {
        switch (themeId) {
            case THEME_BLUE:
                return R.style.AppTheme_Blue;
            case THEME_DARK:
                return R.style.AppTheme_Dark;
            case THEME_PURPLE:
                return R.style.AppTheme_Purple;
            case THEME_GREEN:
                return R.style.AppTheme_Green;
            case THEME_ORANGE:
                return R.style.AppTheme_Orange;
            case THEME_RED:
                return R.style.AppTheme_Red;
            case THEME_PINK:
                return R.style.AppTheme_Pink;
            case THEME_TEAL:
                return R.style.AppTheme_Teal;
            case THEME_GOLD:
                return R.style.AppTheme_Gold;
            case THEME_OCEAN:
                return R.style.AppTheme_Ocean;
            default:
                return R.style.AppTheme_Blue;
        }
    }

    /**
     * Get primary color for theme
     */
    public static int getPrimaryColor(Context context, String themeId) {
        switch (themeId) {
            case THEME_BLUE:
                return context.getResources().getColor(R.color.theme_blue_primary);
            case THEME_DARK:
                return context.getResources().getColor(R.color.theme_dark_primary);
            case THEME_PURPLE:
                return context.getResources().getColor(R.color.theme_purple_primary);
            case THEME_GREEN:
                return context.getResources().getColor(R.color.theme_green_primary);
            case THEME_ORANGE:
                return context.getResources().getColor(R.color.theme_orange_primary);
            case THEME_RED:
                return context.getResources().getColor(R.color.theme_red_primary);
            case THEME_PINK:
                return context.getResources().getColor(R.color.theme_pink_primary);
            case THEME_TEAL:
                return context.getResources().getColor(R.color.theme_teal_primary);
            case THEME_GOLD:
                return context.getResources().getColor(R.color.theme_gold_primary);
            case THEME_OCEAN:
                return context.getResources().getColor(R.color.theme_ocean_primary);
            default:
                return context.getResources().getColor(R.color.theme_blue_primary);
        }
    }

    /**
     * Get accent color for theme
     */
    public static int getAccentColor(Context context, String themeId) {
        switch (themeId) {
            case THEME_BLUE:
                return context.getResources().getColor(R.color.theme_blue_accent);
            case THEME_DARK:
                return context.getResources().getColor(R.color.theme_dark_accent);
            case THEME_PURPLE:
                return context.getResources().getColor(R.color.theme_purple_accent);
            case THEME_GREEN:
                return context.getResources().getColor(R.color.theme_green_accent);
            case THEME_ORANGE:
                return context.getResources().getColor(R.color.theme_orange_accent);
            case THEME_RED:
                return context.getResources().getColor(R.color.theme_red_accent);
            case THEME_PINK:
                return context.getResources().getColor(R.color.theme_pink_accent);
            case THEME_TEAL:
                return context.getResources().getColor(R.color.theme_teal_accent);
            case THEME_GOLD:
                return context.getResources().getColor(R.color.theme_gold_accent);
            case THEME_OCEAN:
                return context.getResources().getColor(R.color.theme_ocean_accent);
            default:
                return context.getResources().getColor(R.color.theme_blue_accent);
        }
    }
}
package com.developerths.calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import com.developerths.calculator.utils.ThemeManager;
import android.util.Log;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2000; // 2 seconds
    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_FIRST_TIME = "isFirstTime";
    private static final String KEY_PIN_SET = "isPinSet";
    private SharedPreferences themePrefs;
    private static final String TAG = "harshit";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "SplashActivity: onCreate");
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(this);
        themePrefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        applyTheme();

        // Make full screen
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_splash);

        // Hide action bar if exists
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Delay and navigate to appropriate screen
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                navigateToNextScreen();
            }
        }, SPLASH_DURATION);
    }

    private void navigateToNextScreen() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isFirstTime = prefs.getBoolean(KEY_FIRST_TIME, true);
        boolean isPinSet = prefs.getBoolean(KEY_PIN_SET, false);
        String savedLanguage = prefs.getString("selectedLanguage", "");

        Intent intent;

        if (isFirstTime && savedLanguage.isEmpty()) {
            // First time user - go to language selection first
            intent = new Intent(SplashActivity.this, LanguageSelectionActivity.class);
            intent.putExtra("fromOnboarding", true);
        } else if (isFirstTime) {
            // Language selected, go to onboarding
            intent = new Intent(SplashActivity.this, OnboardingActivity.class);
        } else if (!isPinSet) {
            // PIN not set - go to PIN setup
            intent = new Intent(SplashActivity.this, SetupPinActivity.class);
        } else {
            // Existing user - go to calculator (login screen)
            intent = new Intent(SplashActivity.this, CalculatorActivity.class);
        }

        startActivity(intent);
        finish();

        // Add transition animation
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void applyTheme() {
        String currentTheme = themePrefs.getString("selected_theme", "Red");

        switch (currentTheme) {
            case "Blue":
                setTheme(R.style.AppTheme_Blue);
                break;
            case "Dark":
                setTheme(R.style.AppTheme_Dark);
                break;
            case "Purple":
                setTheme(R.style.AppTheme_Purple);
                break;
            case "Green":
                setTheme(R.style.AppTheme_Green);
                break;
            case "Orange":
                setTheme(R.style.AppTheme_Orange);
                break;
            case "Red":
                setTheme(R.style.AppTheme_Red);
                break;
            case "Pink":
                setTheme(R.style.AppTheme_Pink);
                break;
            case "Teal":
                setTheme(R.style.AppTheme_Teal);
                break;
            case "Gold":
                setTheme(R.style.AppTheme_Gold);
                break;
            case "Ocean":
                setTheme(R.style.AppTheme_Ocean);
                break;
            default:
                setTheme(R.style.AppTheme_Blue);
                break;
        }
    }

}
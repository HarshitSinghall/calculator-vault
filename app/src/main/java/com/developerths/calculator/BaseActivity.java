package com.developerths.calculator;

import android.content.Context;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.developerths.calculator.utils.LocaleHelper;
import com.developerths.calculator.utils.ThemeManager;

public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply theme before calling super.onCreate()
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        // Apply saved language
        LocaleHelper.onAttach(this);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase));
    }
}

/**
 * Usage: Make all your activities extend BaseActivity instead of AppCompatActivity
 *
 * Example:
 * public class MainActivity extends BaseActivity {
 *     // Your code
 * }
 *
 * public class SettingsActivity extends BaseActivity {
 *     // Your code
 * }
 */
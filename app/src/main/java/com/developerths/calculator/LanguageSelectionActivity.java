package com.developerths.calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.developerths.calculator.adapters.LanguageAdapter;
import com.developerths.calculator.models.Language;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.developerths.calculator.utils.ThemeManager;

public class LanguageSelectionActivity extends AppCompatActivity {

    private RecyclerView rvLanguages;
    private LanguageAdapter adapter;
    private List<Language> languageList;
    private TextInputEditText etSearchLanguage;
    private MaterialButton btnApply;
    private MaterialToolbar toolbar;

    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_LANGUAGE = "selectedLanguage";
    private Language selectedLanguage;
    private boolean isFromOnboarding = false;
    private SharedPreferences themePrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        themePrefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        applyTheme();
        setContentView(R.layout.activity_language_selection);



        // Check if coming from onboarding
        isFromOnboarding = getIntent().getBooleanExtra("fromOnboarding", false);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        rvLanguages = findViewById(R.id.rvLanguages);
        etSearchLanguage = findViewById(R.id.etSearchLanguage);
        btnApply = findViewById(R.id.btnApply);

        // Setup toolbar
        setSupportActionBar(toolbar);
        if (!isFromOnboarding) {
            toolbar.setNavigationOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish();
                }
            });
        } else {
            toolbar.setNavigationIcon(null);
        }

        // Initialize language list
        initializeLanguages();

        // Setup RecyclerView
        setupRecyclerView();

        // Setup search
        setupSearch();

        // Apply button
        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyLanguage();
            }
        });

        // Select current language
        selectCurrentLanguage();
    }

    private void initializeLanguages() {
        languageList = new ArrayList<>();

        languageList.add(new Language("en", "English", "English", "🇺🇸"));
        languageList.add(new Language("hi", "Hindi", "हिन्दी", "🇮🇳"));
        languageList.add(new Language("es", "Spanish", "Español", "🇪🇸"));
        languageList.add(new Language("fr", "French", "Français", "🇫🇷"));
        languageList.add(new Language("de", "German", "Deutsch", "🇩🇪"));
        languageList.add(new Language("pt", "Portuguese", "Português", "🇵🇹"));
        languageList.add(new Language("ru", "Russian", "Русский", "🇷🇺"));
        languageList.add(new Language("zh", "Chinese", "中文", "🇨🇳"));
        languageList.add(new Language("ja", "Japanese", "日本語", "🇯🇵"));
        languageList.add(new Language("ko", "Korean", "한국어", "🇰🇷"));
        languageList.add(new Language("ar", "Arabic", "العربية", "🇸🇦"));
        languageList.add(new Language("bn", "Bengali", "বাংলা", "🇧🇩"));
        languageList.add(new Language("tr", "Turkish", "Türkçe", "🇹🇷"));
        languageList.add(new Language("it", "Italian", "Italiano", "🇮🇹"));
        languageList.add(new Language("pl", "Polish", "Polski", "🇵🇱"));
        languageList.add(new Language("vi", "Vietnamese", "Tiếng Việt", "🇻🇳"));
        languageList.add(new Language("th", "Thai", "ไทย", "🇹🇭"));
        languageList.add(new Language("id", "Indonesian", "Bahasa Indonesia", "🇮🇩"));
        languageList.add(new Language("nl", "Dutch", "Nederlands", "🇳🇱"));
        languageList.add(new Language("sv", "Swedish", "Svenska", "🇸🇪"));

    }

    private void setupRecyclerView() {
        adapter = new LanguageAdapter(languageList, new LanguageAdapter.OnLanguageSelectedListener() {
            @Override
            public void onLanguageSelected(Language language, int position) {
                selectedLanguage = language;
            }
        });

        rvLanguages.setLayoutManager(new LinearLayoutManager(this));
        rvLanguages.setAdapter(adapter);
    }

    private void setupSearch() {
        etSearchLanguage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void selectCurrentLanguage() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String currentLanguageCode = prefs.getString(KEY_LANGUAGE, "en");

        for (int i = 0; i < languageList.size(); i++) {
            if (languageList.get(i).getCode().equals(currentLanguageCode)) {
                adapter.setSelectedPosition(i);
                selectedLanguage = languageList.get(i);
                break;
            }
        }
    }

    private void applyLanguage() {
        if (selectedLanguage == null) {
            Toast.makeText(this, "Please select a language", Toast.LENGTH_SHORT).show();
            return;
        }

        // Save language preference
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putString(KEY_LANGUAGE, selectedLanguage.getCode()).apply();

        // Apply language
        setLocale(selectedLanguage.getCode());

        // Show success message
        Toast.makeText(this, "Language changed successfully", Toast.LENGTH_SHORT).show();

        if (isFromOnboarding) {
            // Continue to onboarding
            Intent intent = new Intent(this, OnboardingActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Restart app to apply language change
            recreateApp();
        }
    }

    private void setLocale(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);

        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }

    private void recreateApp() {
        // Restart the current activity to apply language change
        Intent intent = getIntent();
        finish();
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onBackPressed() {
        if (isFromOnboarding) {
            // Don't allow back press during onboarding
            return;
        }
        super.onBackPressed();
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
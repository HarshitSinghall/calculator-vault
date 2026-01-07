package com.developerths.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.developerths.calculator.adapters.ThemeAdapter;
import com.developerths.calculator.models.AppTheme;
import com.developerths.calculator.utils.ThemeManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;
import android.content.SharedPreferences;



public class ThemeSelectionActivity extends BaseActivity {

    private RecyclerView rvThemes;
    private ThemeAdapter adapter;
    private List<AppTheme> themeList;
    private MaterialButton btnApply;
    private MaterialToolbar toolbar;
    private MaterialCardView cardPreview;
    private View viewAccentPreview;

    private static final String PREFS_NAME = "VaultPrefs";

    private AppTheme selectedTheme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Apply current theme before setContentView
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_theme_selection);

        // Initialize views
        toolbar = findViewById(R.id.toolbar);
        rvThemes = findViewById(R.id.rvThemes);
        btnApply = findViewById(R.id.btnApply);
        cardPreview = findViewById(R.id.cardPreview);
        viewAccentPreview = findViewById(R.id.viewAccentPreview);

        // Setup toolbar
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Initialize theme list
        initializeThemes();

        // Setup RecyclerView
        setupRecyclerView();

        // Apply button
        btnApply.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                applyTheme();
            }
        });

        // Select current theme
        selectCurrentTheme();
    }

    private void initializeThemes() {
        themeList = new ArrayList<>();

        // Free Themes
        themeList.add(new AppTheme(
                ThemeManager.THEME_BLUE,
                "Classic Blue",
                getResources().getColor(R.color.theme_blue_primary),
                getResources().getColor(R.color.theme_blue_accent),
                R.drawable.ic_theme_blue,
                false
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_DARK,
                "Dark Mode",
                getResources().getColor(R.color.theme_dark_primary),
                getResources().getColor(R.color.theme_dark_accent),
                R.drawable.ic_theme_dark,
                false
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_GREEN,
                "Nature Green",
                getResources().getColor(R.color.theme_green_primary),
                getResources().getColor(R.color.theme_green_accent),
                R.drawable.ic_theme_green,
                false
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_TEAL,
                "Ocean Teal",
                getResources().getColor(R.color.theme_teal_primary),
                getResources().getColor(R.color.theme_teal_accent),
                R.drawable.ic_theme_teal,
                false
        ));

        // Premium Themes
        themeList.add(new AppTheme(
                ThemeManager.THEME_PURPLE,
                "Royal Purple",
                getResources().getColor(R.color.theme_purple_primary),
                getResources().getColor(R.color.theme_purple_accent),
                R.drawable.ic_theme_purple,
                true
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_ORANGE,
                "Sunset Orange",
                getResources().getColor(R.color.theme_orange_primary),
                getResources().getColor(R.color.theme_orange_accent),
                R.drawable.ic_theme_orange,
                true
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_RED,
                "Passion Red",
                getResources().getColor(R.color.theme_red_primary),
                getResources().getColor(R.color.theme_red_accent),
                R.drawable.ic_theme_red,
                true
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_PINK,
                "Sweet Pink",
                getResources().getColor(R.color.theme_pink_primary),
                getResources().getColor(R.color.theme_pink_accent),
                R.drawable.ic_theme_pink,
                true
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_GOLD,
                "Luxury Gold",
                getResources().getColor(R.color.theme_gold_primary),
                getResources().getColor(R.color.theme_gold_accent),
                R.drawable.ic_theme_gold,
                true
        ));

        themeList.add(new AppTheme(
                ThemeManager.THEME_OCEAN,
                "Deep Ocean",
                getResources().getColor(R.color.theme_ocean_primary),
                getResources().getColor(R.color.theme_ocean_accent),
                R.drawable.ic_theme_ocean,
                true
        ));
    }

    private void setupRecyclerView() {
        adapter = new ThemeAdapter(this, themeList, new ThemeAdapter.OnThemeSelectedListener() {
            @Override
            public void onThemeSelected(AppTheme theme, int position) {
                selectedTheme = theme;
                updatePreview(theme);
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(this, 1);
        rvThemes.setLayoutManager(layoutManager);
        rvThemes.setAdapter(adapter);
    }

    private void selectCurrentTheme() {
        String currentThemeId = ThemeManager.getSavedTheme(this);

        for (int i = 0; i < themeList.size(); i++) {
            if (themeList.get(i).getId().equals(currentThemeId)) {
                adapter.setSelectedPosition(i);
                selectedTheme = themeList.get(i);
                updatePreview(selectedTheme);
                break;
            }
        }
    }

    private void updatePreview(AppTheme theme) {
        // Update preview card colors
        cardPreview.setCardBackgroundColor(theme.getPreviewColor());
        viewAccentPreview.setBackgroundColor(theme.getAccentColor());
    }

    private void applyTheme() {
        if (selectedTheme == null) {
            Toast.makeText(this, "Please select a theme", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        prefs.edit().putString("selected_theme", selectedTheme.getId()).apply();

        // Save theme preference
        ThemeManager.saveTheme(this, selectedTheme.getId());

        // Show success message
        Toast.makeText(this, "Theme changed successfully", Toast.LENGTH_SHORT).show();

        // Restart app to apply theme
        recreateApp();
    }

    private void recreateApp() {
        // Restart the app to apply theme change
        Intent intent = new Intent(this, SplashActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }
}
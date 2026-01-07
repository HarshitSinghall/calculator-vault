package com.developerths.calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;


import com.developerths.calculator.adapters.OnboardingAdapter;
import com.google.android.material.button.MaterialButton;
import com.developerths.calculator.utils.ThemeManager;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private OnboardingAdapter onboardingAdapter;
    TextView skipTv;
    private MaterialButton nextbtn;
    private static final String KEY_FIRST_TIME = "isFirstTime";
    private static final String PREFS_NAME = "VaultPrefs";
    private SharedPreferences themePrefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        themePrefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        applyTheme();
        setContentView(R.layout.activity_onboarding);

        SharedPreferences sp = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        viewPager = findViewById(R.id.viewPager);
        skipTv = findViewById(R.id.tvSkip);
        nextbtn = findViewById(R.id.btnNext);

        skipTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finishScreen(sp);
            }
        });


        nextbtn.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();

            if (currentItem < onboardingAdapter.getItemCount() - 1) {
                // Move to next page
                viewPager.setCurrentItem(currentItem + 1);
            } else {
                finishScreen(sp);
            }
        });

        // 👉 Change button text on last page
        viewPager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);

                        if (position == onboardingAdapter.getItemCount() - 1) {
                            nextbtn.setText("Get Started");
                        } else {
                            nextbtn.setText("Next");
                        }
                    }
                }
        );



        int[] onboardingImages = new int[]{
                R.drawable.button_equals,
                R.drawable.pin_dot_filled,
                R.drawable.ic_lock,
                R.drawable.pin_dot_filled
        };

        // 3. Set adapter
        onboardingAdapter = new OnboardingAdapter(this, onboardingImages);
        viewPager.setAdapter(onboardingAdapter);

        // Optional: swipe direction (default is horizontal)
        viewPager.setOrientation(ViewPager2.ORIENTATION_HORIZONTAL);
    }

    private void finishScreen(SharedPreferences sp) {
        sp.edit().putBoolean(KEY_FIRST_TIME, false).apply();
        Intent intent = new Intent(OnboardingActivity.this, SetupPinActivity.class);
        startActivity(intent);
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

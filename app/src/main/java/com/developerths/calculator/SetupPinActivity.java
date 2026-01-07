package com.developerths.calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import java.security.MessageDigest;
import java.util.Base64;
import android.util.Log;

public class SetupPinActivity extends AppCompatActivity {

    private static final String TAG = "harshit";
    private TextView tvTitle, tvSubtitle;
    private View dot1, dot2, dot3, dot4;
    private View[] dots;
    private StringBuilder pinBuilder;
    private String firstPin = "";
    private boolean isConfirmMode = false;

    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_PIN_HASH = "pinHash";
    private static final String KEY_PIN_SET = "isPinSet";
    private SharedPreferences themePrefs;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d(TAG, "SetupPinActivity: onCreate");
        super.onCreate(savedInstanceState);
        themePrefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        applyTheme();
        setContentView(R.layout.activity_setup_pin);

        // Initialize views
        tvTitle = findViewById(R.id.tvTitle);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        dot4 = findViewById(R.id.dot4);

        dots = new View[]{dot1, dot2, dot3, dot4};
        pinBuilder = new StringBuilder();

        // Setup number pad
        setupNumberPad();
    }



    private void setupNumberPad() {
        int[] buttonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener numberClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MaterialButton button = (MaterialButton) v;
                String number = button.getText().toString();
                addDigit(number);
            }
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(numberClickListener);
        }

        // Backspace button
        findViewById(R.id.btnBackspace).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                removeDigit();
            }
        });
    }

    private void addDigit(String digit) {
        if (pinBuilder.length() < 4) {
            pinBuilder.append(digit);
            updateDots();

            if (pinBuilder.length() == 4) {
                // PIN complete
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        handlePinComplete();
                    }
                }, 200);
            }
        }
    }

    private void removeDigit() {
        if (pinBuilder.length() > 0) {
            pinBuilder.deleteCharAt(pinBuilder.length() - 1);
            updateDots();
        }
    }

    private void updateDots() {
        int length = pinBuilder.length();
        for (int i = 0; i < dots.length; i++) {
            if (i < length) {
                dots[i].setBackground(ContextCompat.getDrawable(this, R.drawable.pin_dot_filled));
            } else {
                dots[i].setBackground(ContextCompat.getDrawable(this, R.drawable.pin_dot_empty));
            }
        }
    }

    private void handlePinComplete() {
        String pin = pinBuilder.toString();

        if (!isConfirmMode) {
            firstPin = pin;
            isConfirmMode = true;
            tvTitle.setText(R.string.confirm_pin_title);
            tvSubtitle.setText(R.string.confirm_pin_subtitle);
            resetPinInput();
        } else {
            if (pin.equals(firstPin)) {
                savePinAndProceed(pin);
            } else {
                // PINs don't match
                Toast.makeText(this, R.string.pin_mismatch, Toast.LENGTH_SHORT).show();
                shakeDots();
                resetToFirstPin();
            }
        }
    }

    private void resetPinInput() {
        pinBuilder.setLength(0);
        updateDots();
    }

    private void resetToFirstPin() {
        firstPin = "";
        isConfirmMode = false;
        tvTitle.setText(R.string.setup_pin_title);
        tvSubtitle.setText(R.string.setup_pin_subtitle);
        resetPinInput();
    }

    private void shakeDots() {
        // Simple shake animation for dots
        for (View dot : dots) {
            dot.animate()
                    .translationX(-10f)
                    .setDuration(50)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            dot.animate()
                                    .translationX(10f)
                                    .setDuration(50)
                                    .withEndAction(new Runnable() {
                                        @Override
                                        public void run() {
                                            dot.animate()
                                                    .translationX(0f)
                                                    .setDuration(50)
                                                    .start();
                                        }
                                    })
                                    .start();
                        }
                    })
                    .start();
        }
    }

    private void savePinAndProceed(String pin) {
        try {
            String pinHash = hashPin(pin);


            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit()
                    .putString(KEY_PIN_HASH, pinHash)
                    .putBoolean(KEY_PIN_SET, true)
                    .apply();

            Toast.makeText(this, R.string.pin_created_success, Toast.LENGTH_SHORT).show();

            // Navigate to Calculator screen
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    Intent intent = new Intent(SetupPinActivity.this, CalculatorActivity.class);
                    startActivity(intent);
                    finish();
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                }
            }, 500);

        } catch (Exception e) {
            Toast.makeText(this, R.string.error_occurred, Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }

    private String hashPin(String pin) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(pin.getBytes("UTF-8"));
        return android.util.Base64.encodeToString(hash, android.util.Base64.DEFAULT);
    }


    @Override
    public void onBackPressed() {
        if (isConfirmMode) {
            resetToFirstPin();
        } else {
            super.onBackPressed();
        }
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
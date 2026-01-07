package com.developerths.calculator;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.DecimalFormat;
import java.security.MessageDigest;
import java.util.Base64;

public class CalculatorActivity extends BaseActivity {

    private TextView tvExpression, tvResult;

    private String currentExpression = "";
    private String currentNumber = "";
    private String operator = "";
    private double firstNumber = 0;
    private boolean isNewCalculation = true;

    // Secret code for vault access
    private String enteredSequence = "";

    private static final String PREFS_NAME = "VaultPrefs";
    private static final String KEY_PIN_HASH = "pinHash";

    private DecimalFormat decimalFormat = new DecimalFormat("#.##########");
    private SharedPreferences themePrefs;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        themePrefs = getSharedPreferences("theme_prefs", MODE_PRIVATE);
        applyTheme();
        setContentView(R.layout.activity_calculator);

        // Initialize views
        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        // Setup calculator buttons
        setupCalculatorButtons();
    }

    private void setupCalculatorButtons() {
        // Number buttons
        int[] numberButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        View.OnClickListener numberClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Button button = (Button) v;
                String number = button.getText().toString();
                onNumberClick(number);
            }
        };

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(numberClickListener);
        }

        // Operator buttons
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperatorClick("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> onOperatorClick("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> onOperatorClick("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> onOperatorClick("÷"));
        findViewById(R.id.btnPercent).setOnClickListener(v -> onPercentClick());

        // Function buttons
        findViewById(R.id.btnEquals).setOnClickListener(v -> onEqualsClick());
        findViewById(R.id.btnClear).setOnClickListener(v -> onClearClick());
        findViewById(R.id.btnDelete).setOnClickListener(v -> onDeleteClick());
        findViewById(R.id.btnDecimal).setOnClickListener(v -> onDecimalClick());
        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> onPlusMinusClick());
    }

    private void onNumberClick(String number) {
        if (isNewCalculation) {
            currentNumber = number;
            currentExpression = number;
            isNewCalculation = false;
        } else {
            currentNumber += number;
            currentExpression += number;
        }

        tvExpression.setText(currentExpression);
        tvResult.setText(currentNumber);

        // Check for secret code
        enteredSequence += number;
        checkSecretCode();
    }

    private void onOperatorClick(String op) {
        if (!currentNumber.isEmpty()) {
            if (!operator.isEmpty()) {
                calculate();
            } else {
                firstNumber = Double.parseDouble(currentNumber);
            }

            operator = op;
            currentExpression += " " + op + " ";
            tvExpression.setText(currentExpression);
            currentNumber = "";
            isNewCalculation = false;
        }

        // Check for secret code (e.g., "123+")
        enteredSequence += op;
        checkSecretCode();
    }

    private void onEqualsClick() {
        verifyPinAndOpenVault();
        if (!operator.isEmpty() && !currentNumber.isEmpty()) {
            calculate();
            operator = "";
            isNewCalculation = true;
        }

    }

    private void calculate() {
        if (currentNumber.isEmpty()) return;

        double secondNumber = Double.parseDouble(currentNumber);
        double result = 0;

        switch (operator) {
            case "+":
                result = firstNumber + secondNumber;
                break;
            case "-":
                result = firstNumber - secondNumber;
                break;
            case "×":
                result = firstNumber * secondNumber;
                break;
            case "÷":
                if (secondNumber != 0) {
                    result = firstNumber / secondNumber;
                } else {
                    tvResult.setText("Error");
                    return;
                }
                break;
        }

        String resultStr = decimalFormat.format(result);
        tvResult.setText(resultStr);
        currentNumber = resultStr;
        firstNumber = result;
        currentExpression = resultStr;
    }

    private void onClearClick() {
        currentExpression = "";
        currentNumber = "";
        operator = "";
        firstNumber = 0;
        isNewCalculation = true;
        enteredSequence = "";

        tvExpression.setText("");
        tvResult.setText("0");
    }

    private void onDeleteClick() {
        if (!currentNumber.isEmpty()) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
            if (!currentExpression.isEmpty()) {
                currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
            }

            tvExpression.setText(currentExpression);
            tvResult.setText(currentNumber.isEmpty() ? "0" : currentNumber);

            if (enteredSequence.length() > 0) {
                enteredSequence = enteredSequence.substring(0, enteredSequence.length() - 1);
            }
        }
    }

    private void onDecimalClick() {
        if (!currentNumber.contains(".")) {
            if (currentNumber.isEmpty()) {
                currentNumber = "0.";
                currentExpression += "0.";
            } else {
                currentNumber += ".";
                currentExpression += ".";
            }

            tvExpression.setText(currentExpression);
            tvResult.setText(currentNumber);
        }
    }

    private void onPercentClick() {
        if (!currentNumber.isEmpty()) {
            double value = Double.parseDouble(currentNumber);
            value = value / 100;
            currentNumber = decimalFormat.format(value);
            tvResult.setText(currentNumber);
        }
    }

    private void onPlusMinusClick() {
        if (!currentNumber.isEmpty() && !currentNumber.equals("0")) {
            if (currentNumber.startsWith("-")) {
                currentNumber = currentNumber.substring(1);
            } else {
                currentNumber = "-" + currentNumber;
            }
            tvResult.setText(currentNumber);
        }
    }

    private void checkSecretCode() {
        if (enteredSequence.length() > 20) {
            enteredSequence = "";
        }
    }

    private void verifyPinAndOpenVault() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String savedPinHash = prefs.getString(KEY_PIN_HASH, "");



        try{
            if(savedPinHash.trim().equals(hashPin(enteredSequence).trim())){
                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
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
        // Ask user to confirm exit
        super.onBackPressed();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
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
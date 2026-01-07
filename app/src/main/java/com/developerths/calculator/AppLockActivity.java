package com.developerths.calculator;

import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.developerths.calculator.adapters.AppLockPagerAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AppLockActivity extends AppCompatActivity {

    private LinearLayout permissionLayout;
    private LinearLayout fragmentContainerLayout;

    private LinearLayout usageAccessLayout;
    private LinearLayout overlayLayout;

    private ImageView usageAccessStatus;
    private ImageView overlayStatus;

    private Button btnUsageAccess;
    private Button btnOverlay;

    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    private static final int REQUEST_USAGE_ACCESS = 100;
    private static final int REQUEST_OVERLAY = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_lock);

        initViews();
        checkAndRequestPermissions();
    }

    private void initViews() {
        permissionLayout = findViewById(R.id.permissionLayout);
        fragmentContainerLayout = findViewById(R.id.fragmentContainerLayout);

        usageAccessLayout = findViewById(R.id.usageAccessLayout);
        overlayLayout = findViewById(R.id.overlayLayout);

        usageAccessStatus = findViewById(R.id.usageAccessStatus);
        overlayStatus = findViewById(R.id.overlayStatus);

        btnUsageAccess = findViewById(R.id.btnUsageAccess);
        btnOverlay = findViewById(R.id.btnOverlay);

        viewPager = findViewById(R.id.viewPager);
        tabLayout = findViewById(R.id.tabLayout);

        // Set click listeners for permission buttons
        btnUsageAccess.setOnClickListener(v -> requestUsageAccessPermission());
        btnOverlay.setOnClickListener(v -> requestOverlayPermission());
    }

    private void checkAndRequestPermissions() {
        boolean usageAccess = checkUsageAccessPermission();
        boolean overlay = checkOverlayPermission();

        updatePermissionStatus(usageAccess, overlay);

        if (usageAccess && overlay) {
            showFragments();
        } else {
            showPermissionScreen();
        }
    }

    private boolean checkUsageAccessPermission() {
        AppOpsManager appOps = (AppOpsManager) getSystemService(Context.APP_OPS_SERVICE);
        int mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS,
                android.os.Process.myUid(), getPackageName());
        return mode == AppOpsManager.MODE_ALLOWED;
    }

    private boolean checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return Settings.canDrawOverlays(this);
        }
        return true;
    }

    private void updatePermissionStatus(boolean usageAccess, boolean overlay) {
        // Update Usage Access status
        if (usageAccess) {
            usageAccessStatus.setImageResource(android.R.drawable.checkbox_on_background);
            btnUsageAccess.setEnabled(false);
            btnUsageAccess.setText("Granted");
        } else {
            usageAccessStatus.setImageResource(android.R.drawable.checkbox_off_background);
            btnUsageAccess.setEnabled(true);
            btnUsageAccess.setText("Grant Permission");
        }

        // Update Overlay status
        if (overlay) {
            overlayStatus.setImageResource(android.R.drawable.checkbox_on_background);
            btnOverlay.setEnabled(false);
            btnOverlay.setText("Granted");
        } else {
            overlayStatus.setImageResource(android.R.drawable.checkbox_off_background);
            btnOverlay.setEnabled(true);
            btnOverlay.setText("Grant Permission");
        }
    }

    private void requestUsageAccessPermission() {
        Intent intent = new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS);
        startActivityForResult(intent, REQUEST_USAGE_ACCESS);
    }

    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQUEST_OVERLAY);
        }
    }

    private void showPermissionScreen() {
        permissionLayout.setVisibility(View.VISIBLE);
        fragmentContainerLayout.setVisibility(View.GONE);
    }

    private void showFragments() {
        permissionLayout.setVisibility(View.GONE);
        fragmentContainerLayout.setVisibility(View.VISIBLE);

        // Setup ViewPager2 with TabLayout
        AppLockPagerAdapter adapter = new AppLockPagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    if (position == 0) {
                        tab.setText("Locked Apps");
                    } else {
                        tab.setText("All Apps");
                    }
                }).attach();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Recheck permissions when returning from settings
        checkAndRequestPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recheck permissions when activity resumes
        checkAndRequestPermissions();
    }
}
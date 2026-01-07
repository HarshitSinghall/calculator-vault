package com.developerths.calculator.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.developerths.calculator.fragments.AllAppsFragment;
import com.developerths.calculator.fragments.LockedAppsFragment;

public class AppLockPagerAdapter extends FragmentStateAdapter {

    public AppLockPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == 0) {
            // Return Locked Apps Fragment (you'll create this later)
            return new LockedAppsFragment();
        } else {
            // Return All Apps Fragment
            return new AllAppsFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 2; // Two fragments: Locked Apps and All Apps
    }
}
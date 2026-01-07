package com.developerths.calculator.fragments;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.developerths.calculator.R;
import com.developerths.calculator.adapters.AllAppsAdapter;
import com.developerths.calculator.models.AppInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AllAppsFragment extends Fragment {

    private RecyclerView recyclerView;
    private AllAppsAdapter adapter;
    private ProgressBar progressBar;
    private List<AppInfo> appsList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_all_apps, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewAllApps);
        progressBar = view.findViewById(R.id.progressBar);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        appsList = new ArrayList<>();
        adapter = new AllAppsAdapter(appsList, getContext());
        recyclerView.setAdapter(adapter);

        loadInstalledApps();

        return view;
    }

    private void loadInstalledApps() {
        progressBar.setVisibility(View.VISIBLE);

        new Thread(() -> {
            PackageManager pm = getContext().getPackageManager();
            List<ApplicationInfo> packages = pm.getInstalledApplications(PackageManager.GET_META_DATA);

            appsList.clear();

            for (ApplicationInfo packageInfo : packages) {
                // Filter out system apps (optional - remove if condition to show all apps)
                if ((packageInfo.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
                    AppInfo appInfo = new AppInfo();
                    appInfo.setAppName(packageInfo.loadLabel(pm).toString());
                    appInfo.setPackageName(packageInfo.packageName);
                    appInfo.setAppIcon(packageInfo.loadIcon(pm));
                    appInfo.setLocked(false); // Default not locked

                    appsList.add(appInfo);
                }
            }

            // Sort apps alphabetically
            Collections.sort(appsList, (app1, app2) ->
                    app1.getAppName().compareToIgnoreCase(app2.getAppName()));

            // Update UI on main thread
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    adapter.notifyDataSetChanged();
                    progressBar.setVisibility(View.GONE);
                });
            }
        }).start();
    }
}
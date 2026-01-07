package com.developerths.calculator.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.developerths.calculator.R;
import com.developerths.calculator.models.AppInfo;

import java.util.List;

public class AllAppsAdapter extends RecyclerView.Adapter<AllAppsAdapter.AppViewHolder> {

    private List<AppInfo> appsList;
    private Context context;

    public AllAppsAdapter(List<AppInfo> appsList, Context context) {
        this.appsList = appsList;
        this.context = context;
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app, parent, false);
        return new AppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        AppInfo appInfo = appsList.get(position);

        holder.appName.setText(appInfo.getAppName());
        holder.appPackage.setText(appInfo.getPackageName());
        holder.appIcon.setImageDrawable(appInfo.getAppIcon());
        holder.lockSwitch.setChecked(appInfo.isLocked());

        // Handle switch toggle
        holder.lockSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            appInfo.setLocked(isChecked);
            // TODO: Save locked state to SharedPreferences or Database
            // TODO: Request background permission when first app is locked
        });
    }

    @Override
    public int getItemCount() {
        return appsList.size();
    }

    static class AppViewHolder extends RecyclerView.ViewHolder {
        ImageView appIcon;
        TextView appName;
        TextView appPackage;
        Switch lockSwitch;

        public AppViewHolder(@NonNull View itemView) {
            super(itemView);
            appIcon = itemView.findViewById(R.id.appIcon);
            appName = itemView.findViewById(R.id.appName);
            appPackage = itemView.findViewById(R.id.appPackage);
            lockSwitch = itemView.findViewById(R.id.lockSwitch);
        }
    }
}

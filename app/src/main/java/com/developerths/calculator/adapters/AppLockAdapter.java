package com.developerths.calculator.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.developerths.calculator.R;
import com.developerths.calculator.models.AppInfo;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.List;

public class AppLockAdapter extends RecyclerView.Adapter<AppLockAdapter.AppViewHolder> {

    private Context context;
    private List<AppInfo> apps;
    private OnAppLockChangeListener listener;

    public interface OnAppLockChangeListener {
        void onLockChanged(AppInfo appInfo, boolean isLocked);
    }

    public AppLockAdapter(Context context, List<AppInfo> apps, OnAppLockChangeListener listener) {
        this.context = context;
        this.apps = apps;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_app_lock, parent, false);
        return new AppViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        AppInfo app = apps.get(position);
        holder.bind(app);
    }

    @Override
    public int getItemCount() {
        return apps.size();
    }

    class AppViewHolder extends RecyclerView.ViewHolder {

        ImageView ivAppIcon;
        TextView tvAppName;
        TextView tvPackageName;
        SwitchMaterial switchLock;

        public AppViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAppIcon = itemView.findViewById(R.id.ivAppIcon);
            tvAppName = itemView.findViewById(R.id.tvAppName);
            tvPackageName = itemView.findViewById(R.id.tvPackageName);
            switchLock = itemView.findViewById(R.id.switchLock);
        }

        public void bind(AppInfo app) {
            tvAppName.setText(app.getAppName());
            tvPackageName.setText(app.getPackageName());
            ivAppIcon.setImageDrawable(app.getAppIcon());

            // Set switch state without triggering listener
            switchLock.setOnCheckedChangeListener(null);
            switchLock.setChecked(app.isLocked());

            // Set up listener
            switchLock.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onLockChanged(app, isChecked);
                }
            });
        }
    }
}
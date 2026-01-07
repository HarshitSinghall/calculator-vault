package com.developerths.calculator.adapters;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.developerths.calculator.R;
import com.developerths.calculator.models.AppTheme;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class ThemeAdapter extends RecyclerView.Adapter<ThemeAdapter.ThemeViewHolder> {

    private Context context;
    private List<AppTheme> themeList;
    private OnThemeSelectedListener listener;
    private int selectedPosition = -1;

    public interface OnThemeSelectedListener {
        void onThemeSelected(AppTheme theme, int position);
    }

    public ThemeAdapter(Context context, List<AppTheme> themeList, OnThemeSelectedListener listener) {
        this.context = context;
        this.themeList = themeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ThemeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_theme, parent, false);
        return new ThemeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ThemeViewHolder holder, int position) {
        AppTheme theme = themeList.get(position);

        // Set theme name
        holder.tvThemeName.setText(theme.getName());

        // Set color previews with circles
        setCircleColor(holder.viewPrimaryColor, theme.getPreviewColor());
        setCircleColor(holder.viewAccentColor, theme.getAccentColor());

        // Show/hide premium badge
        if (theme.isPremium()) {
            holder.layoutPremium.setVisibility(View.VISIBLE);
        } else {
            holder.layoutPremium.setVisibility(View.GONE);
        }

        // Handle selection state
        boolean isSelected = position == selectedPosition;

        if (isSelected) {
            // Show selection indicator
            holder.ivCheck.setVisibility(View.VISIBLE);
            holder.viewCheckBackground.setVisibility(View.VISIBLE);

            // Add stroke to card
            holder.cardTheme.setStrokeWidth(3);
            holder.cardTheme.setStrokeColor(theme.getPreviewColor());

            // Set check background color
            setCircleColor(holder.viewCheckBackground, lightenColor(theme.getPreviewColor()));
        } else {
            // Hide selection indicator
            holder.ivCheck.setVisibility(View.INVISIBLE);
            holder.viewCheckBackground.setVisibility(View.INVISIBLE);

            // Remove stroke
            holder.cardTheme.setStrokeWidth(0);
        }

        // Handle click
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int previousPosition = selectedPosition;
                selectedPosition = holder.getAdapterPosition();

                // Update UI
                if (previousPosition != -1) {
                    notifyItemChanged(previousPosition);
                }
                notifyItemChanged(selectedPosition);

                // Notify listener
                if (listener != null) {
                    listener.onThemeSelected(theme, selectedPosition);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return themeList.size();
    }

    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;

        if (previousPosition != -1) {
            notifyItemChanged(previousPosition);
        }
        notifyItemChanged(selectedPosition);
    }

    public AppTheme getSelectedTheme() {
        if (selectedPosition >= 0 && selectedPosition < themeList.size()) {
            return themeList.get(selectedPosition);
        }
        return null;
    }

    private void setCircleColor(View view, int color) {
        GradientDrawable drawable = (GradientDrawable) ContextCompat.getDrawable(context, R.drawable.circle_shape);
        if (drawable != null) {
            drawable.setColor(color);
            view.setBackground(drawable);
        }
    }

    private int lightenColor(int color) {
        float factor = 0.2f;
        int alpha = android.graphics.Color.alpha(color);
        int red = (int) ((android.graphics.Color.red(color) * (1 - factor) / 255 + factor) * 255);
        int green = (int) ((android.graphics.Color.green(color) * (1 - factor) / 255 + factor) * 255);
        int blue = (int) ((android.graphics.Color.blue(color) * (1 - factor) / 255 + factor) * 255);
        return android.graphics.Color.argb(alpha, red, green, blue);
    }

    static class ThemeViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardTheme;
        View viewPrimaryColor;
        View viewAccentColor;
        View viewCheckBackground;
        TextView tvThemeName;
        LinearLayout layoutPremium;
        TextView tvPremiumBadge;
        ImageView ivCheck;

        public ThemeViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTheme = itemView.findViewById(R.id.cardTheme);
            viewPrimaryColor = itemView.findViewById(R.id.viewPrimaryColor);
            viewAccentColor = itemView.findViewById(R.id.viewAccentColor);
            viewCheckBackground = itemView.findViewById(R.id.viewCheckBackground);
            tvThemeName = itemView.findViewById(R.id.tvThemeName);
            layoutPremium = itemView.findViewById(R.id.layoutPremium);
            tvPremiumBadge = itemView.findViewById(R.id.tvPremiumBadge);
            ivCheck = itemView.findViewById(R.id.ivCheck);
        }
    }
}
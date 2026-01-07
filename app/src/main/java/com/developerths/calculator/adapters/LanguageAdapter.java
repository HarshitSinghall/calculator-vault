package com.developerths.calculator.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.developerths.calculator.R;
import com.developerths.calculator.models.Language;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class LanguageAdapter extends RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder> {

    private List<Language> languageList;
    private List<Language> languageListFull; // For search functionality
    private OnLanguageSelectedListener listener;
    private int selectedPosition = -1;

    public interface OnLanguageSelectedListener {
        void onLanguageSelected(Language language, int position);
    }

    public LanguageAdapter(List<Language> languageList, OnLanguageSelectedListener listener) {
        this.languageList = languageList;
        this.languageListFull = new ArrayList<>(languageList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public LanguageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_language, parent, false);
        return new LanguageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LanguageViewHolder holder, int position) {
        Language language = languageList.get(position);

        holder.tvLanguageName.setText(language.getName());
        holder.tvNativeName.setText(language.getNativeName());
        holder.tvFlag.setText(language.getFlagResource());
        holder.rbSelected.setChecked(position == selectedPosition);

        // Update card appearance based on selection
        if (position == selectedPosition) {
            holder.cardLanguage.setStrokeWidth(3);
            holder.cardLanguage.setStrokeColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_blue)
            );
            holder.cardLanguage.setCardBackgroundColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.primary_blue_light)
            );
        } else {
            holder.cardLanguage.setStrokeWidth(0);
            holder.cardLanguage.setCardBackgroundColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.background_white)
            );
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int previousPosition = selectedPosition;
                selectedPosition = holder.getAdapterPosition();

                // Update selection state
                if (previousPosition != -1) {
                    notifyItemChanged(previousPosition);
                }
                notifyItemChanged(selectedPosition);

                if (listener != null) {
                    listener.onLanguageSelected(language, selectedPosition);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return languageList.size();
    }

    public void setSelectedPosition(int position) {
        int previousPosition = selectedPosition;
        selectedPosition = position;

        if (previousPosition != -1) {
            notifyItemChanged(previousPosition);
        }
        notifyItemChanged(selectedPosition);
    }

    public Language getSelectedLanguage() {
        if (selectedPosition >= 0 && selectedPosition < languageList.size()) {
            return languageList.get(selectedPosition);
        }
        return null;
    }

    // Search filter
    public void filter(String query) {
        languageList.clear();

        if (query.isEmpty()) {
            languageList.addAll(languageListFull);
        } else {
            String lowerCaseQuery = query.toLowerCase().trim();
            for (Language language : languageListFull) {
                if (language.getName().toLowerCase().contains(lowerCaseQuery) ||
                        language.getNativeName().toLowerCase().contains(lowerCaseQuery) ||
                        language.getCode().toLowerCase().contains(lowerCaseQuery)) {
                    languageList.add(language);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class LanguageViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardLanguage;
        TextView tvFlag;
        TextView tvLanguageName;
        TextView tvNativeName;
        RadioButton rbSelected;

        public LanguageViewHolder(@NonNull View itemView) {
            super(itemView);
            cardLanguage = itemView.findViewById(R.id.cardLanguage);
            tvFlag = itemView.findViewById(R.id.ivFlag);
            tvLanguageName = itemView.findViewById(R.id.tvLanguageName);
            tvNativeName = itemView.findViewById(R.id.tvNativeName);
            rbSelected = itemView.findViewById(R.id.rbSelected);
        }
    }
}
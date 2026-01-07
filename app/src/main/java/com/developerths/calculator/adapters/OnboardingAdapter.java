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

public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {

    private Context context;
    private int[] images;

    // Onboarding data
    private String[] titles;
    private String[] descriptions;

    public OnboardingAdapter(Context context, int[] images) {
        this.context = context;
        this.images = images;

        // Initialize titles and descriptions from resources
        titles = new String[]{
                context.getString(R.string.onboarding_title_1),
                context.getString(R.string.onboarding_title_2),
                context.getString(R.string.onboarding_title_3),
                context.getString(R.string.onboarding_title_4)
        };

        descriptions = new String[]{
                context.getString(R.string.onboarding_desc_1),
                context.getString(R.string.onboarding_desc_2),
                context.getString(R.string.onboarding_desc_3),
                context.getString(R.string.onboarding_desc_4)
        };
    }

    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(
                R.layout.item_onboarding_slide, parent, false
        );
        return new OnboardingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        holder.ivSlideImage.setImageResource(images[position]);
        holder.tvSlideTitle.setText(titles[position]);
        holder.tvSlideDescription.setText(descriptions[position]);
    }

    @Override
    public int getItemCount() {
        return images.length;
    }

    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        ImageView ivSlideImage;
        TextView tvSlideTitle;
        TextView tvSlideDescription;

        public OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivSlideImage = itemView.findViewById(R.id.ivSlideImage);
            tvSlideTitle = itemView.findViewById(R.id.tvSlideTitle);
            tvSlideDescription = itemView.findViewById(R.id.tvSlideDescription);
        }
    }
}
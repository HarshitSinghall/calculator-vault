package com.developerths.calculator.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.developerths.calculator.R;
import com.developerths.calculator.models.MediaFile;
import java.util.ArrayList;
import java.util.List;

public class MediaPickerAdapter extends RecyclerView.Adapter<MediaPickerAdapter.MediaViewHolder> {

    private Context context;
    private List<MediaFile> mediaFiles;
    private OnMediaSelectionListener listener;

    public interface OnMediaSelectionListener {
        void onSelectionChanged(int selectedCount);
    }

    public MediaPickerAdapter(Context context, List<MediaFile> mediaFiles, OnMediaSelectionListener listener) {
        this.context = context;
        this.mediaFiles = mediaFiles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_media_picker, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        MediaFile mediaFile = mediaFiles.get(position);

        // Load thumbnail
        if (mediaFile.getType().equals("image") || mediaFile.getType().equals("video")) {
            if (mediaFile.getUri() != null) {
                Glide.with(context)
                        .load(mediaFile.getUri())
                        .centerCrop()
                        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                        .placeholder(R.drawable.ic_placeholder)
                        .error(R.drawable.ic_placeholder)
                        .into(holder.ivThumbnail);
            } else if (mediaFile.getPath() != null) {
                Glide.with(context)
                        .load(mediaFile.getPath())
                        .centerCrop()
                        .diskCacheStrategy(DiskCacheStrategy.AUTOMATIC)
                        .placeholder(R.drawable.ic_placeholder)
                        .error(R.drawable.ic_placeholder)
                        .into(holder.ivThumbnail);
            }
        } else if (mediaFile.getType().equals("audio")) {
            holder.ivThumbnail.setImageResource(R.drawable.ic_audio);
        } else {
            holder.ivThumbnail.setImageResource(R.drawable.ic_document);
        }

        holder.tvName.setText(mediaFile.getName());
        holder.tvSize.setText(mediaFile.getFormattedSize());
        holder.checkBox.setChecked(mediaFile.isSelected());

        // Show duration for video/audio
        if ((mediaFile.getType().equals("video") || mediaFile.getType().equals("audio"))
                && mediaFile.getDuration() > 0) {
            holder.tvDuration.setVisibility(View.VISIBLE);
            holder.tvDuration.setText(mediaFile.getFormattedDuration());
        } else {
            holder.tvDuration.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            mediaFile.setSelected(!mediaFile.isSelected());
            holder.checkBox.setChecked(mediaFile.isSelected());
            notifySelectionChanged();
        });

        holder.checkBox.setOnClickListener(v -> {
            mediaFile.setSelected(holder.checkBox.isChecked());
            notifySelectionChanged();
        });
    }

    @Override
    public int getItemCount() {
        return mediaFiles.size();
    }

    public List<MediaFile> getSelectedFiles() {
        List<MediaFile> selected = new ArrayList<>();
        for (MediaFile file : mediaFiles) {
            if (file.isSelected()) {
                selected.add(file);
            }
        }
        return selected;
    }

    private void notifySelectionChanged() {
        if (listener != null) {
            listener.onSelectionChanged(getSelectedFiles().size());
        }
    }

    static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvName, tvSize, tvDuration;
        CheckBox checkBox;

        MediaViewHolder(View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvName = itemView.findViewById(R.id.tvName);
            tvSize = itemView.findViewById(R.id.tvSize);
            tvDuration = itemView.findViewById(R.id.tvDuration);
            checkBox = itemView.findViewById(R.id.checkbox);
        }
    }
}
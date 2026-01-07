package com.developerths.calculator.adapters;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.developerths.calculator.R;
import com.developerths.calculator.models.MediaFile;
import java.io.File;
import java.util.List;

public class VaultMediaAdapter extends RecyclerView.Adapter<VaultMediaAdapter.MediaViewHolder> {

    private Context context;
    private List<MediaFile> mediaFiles;
    private OnMediaActionListener listener;

    public interface OnMediaActionListener {
        void onMediaClick(MediaFile mediaFile);
        void onMediaLongClick(MediaFile mediaFile);
    }

    public VaultMediaAdapter(Context context, List<MediaFile> mediaFiles, OnMediaActionListener listener) {
        this.context = context;
        this.mediaFiles = mediaFiles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MediaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_vault_media, parent, false);
        return new MediaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MediaViewHolder holder, int position) {
        MediaFile mediaFile = mediaFiles.get(position);

        // Load thumbnail
        if (mediaFile.getThumbnailPath() != null && !mediaFile.getThumbnailPath().isEmpty()) {
            File thumbnailFile = new File(mediaFile.getThumbnailPath());
            if (thumbnailFile.exists()) {
                Glide.with(context)
                        .load(thumbnailFile)
                        .centerCrop()
                        .placeholder(R.drawable.ic_placeholder)
                        .into(holder.ivThumbnail);
            } else {
                loadDefaultIcon(holder, mediaFile);
            }
        } else {
            loadDefaultIcon(holder, mediaFile);
        }

        holder.tvName.setText(mediaFile.getName());

        // Show duration for video/audio
        if ((mediaFile.getType().equals("video") || mediaFile.getType().equals("audio"))
                && mediaFile.getDuration() > 0) {
            holder.tvDuration.setVisibility(View.VISIBLE);
            holder.tvDuration.setText(mediaFile.getFormattedDuration());
        } else {
            holder.tvDuration.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMediaClick(mediaFile);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onMediaLongClick(mediaFile);
            }
            return true;
        });
    }

    private void loadDefaultIcon(MediaViewHolder holder, MediaFile mediaFile) {
        int iconRes;
        switch (mediaFile.getType()) {
            case "image":
                iconRes = R.drawable.ic_photo;
                break;
            case "video":
                iconRes = R.drawable.ic_video;
                break;
            case "audio":
                iconRes = R.drawable.ic_audio;
                break;
            case "document":
                iconRes = R.drawable.ic_document;
                break;
            default:
                iconRes = R.drawable.ic_placeholder;
        }
        holder.ivThumbnail.setImageResource(iconRes);
    }

    @Override
    public int getItemCount() {
        return mediaFiles.size();
    }

    static class MediaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvName, tvDuration;

        MediaViewHolder(View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvName = itemView.findViewById(R.id.tvName);
            tvDuration = itemView.findViewById(R.id.tvDuration);
        }
    }
}
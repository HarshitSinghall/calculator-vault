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
import com.developerths.calculator.models.VaultItem;
import java.util.List;

public class VaultAdapter extends RecyclerView.Adapter<VaultAdapter.VaultViewHolder> {

    private Context context;
    private List<VaultItem> items;
    private OnVaultItemClickListener listener;

    public interface OnVaultItemClickListener {
        void onVaultItemClick(VaultItem item);
    }

    public VaultAdapter(Context context, List<VaultItem> items, OnVaultItemClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    // Constructor for backward compatibility
    public VaultAdapter(Context context, List<VaultItem> items) {
        this.context = context;
        this.items = items;
        this.listener = null;
    }

    @NonNull
    @Override
    public VaultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_vault, parent, false);
        return new VaultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VaultViewHolder holder, int position) {
        VaultItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvCount.setText(String.valueOf(item.getCount()));
        holder.ivIcon.setImageResource(item.getIconResId());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onVaultItemClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VaultViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvTitle, tvCount;

        VaultViewHolder(View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivItemIcon);
            tvTitle = itemView.findViewById(R.id.tvItemTitle);
            tvCount = itemView.findViewById(R.id.tvItemCount);
        }
    }
}
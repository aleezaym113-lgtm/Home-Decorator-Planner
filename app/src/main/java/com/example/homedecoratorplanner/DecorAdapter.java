package com.example.homedecoratorplanner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class DecorAdapter extends RecyclerView.Adapter<DecorAdapter.DecorViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(DecorItem item, int position);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(DecorItem item, int position, View view);
    }

    public interface OnPopupMenuClickListener {
        void onPopupMenuClick(DecorItem item, int position, View anchorView);
    }

    private List<DecorItem> items;
    private final OnItemClickListener clickListener;
    private final OnItemLongClickListener longClickListener;
    private final OnPopupMenuClickListener popupClickListener;
    private int selectedPosition = -1;

    public DecorAdapter(List<DecorItem> items,
                        OnItemClickListener clickListener,
                        OnItemLongClickListener longClickListener,
                        OnPopupMenuClickListener popupClickListener) {
        this.items = items;
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
        this.popupClickListener = popupClickListener;
    }

    public int getSelectedPosition() {
        return selectedPosition;
    }

    public DecorItem getItem(int position) {
        if (position >= 0 && position < items.size()) {
            return items.get(position);
        }
        return null;
    }

    public void updateList(List<DecorItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DecorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_decor, parent, false);
        return new DecorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DecorViewHolder holder, int position) {
        DecorItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvCategory.setText(item.getCategory());
        holder.tvDescription.setText(item.getDescription());
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", item.getPrice()));
        holder.tvFavoriteTag.setVisibility(item.isFavorite() ? View.VISIBLE : View.GONE);
        holder.tvCategoryIcon.setText(getIconForCategory(item.getCategory()));

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onItemClick(item, holder.getAdapterPosition());
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            selectedPosition = holder.getAdapterPosition();
            v.showContextMenu();
            if (longClickListener != null) {
                longClickListener.onItemLongClick(item, selectedPosition, v);
            }
            return true;
        });

        holder.btnOverflow.setOnClickListener(v -> {
            if (popupClickListener != null) {
                popupClickListener.onPopupMenuClick(item, holder.getAdapterPosition(), v);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private String getIconForCategory(String category) {
        if (category == null) return "🪴";
        switch (category.toLowerCase(Locale.US)) {
            case "living room": return "🛋️";
            case "bedroom": return "🛏️";
            case "kitchen": return "🍳";
            case "outdoor": return "🪴";
            case "office": return "💻";
            case "bathroom": return "🛁";
            default: return "🎨";
        }
    }

    public static class DecorViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvDescription, tvPrice, tvFavoriteTag, tvCategoryIcon;
        ImageButton btnOverflow;

        public DecorViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvFavoriteTag = itemView.findViewById(R.id.tvFavoriteTag);
            tvCategoryIcon = itemView.findViewById(R.id.tvCategoryIcon);
            btnOverflow = itemView.findViewById(R.id.btnOverflow);
        }
    }
}

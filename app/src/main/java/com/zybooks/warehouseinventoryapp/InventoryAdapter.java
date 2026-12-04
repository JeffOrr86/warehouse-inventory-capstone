package com.zybooks.warehouseinventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    // Custom interface so click events on individual card buttons pass back to InventoryActivity
    public interface OnInventoryActionListener {
        void onIncrement(InventoryItem item, int position);
        void onDecrement(InventoryItem item, int position);
        void onDelete(InventoryItem item, int position);
    }

    private List<InventoryItem> items;
    private OnInventoryActionListener listener;

    public InventoryAdapter(List<InventoryItem> items, OnInventoryActionListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate our card layout for each row in the inventory list
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inventory_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventoryItem item = items.get(position);

        // Bind the item values from SQLite to our card view text elements
        holder.textName.setText(item.getName());
        holder.textSku.setText("SKU: " + item.getSku());
        holder.textLocation.setText("Location: " + item.getLocation());
        holder.textQuantity.setText("Stock: " + item.getQuantity());

        // Wire up the plus button click to trigger increment logic
        holder.buttonPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onIncrement(item, holder.getAdapterPosition());
            }
        });

        // Wire up the minus button click to trigger decrement logic and zero checks
        holder.buttonMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDecrement(item, holder.getAdapterPosition());
            }
        });

        // Wire up the delete button click to prompt for database removal
        holder.buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onDelete(item, holder.getAdapterPosition());
            }
        });
    }

    @Override
    public int getItemCount() {
        // Return total number of inventory items loaded from SQLite
        return items.size();
    }

    // Refresh the adapter when the user adds or deletes an item
    public void updateList(List<InventoryItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textName, textSku, textLocation, textQuantity;
        ImageButton buttonPlus, buttonMinus, buttonDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Grab references to all card layout elements
            textName = itemView.findViewById(R.id.textItemName);
            textSku = itemView.findViewById(R.id.textItemSku);
            textLocation = itemView.findViewById(R.id.textItemLocation);
            textQuantity = itemView.findViewById(R.id.textQuantityCount);
            buttonPlus = itemView.findViewById(R.id.buttonPlus);
            buttonMinus = itemView.findViewById(R.id.buttonMinus);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}

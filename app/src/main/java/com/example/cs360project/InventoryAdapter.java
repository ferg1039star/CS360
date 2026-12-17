package com.example.cs360project;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {
    private ArrayList<InventoryItem> items;
    private InventoryActivity activity;

    public InventoryAdapter(ArrayList<InventoryItem> items, InventoryActivity activity) {
        this.items = items;
        this.activity = activity;
    }

    //creates the new row view from the item_inventory.xml

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(view);
    }

    //binds one inventory itmes data to the row layout and wires the button clicks

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventoryItem item = items.get(position);
        holder.itemName.setText(item.name);
        holder.itemQuantity.setText("Qty: " + item.quantity);
        holder.itemSKU.setText("SKU: " + item.sku);
        holder.deleteButton.setOnClickListener(v -> activity.deleteItem(item.id));
        //holder.plusButton.setOnClickListener(v -> activity.updateQuantity(item.id, item.quantity + 1));
        //holder.minusButton.setOnClickListener(v -> activity.updateQuantity(item.id, Math.max(0, item.quantity = 1)));
        holder.editButton.setOnClickListener(v -> { activity.showQuantityDialog(item.id, item.name, item.quantity);});

        /*
        I wanted to add a functional increment/decrement button for changing the quantity of an item
        but the two additional buttons took up too much space in the square for each item. I prefer the
        increment/decrement over the current solution and would like to add this functionality after further
        testing and tweaking.
        */
    }

    //returns the number of items currently in the list

    @Override
    public int getItemCount() {
        return items.size();
    }

    //holds references to the views inside a single inventory row

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView itemName, itemQuantity, itemSKU;
        Button deleteButton;
        Button plusButton;
        Button minusButton;
        Button editButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemQuantity = itemView.findViewById(R.id.itemQuantity);
            itemSKU = itemView.findViewById(R.id.itemSKU);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            //plusButton = itemView.findViewById(R.id.plusButton);
            //minusButton = itemView.findViewById(R.id.minusButton);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }
}

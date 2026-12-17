package com.example.cs360project;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import android.widget.EditText;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import android.Manifest;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class InventoryActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private RecyclerView inventoryGrid;
    private InventoryAdapter adapter;
    private ArrayList<InventoryItem> itemList;

    //initializes the screen, binds the views, and sets the listeners


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);
        dbHelper = new DatabaseHelper(this);
        inventoryGrid = findViewById(R.id.inventoryGrid);
        Button addItemButton = findViewById(R.id.addItemButton);
        itemList = new ArrayList<>();
        adapter = new InventoryAdapter(itemList, this);
        inventoryGrid.setLayoutManager(new GridLayoutManager(this, 2));
        inventoryGrid.setAdapter(adapter);

        loadItems();

        addItemButton.setOnClickListener(v -> {
            boolean added = dbHelper.addItem("New Item", 10, "SKU" + System.currentTimeMillis());
            if (added) {
                loadItems();
                Toast.makeText(this, "Item added", Toast.LENGTH_SHORT).show();
            }

        });
    }

    //loads every inventory from the database into the recyclerview
    public void loadItems() {
        itemList.clear();
        Cursor cursor = dbHelper.getAllItems();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_NAME));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_QTY));
                String sku = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ITEM_SKU));
                itemList.add(new InventoryItem(id, name, qty, sku));

            }
            while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    //deletes an item and refreshes the grid

    public void deleteItem(int id) {
        if (dbHelper.deleteItem(id)) {
            loadItems();
            Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
        }
    }

    //updates the quantity and sends a low stock sms if permission is granted and qty <=5
    public void updateQuantity(int id, int newQty) {
        if (dbHelper.updateQuantity(id, newQty)) {
            loadItems();
            if (newQty <= 5) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                    sendLowInventorySms("Item stock is low");
                }
                else {
                    Toast.makeText(this, "SMS alerts not enabled", Toast.LENGTH_SHORT).show();
                }
            }

        }
    }

    //sends an sms alert

    private void sendLowInventorySms(String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage("9039186999", null, message, null, null);
            Toast.makeText(this, "Message sent", Toast.LENGTH_SHORT).show();
        }
        catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS", Toast.LENGTH_SHORT).show();
        }
    }





    //shows a dialog so the user can type new qty for an item

    public void showQuantityDialog(int itemId, String itemName, int currentQty) {
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(currentQty));
        input.setSelection(input.getText().length());
        new androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Update Quantity")
                .setMessage(itemName).setView(input).setPositiveButton("Save", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (!value.isEmpty()) {
                        int newQty = Integer.parseInt(value);
                        updateQuantity(itemId, newQty);
                    }
                }).setNegativeButton("Cancel", null).show();
    }
}

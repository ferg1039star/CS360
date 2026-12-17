package com.example.cs360project;

public class InventoryItem {
    public int id;
    public String name;
    public int quantity;
    public String sku;

    public InventoryItem(int id, String name, int quantity, String sku) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.sku = sku;
    }
}

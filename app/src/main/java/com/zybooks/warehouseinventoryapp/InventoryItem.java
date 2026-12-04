package com.zybooks.warehouseinventoryapp;

public class InventoryItem {
    private int id;
    private String name;
    private String sku;
    private int quantity;
    private String location;

    // Standard constructor for holding warehouse items from the database
    public InventoryItem(int id, String name, String sku, int quantity, String location) {
        this.id = id;
        this.name = name;
        this.sku = sku;
        this.quantity = quantity;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSku() {
        return sku;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getLocation() {
        return location;
    }
}

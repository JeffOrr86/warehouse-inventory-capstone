package com.zybooks.warehouseinventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database setup information
    private static final String DATABASE_NAME = "warehouse_inventory.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_ITEMS = "items";

    // User columns
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_NAME = "username";
    public static final String COL_USER_PASS = "password";

    // Item columns
    public static final String COL_ITEM_ID = "id";
    public static final String COL_ITEM_NAME = "name";
    public static final String COL_ITEM_SKU = "sku";
    public static final String COL_ITEM_QTY = "quantity";
    public static final String COL_ITEM_LOC = "location";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Table for login and user accounts
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_NAME + " TEXT UNIQUE, "
                + COL_USER_PASS + " TEXT)";
        db.execSQL(createUsersTable);

        // Table for warehouse inventory items
        String createItemsTable = "CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ITEM_NAME + " TEXT, "
                + COL_ITEM_SKU + " TEXT, "
                + COL_ITEM_QTY + " INTEGER, "
                + COL_ITEM_LOC + " TEXT)";
        db.execSQL(createItemsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    // Check if the username is already registered in the system
    public boolean checkUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_NAME + "=?", new String[]{username}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Insert a brand new user into SQLite
    public boolean addUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, username);
        values.put(COL_USER_PASS, password);
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // Check username and password match for login
    public boolean verifyUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_NAME + "=? AND " + COL_USER_PASS + "=?",
                new String[]{username, password}, null, null, null);
        boolean isValid = (cursor.getCount() > 0);
        cursor.close();
        return isValid;
    }

    // Add a new inventory row
    public long insertItem(String name, String sku, int quantity, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_NAME, name);
        values.put(COL_ITEM_SKU, sku);
        values.put(COL_ITEM_QTY, quantity);
        values.put(COL_ITEM_LOC, location);
        return db.insert(TABLE_ITEMS, null, values);
    }

    // Read all inventory rows for the grid
    public List<InventoryItem> getAllInventoryItems() {
        List<InventoryItem> items = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ITEMS + " ORDER BY " + COL_ITEM_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ITEM_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_NAME));
                String sku = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_SKU));
                int qty = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ITEM_QTY));
                String loc = cursor.getString(cursor.getColumnIndexOrThrow(COL_ITEM_LOC));

                items.add(new InventoryItem(id, name, sku, qty, loc));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return items;
    }

    // Update quantity for increment and decrement actions
    public int updateQuantity(int itemId, int newQuantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ITEM_QTY, newQuantity);
        return db.update(TABLE_ITEMS, values, COL_ITEM_ID + "=?", new String[]{String.valueOf(itemId)});
    }

    // Delete item from database
    public int deleteItem(int itemId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_ITEMS, COL_ITEM_ID + "=?", new String[]{String.valueOf(itemId)});
    }
}

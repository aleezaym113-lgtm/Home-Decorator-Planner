package com.example.homedecoratorplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HomeDecorator.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_DECOR = "decor_items";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_CATEGORY = "category";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_IS_FAVORITE = "is_favorite";
    public static final String COLUMN_IS_SYNCED = "is_synced";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_DECOR + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_TITLE + " TEXT NOT NULL, "
                + COLUMN_CATEGORY + " TEXT, "
                + COLUMN_PRICE + " REAL, "
                + COLUMN_DESCRIPTION + " TEXT, "
                + COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0, "
                + COLUMN_IS_SYNCED + " INTEGER DEFAULT 0"
                + ");";
        db.execSQL(CREATE_TABLE);

        seedInitialData(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        insertSample(db, "Modern Velvet Sofa", "Living Room", 599.99, "Navy blue 3-seater sofa with gold accents", 1);
        insertSample(db, "King Wooden Bed Frame", "Bedroom", 749.00, "Solid oak bed frame with upholstered headboard", 0);
        insertSample(db, "Marble Top Dining Table", "Kitchen", 420.50, "6-seater minimalist marble dining table", 1);
        insertSample(db, "Ergonomic Office Chair", "Office", 189.99, "Breathable mesh chair with lumbar support", 0);
        insertSample(db, "Boho Ceramic Table Lamp", "Living Room", 45.00, "Warm ambient lighting ceramic lamp", 0);
        insertSample(db, "Scandinavian Nightstand", "Bedroom", 120.00, "2-drawer light wood bedside table", 1);
    }

    private void insertSample(SQLiteDatabase db, String title, String cat, double price, String desc, int fav) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, title);
        values.put(COLUMN_CATEGORY, cat);
        values.put(COLUMN_PRICE, price);
        values.put(COLUMN_DESCRIPTION, desc);
        values.put(COLUMN_IS_FAVORITE, fav);
        values.put(COLUMN_IS_SYNCED, 1);
        db.insert(TABLE_DECOR, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DECOR);
        onCreate(db);
    }

    public long insertDecorItem(DecorItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_CATEGORY, item.getCategory());
        values.put(COLUMN_PRICE, item.getPrice());
        values.put(COLUMN_DESCRIPTION, item.getDescription());
        values.put(COLUMN_IS_FAVORITE, item.isFavorite() ? 1 : 0);
        values.put(COLUMN_IS_SYNCED, 0);
        long id = db.insert(TABLE_DECOR, null, values);
        db.close();
        return id;
    }

    public List<DecorItem> getAllDecorItems() {
        List<DecorItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_DECOR, null, null, null, null, null, COLUMN_ID + " DESC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                String cat = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY));
                double price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION));
                boolean fav = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_IS_FAVORITE)) == 1;

                list.add(new DecorItem(id, title, cat, price, desc, fav));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    public int updateDecorItem(DecorItem item) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, item.getTitle());
        values.put(COLUMN_CATEGORY, item.getCategory());
        values.put(COLUMN_PRICE, item.getPrice());
        values.put(COLUMN_DESCRIPTION, item.getDescription());
        values.put(COLUMN_IS_FAVORITE, item.isFavorite() ? 1 : 0);
        values.put(COLUMN_IS_SYNCED, 0);

        int rows = db.update(TABLE_DECOR, values, COLUMN_ID + "=?", new String[]{String.valueOf(item.getId())});
        db.close();
        return rows;
    }

    public void deleteDecorItem(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_DECOR, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
}

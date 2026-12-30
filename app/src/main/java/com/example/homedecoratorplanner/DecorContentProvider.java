package com.example.homedecoratorplanner;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class DecorContentProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.homedecoratorplanner.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/decor_items");

    private static final int DECOR_ITEMS = 1;
    private static final int DECOR_ITEM_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, "decor_items", DECOR_ITEMS);
        uriMatcher.addURI(AUTHORITY, "decor_items/#", DECOR_ITEM_ID);
    }

    private DatabaseHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new DatabaseHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;
        int match = uriMatcher.match(uri);

        switch (match) {
            case DECOR_ITEMS:
                cursor = db.query(DatabaseHelper.TABLE_DECOR, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case DECOR_ITEM_ID:
                selection = DatabaseHelper.COLUMN_ID + "=?";
                selectionArgs = new String[]{String.valueOf(ContentUris.parseId(uri))};
                cursor = db.query(DatabaseHelper.TABLE_DECOR, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case DECOR_ITEMS:
                return "vnd.android.cursor.dir/vnd.com.example.homedecoratorplanner.decor_items";
            case DECOR_ITEM_ID:
                return "vnd.android.cursor.item/vnd.com.example.homedecoratorplanner.decor_items";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(DatabaseHelper.TABLE_DECOR, null, values);
        if (id > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
            return ContentUris.withAppendedId(CONTENT_URI, id);
        }
        return null;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(DatabaseHelper.TABLE_DECOR, selection, selectionArgs);
        if (rows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rows;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.update(DatabaseHelper.TABLE_DECOR, values, selection, selectionArgs);
        if (rows > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rows;
    }
}

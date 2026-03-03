package com.ripprotocol.keynest;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "keynest.db";
    private static final int DATABASE_VERSION = 2; // увеличено из-за структурных изменений

    // === Таблица entries ===
    public static final String TABLE_ENTRIES = "entries";
    public static final String COLUMN_ENTRY_ID = "_id";          // ← обязательно _id для SimpleCursorAdapter
    public static final String COLUMN_TITLE = "title";
    public static final String COLUMN_LOGIN = "login";
    public static final String COLUMN_NOTE = "note";
    public static final String COLUMN_CATEGORY_ID_REF = "category_id";

    // === Таблица categories ===
    public static final String TABLE_CATEGORIES = "categories";
    public static final String COLUMN_CATEGORY_ID = "_id";
    public static final String COLUMN_CATEGORY_NAME = "name";

    // SQL: создание таблицы записей
    private static final String CREATE_TABLE_ENTRIES =
            "CREATE TABLE " + TABLE_ENTRIES + " (" +
                    COLUMN_ENTRY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT NOT NULL, " +
                    COLUMN_LOGIN + " TEXT, " +
                    COLUMN_NOTE + " TEXT NOT NULL, " +
                    COLUMN_CATEGORY_ID_REF + " INTEGER NOT NULL" +
                    ");";

    // SQL: создание таблицы категорий
    private static final String CREATE_TABLE_CATEGORIES =
            "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                    COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CATEGORY_NAME + " TEXT NOT NULL UNIQUE" +
                    ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_CATEGORIES);
        db.execSQL(CREATE_TABLE_ENTRIES);
        insertDefaultCategories(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ENTRIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        onCreate(db);
    }

    // Вставка стандартных категорий при первом запуске
    private void insertDefaultCategories(SQLiteDatabase db) {
        String[] defaults = {"Соцсети", "Почта", "Учёба", "Развлечения", "Другое"};
        for (String name : defaults) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_CATEGORY_NAME, name);
            db.insert(TABLE_CATEGORIES, null, values);
        }
    }

    // === Методы для категорий ===

    public List<String> getAllCategoryNames() {
        List<String> names = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES,
                new String[]{COLUMN_CATEGORY_NAME},
                null, null, null, null, null);
        while (cursor.moveToNext()) {
            names.add(cursor.getString(0));
        }
        cursor.close();
        return names;
    }

    public long addCategory(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY_NAME, name.trim());
        return db.insert(TABLE_CATEGORIES, null, values); // вернёт -1 при дубликате (из-за UNIQUE)
    }

    public long getCategoryIdByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES,
                new String[]{COLUMN_CATEGORY_ID},
                COLUMN_CATEGORY_NAME + "=?",
                new String[]{name}, null, null, null);
        long id = -1;
        if (cursor.moveToFirst()) {
            id = cursor.getLong(0);
        }
        cursor.close();
        return id;
    }

    public String getCategoryNameById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES,
                new String[]{COLUMN_CATEGORY_NAME},
                COLUMN_CATEGORY_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        String name = "—";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }
}
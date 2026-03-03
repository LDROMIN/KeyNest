package com.ripprotocol.keynest;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class EditEntryActivity extends AppCompatActivity {

    private EditText titleInput, loginInput, noteInput;
    private Spinner tagSpinner;
    private ImageButton addCategoryButton;
    private Button saveButton;
    private DatabaseHelper dbHelper;
    private long entryId = -1; // -1 = новая запись

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_entry);

        dbHelper = new DatabaseHelper(this);
        titleInput = findViewById(R.id.titleInput);
        loginInput = findViewById(R.id.loginInput);
        noteInput = findViewById(R.id.noteInput);
        tagSpinner = findViewById(R.id.tagSpinner);
        addCategoryButton = findViewById(R.id.addCategoryButton);
        saveButton = findViewById(R.id.saveButton);

        loadCategories();

        addCategoryButton.setOnClickListener(v -> showAddCategoryDialog());

        Intent intent = getIntent();
        if (intent.hasExtra("ENTRY_ID")) {
            entryId = intent.getLongExtra("ENTRY_ID", -1);
            loadEntry(entryId);
        }
    }

    private void loadCategories() {
        List<String> categories = dbHelper.getAllCategoryNames();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tagSpinner.setAdapter(adapter);
    }

    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Новая категория");

        final EditText input = new EditText(this);
        input.setHint("Введите название");
        builder.setView(input);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String name = input.getText().toString().trim();
            if (!name.isEmpty()) {
                long result = dbHelper.addCategory(name);
                if (result != -1) {
                    loadCategories();
                    tagSpinner.setSelection(tagSpinner.getCount() - 1);
                } else {
                    Toast.makeText(this, "Категория уже существует", Toast.LENGTH_SHORT).show();
                }
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void loadEntry(long id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_ENTRIES,
                null,
                DatabaseHelper.COLUMN_ENTRY_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null
        );
        if (cursor.moveToFirst()) {
            titleInput.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE)));
            loginInput.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOGIN)));
            noteInput.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE)));

            long catId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID_REF));
            String categoryName = dbHelper.getCategoryNameById(catId);
            for (int i = 0; i < tagSpinner.getCount(); i++) {
                if (tagSpinner.getItemAtPosition(i).equals(categoryName)) {
                    tagSpinner.setSelection(i);
                    break;
                }
            }
        }
        cursor.close();
    }

    public void saveEntry(View view) {
        String title = titleInput.getText().toString().trim();
        String login = loginInput.getText().toString().trim();
        String note = noteInput.getText().toString().trim();
        String selectedCategory = tagSpinner.getSelectedItem().toString();

        if (title.isEmpty() || note.isEmpty()) {
            Toast.makeText(this, "Название и заметка обязательны", Toast.LENGTH_SHORT).show();
            return;
        }

        long categoryId = dbHelper.getCategoryIdByName(selectedCategory);
        if (categoryId == -1) {
            Toast.makeText(this, "Ошибка: категория не найдена", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues values = new android.content.ContentValues();
        values.put(DatabaseHelper.COLUMN_TITLE, title);
        values.put(DatabaseHelper.COLUMN_LOGIN, login);
        values.put(DatabaseHelper.COLUMN_NOTE, note);
        values.put(DatabaseHelper.COLUMN_CATEGORY_ID_REF, categoryId);

        if (entryId == -1) {
            db.insert(DatabaseHelper.TABLE_ENTRIES, null, values);
        } else {
            db.update(DatabaseHelper.TABLE_ENTRIES, values,
                    DatabaseHelper.COLUMN_ENTRY_ID + "=?", new String[]{String.valueOf(entryId)});
        }
        db.close();

        Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
        finish();
    }
}
package com.ripprotocol.keynest;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class EntryViewActivity extends AppCompatActivity {

    private long entryId;
    private DatabaseHelper dbHelper;
    private TextView titleView, loginView, noteView, tagView;
    private Button editButton, deleteButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_entry_view);

        dbHelper = new DatabaseHelper(this);
        titleView = findViewById(R.id.titleView);
        loginView = findViewById(R.id.loginView);
        noteView = findViewById(R.id.noteView);
        tagView = findViewById(R.id.tagView);
        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);

        entryId = getIntent().getLongExtra("ENTRY_ID", -1);
        if (entryId == -1) {
            finish();
            return;
        }

        loadEntry();

        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, EditEntryActivity.class);
            intent.putExtra("ENTRY_ID", entryId);
            startActivity(intent);
        });

        deleteButton.setOnClickListener(v -> confirmDelete());
    }

    private void loadEntry() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_ENTRIES,
                null,
                DatabaseHelper.COLUMN_ENTRY_ID + "=?",
                new String[]{String.valueOf(entryId)},
                null, null, null
        );
        if (cursor.moveToFirst()) {
            titleView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE)));
            loginView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LOGIN)));
            noteView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_NOTE)));

            long catId = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CATEGORY_ID_REF));
            String categoryName = dbHelper.getCategoryNameById(catId);
            tagView.setText(categoryName);
        } else {
            Toast.makeText(this, "Запись не найдена", Toast.LENGTH_SHORT).show();
            finish();
        }
        cursor.close();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Удалить запись?")
                .setMessage("Это действие нельзя отменить.")
                .setPositiveButton("Удалить", (dialog, which) -> deleteEntry())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteEntry() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted = db.delete(DatabaseHelper.TABLE_ENTRIES,
                DatabaseHelper.COLUMN_ENTRY_ID + "=?",
                new String[]{String.valueOf(entryId)});
        db.close();

        if (rowsDeleted > 0) {
            Toast.makeText(this, "Запись удалена", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Ошибка при удалении", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
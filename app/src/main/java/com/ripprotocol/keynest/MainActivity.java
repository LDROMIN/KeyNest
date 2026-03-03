// MainActivity.java
package com.ripprotocol.keynest;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView entriesList;
    private SimpleCursorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        entriesList = findViewById(R.id.entriesList);

        // Настройка адаптера для списка
        String[] from = {DatabaseHelper.COLUMN_TITLE, DatabaseHelper.COLUMN_LOGIN};
        int[] to = {android.R.id.text1, android.R.id.text2};

        adapter = new SimpleCursorAdapter(
                this,
                R.layout.list_item_entry,  // ← вот так
                null,
                from,
                to,
                0
        );

        entriesList.setAdapter(adapter);
        loadEntries();

        // Клик по элементу → открыть запись
        entriesList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(MainActivity.this, EntryViewActivity.class);
            intent.putExtra("ENTRY_ID", id);
            startActivity(intent);
        });

        // Добавление новой записи по кнопке "+"
        findViewById(R.id.addButton).setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EditEntryActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEntries(); // Обновляем список при возврате
    }

    private void loadEntries() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(
                DatabaseHelper.TABLE_ENTRIES,
                null, null, null, null, null,
                DatabaseHelper.COLUMN_TITLE
        );
        adapter.swapCursor(cursor);
    }
}
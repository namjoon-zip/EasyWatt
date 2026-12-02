package com.example.easywatt;

import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    // Declare variables and View objects
    String[] register;
    long[] ids;

    ListView ListView01;
    TextView textEmpty;

    // Access database
    DataHelper dbcenter;
    protected Cursor cursor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.history_activity);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    int padding = (int) (20 *
                            getResources().getDisplayMetrics().density);

                    v.setPadding(
                            bars.left + padding,
                            bars.top + padding,
                            bars.right + padding,
                            bars.bottom + padding);

                    return insets;
                });

        // Initialize database
        dbcenter = new DataHelper(this);

        // Assign View objects
        ListView01 = findViewById(R.id.listView1);
        textEmpty = findViewById(R.id.textEmpty);

        // Display message when no records exist
        ListView01.setEmptyView(textEmpty);

        // Open selected bill details
        ListView01.setOnItemClickListener(
                new AdapterView.OnItemClickListener() {

                    @Override
                    public void onItemClick(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        Intent intent = new Intent(
                                HistoryActivity.this,
                                ViewBillActivity.class);

                        intent.putExtra("id", ids[position]);

                        startActivity(intent);
                    }
                });

        // Back button
        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());
    }

    // Refresh list when returning to this page
    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    // Retrieve data from SQLite database
    public void RefreshList() {

        SQLiteDatabase db =
                dbcenter.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT id, month, finalcost FROM bills " +
                        "ORDER BY CASE month " +
                        "WHEN 'January' THEN 1 " +
                        "WHEN 'February' THEN 2 " +
                        "WHEN 'March' THEN 3 " +
                        "WHEN 'April' THEN 4 " +
                        "WHEN 'May' THEN 5 " +
                        "WHEN 'June' THEN 6 " +
                        "WHEN 'July' THEN 7 " +
                        "WHEN 'August' THEN 8 " +
                        "WHEN 'September' THEN 9 " +
                        "WHEN 'October' THEN 10 " +
                        "WHEN 'November' THEN 11 " +
                        "WHEN 'December' THEN 12 END, id",
                null);

        register = new String[cursor.getCount()];
        ids = new long[cursor.getCount()];

        // Retrieve each saved record
        for (int cc = 0; cc < cursor.getCount(); cc++) {

            cursor.moveToPosition(cc);

            ids[cc] = cursor.getLong(0);

            register[cc] = cursor.getString(1)
                    + "     "
                    + String.format(
                    Locale.US,
                    "RM %.2f",
                    cursor.getDouble(2));
        }

        cursor.close();

        // Display month and final cost in ListView
        ListView01.setAdapter(
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_list_item_1,
                        register));

        ListView01.setSelected(true);

        ((ArrayAdapter<?>) ListView01.getAdapter())
                .notifyDataSetInvalidated();
    }

    // Close database connection
    @Override
    protected void onDestroy() {

        if (dbcenter != null) {
            dbcenter.close();
        }

        super.onDestroy();
    }
}

package com.example.easywatt;

import android.os.Bundle;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    DataHelper dbcenter;
    protected Cursor cursor;

    TextView textMonth, textUnit, textRebate;
    TextView textTotal, textFinal;

    long billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bill);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        dbcenter = new DataHelper(this);

        textMonth = findViewById(R.id.textMonth);
        textUnit = findViewById(R.id.textUnit);
        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);

        billId = getIntent().getLongExtra("id", -1);

        // Edit button
        findViewById(R.id.buttonEdit)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            ViewBillActivity.this,
                            MainActivity.class);

                    intent.putExtra("edit_id", billId);

                    startActivity(intent);
                });

        // Delete button
        findViewById(R.id.buttonDelete)
                .setOnClickListener(v -> deleteBill());

        // Back button
        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        displayBill();
    }

    // Retrieve selected record
    public void displayBill() {

        SQLiteDatabase db =
                dbcenter.getReadableDatabase();

        cursor = db.rawQuery(
                "SELECT * FROM bills WHERE id=?",
                new String[]{String.valueOf(billId)});

        if (cursor.moveToFirst()) {

            textMonth.setText(cursor.getString(1));

            textUnit.setText("Electricity usage: "
                    + cursor.getInt(2) + " kWh");

            textRebate.setText("Rebate: "
                    + cursor.getInt(3) + "%");

            textTotal.setText(String.format(
                    Locale.US,
                    "Total charges: RM %.2f",
                    cursor.getDouble(4)));

            textFinal.setText(String.format(
                    Locale.US,
                    "RM %.2f",
                    cursor.getDouble(5)));

        } else {

            Toast.makeText(this,
                    "Record not found",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
    }

    // Delete selected record
    public void deleteBill() {

        AlertDialog.Builder builder =
                new AlertDialog.Builder(this);

        builder.setTitle("Delete record");

        builder.setMessage(
                "Are you sure you want to delete this bill?");

        builder.setPositiveButton(
                "Delete", (dialog, which) -> {

                    SQLiteDatabase db =
                            dbcenter.getWritableDatabase();

                    db.execSQL(
                            "DELETE FROM bills WHERE id=?",
                            new Object[]{billId});

                    Toast.makeText(
                            getApplicationContext(),
                            "Bill successfully deleted",
                            Toast.LENGTH_SHORT).show();

                    finish();
                });

        builder.setNegativeButton("Cancel", null);

        builder.show();
    }
}

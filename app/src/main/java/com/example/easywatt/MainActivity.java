
package com.example.easywatt;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class MainActivity extends AppCompatActivity {

    // Database
    DataHelper dbcenter;
    long editId = -1;

    // Declare View objects
    Spinner spinnerMonth;
    EditText textUnit;
    SeekBar seekBarRebate;

    TextView textRebate, textTotal, textFinal;

    Button btnCalculate, btnSave, btnHistory, btnAbout;

    // Declare variables
    String month;
    int unit, rebate;
    double total, finalCost;

    String[] months = {
            "Select month",
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        dbcenter = new DataHelper(this);

        // Set system bar padding
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom);

                    return insets;
                });

        // Assign View objects
        spinnerMonth = findViewById(R.id.spinnerMonth);
        textUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);

        textRebate = findViewById(R.id.textViewRebate);
        textTotal = findViewById(R.id.textViewTotal);
        textFinal = findViewById(R.id.textViewFinal);

        btnCalculate = findViewById(R.id.buttonCalculate);
        btnSave = findViewById(R.id.buttonSave);
        btnHistory = findViewById(R.id.buttonHistory);
        btnAbout = findViewById(R.id.buttonAbout);

        // Populate month dropdown
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        months);

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);

        spinnerMonth.setAdapter(adapter);

        // Display rebate percentage
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        textRebate.setText(
                                "Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        if (calculateBill()) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Calculation successful",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
                });

        // Save or update button
        btnSave.setEnabled(true);

        btnSave.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        saveBill();
                    }
                });

        // History button
        btnHistory.setEnabled(true);

        btnHistory.setOnClickListener(
                new View.OnClickListener() {

                    @Override
                    public void onClick(View v) {

                        Intent intent = new Intent(
                                MainActivity.this,
                                HistoryActivity.class);

                        startActivity(intent);
                    }
                });

        // About button
        btnAbout.setEnabled(true);

        btnAbout.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {

                Intent intent = new Intent(
                        MainActivity.this,
                        AboutActivity.class);

                startActivity(intent);
            }
        });

        // Check whether editing an existing bill
        editId = getIntent().getLongExtra("edit_id", -1);

        if (editId != -1) {

            btnSave.setText("Update record");

            btnHistory.setVisibility(View.GONE);
            btnAbout.setVisibility(View.GONE);

            loadEditBill();
        }
    }

    // Method to calculate electricity bill
    public boolean calculateBill() {

        textTotal.setText("RM 0.00");
        textFinal.setText("RM 0.00");

        // Validate month
        if (spinnerMonth.getSelectedItemPosition() <= 0) {

            Toast.makeText(
                    this,
                    "Please select a month",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        // Retrieve electricity usage
        String input =
                textUnit.getText().toString().trim();

        // Validate empty input
        if (input.isEmpty()) {

            textUnit.setError(
                    "Please enter electricity usage");

            textUnit.requestFocus();

            return false;
        }

        // Convert input to integer
        try {

            unit = Integer.parseInt(input);

        } catch (NumberFormatException e) {

            textUnit.setError(
                    "Please enter a valid number");

            return false;
        }

        // Validate electricity usage
        if (unit < 1 || unit > 1000) {

            textUnit.setError(
                    "Enter usage between 1 and 1000 kWh");

            textUnit.requestFocus();

            return false;
        }

        textUnit.setError(null);

        // Retrieve selected month and rebate
        month = spinnerMonth.getSelectedItem().toString();

        rebate = seekBarRebate.getProgress();

        // Calculate total charges
        if (unit <= 200) {

            total = unit * 0.218;

        } else if (unit <= 300) {

            total = (200 * 0.218)
                    + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            total = (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);

        } else {

            total = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }

        // Calculate final cost after rebate
        BigDecimal amount = BigDecimal.valueOf(total)
                .setScale(3, RoundingMode.HALF_UP);

        BigDecimal discount =
                BigDecimal.valueOf(100 - rebate)
                        .movePointLeft(2);

        finalCost = amount.multiply(discount)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        // Display calculation results
        textTotal.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        total));

        textFinal.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        finalCost));

        return true;
    }

    // Method to save or update electricity bill
    public void saveBill() {

        // Validate and calculate before saving
        if (!calculateBill()) {
            return;
        }

        try {

            SQLiteDatabase db =
                    dbcenter.getWritableDatabase();

            if (editId == -1) {

                // INSERT new record
                db.execSQL(
                        "INSERT INTO bills " +
                                "(month, unit, rebate, total, finalcost) " +
                                "VALUES (?, ?, ?, ?, ?)",

                        new Object[]{
                                month,
                                unit,
                                rebate,
                                total,
                                finalCost
                        });

                Toast.makeText(
                        getApplicationContext(),
                        "Bill successfully saved",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                // UPDATE existing record
                db.execSQL(
                        "UPDATE bills SET " +
                                "month=?, unit=?, rebate=?, " +
                                "total=?, finalcost=? WHERE id=?",

                        new Object[]{
                                month,
                                unit,
                                rebate,
                                total,
                                finalCost,
                                editId
                        });

                Toast.makeText(
                        getApplicationContext(),
                        "Bill successfully updated",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to save bill: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Method to load an existing bill for editing
    public void loadEditBill() {

        SQLiteDatabase db =
                dbcenter.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills WHERE id=?",
                new String[]{String.valueOf(editId)});

        if (cursor.moveToFirst()) {

            // Retrieve saved month
            String savedMonth = cursor.getString(1);

            for (int i = 0; i < months.length; i++) {

                if (months[i].equals(savedMonth)) {

                    spinnerMonth.setSelection(i);
                    break;
                }
            }

            // Retrieve electricity usage
            textUnit.setText(
                    String.valueOf(cursor.getInt(2)));

            // Retrieve rebate
            int savedRebate = cursor.getInt(3);

            seekBarRebate.setProgress(savedRebate);

            textRebate.setText(
                    "Rebate: " + savedRebate + "%");

            // Display saved total charges
            textTotal.setText(
                    String.format(
                            Locale.US,
                            "RM %.2f",
                            cursor.getDouble(4)));

            // Display saved final cost
            textFinal.setText(
                    String.format(
                            Locale.US,
                            "RM %.2f",
                            cursor.getDouble(5)));

        } else {

            Toast.makeText(
                    this,
                    "Record not found",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }

        cursor.close();
    }

    @Override
    protected void onDestroy() {

        if (dbcenter != null) {
            dbcenter.close();
        }

        super.onDestroy();
    }
}

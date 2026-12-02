
package com.example.easywatt;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DataHelper extends SQLiteOpenHelper {

    // Database name
    private static final String DATABASE_NAME =
            "electricitybill.db";

    // Database version
    private static final int DATABASE_VERSION = 1;

    // Constructor
    public DataHelper(Context context) {
        super(context, DATABASE_NAME,
                null, DATABASE_VERSION);
    }

    // Create table
    @Override
    public void onCreate(SQLiteDatabase db) {

        String sql = "CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NOT NULL, " +
                "unit INTEGER NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "total REAL NOT NULL, " +
                "finalcost REAL NOT NULL);";

        Log.d("Data", "onCreate: " + sql);

        db.execSQL(sql);
    }

    // Upgrade database
    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

    }
}

package com.example.cs360nagyappproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class UserWeight extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "weight.db";
    private static final int VERSION = 1;

    public UserWeight(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    private static final class WeightTable {
        private static final String TABLE = "users";
        private static final String COL_ID = "_id";
        private static final String COL_USER_ID = "user_id";
        private static final String COL_NAME = "Name";
        private static final String COL_WEIGHT = "Weight";
        private static final String COL_DATE = "Date";
        private static final String COL_START = "Start";
        private static final String COL_GOAL = "Goal";
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("create table if not exists " + WeightTable.TABLE + " (" +
                WeightTable.COL_ID + " integer primary key autoincrement, " +
                WeightTable.COL_USER_ID + " text, " +
                WeightTable.COL_WEIGHT + " text, " +
                WeightTable.COL_DATE + " text, " +
                WeightTable.COL_START + " text, " +
                WeightTable.COL_GOAL + " text);" );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion,
                          int newVersion) {
        db.execSQL("drop table if exists " + WeightTable.TABLE);
        onCreate(db);
    }

    public long AddUserWeight(long user_id, String weight, LocalDate date) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(WeightTable.COL_USER_ID, user_id);
        values.put(WeightTable.COL_WEIGHT, weight);
        values.put(WeightTable.COL_DATE, String.valueOf(date));

        return db.insert(WeightTable.TABLE, null, values);
    }

    public void AddUserStart(String user_id, String weight) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(WeightTable.COL_START, weight);

        // Update existing start row if present; otherwise insert once
        int rows = db.update(
                WeightTable.TABLE,
                values,
                WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_START + " IS NOT NULL",
                new String[]{user_id}
        );

        if (rows == 0) {
            values.put(WeightTable.COL_USER_ID, user_id);
            db.insert(WeightTable.TABLE, null, values);
        }
    }

    public void AddUserGoal(String user_id, String weight) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(WeightTable.COL_GOAL, weight);

        // Update existing goal row if present; otherwise insert once
        int rows = db.update(
                WeightTable.TABLE,
                values,
                WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_GOAL + " IS NOT NULL",
                new String[]{user_id}
        );

        if (rows == 0) {
            values.put(WeightTable.COL_USER_ID, user_id);
            db.insert(WeightTable.TABLE, null, values);
        }
    }

    public String GetUserStart(String user_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String start = null;

        String selection = WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_START + " IS NOT NULL";
        String[] selectionArgs = {String.valueOf(user_id)};

        Cursor cursor = db.query(
                WeightTable.TABLE, null, selection, selectionArgs,
                null, null, null
        );

        if (cursor.moveToFirst()) {
            start = cursor.getString(cursor.getColumnIndexOrThrow(WeightTable.COL_START));
        }
        cursor.close();

        return start;

    }

    public String GetUserGoal(String user_id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String goal = null;

        String selection = WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_GOAL + " IS NOT NULL";
        String[] selectionArgs = {String.valueOf(user_id)};

        Cursor cursor = db.query(
                WeightTable.TABLE, null, selection, selectionArgs,
                null, null, null
        );

        if (cursor.moveToFirst()) {
            goal = cursor.getString(cursor.getColumnIndexOrThrow(WeightTable.COL_GOAL));
        }
        cursor.close();

        return goal;
    }

    public Map<Long, WeightEntry> getUserWeights(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_WEIGHT +
                " IS NOT NULL AND " + WeightTable.COL_DATE + " IS NOT NULL";
        String[] selectionArgs = {String.valueOf(userId)};
        String orderBy = WeightTable.COL_DATE + " DESC";
        Map<Long, WeightEntry> entries = new HashMap<>();

        Cursor cursor = db.query(WeightTable.TABLE, null, selection, selectionArgs,
                null, null, orderBy);

        while (cursor.moveToNext()) {
            long id = cursor.getLong(cursor.getColumnIndexOrThrow(WeightTable.COL_ID));
            String weight = cursor.getString(cursor.getColumnIndexOrThrow(WeightTable.COL_WEIGHT));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(WeightTable.COL_DATE));

            entries.put(id, new WeightEntry(id, userId, weight, date));
        }
        cursor.close();
        return entries;
    }

    public String GetLatestWeight(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String latestWeight = null;

        String selection = WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_WEIGHT + " IS NOT NULL";
        String[] selectionArgs = {String.valueOf(userId)};
        String orderBy = WeightTable.COL_ID + " DESC, " + WeightTable.COL_DATE + " DESC";

        Cursor cursor = db.query(
                WeightTable.TABLE,
                new String[]{WeightTable.COL_WEIGHT},
                selection,
                selectionArgs,
                null,
                null,
                orderBy,
                "1"
        );

        if (cursor.moveToFirst()) {
            latestWeight = cursor.getString(cursor.getColumnIndexOrThrow(WeightTable.COL_WEIGHT));
        }
        cursor.close();

        return latestWeight;
    }

    public void updateUserWeight(long weightId, String newWeight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(WeightTable.COL_WEIGHT, newWeight);

        String whereClause = WeightTable.COL_ID + " = ?";
        String[] whereArgs = {String.valueOf(weightId)};
        db.update(WeightTable.TABLE, values, whereClause, whereArgs);
    }

    public void updateStart(long weightId, String newStart) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(WeightTable.COL_START, newStart);

        String whereClause = WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_START + " IS NOT NULL";
        String[] whereArgs = {String.valueOf(weightId)};
        db.update(WeightTable.TABLE, values, whereClause, whereArgs);
    }

    public void updateGoal(long weightId, String newGoal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(WeightTable.COL_GOAL, newGoal);

        String whereClause = WeightTable.COL_USER_ID + " = ? AND " + WeightTable.COL_GOAL + " IS NOT NULL";
        String[] whereArgs = {String.valueOf(weightId)};
        db.update(WeightTable.TABLE, values, whereClause, whereArgs);
    }

    public void deleteUserWeight(long weightId) {
        SQLiteDatabase db = this.getWritableDatabase();

        String whereClause = WeightTable.COL_ID + " = ?";
        String[] whereArgs = {String.valueOf(weightId)};
        db.delete(WeightTable.TABLE, whereClause, whereArgs);
    }
}
